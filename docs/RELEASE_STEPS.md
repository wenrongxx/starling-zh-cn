# Starling 汉化版 · 发版流程（R2 + GitHub 双源）

> 目的：一次发版同时更新 **R2 对象存储（国内主源）**、**GitHub Release（备源/存档）**、
> **官网 JSON（version.json / beta.json）**。客户端与官网都优先用 R2 地址。

---

## 0. 前置条件

| 项 | 位置 / 说明 |
|---|---|
| 构建机 | Mac `192.168.1.18`，`~/build_zh.sh`（`cargo build --profile fast -p horizon-android`） |
| 打包工具 | `_work/bt35/android-15/`（zipalign、apksigner）、`_work/starling.jks`（密码 `starling123`，别名 `starling`） |
| 内置资源 | 打包时需补 `assets/jre25-android-arm64.tar.xz`、`assets/licenses/*`、`assets/lowbudget.zip`（从上一版正式版 APK 里拷） |
| R2 密钥 | `_work/secrets/r2.env`（`R2_API_TOKEN` / `R2_ACCOUNT` / `R2_BUCKET` / `R2_PUBLIC`）——**已在 gitignore，绝不进仓库** |
| 上传脚本 | `_work/r2.py`（`upload` / `clean` / `list`） |
| 统计脚本 | `_work/dl_stats_all.py`（R2 + GitHub 下载量） |

---

## 1. 升版本号（源码）

`crates/horizon-client/src/ha_launcher/update.rs`

```rust
pub const BUILD: u32 = 20;                       // 每次 +1
pub const VERSION: &str = "0.9.0-zh-cn.20";      // 正式版
// 测试版：BETA = true，VERSION 形如 "0.9.0-zh-cn.20-beta.3"
```

> 安卓 manifest 仍是上游的 `versionName 0.9.0 / versionCode 14`，更新判断靠 `BUILD`。

---

## 2. 构建

```bash
# Mac
bash ~/build_zh.sh                     # 约 2.5–4 分钟
~/android-ndk-r27c/.../llvm-strip --strip-unneeded \
  ~/starling-starling/target/aarch64-linux-android/fast/libhorizon_android.so
```

把 `.so` 拉回 Windows，替换进上一版 APK（或走源码构建的 `build_apk.py`，见下）：

```bash
# 源码构建（beta 通道 / 以后正式版）
export ANDROID_HOME=$HOME/Android/Sdk JAVA_HOME=$HOME/jdk-25/Contents/Home
python3 packaging/android/build_apk.py --beta --no-build --profile fast
```

---

## 3. 打包 + 签名（Windows）

```powershell
.\_work\bt35\android-15\zipalign.exe -f -p 4 <输入.apk> <对齐.apk>
java -jar _work\bt35\android-15\lib\apksigner.jar sign `
  --ks _work\starling.jks --ks-pass pass:starling123 `
  --key-pass pass:starling123 --ks-key-alias starling <对齐.apk>
```

产出命名（与 GitHub 资源名保持一致，R2 也用它）：

- 正式版：`starling-0.9.0-arm64-v8a-zh-cn-built-r<NN>.apk`
- 测试版：`starling-beta-0.9.0-arm64-v8a.apk`

---

## 4. 传到 R2（国内主源）

```bash
# 上传正式版（对象名 = GitHub 资源名）
python _work/r2.py upload starling-0.9.0-arm64-v8a-zh-cn-built-r37.apk starling-0.9.0-arm64-v8a-zh-cn-built-r37.apk

# 上传测试版
python _work/r2.py upload starling-beta-0.9.0-zh-cn.20-beta.3-xxx.apk starling-beta-0.9.0-arm64-v8a.apk

# 清理：桶里只留最新正式版 + 最新测试版
python _work/r2.py clean starling-0.9.0-arm64-v8a-zh-cn-built-r37.apk starling-beta-0.9.0-arm64-v8a.apk

# 确认
python _work/r2.py list
```

公开地址（**实测 3.4 MB/s**）：

```
https://dl.starling.wenrongxx.top/<对象名>
```

---

## 5. 发 GitHub Release

```powershell
# 正式版
gh release create v0.9.0-zh-cn.20 --repo wenrongxx/starling-zh-cn `
  --title "Starling 0.9.0 简体中文汉化（v0.9.0-zh-cn.20）" `
  --notes-file _work\release_notes_v20.md `
  starling-0.9.0-arm64-v8a-zh-cn-built-r37.apk _work\SHA256SUMS.txt
gh release edit v0.9.0-zh-cn.20 --repo wenrongxx/starling-zh-cn --latest

# 测试版（独立仓库、独立包名/签名）
gh release create v0.9.0-zh-cn.20-beta.3 --repo wenrongxx/starling-zh-cn-beta `
  --title "Starling 测试版 v0.9.0-zh-cn.20-beta.3" `
  --notes-file _work\beta_notes3.md `
  starling-beta-0.9.0-arm64-v8a.apk _work\SHA256SUMS.txt
```

> `SHA256SUMS.txt` 资产名必须叫这个，站点工作流靠它取 sha256。

---

## 6. 更新官网 JSON

```powershell
gh workflow run version.yml --repo wenrongxx/starling-site
# 等 60 秒后检查
curl.exe -sL "https://starling.wenrongxx.top/version.json?t=1"
```

工作流会生成（两个 JSON 都带双源，R2 在前）：

```json
{
  "build": 20,
  "version": "0.9.0-zh-cn.20",
  "tag": "v0.9.0-zh-cn.20",
  "apk_name": "starling-0.9.0-arm64-v8a-zh-cn-built-r37.apk",
  "apk_url": "https://github.com/…/releases/download/…/…apk",
  "apk_urls": [
    "https://dl.starling.wenrongxx.top/starling-0.9.0-arm64-v8a-zh-cn-built-r37.apk",
    "https://github.com/…/releases/download/…/…apk"
  ],
  "size": "136.2 MiB",
  "sha256": "……"
}
```

官网 `index.html` 会自动用 `apk_urls[0]` 做「下载最新版」，并额外显示「GitHub 备用下载」按钮。

---

## 7. 验证清单

- [ ] `curl -I https://dl.starling.wenrongxx.top/<对象名>` → `200`，`Content-Length` 与本地文件一致
- [ ] `version.json` / `beta.json` 的 `apk_urls[0]` 指向 R2，`sha256` 与新包一致
- [ ] GitHub 两个 Release 的 APK 都在，且标了 `--latest`
- [ ] `python _work/dl_stats_all.py 7` 能看到当天请求数增长
- [ ] R2 桶里**只有两个对象**（最新正式版 + 最新测试版）

---

## 8. 注意事项

1. **令牌安全**：R2 令牌只放 `_work/secrets/r2.env`；不要把 `cfut_…` 写进脚本或文档；曾在对话/日志出现过的令牌建议吊销重建。
2. **对象名对齐**：R2 对象名 = GitHub 资源名，站点工作流才能拼出 `dl.<域名>/<apk_name>`。
3. **只留两个对象**：`r2.py clean` 会删掉其它所有对象，执行前确认参数。
4. **客户端多源**：`update.rs` 目前只读 `apk_url`（GitHub）；`apk_urls` 的多源回退会随下一版客户端发布生效。
5. **CF 缓存**（可选加速）：域名 → 缓存 → Cache Rules，`URI Path` 以 `.apk` 结尾 → Eligible for cache，Edge TTL 1 个月，减少 R2 请求数。
