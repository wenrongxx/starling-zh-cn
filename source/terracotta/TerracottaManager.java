package io.github.juanluci.starling;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;

import net.burningtnt.terracotta.TerracottaAndroidAPI;

/**
 * 陶瓦联机的统一入口：UI（联机页）只调这里，不直接碰 TerracottaAndroidAPI。
 *
 * 所有方法都从后台线程调用；initialize 只会成功一次，之后复用。
 * 第三方组件来源与授权见 THIRD_PARTY_NOTICES.md（AGPL-3.0-or-later）。
 */
public final class TerracottaManager {
    private static boolean initialized;

    /** 初始化时传进来的 Activity：VPN 回调要用它拉起授权/服务。 */
    private static Activity appActivity;

    private TerracottaManager() {
    }

    /** 初始化（幂等）。返回 null 表示成功，否则是错误描述。 */
    public static synchronized String initialize(Activity activity) {
        if (initialized) {
            return null;
        }
        appActivity = activity;
        try {
            TerracottaAndroidAPI.Metadata meta = TerracottaAndroidAPI.initialize(
                    activity, TerracottaManager::onVpnRequested);
            android.util.Log.i("StarlingTC", "terracotta " + meta.getTerracottaVersion()
                    + " / EasyTier " + meta.getEasyTierVersion());
            initialized = true;
            return null;
        } catch (Throwable e) {
            android.util.Log.e("StarlingTC", "initialize failed", e);
            return String.valueOf(e);
        }
    }

    /** 当前状态（JSON 字符串）；未初始化时返回 {"state":"idle"}。 */
    public static String state() {
        if (!initialized) {
            return "{\"state\":\"idle\"}";
        }
        try {
            return TerracottaAndroidAPI.getState();
        } catch (Throwable e) {
            return "{\"state\":\"error\",\"message\":\"" + e + "\"}";
        }
    }

    /** 房主：等人加入。 */
    public static synchronized String startHosting(Activity activity) {
        String failure = initialize(activity);
        if (failure != null) {
            return failure;
        }
        try {
            String consentError = ensureConsent(activity);
            if (consentError != null) {
                return consentError;
            }
            vpnWatchdog(activity);
            // 房主：扫描局域网里的世界并创建房间（房间号会出现在状态里）。
            TerracottaAndroidAPI.setScanning(null, "Starling");
            return null;
        } catch (Throwable e) {
            android.util.Log.e("StarlingTC", "scanning failed", e);
            return String.valueOf(e);
        }
    }

    /** 加入别人的房间；返回 null 表示接受，否则是错误描述。 */
    public static synchronized String join(Activity activity, String room, String playerName) {
        String failure = initialize(activity);
        if (failure != null) {
            return failure;
        }
        try {
            if (TerracottaAndroidAPI.parseRoomCode(room) == null) {
                return "房间号不对";
            }
            String consentError = ensureConsent(activity);
            if (consentError != null) {
                return consentError;
            }
            // resetBeforeJoin：上一次的等待/房间可能还占着，先回到等待再加入。
            try {
                TerracottaAndroidAPI.setWaiting();
                Thread.sleep(200);
            } catch (Throwable ignored) {
            }
            if (!TerracottaAndroidAPI.setGuesting(room, playerName)) {
                return "加入失败";
            }
            vpnWatchdog(activity);
            return null;
        } catch (Throwable e) {
            return String.valueOf(e);
        }
    }

    /** 回到等待状态（相当于断开当前房间）。 */
    public static void stop() {
        if (!initialized) {
            return;
        }
        try {
            TerracottaAndroidAPI.setWaiting();
        } catch (Throwable e) {
            android.util.Log.w("StarlingTC", "setWaiting failed", e);
        }
        // 关掉 VpnService，把 TUN 释放掉（否则下一次联机会复用坏掉的接口）。
        try {
            Activity activity = appActivity;
            if (activity != null) {
                activity.stopService(new Intent(activity, TerracottaVpnService.class));
            }
        } catch (Throwable e) {
            android.util.Log.w("StarlingTC", "stop vpn service failed", e);
        }
    }

