# 0.9.0 对应源码与构建说明（AGPL-3.0 / MIT）

本目录是 `wenrongxx/starling-zh-cn`（0.9.0 正式版线）的**对应源码补充**。0.9.0 线自 2026-12-28 起停止维护；本目录与 Release 的 `starling-0.9.0-zh-cn-src.zip` 用于满足 AGPL-3.0 与第三方许可的源码提供要求。**0.9.3 测试版是另一条线**（`wenrongxx/starling-zh-cn-beta`，PolyForm Shield 1.0.0 + Sunrise Additional Terms 1.0），不并入本仓库，也不按本目录许可。

## 对应源码组成

`starling-0.9.0-zh-cn-src.zip` 与仓库内容共同构成 0.9.0 构建（r38 及 r37 同源）的完整对应源码：

1. **上游 Starling v0.9.0 / Horizon 0.9.0 源码**（MIT）：`crates/horizon-*`、`crates/starling-*`、`packaging/`、`tools/` 等；上游仓库 <https://github.com/starling-client/starling>。
2. **本汉化版改动**（AGPL-3.0-or-later，见仓库 `LICENSE`）：
   - `crates/horizon-client/src/i18n_zh.rs`、`github_raw.rs`、`ha_launcher/update.rs`、`crates/starling-account/src/littleskin.rs` 等源码改动；
   - `crates/horizon-client/assets/horizon/lang/{zh_cn,en_us}.json`、`crates/horizon-client-core/src/lang.rs` 等；
   - `packaging/android/` 的 Android 外壳、Terracotta 接入、资源、`build_apk.py` 适配；
   - `packaging/lowbudget/` 的皮肤/语言/字体包与 `zh.ttf`；
   - 仓库根目录 `i18n/`（上游源文件镜像）、`scripts/build_zh_mac.sh`、`packaging/`（语言与 pack.mcmeta）、本说明与许可文件。
3. **预构建/第三方**（各自许可，未修改者原样分发）：
   - **陶瓦联机 Terracotta**（AGPL-3.0）：`source/terracotta/` 保存修改/新增的 Java 源码：
     - `net/burningtnt/terracotta/TerracottaAndroidAPI.java`（相对上游 0.4.2 修改：VpnService 请求超时/被拒时记录警告并返回 `-1`，不抛异常穿透 JNI；源码在 `source/terracotta/`）；
     - `io/github/juanluci/starling/TerracottaManager.java`、`TerracottaVpnService.java`（宿主侧新增/接入，源码在 `source/terracotta/`）；
     - `packaging/android/prebuilt/arm64-v8a/libterracotta.so` = 上游 Terracotta **0.4.2** 预构建（未修改，SHA-256 前缀 `fc426710…`）；对应源码 <https://github.com/burningtnt/Terracotta>（0.4.2）；AGPL 全文 = 仓库 `LICENSE`（AGPL-3.0）。
   - **OpenJDK 25**（GPLv2 + Classpath Exception）：`third_party/jre25/`（GPLv2、Classpath Exception、Additional License Info、NOTICE）；APK 内 `assets/jre25-android-arm64.tar.xz` 为 AngelAuraMC `download_jre25` 的 OpenJDK 25.0.5 Android arm64 构建（未修改）；对应源码 <https://github.com/openjdk/jdk>、构建脚本 <https://github.com/AngelAuraMC/angelauramc-openjdk-build>。
   - **Noto Sans SC / Geist 字体**（SIL OFL 1.1）：`fonts/OFL.txt`；`packaging/lowbudget/pack/assets/minecraft/font/zh.ttf`（Noto+Geist 合并）；OFL 随 `lowbudget.zip`/APK `assets/licenses/` 分发。
4. **许可证/声明**：`LICENSE`（AGPL-3.0）、`LICENSE-MIT.txt`（Horizon/上游 MIT）、`NOTICE.md`、`THIRD_PARTY_NOTICES.md`（上游第三方声明 + 本分支补充）、`source/terracotta/`。

## 构建/打包（要点；无密码、无本机信息）

r37/r38 的构建流程（在发布者本机执行，工具链为历史版本）：

1. 以上游 v0.9.0 源码树（`starling_src2/starling-starling`）+ 上述改动编译 `libhorizon_android.so`：`scripts/build_zh_mac.sh`（macOS + NDK r27c + Rust；`cargo build --target aarch64-linux-android -Zbuild-std=std,panic_unwind --profile fast -p horizon-android`）。Windows 上早期版本用仓库 `i18n/` 与 `crates/horizon-client/...` 同步后编译。
2. 将上游 0.9.0 APK 作为外壳，替换/加入：
   - `lib/arm64-v8a/libhorizon_android.so`（本分支编译）；
   - `lib/arm64-v8a/libterracotta.so`（上游 0.4.2 预构建）；
   - `classes.dex`（`packaging/android/java` + `TerracottaManager/VpnService` 等重新编译）；
   - `assets/lowbudget.zip`、`assets/StarlingVisuals.zip`、`assets/prepare-kit.zip`、`assets/jre25-android-arm64.tar.xz`；
   - `assets/licenses/`（AGPL、MIT、第三方、JRE、OFL、NOTICE 等；**旧 r37/r38 APK 内曾缺 AGPL 全文，见 Release 说明**）。
3. `zipalign -f -p 4` → `apksigner sign`（发布者自有密钥；密钥与密码不随仓库分发）。
4. 校验 SHA-256、上传 Release/对象存储。

> 旧版 `docs/RELEASE_STEPS.md`、`HANDOVER*.md`、`ENGINEERING_LOG.md` 含本机构建信息（内网地址、签名密码等），已从公开仓库移除并归档到发布者本地；**其中的旧签名密码已不再使用，如恢复维护必须更换新密钥**。Git 历史中仍可能检索到旧文档，请勿使用旧密码/旧密钥。

## 0.9.0 与 0.9.3
- 0.9.0 正式版（本仓库）：上游 v0.9.0 **MIT** + 自有层 **AGPL-3.0-or-later** + Terracotta AGPL + JRE GPLv2+CE + 字体 OFL；**已停止维护**，最后构建 r38。
- 0.9.3 测试版（beta 仓库）：基于 Sunrise 的 **PolyForm Shield 1.0.0 + Sunrise Additional Terms 1.0**；与本仓库许可不同、互不并入；并非本仓库的更新版本。
