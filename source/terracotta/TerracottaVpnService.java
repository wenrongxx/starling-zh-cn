package io.github.juanluci.starling;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.VpnService;
import android.os.Build;
import android.os.ParcelFileDescriptor;

import net.burningtnt.terracotta.TerracottaAndroidAPI;

/**
 * 陶瓦联机的 VpnService 宿主。
 *
 * 照 FoldCraftLauncher / ZalithLauncher2 的写法：Builder 只设 session 并排除自己，
 * 地址与路由由 TerracottaAndroidAPI.startVpnService 配置。
 * 第三方组件来源与授权见 THIRD_PARTY_NOTICES.md（AGPL-3.0-or-later）。
 */
public class TerracottaVpnService extends VpnService {
    public static final String ACTION_START = "io.github.juanluci.starling.TERRACOTTA_START";
    /** 只进前台等请求，不建隧道：先占好前台服务的位，联机时才不会再被系统拒绝启动。 */
    public static final String ACTION_PREPARE = "io.github.juanluci.starling.TERRACOTTA_PREPARE";
    private static final String CHANNEL = "terracotta";
    private static final int NOTIFICATION_ID = 7101;

    private static volatile TerracottaVpnService instance;

    private ParcelFileDescriptor tun;

    /** 当前 TUN 的 fd（没有时为 -1），给自检/状态显示用。 */
    public static int tunFd() {
        TerracottaVpnService service = instance;
        return service == null || service.tun == null ? -1 : service.tun.getFd();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        instance = this;
        startInForeground();

        if (intent != null && ACTION_PREPARE.equals(intent.getAction())) {
            // 只是占位：90 秒内没有真正的建隧道请求就自己退出，避免常驻前台通知。
            new Thread(() -> {
                try {
                    Thread.sleep(90_000);
                } catch (InterruptedException e) {
                    return;
                }
                if (tunFd() < 0) {
                    stopSelf();
                }
            }, "starling-terracotta-prepare-timeout").start();
            return START_STICKY;
        }
        if (intent == null || !ACTION_START.equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }

        Builder builder = new Builder().setSession("Starling 联机");
        try {
            builder.addDisallowedApplication(getPackageName());
        } catch (PackageManager.NameNotFoundException ignored) {
        }

        TerracottaAndroidAPI.VpnServiceRequest request;
        try {
            request = TerracottaAndroidAPI.getPendingVpnServiceRequest();
        } catch (IllegalStateException e) {
            // 没有挂起的请求（授权超时），不用建隧道。
            stopSelf();
            return START_NOT_STICKY;
        }
        try {
            tun = request.startVpnService(builder);
        } catch (Throwable e) {
            android.util.Log.e("StarlingTC", "startVpnService failed", e);
            stopSelf();
            return START_NOT_STICKY;
        }
        android.util.Log.i("StarlingTC", "vpn established fd=" + tunFd());
        return START_STICKY;
    }

    private void startInForeground() {
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (Build.VERSION.SDK_INT >= 26 && manager != null) {
            manager.createNotificationChannel(new NotificationChannel(
                    CHANNEL, "联机", NotificationManager.IMPORTANCE_LOW));
        }
        PendingIntent pending = PendingIntent.getActivity(
                this, 0, new Intent(this, GameActivity.class), PendingIntent.FLAG_IMMUTABLE);
        Notification notification = new Notification.Builder(this, CHANNEL)
                .setContentTitle("Starling 联机")
                .setContentText("正在通过陶瓦联机连接")
                .setSmallIcon(android.R.drawable.stat_sys_warning)
                .setContentIntent(pending)
                .build();
        startForeground(NOTIFICATION_ID, notification);
    }

    @Override
    public void onRevoke() {
        closeTun();
        stopSelf();
        super.onRevoke();
    }

    @Override
    public void onDestroy() {
        closeTun();
        instance = null;
        super.onDestroy();
    }

    private void closeTun() {
        if (tun != null) {
            try {
                tun.close();
            } catch (Exception ignored) {
            }
            tun = null;
        }
    }
}
