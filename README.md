# TianWi

> 极简天气：石灰白与墨黑的单色高奢版式。

![TianWi banner](docs/banner.png)

[![License](https://img.shields.io/badge/license-CC%20BY--NC--SA%204.0-111111)](LICENSE)
[![Latest release](https://img.shields.io/github/v/release/tourisain/TianWi?color=111111)](https://github.com/tourisain/TianWi/releases/latest)
![Platform](https://img.shields.io/badge/Android-8.0%2B-3DDC84)
![Language](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)

[下载 APK](https://github.com/tourisain/TianWi/releases/latest) · [更新日志](CHANGELOG.md) · [问题反馈](https://github.com/tourisain/TianWi/issues) · [参与贡献](CONTRIBUTING.md)

## 简介

TianWi 是 Android 端的极简天气应用，设计取向为 iOS 18 风格的留白与层级：石灰白 `#F2EFE8`、墨黑 `#111111`、Bodoni Moda / Cormorant Garamond / Inter / Noto Serif SC 字体，以及来自 [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) 的液态玻璃控件。

- 应用名：**TianWi**
- 包名：`com.tourisain.tianwi`
- 当前版本：**1.3.0**（versionCode 6）
- 最低系统：Android 8.0（API 26） · 目标系统：Android 17（API 37）
- 技术栈：Kotlin + Jetpack Compose
- 天气数据：[Open-Meteo](https://open-meteo.com/)（CC BY 4.0），无需 API Key

## 特性

- 当前天气、体感温度、最高 / 最低；未来 24 小时逐时天气与未来 7 天预报。
- 城市搜索（Open-Meteo Geocoding，中文结果），默认城市上海，可在设置中更换。
- °C / °F 切换即时生效并本地保存。
- 天气数据与上次结果缓存于本机；断网时继续显示上次结果并标注「离线」。
- 启动、回到前台时自动刷新；前台每 10 分钟自动更新一次；更新时间精确到秒。
- **桌面小部件**：默认 4×2 宽版（当前天气线稿、最高 / 最低、未来 4 小时逐时），缩到 2×2 自动切紧凑版；每 30 分钟尝试后台更新，点击打开应用。
- 天气符号全部用 1 dp 级细线在 Canvas 上绘制，主温度右侧的天气符号带持续动画。
- 无定位权限、无后台定位、无广告、无统计、无账号。

## 下载安装

最新版 APK 通过 [GitHub Releases](https://github.com/tourisain/TianWi/releases/latest) 发布：

- `TianWi-1.3.0.apk`（[下载](https://github.com/tourisain/TianWi/releases/download/v1.3.0/TianWi-1.3.0.apk)）
- SHA-256：

```text
6c6dba9a34d723063e1017f928c701e3548261c49e2a1f43c355804059b93eef  TianWi-1.3.0.apk
```

```bash
adb install -r TianWi-1.3.0.apk
```

应用锁定竖屏；小部件默认 4×2，可缩到 2×2，不同启动器的实际留白可能略有差异。

## 构建

环境要求：JDK 21、Android SDK Platform 37.2、Build-Tools 37.0.0、Gradle 9.9.3（项目自带 wrapper）。

1. 创建 `local.properties`（不提交）：

   ```properties
   sdk.dir=/path/to/Android/Sdk
   ```

2. 构建调试包：

   ```bash
   ./gradlew :app:assembleDebug
   ```

3. 发行构建需要自己的签名密钥，放在 `signing/tianwi-release.jks` 与 `signing/keystore.properties`（均被 `.gitignore` 忽略）：

   ```bash
   bash scripts/release.sh none    # 保持当前版本构建
   bash scripts/release.sh         # 递增 patch 与 versionCode
   bash scripts/release.sh minor   # 递增 minor
   bash scripts/release.sh major   # 递增 major
   ```

发行脚本会校验 v2 / v3 签名、证书指纹、包名与版本号，并在 `dist/` 输出 APK、SHA-256 与验证报告。**仓库不含发布签名密钥。**

## 项目结构

```text
app/src/main/java/com/tourisain/tianwi/
  MainActivity.kt          edge-to-edge 入口
  TianWiApp.kt             页面状态、刷新、城市与单位
  data/                    Open-Meteo 请求与解析、城市、本地缓存
  ui/                      首页、设置、液态玻璃、天气线稿、图标
  widget/                  自适应桌面小部件与天气线稿渲染
  util/                    温度、星期、日期格式化
app/src/main/res/font/     Bodoni / Cormorant / Inter / Noto Serif SC 子集
scripts/
  bump_version.py          versionCode + 语义化版本
  release.sh               构建 + 签名 + 校验 + 归档
docs/                      横幅与图标
version.properties         当前发行版本
```

## 技术栈

- Kotlin + Jetpack Compose（foundation / animation，无 Material 组件）
- `io.github.kyant0:backdrop:2.0.2`、`io.github.kyant0:shapes:1.2.1`
- `lifecycle-runtime-compose`、`androidx.activity:activity-compose`
- 桌面小部件与 Canvas 线稿天气符号

## 权限与隐私

| 权限 | 用途 |
| --- | --- |
| `INTERNET` | 获取 Open-Meteo 天气与城市搜索结果 |

- 不申请定位权限；城市由用户手动搜索选择。
- 天气缓存保存在本机；卸载或清除应用数据会同时清除城市与缓存。
- 无广告、无统计、无账号。

## 数据来源与致谢

- 天气与城市检索数据来自 [Open-Meteo](https://open-meteo.com/)，采用 CC BY 4.0 许可。
- 液态玻璃控件来自 [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass)，Apache License 2.0。
- 字体 Bodoni Moda、Cormorant Garamond、Inter、Noto Serif SC，SIL Open Font License 1.1。

完整声明见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。

## 许可证

本项目**源代码**采用 [Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International（CC BY-NC-SA 4.0）](LICENSE)：

- **署名**：再分发或修改时须保留作者署名（tourisain）与许可链接，并说明是否做过修改；
- **非商业**：不得将本项目用于商业目的；商业使用必须事先取得作者的书面许可；
- **相同方式共享**：基于本项目创作的派生作品须以相同的 CC BY-NC-SA 4.0 许可发布。

该许可证不是 OSI 认可的软件开源许可证。

商业授权请联系作者：tourisain <tourisain@163.com>。

Copyright © 2026 tourisain

本仓库不包含发布签名密钥（`*.jks`、`keystore.properties`、`local.properties`）与构建产物；APK 仅通过 Releases 提供。第三方组件、字体与素材仍遵循各自原有的许可证。
## 参与贡献

欢迎通过 [Issues](https://github.com/tourisain/TianWi/issues) 反馈问题或提出建议，也欢迎提交 Pull Request。请先阅读 [CONTRIBUTING.md](CONTRIBUTING.md) 与 [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)；安全问题请按 [SECURITY.md](SECURITY.md) 私下报告。

## 联系

- 作者：tourisain
- 邮箱：tourisain@163.com
