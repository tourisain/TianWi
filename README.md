# TianWi

Android 端的 iOS 18 风格极简天气软件，石灰白与墨黑的单色高奢版式。

- 软件名：**TianWi**
- 包名：`com.tourisain.tianwi`
- 当前版本：`1.3.0`（versionCode `6`）
- 最低系统：Android 8.0（API 26）
- 目标系统：Android 17（API 37）
- 技术栈：Kotlin + Jetpack Compose
- 液态玻璃：`io.github.kyant0:backdrop:2.0.2`（[Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass)）
- 配色：石灰白 `#F2EFE8` + 墨黑 `#111111`
- 字体：Bodoni Moda（字标）、Cormorant Garamond（数字）、Inter（西文小标）、Noto Serif SC（中文）

## 界面

- 顶栏只有最左侧的 **TianWi** 字标和最右侧的液态玻璃设置按钮；没有软件图标，没有中文标题，二者在同一条水平中线上对齐。
- 首页只有四块内容：城市与日期、超大温度与天气、逐时预报、七日预报。
- 没有分区标题、没有英文副标题、没有分隔线、没有温度区间轨道、没有数据来源页脚、没有湿度/风速/紫外线区块。
- 城市与日期下方是一行“更新于 17:37:08 · 12s”，显示实际拉取时间与实时秒数，秒数每秒跳动；轻触可立即刷新。
- 逐时预报只保留小时、天气符号与温度；当前小时用墨色，其余留白淡化。
- 七日预报只保留星期、天气符号与最低/最高温度，用间距而不用线条分隔。
- 设置页只有一枚液态玻璃搜索框、一枚 °C/°F 玻璃按钮和关于（软件名、版本、开发者邮箱）；没有标题、说明、分隔线或数据来源行。
- 天气符号全部用 1 dp 级细线在 Canvas 上绘制；主温度右侧以 18% 透明度放大一枚天气符号，并持续运动：日轮缓转、云层漂移、雨雪落下、月星呼吸、雷暴闪动。
- 桌面小部件有两种自适应布局：默认 4×2 宽版，显示 Tw、城市、当前温度/天气、最高最低、线稿天气符号和未来 4 小时逐时；缩到 2×2 时自动切为紧凑版。
- 图标：石灰白底 + 黑色 Bodoni 艺术字母 **Tw**（大写 T 与斜体 w 的并置），含 Android 13 单色图标与圆形图标。

## 功能

- 当前天气、体感温度、最高/最低。
- 未来 24 小时逐时天气。
- 未来 7 天预报，最低/最高温度。
- 城市搜索（Open-Meteo Geocoding，中文结果）。
- °C/°F 切换，即时生效并本地保存。
- 天气数据与上次结果缓存在本机；断网时继续显示上次获取的天气，并在日期前标注“离线”。
- 启动、回到前台时自动刷新；前台每 10 分钟自动更新一次。
- 4×2 桌面小部件（可缩为 2×2 紧凑版）：当前天气线稿、最高/最低、未来 4 小时逐时；每 30 分钟尝试后台更新一次，应用刷新时立即同步；点击打开应用。
- 默认城市上海，可在设置中搜索并更换。
- 无定位权限、无后台定位、无广告、无统计、无账号。

## 安装包

已构建、签名并通过校验：

```
/sdcard/Download/005/TianWi-1.3.0-6.apk
/sdcard/Download/DSH-Go/TianWi-1.3.0-6.apk
```

SHA-256：

```
6c6dba9a34d723063e1017f928c701e3548261c49e2a1f43c355804059b93eef
```

签名证书 SHA-256：

```
94:9D:2D:00:AD:7B:DE:50:7C:3E:D8:19:CE:71:8C:07:F1:87:68:CD:61:74:93:F3:3B:1A:A4:11:27:49:BB:0E
```

- 使用 APK Signature Scheme v2 + v3（minSdk 26，v1 非必需）。
- 发行包由 `apksigner` 自动校验：证书指纹与 `signing/cert.sha256` 不一致时拒绝发布。
- 未在设备上安装测试；按需求在打包与签名校验完成后交付，由用户自行安装体验。

## 构建

环境：JDK 21、Android SDK Platform 37.2、Build-Tools 37.0.0、Gradle 9.9.3（项目自带 wrapper）。

`local.properties` 指向本机 SDK：

```
sdk.dir=/root/android-sdk
```

构建调试包：

```bash
./gradlew :app:assembleDebug
```

## 发行与自动版本

```bash
./scripts/release.sh          # 默认 patch：1.3.0 -> 1.3.1，versionCode +1
./scripts/release.sh minor    # 1.4.0
./scripts/release.sh major    # 2.0.0
./scripts/release.sh none     # 保持当前版本重新构建
```

每次发行会自动：

1. 递增 `version.properties` 中的 `VERSION_CODE`（Android 要求每次发布单调递增）与语义化 `VERSION_NAME`。
2. 使用 `signing/tianwi-release.jks` 签名。
3. 用 `apksigner` 校验 v2/v3 签名，并与 `signing/cert.sha256` 比对证书指纹。
4. 校验 `applicationId = com.tourisain.tianwi` 与版本号。
5. 输出到 `dist/TianWi-<版本>-<code>.apk`，写入 `.sha256` 与 `verification-<版本>-<code>.txt`，并复制到 `/sdcard/Download/DSH-Go`。
6. 构建或校验失败时自动恢复 `version.properties`。

