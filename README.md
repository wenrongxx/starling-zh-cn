# Starling 简体中文汉化（Starling 0.9.0 / Horizon 26.3）

> 非官方汉化工程：把 [Starling](https://github.com/starling-client/starling)（Horizon 的安卓启动器 + Minecraft Java 版 Rust 实现）
> 的启动器界面、设置、向导与游戏内菜单翻成简体中文，并修掉几个和中文相关的功能性 bug。
>
> 本项目自有层以 **AGPL-3.0-or-later** 发布（上游 Starling v0.9.0 / Horizon 代码保留 MIT 许可；陶瓦联机为 AGPL-3.0；OpenJDK 为 GPLv2+CE；字体 OFL）；与 Mojang / Microsoft 无关。
>
> **项目状态：0.9.0 正式版已停止维护（2026-12-28）** — 不再发布新版本；历史 Release、源码与许可保留。**0.9.3 测试版**在 [wenrongxx/starling-zh-cn-beta](https://github.com/wenrongxx/starling-zh-cn-beta)，按 **PolyForm Shield 1.0.0 + Sunrise Additional Terms 1.0** 继续测试维护；两条线许可不同、互不并入。
>
> **安全提示**：旧签名密码曾在早期内部文档中出现，相关文档已从当前仓库移除；该旧密码/旧密钥不再用于任何新构建，如恢复维护必须更换新签名密钥（详见 [NOTICE.md](NOTICE.md)）。

官网：https://starling.wenrongxx.top/

## 下载

**最新版：[v0.9.0-zh-cn.21](../../releases/latest)**（arm64-v8a，Android 8+）

| 文件 | 大小 | SHA-256 |
|---|---|---|
| `starling-0.9.0-arm64-v8a-zh-cn-built-r38.apk` | 110.9 MiB | `3f750e3301c233b0ceeba6c29afaea783161d101e343d801244ce69cbb1389ad` |
| `SHA256SUMS.txt` | — | 校验用（`sha256sum -c`） |
| `starling-0.9.0-zh-cn-src.zip` | — | **对应源码**（上游 v0.9.0 + 本仓库改动 + `source/` + 许可/声明；见 [source/README.md](source/README.md)） |

- 覆盖安装即可：同签名保留数据，换签名需先卸载（存档在 `Starling` 文件夹，不受影响）。
- Java 运行时已内置；首次启动会下载游戏文件（约 670 MB），默认自动测速选择更快的下载源。
- APK 内 `assets/licenses/` 随附 MIT 许可证、第三方声明与合规说明；**旧 r37/r38 APK 内缺 AGPL 全文**，AGPL 全文（`LICENSE`）、更新后的 `NOTICE.md` 与对应源码随本 Release 一并提供；重新分发/新构建须携带 AGPL 全文与更新后的声明。

## 这个版本做了什么

| 方面 | 内容 |
|---|---|
| 启动器界面 | 侧边栏、开始游戏、模组、资源包、光影、已安装、设置、皮肤、账户、诊断等全部页面中文化 |
| 设置向导 | 登录、离线档案、文件卡片、下载与准备页（含缺字修复） |
| 游戏内菜单 | 选项、语言、资源包、控制、音乐、辅助功能等简洁版设置页 |
| 微软登录 | 改用旧版 MSA 设备码流程（`login.live.com/oauth20_connect.srf`），登录页自动带出代码；登录后浏览器不再报 `invalid_request` |
| 中文渲染 | 字体替换为 Noto Sans SC 合并字体；图集字形区域扩容，修掉“切出去再回来整片缺字” |
| 语言设置 | 默认语言真正存成 `zh_cn`，语言列表不会再出现“界面中文、选中 English” |

完整改动见 [CHANGES.md](CHANGES.md)；对应源码与构建见 [source/README.md](source/README.md)；发行合规说明（许可、Terracotta/JRE/字体、Mojang 资源、语言文件来源）见 [NOTICE.md](NOTICE.md)。
旧内部工程/交接文档（含本机构建信息与旧签名密码）已从公开仓库移除并归档到发布者本地，详见 [NOTICE.md](NOTICE.md) 安全提示。
正版登录的实现思路见 [docs/LOGIN.md](docs/LOGIN.md)。

## 账号与皮肤（LittleSkin 与自定义皮肤站）

- 支持 **LittleSkin**（Yggdrasil / authlib-injector）账号：启动器、游戏内「账户」页、首次设置向导三处都能登录；
- 皮肤站地址可自行填写（默认 LittleSkin），也支持其它兼容 Yggdrasil 的皮肤站；
- 皮肤：启动器头像、大厅预览、服务器内自己与他人的材质都按皮肤站下发的材质解析，无需 Mojang 签名；
- 联机加入请求发往皮肤站自己的 sessionserver；
- 微软账号 / Ely.by / 离线账号照旧可用，互不影响。

## 最低要求

- Android 8.0（API 26）及以上，仅 arm64-v8a；
- Vulkan 或 OpenGL ES 3.x 的 GPU；
- 建议 3–4 GB 以上内存，安装后至少预留 ~3 GB 空间；
- 内置 JRE 25，无需另装 Java。

## 联机（内置陶瓦联机，实验功能）

- 游戏内「Starling 控制中心」→ **联机**：状态、房间号输入框、加入房间、创建房间、复制房间号、停止联机；
- 房主：先在游戏里对局域网开放，再点「创建房间」，得到房间号 `U/XXXX-XXXX-XXXX-XXXX`；
- 加入：把房间号填进输入框点「加入这个房间」，首次需允许 Android 的 VPN 请求；
- 连上后页面显示 `127.0.0.1:端口`，在「多人游戏 → 直接连接」里填它进服；
- 组件为陶瓦联机（AGPL-3.0），授权与修改说明见 `THIRD_PARTY_NOTICES.md`。

## 两种包

| 包 | 大小 | 用在哪 |
|---|---|---|
| 完整包 `…-built-r38.apk` | 110.9 MiB | 全新安装（内置 JRE，首次启动不用联网下 Java） |
| 更新包 `…-update-r38.apk` | 74.6 MiB | 已经装过本版的设备，覆盖安装即可（JRE 已在手机上） |

更新提示会优先下载更新包（`version.json` 里的 `apk_update_url`），取不到再退回完整包（R2 → GitHub）。

## 更新提示

- **注意**：0.9.0-zh-cn.20 及更早版本无法在应用内检测更新（旧版打包标志导致其更新检查被跳过），请手动下载 0.9.0-zh-cn.21 安装一次；从 v21 起更新提示恢复正常。


- 打开游戏后，标题画面会检查官网的 [`version.json`](https://starling.wenrongxx.top/version.json)：
  有新版本就弹出「Starling … 有新版本」，可选**更新 / 明天 / 不了**；
- 点「更新」会下载 APK、按 SHA-256 校验，再交给 Android 安装（首次需允许「安装未知应用」）；
  「明天」24 小时后再提示，「不了」下次启动再问；
- 官网的版本号、APK 名、大小、SHA-256、下载链接和这段说明都由站点仓库的 GitHub Actions
  在每次发版后自动生成，页面不用手改；
- 启动器「设置 → 启动器」里也有**「联机中继（可选）」**：填自己的 `horizon-relay` 地址
  （`host:port`），手机流量 / 双重 CGNAT 时用它兜底，留空表示不用。

## IPv6 联机

从 v0.9.0-zh-cn.10 起，「对局域网开放」是双栈监听（IPv4 + IPv6），可以不走中继直接连：

1. 房主「对局域网开放」，聊天栏会显示端口，并多出 `IPv6 直连：[地址]:端口`
   （前缀白色、地址绿色，点地址即复制；开房间时自动复制第一条）；
   本机有多个公网 IPv6 时会全部列出（`IPv6 直连 1/2/…`），末尾还有一行提示：
   可以都发给朋友测试，哪个能进就用哪个；
2. 朋友在「多人游戏 → 添加服务器」填 `[房主的公网IPv6]:端口`，例如
   `[240e:3b1:2c40:5a00::1234]:25565`；
3. 局域网自动发现仍是 IPv4 组播（与原版一致），走 IPv6 要手动填地址；能否连上还取决于
   双方防火墙/运营商是否放行入站 IPv6。

> 如果双方 WiFi 都没有 IPv6，可以改用手机流量：运营商一般会下发 IPv6 地址。

## 截图

| 启动器 · 视频设置 | 渲染后端选择 |
|---|---|
| ![视频设置](screenshots/01-video-settings.webp) | ![渲染模式](screenshots/02-renderer.webp) |

![诊断与日志](screenshots/03-diagnostics.webp)

## 仓库内容

```
i18n/i18n_zh.rs              启动器词库（ZH 精确表 + ZH_EXTRA 子串表）
i18n/zh_cn.json              内置语言文件（assets/horizon/lang/zh_cn.json）
packaging/minecraft-zh_cn.json  皮肤包语言文件（必须与上面那份保持一致）
packaging/pack.mcmeta        语言声明（zh_cn / en_us），语言列表靠它
scripts/build_zh_mac.sh      macOS 上交叉编译 libhorizon_android.so
source/                      0.9.0 对应源码补充：源码组成、Terracotta 修改源、构建/打包说明
source/terracotta/           TerracottaAndroidAPI.java（修改）+ TerracottaManager/VpnService.java
docs/LOGIN.md                微软正版登录的排查与修复思路
third_party/jre25/          OpenJDK 25 的许可证与来源说明（APK 内也随附）
NOTICE.md                    发行合规说明（不含 Mojang 资源、字体许可、语言文件来源）
CHANGELOG.md                 版本记录
fonts/OFL.txt                Noto Sans SC / Geist 的 SIL OFL 1.1 许可证
THIRD_PARTY_NOTICES.md       上游第三方声明 + 本分支补充（Terracotta/JRE/字体/许可说明）
LICENSE                      AGPL-3.0（本仓库自有层）
LICENSE-MIT.txt              上游 Starling v0.9.0 / Horizon 的 MIT 许可证
```

## 构建

> 完整对应源码与逐步打包说明见 [source/README.md](source/README.md)；本节是简要版。

1. 准备上游源码树（v0.9.0）与 Rust、Android NDK r27c（脚本会检查，缺了会自己下）。
2. **字体**：把 `crates/horizon-theme/fonts/Geist-{Regular,Medium,SemiBold}.ttf` 与 `GeistMono-Regular.ttf`
   换成 Noto Sans SC（可只保留常用字以减小体积）合并 Geist 字重的字体；不换的话中文会显示成方框。
   字体不在仓库里（体积 + SIL OFL 授权），Release 的 APK 已内置。
3. 应用语言文件：把 `i18n/zh_cn.json` 放到 `crates/horizon-client/assets/horizon/lang/zh_cn.json`，
   `packaging/minecraft-zh_cn.json` 放到 `packaging/lowbudget/pack/assets/minecraft/lang/zh_cn.json`。
4. `bash scripts/build_zh_mac.sh`，产物是 `target/aarch64-linux-android/fast/libhorizon_android.so`。
5. 替换 APK 里的 `lib/arm64-v8a/libhorizon_android.so`、重建 `assets/lowbudget.zip`，`zipalign` + `apksigner` 签名。

## 已知问题

- **缺字（仍未根治）**：设置向导的卡片页、以及切到后台再回来的部分场景，会出现整片文字消失、
  只剩零星几个字（见下图），重启应用可恢复。已做过字形图集扩容、字形写回 CPU 副本等修复，
  但某些机型与时序下仍会复现。

  ![缺字](screenshots/04-missing-glyphs.webp)

- 简洁版设置里仍有少量原生英文（如 `Auto Sprint` 之外的个别按键名），属于上游 Horizon 新增功能。
- “Horizon 设置”页的页面说明已改为只显示在底部说明条（之前会浮在按钮上）。
- 微软登录依赖微软自家客户端 id `00000000402b5328`；若微软调整旧版设备码流程，登录可能需要再适配。

## 许可证

- **本仓库自有层（汉化改动、Rust/Java 改动、构建脚本、文档、重新打包）：[AGPL-3.0-or-later](LICENSE)**；
- **来自上游 Starling v0.9.0 / Horizon 的代码：MIT**，版权归原作者，原文见 [LICENSE-MIT.txt](LICENSE-MIT.txt)；
- **陶瓦联机 Terracotta：AGPL-3.0**（修改/新增 Java 源码在 [source/terracotta/](source/terracotta/)；`libterracotta.so` 为上游 0.4.2 未修改预构建；AGPL 全文 = `LICENSE`）；
- **OpenJDK 25：GPLv2 + Classpath Exception**（[third_party/jre25/](third_party/jre25/)；对应源码见 [source/README.md](source/README.md)）；
- **字体：SIL OFL 1.1**（[fonts/OFL.txt](fonts/OFL.txt)）；
- **对应源码**：Release 附件 `starling-0.9.0-zh-cn-src.zip` + 本仓库（`i18n/`、`scripts/`、`packaging/`、`source/`）+ 上游 Starling v0.9.0 源码；见 [source/README.md](source/README.md)。

### 组件区分

| 组件 | 位置 | 许可证 |
|---|---|---|
| 本汉化版的改动（Rust/Java/文档/构建脚本/打包） | 本仓库 + 源码 zip | AGPL-3.0-or-later |
| 上游 Starling v0.9.0 / Horizon（Rust 与 Java 源码） | 上游仓库 | MIT |
| 陶瓦联机 Terracotta（Java 修改源 + 上游 0.4.2 `.so`） | `source/terracotta/` + APK `lib/` | AGPL-3.0 |
| 内置 OpenJDK 25 | APK `assets/jre25-*` | GPLv2 + Classpath Exception |
| 字体（Noto Sans SC / Geist） | 字体子集 | SIL OFL 1.1 |
| libadrenotools 等上游原生库 | APK `lib/` | 见 THIRD_PARTY_NOTICES.md |

非官方项目，与 Mojang / Microsoft 无关；APK 不分发 Minecraft 游戏资源。**0.9.0 已停止维护**；0.9.3 测试版按 Shield + Sunrise Additional Terms 在 beta 仓库维护，与本仓库许可不同、互不并入。

## 致谢

- [starling-client/starling](https://github.com/starling-client/starling) 与上游 Horizon 项目
- Noto Sans SC（Google Fonts）
