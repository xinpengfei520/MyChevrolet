# 2024 款雪佛兰科鲁泽车机常用软件与工具下载清单

> 面向 **2024 款科鲁泽车机（Android 10 / API 29、`arm64-v8a`、`1920×720` 横屏、3.0 GB RAM / 8.9 GB 可用存储）** 整理，所有链接均经过可用性核验，优先提供 **官方网站直链** 与 **GitHub 官方 Releases**，已剔除失效域名与年久失修的旧仓库，并标注仿冒引流站避坑提醒。

---

## 一、原生横屏车载应用（导航 / 影音 / 浏览器 / AI）

| 软件名称 | 包名 | 官方渠道 / 可用直链 | 适配与使用说明 |
|---|---|---|---|
| **高德地图车机版** | `com.autonavi.amapauto` | 官网：[https://auto.amap.com](https://auto.amap.com) | 科鲁泽出厂已预装，可在官网获取新版覆盖升级；原生横屏、支持手机微信/高德互联发定位 |
| **QQ 音乐车载版** | `com.tencent.qqmusiccar` | 官网下载页：[https://y.qq.com/download/download.html](https://y.qq.com/download/download.html)<br>直链参考（v3.18.0.3，约 79 MB）：`https://dldir1v6.qq.com/music/release/upload/t_mm_file_publish/12957812.apk` | 官网「在车载上听 → Android 车载」入口，原生横屏适配、支持微信/QQ 扫码登录；若直链随版本更新失效，从官网下载页重新获取即可 |
| **哔哩哔哩车机版** | `com.bilibili.bilithings` | 官网下载页：[https://app.bilibili.com/](https://app.bilibili.com/)<br>官方车机版直链（约 42 MB）：`https://dl.hdslb.com/mobile/latest/android_bilithings_super/bilithings-master.apk` | 原生横屏车机版，主打行车 FM/播客听音频，驻车可看视频，体积小、3GB 内存友好 |
| **洛雪音乐 (LX Music)** | `cn.toside.music.mobile` | GitHub Releases：[https://github.com/lyswhut/lx-music-mobile/releases](https://github.com/lyswhut/lx-music-mobile/releases) | 开源免费无广告，下载时优先选 `arm64-v8a.apk`；需自行导入自定义音源脚本 |
| **Via 浏览器** | `mark.via` | 官网：[https://viayoo.com/zh-cn/](https://viayoo.com/zh-cn/) | 仅约 2–3 MB，极轻省内存，可替代原厂屏蔽下载功能的自带浏览器 |
| **DeepSeek** | `com.deepseek.chat` | 官网：[https://download.deepseek.com/](https://download.deepseek.com/)<br>官方直链（约 22 MB）：`https://download.deepseek.com/apk/deepseek.apk` | 原生 `arm64-v8a`（`minSdk 24`）可正常登录与联网（连 iPhone 热点需开启 `dns.alidns.com` 私人 DNS）；但官方包锁定竖屏，在 `1920×720` 车机上仅以居中竖窗显示 |
| **网易云音乐车机版 / 喜马拉雅车载版** | `com.netease.cloudmusic.iot`<br>`com.ximalaya.ting.android.car` | 建议通过 **当贝市场车机版** 或 **酷安** 搜索对应包名下载 | 两家官网未直接公开车机版直链；务必认准 `.iot` / `.car` 车机包名，避免安装臃肿的手机竖屏版 |

---

## 二、车机调试、权限管理与系统增强工具

| 工具名称 | 安装端 | 官方渠道 / GitHub Releases | 适配与常用激活命令 |
|---|---|---|---|
| **甲壳虫 ADB 助手** | 另一台安卓手机（免电脑连车机用） | GitHub 仓库：[https://github.com/didjdk/adbhelper](https://github.com/didjdk/adbhelper)<br>官方 v1.3.1 APK 直链：`https://github.com/didjdk/adbhelper/releases/download/v1.3.1/adbhelper_v1.3.1.apk` | 原作者 `didjdk` 无独立商业官网，**切勿从 `jiakechongadb.com` 等第三方网盘拉新仿冒站下载**；若使用 Mac 电脑，直接用 `adb` 命令行更稳定 |
| **Shizuku** | 车机端 | 官网：[https://shizuku.rikka.app/](https://shizuku.rikka.app/)<br>GitHub Releases：[https://github.com/RikkaApps/Shizuku/releases](https://github.com/RikkaApps/Shizuku/releases) | 供 App Ops / 系统调节工具免 Root 调用系统 API；每次车机彻底重启后需重新通过 ADB 激活：<br>`adb shell sh /storage/emulated/0/Android/data/moe.shizuku.privileged.api/start.sh` |
| **App Ops（权限管理）** | 车机端 | 官网：[https://appops.rikka.app/](https://appops.rikka.app/)（与 Shizuku 同作者 RikkaApps 持续维护） | 替代年久失修的旧版权限狗仓库；配合 Shizuku 细粒度控制应用权限与后台行为 |
| **系统界面调节器 (SystemUI Tuner)** | 车机端 | GitHub 源码：[https://github.com/zacharee/SystemUITunerRedesign](https://github.com/zacharee/SystemUITunerRedesign)<br>APK：Google Play / 酷安 | 可调整隐藏系统 UI 选项；注意科鲁泽左侧 164px Dock 由 `BDSystemUIPlugin` 托管，谨慎开启全局沉浸以免影响原厂 Dock |
| **Wavelet（音效均衡器）** | 车机端 | 官方文档：[https://pittvandewitt.github.io/Wavelet/](https://pittvandewitt.github.io/Wavelet/)<br>APK：Google Play / APKMirror / 酷安 | 车友实测音质提升明显，首次打开需启用 **传统模式（Legacy mode）** 后调节均衡器与低音增强 |
| **当贝市场（车机/大屏应用商店）** | 车机端 | 官网：[https://www.dangbei.com/](https://www.dangbei.com/) | 若不想逐个找 APK，可装当贝市场车机版一站式获取大屏横屏版影音与电台软件 |
| **酷安 / 简悬浮 Pro / MacroDroid / 布丁 UI** | 车机端 | **酷安（Coolapk）** 客户端内搜对应名称（如 `布丁UI`、`简悬浮`、`MacroDroid`） | 注意：布丁 UI 官网目前不可访问；`MyChevrolet` 已内置 78dp 全局侧边悬浮返回圆点，无需再叠装简悬浮 Pro + MacroDroid |

---

## 三、通过 Mac WiFi ADB 安装任意 APK 的通用流程

在已按 [MONZA_2024_REAL_CAR_DEBUG_NOTES.md](./MONZA_2024_REAL_CAR_DEBUG_NOTES.md) 完成 WiFi ADB 授权后，任何官方 APK 都可通过以下 3 步安全校验并安装到车机：

```bash
# 1. 下载前/安装前先用 aapt2 核对包名、架构与 Android 10 (API 29) 兼容性（minSdkVersion <= 29）
AAPT2=$(ls "$HOME/Library/Android/sdk/build-tools"/*/aapt2 | tail -n 1)
"$AAPT2" dump badging /path/to/app.apk | grep -E "^package:|minSdkVersion|native-code"

# 2. 通过 WiFi ADB 安装（如提示 No route to host，先执行 adb kill-server && adb start-server）
adb connect <车机IP>:5555
adb -s <车机IP>:5555 install -r /path/to/app.apk

# 3. 若不需要某个第三方 App，可随时彻底卸载释放空间与内存
adb -s <车机IP>:5555 uninstall <包名>
```

---

## 四、科鲁泽 2024 选装软件 4 条避坑原则

1. **优先认准官网与 GitHub Releases**：凡是拼音域名 + 跳转个人网盘（如 `jiakechongadb.com` 跳夸克网盘）的所谓「官网」，一律视为第三方引流站，避免二次打包风险。
2. **核对系统与架构红线**：本车机为 **Android 10（API 29）+ `arm64-v8a` / `armeabi-v7a`**，安装前确认 `minSdkVersion <= 29`；优先装车机横屏专用版，避免竖屏手机 App 在 `1920×720` 屏幕上显示成窄竖条。
3. **严守 3GB 内存预算**：车机总内存仅 3.0 GB（可用约 1.0–1.2 GB），避免同时常驻多个重型第三方桌面或后台保活工具；如果你日常用 **Apple CarPlay**，音乐/播客/导航直接走手机端生态通常最省车机内存。
4. **热点联网提前配好私人 DNS**：若连 iPhone 热点后第三方 App 提示「网络不佳 / 无法解析域名」，按 [MONZA_2024_REAL_CAR_DEBUG_NOTES.md](./MONZA_2024_REAL_CAR_DEBUG_NOTES.md) 启用 `dns.alidns.com` 即可一次解决。