### Android 版本规范

- `versionCode`：整数，每次发布必须比上一版大；由脚本统一递增，不要手工倒退。
- `versionName`：`主.次.补丁`；功能更新用 minor，修复用 patch，不兼容改版用 major。
- `minSdk 26`、`targetSdk 37`；升级 targetSdk 时同步在 `app/build.gradle.kts` 修改。
- 后续更新必须继续使用同一把签名密钥，否则无法覆盖安装。

## 签名密钥（务必备份）

```
signing/tianwi-release.jks      # 4096 位 RSA，SHA384withRSA，有效期 30 年
signing/keystore.properties     # 密钥密码
signing/cert.sha256             # 期望证书指纹
```

请把整个 `signing/` 目录备份到安全位置；不要提交到公开仓库。丢失密钥后，已安装用户将无法通过覆盖安装升级。

## 目录

```
app/src/main/java/com/tourisain/tianwi/
  MainActivity.kt          # edge-to-edge、浅色系统栏
  TianWiApp.kt             # 页面状态、刷新、城市与单位
  data/                    # Open-Meteo 请求与解析、城市、本地缓存
  ui/                      # 首页、设置、液态玻璃、天气线稿、图标
  widget/                  # 自适应桌面小部件与天气线稿渲染
  util/                    # 温度、星期、日期格式化
app/src/main/res/font/     # Bodoni / Cormorant / Inter / Noto Serif SC 子集
scripts/
  bump_version.py          # versionCode + 语义化版本
  release.sh               # 构建 + 签名 + 校验 + 归档
assets/                    # 图标生成脚本、字体、设计预览
```

## 数据

天气与城市检索来自 [Open-Meteo](https://open-meteo.com/)（CC BY 4.0），无需 API Key。中国大陆网络环境下如遇连接失败，界面会给出重试；已有缓存时继续显示上次结果并标注“离线”。

## 更新记录

- **1.3.0 (versionCode 6)**：桌面小部件升级为自适应双布局：默认 4×2 宽版，含当前天气线稿、最高/最低与未来 4 小时逐时；缩到 2×2 自动切紧凑版。保留 30 分钟后台更新与点击打开应用。
- **1.2.0 (versionCode 5)**：新增 2×2 桌面小部件：石灰白圆角卡片、Tw 字标、城市、温度、天气与更新时间；每 30 分钟后台更新，点击打开应用。删除设置页底部数据来源行。
- **1.1.0 (versionCode 4)**：天气更新时间精确到秒，并显示实际拉取时间与实时秒数；前台每 10 分钟自动刷新。温度右侧天气符号改为动画刻痕：日轮缓转、云层漂移、雨雪落下、月星呼吸、雷暴闪动，透明度提高到 18%。
- **1.0.2 (versionCode 3)**：设置页增加“关于”，显示 TianWi、版本号与开发者邮箱 tourisain@163.com。
- **1.0.1 (versionCode 2)**：删除所有分区标题、分隔线、栏目说明、英文副标题、降水概率、日期副行、湿度/风速/紫外线区块与页脚；逐时与七日预报改为纯留白排版；设置页删除标题、当前城市行、关于信息与全部分隔线，搜索改为液态玻璃胶囊，单位切换收成一枚玻璃按钮。
- **1.0.0 (versionCode 1)**：首次发布。iOS 18 式极简版式、液态玻璃按钮、石灰白单色、艺术字母图标、逐时/七日预报、城市搜索、°C/°F、本地缓存与断网回退。

## 备注

- 按你的要求没有进行安装测试；安装包已完成构建、签名与指纹校验。
- 应用锁定竖屏，以保持版式。
- 卸载应用或清除应用数据会同时清除已保存的城市与天气缓存。
- 小部件默认 4×2，可缩到 2×2；不同启动器的实际留白与尺寸可能略有差异。

## 开源许可

本项目**源代码**采用 [PolyForm Noncommercial License 1.0.0](LICENSE)（该许可属于「源码可用」许可，并非 OSI 定义的开源许可）：

- 可以自由学习、研究、修改、二次开发和再分发；
- **仅限非商业用途**；任何商业使用都必须事先取得作者的书面许可；
- 再分发或发布修改版本时，须保留本许可证及原有的版权与署名声明。

如需商业授权，请联系作者：tourisain <tourisain@163.com>。

Copyright © 2026 tourisain

注意：

- 本仓库不包含发布签名密钥（`*.jks`、`keystore.properties`、`local.properties`）与构建产物，自行构建请使用自己的签名配置。
- 第三方组件、字体、素材仍遵循其原有许可证，详见正文中的第三方声明 / 许可与署名或仓库内的许可文件。
- 特别注意：`third_party/p7zip/` 以及由它构建的 `app/src/main/jniLibs/libp7zip.so` 等属于第三方代码，遵循 GNU LGPL 2.1 / GPL 2.0 及 unRAR 许可限制，**不受本项目的非商业许可覆盖**；再分发时须同时遵守其原有许可并提供对应源码。