    /** 加入后主动盯一会儿：陶瓦的 native 回调不一定在 UI 线程上，这里兜底。 */
    private static void watchVpnRequest(Activity activity) {
        new Thread(() -> {
            for (int i = 0; i < 40; i++) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    return;
                }
                boolean pending;
                try {
                    pending = TerracottaAndroidAPI.getPendingVpnServiceRequest() != null;
                } catch (Throwable e) {
                    pending = false;
                }
                if (pending) {
                    onVpnRequested();
                    return;
                }
            }
        }, "starling-terracotta-vpn-watch").start();
    }

    /**
     * 陶瓦在提交 VPN 请求后**最多等 30 秒**，等不到就抛 IllegalStateException，
     * 而这个异常穿过 JNI 会让进程直接 SIGABRT。所以必须先拿到授权，再让陶瓦发起请求。
     * 返回 null 表示已授权，否则是错误描述。
     */
    private static String ensureConsent(Activity activity) {
        try {
            if (android.net.VpnService.prepare(activity) == null) {
                // 已经授权：也要先把前台服务占住，之后建隧道才不会被系统拒绝。
                prepareVpnService(activity);
                return null;
            }
            final boolean[] granted = {false};
            activity.runOnUiThread(() -> {
                try {
                    final android.content.Intent consent = android.net.VpnService.prepare(activity);
                    if (consent != null) {
                        activity.startActivityForResult(consent, 7101);
                    }
                } catch (Throwable e) {
                    android.util.Log.e("StarlingTC", "consent launch failed", e);
                }
            });
            for (int i = 0; i < 240; i++) {
                try {
                    Thread.sleep(250);
                } catch (InterruptedException e) {
                    break;
                }
                if (android.net.VpnService.prepare(activity) == null) {
                    granted[0] = true;
                    break;
                }
            }
            if (granted[0]) {
                prepareVpnService(activity);
                return null;
            }
            return "需要允许 VPN 连接才能联机";
        } catch (Throwable e) {
            return "授权检查失败：" + e;
        }
    }

    /** 先把前台服务占住，之后真正建隧道时就不会被系统拒绝启动。 */
    private static void prepareVpnService(Activity activity) {
        try {
            Intent prepare = new Intent(activity, TerracottaVpnService.class);
            prepare.setAction(TerracottaVpnService.ACTION_PREPARE);
            activity.startForegroundService(prepare);
        } catch (Throwable e) {
            android.util.Log.w("StarlingTC", "prepare service failed", e);
        }
    }

    /**
     * 陶瓦提交 VPN 请求后最多等 30 秒，等不到就抛异常并让进程 SIGABRT。
     * 这里照看 25 秒：只要还有待处理的请求，就反复去把它建好。
     */
    private static void vpnWatchdog(Activity activity) {
        new Thread(() -> {
            for (int i = 0; i < 50; i++) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    return;
                }
                boolean pending;
                try {
                    pending = TerracottaAndroidAPI.getPendingVpnServiceRequest() != null;
                } catch (Throwable e) {
                    pending = false;
                }
                if (pending) {
                    startVpnService(activity);
                }
            }
        }, "starling-terracotta-vpn-watchdog").start();
    }

    /** 真正启动 VpnService（授权已具备时调用）。 */
    private static void startVpnService(Activity activity) {
        Intent start = new Intent(activity, TerracottaVpnService.class);
        start.setAction(TerracottaVpnService.ACTION_START);
        try {
            // 服务已在前台（prepare 阶段），这里用 startService 即可，避免前台服务启动限制。
            activity.startService(start);
        } catch (Throwable e) {
            android.util.Log.e("StarlingTC", "start vpn service failed", e);
            try {
                if (Build.VERSION.SDK_INT >= 26) {
                    activity.startForegroundService(start);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    /** 陶瓦要 VPN 时：拉起我们的 VpnService（授权由系统弹窗处理）。 */
    private static void onVpnRequested() {
        // 这个回调是 native 通过 JNI 调进来的：任何异常都不能漏出去，
        // 否则会变成 pending exception，native 再调 NewStringUTF 时进程直接 SIGABRT。
        try {
            Activity activity = appActivity;
            if (activity == null) {
                android.util.Log.w("StarlingTC", "vpn requested with no activity");
                return;
            }
            activity.runOnUiThread(() -> {
                try {
                    // 授权已在 join/host 之前拿到，这里立刻建隧道，避免陶瓦 30 秒超时。
                    startVpnService(activity);
                } catch (Throwable e) {
                    android.util.Log.e("StarlingTC", "vpn consent failed", e);
                }
            });
        } catch (Throwable e) {
            android.util.Log.e("StarlingTC", "vpn callback failed", e);
        }
    }

}
