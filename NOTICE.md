# 关于本发行版（0.9.0 正式版 / 与上游的差异、合规说明）

> **项目状态：0.9.0 正式版自 2026-12-28 起停止维护**，不再发布新版本；历史 Release、源码与许可保留。**0.9.3 测试版**是另一条线（`wenrongxx/starling-zh-cn-beta`，PolyForm Shield 1.0.0 + Sunrise Additional Terms 1.0），**继续测试维护**，与本仓库许可不同、互不并入；本仓库不包含 0.9.3 代码。

本仓库与 Release 只分发汉化层和我们自己构建的 APK，**不含 Minecraft 游戏本体资源**。

## 许可证总览

| 组件 / 内容 | 许可证 | 版权 / 来源 |
|---|---|---|
| 上游 Starling v0.9.0（Horizon 0.9.0）代码（`lib*.so`、`prepare-kit.zip`、`StarlingVisuals.zip` 等） | **MIT** | Ludovic Marie 与 Horizon 贡献者；`LICENSE-MIT.txt` |
| 本汉化版改动（`i18n/`、语言文件、Rust/Java 源码改动、构建脚本、文档、重新打包） | **AGPL-3.0-or-later** | wenrongxx；`LICENSE`（AGPL-3.0） |
| 陶瓦联机 Terracotta（内置，**已修改 Java**；`.so` 为上游 0.4.2 未修改预构建） | **AGPL-3.0** | burningtnt/Terracotta；修改/新增 Java 源码见 `source/terracotta/`；AGPL 全文 = `LICENSE` |
| OpenJDK 25（APK 内置，未修改） | GPLv2 + Classpath Exception | OpenJDK / AngelAuraMC；`third_party/jre25/` |
| Noto Sans SC / Geist 字体 | SIL OFL 1.1 | Adobe / Google / The Geist Project；`fonts/OFL.txt` |
| Minecraft 游戏资源与官方译文 | 不随本项目分发；版权归 Mojang | Mojang |

整体：**自有层/改动按 AGPL-3.0-or-later；上游 v0.9.0 保留 MIT；第三方各自许可**。详见 `LICENSE`、`LICENSE-MIT.txt`、`THIRD_PARTY_NOTICES.md` 与 `source/README.md`。

## 对应源码（AGPL/Terracotta 合规）

- Release 附件 **`starling-0.9.0-zh-cn-src.zip`**：上游 v0.9.0 源码 + 本仓库改动（i18n、脚本、打包、Java/Terracotta 等）+ `source/` + 许可/声明；
- 本仓库：`i18n/`、`scripts/`、`packaging/`、`source/`、`third_party/jre25/`、`fonts/`、许可文件；
- 详见 [source/README.md](source/README.md)（含构建/打包步骤与 Terracotta 修改说明）。

## APK 里有什么

- `lib/arm64-v8a/lib*.so`：上游 MIT 代码的本地化构建 + 本分支编译的 `libhorizon_android.so`；
- `lib/arm64-v8a/libterracotta.so`：上游 Terracotta 0.4.2 预构建（未修改，AGPL-3.0）；
- `assets/lowbudget.zip`：本项目自己的皮肤包 + 合并字体（Noto Sans SC/Geist）+ 字体许可证；
- `assets/jre25-android-arm64.tar.xz`：OpenJDK 25（Android arm64，未修改），附 GPLv2 + Classpath Exception（见 `third_party/jre25/` 与 APK 内 `assets/licenses/`）；
- `assets/StarlingVisuals.zip`、`assets/prepare-kit.zip`、`classes.dex`、`res/`：上游 MIT 内容 + 本分支 Java/资源；
- **`assets/licenses/`**：旧 r37/r38 APK 内有 MIT/GPLv2/JRE/NOTICE/THIRD_PARTY/字体许可，但**缺 AGPL 全文**且 NOTICE 仍写“整体 MIT”；**自本仓库修复起**，`LICENSE`（AGPL-3.0）、`NOTICE.md`、`source/README.md` 与 `starling-0.9.0-zh-cn-src.zip` 随 Release 一并提供；**重新分发/新构建必须携带 AGPL 全文与更新后的 NOTICE**。

## APK 里特意没有的东西

| 内容 | 原因 |
|---|---|
| Mojang 的游戏资源（`bedrock-controls.zip`、游戏 jar/assets、官方贴图） | Minecraft EULA 不允许再分发；首次启动时由应用从 Mojang 官方地址下载 |

> v0.9.0-zh-cn.1 曾把 Mojang 的触控按钮贴图打进 APK，已撤回；本地保留存档，不再分发。

## Java 运行时（OpenJDK 25）

- 来源：AngelAuraMC 的 Android 构建，release `download_jre25`（未修改，原样重新分发）；
- 许可：GPLv2 + Classpath Exception，全文见 `third_party/jre25/GPLv2.txt`、`CLASS-PATH-EXCEPTION.txt`、`ADDITIONAL_LICENSE_INFO.txt`、`NOTICE-JRE25.txt`；
- 对应源码：<https://github.com/openjdk/jdk>（25.0.5），构建脚本与补丁见 <https://github.com/AngelAuraMC/angelauramc-openjdk-build>；
- 校验：应用启动时核对 SHA-256（见 `third_party/jre25/NOTICE-JRE25.txt`），只用于在本机准备游戏文件。

内置而非首次运行时下载：国内网络拉取 36 MB 运行时很慢，内置可让首次设置直接开始。

## 字体

- Noto Sans SC（SIL OFL 1.1，Adobe / Google），与 Geist 的字重合并为 `zh.ttf`；
- Geist / Geist Mono（SIL OFL 1.1，The Geist Project Authors）。
- 许可证全文见 [fonts/OFL.txt](fonts/OFL.txt)；APK 内随附（`assets/minecraft/font/OFL-NotoSansSC.txt`、`OFL-Geist.txt`、`assets/diagnostic-fonts/OFL-Geist.txt`）。

## 语言文件

`i18n/zh_cn.json` 与 `packaging/minecraft-zh_cn.json` 以 Minecraft 的英文原文为键，在官方简体中文译文基础上整理、补充与机器翻译修订。本项目对“整理、补充与修订”的部分以 **AGPL-3.0-or-later** 授权；其中的 Minecraft 英文原文与官方简体中文译文版权归 Mojang 与原译者，不在本项目授权范围内。

## 非官方 / 安全 / 停止维护

- 本项目是社区非官方汉化，与 Mojang、Microsoft、Starling 及 Horizon 项目**没有隶属关系**；“Minecraft” 是 Mojang 的商标。
- **旧签名密码曾在早期内部文档中泄露**；相关文档已从当前公开仓库移除（仍可能存在于 Git 历史）。**该旧密码/旧密钥不再用于任何新构建；如恢复维护，必须更换新签名密钥**。请勿在公开渠道使用旧密钥/旧密码。
- 0.9.0 正式版停止维护后：不再发新版；历史 APK/源码/许可保留；已分发副本的接收者按各自许可（MIT/AGPL/GPL/OFL）享有权利。
- 0.9.3 测试版（含其 Shield 合规、源码与声明）见 beta 仓库，按 Shield + Sunrise Additional Terms 继续维护/测试。
