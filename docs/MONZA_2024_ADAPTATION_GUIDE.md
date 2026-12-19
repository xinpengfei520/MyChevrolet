# 2024 款雪佛兰科鲁泽双联屏车机 实机适配与调优指南

本文档基于实车硬件与系统档案（详见 [MONZA_2024_HARDWARE_PROFILE.md](./MONZA_2024_HARDWARE_PROFILE.md)，机型 `eemc21ap1_64_car`、Android 10 / API 29、MTK 8 核、3.0 GB RAM、`QP1A.190711.020 test-keys`）编写，用于指导**第一阶段上车安装、数据探测与安全可逆调优**。

---

## 一、上车前准备（Mac 端）

在仓库根目录用 JDK 17 构建 Debug APK（与车机覆盖安装共用固定签名 `automotive/automotive.jks`）：

```bash
./gradlew :automotive:assembleDebug
```

产物位于：`automotive/build/outputs/apk/debug/automotive-debug.apk`。

---

## 二、进入车机工程模式并连接 ADB

1. 打开车机原厂**电话拨号盘**，输入 **`*#111#*`** 并点击**拨号键**进入工程模式。
2. 确认开发者选项已开启（可从工程模式「原生设置入口」进入确认）。
3. 选择以下任一连接方式：
   - **WiFi ADB（推荐，最省事）**：让电脑与车机连入同一手机热点，点击工程模式里的 **`WIFI ADB`**，记下车机 IP（如 `192.168.43.100`，默认端口通常为 `5555`）。
   - **USB ADB**：点击工程模式里的 **`ADB模式切换`** 切到 USB Device 模式，用双公头 USB 线连接电脑。

---

## 三、安装桌面、授权并做一次完整只读探测

```bash
# 1. 安装 MyChevrolet 桌面（WiFi ADB 时加上 -s <车机IP>:5555）
./scripts/monza_adb_tune.sh -s <车机IP>:5555 install

# 2. 授予系统全局亮度调节等安全权限（并探测车控权限开放情况）
./scripts/monza_adb_tune.sh -s <车机IP>:5555 grant

# 3. 在车机上打开 MyChevrolet，点击右上角「诊断与设置」->「导出报告」
#    同时可以在左侧滑块实时微调「原厂左侧常驻 Dock 避让留白」，观察是否与左侧 5 图标栏完美对齐

# 4. 运行只读全量探测脚本（零系统改动，自动保存至 diagnostics_output/，已 gitignore）
./scripts/monza_adb_probe.sh <车机IP>:5555
```

---

## 四、将 MyChevrolet 设为默认桌面（及一键回滚）

在确认桌面显示与触控均正常后，可执行以下命令将其设为默认桌面（脚本会**自动备份原厂桌面组件名**）：

```bash
# 设为默认桌面（按左 Dock 首页键直接回到 MyChevrolet）
./scripts/monza_adb_tune.sh -s <车机IP>:5555 set-home

# 如需随时一键恢复原厂桌面
./scripts/monza_adb_tune.sh -s <车机IP>:5555 restore-home
```

---

## 五、安全可逆的 3GB 内存瘦身（待探测完成后按报告操作）

由于原厂系统常态已占用约 `2.2 / 3.0 GB` RAM，**请勿盲目停用未知系统包**。
先通过 `monza_adb_probe.sh` 导出 `03_memory_profile.txt` 和 `04_packages_and_home.txt` 后，结合内存大户清单再使用可逆冻结命令：

```bash
# 停用确认无用的非核心预装应用（脚本已内置核心系统包保护白名单，禁止冻结 SystemUI/Car/Phone 等）
./scripts/monza_adb_tune.sh -s <车机IP>:5555 freeze <确认安全的包名>

# 随时恢复
./scripts/monza_adb_tune.sh -s <车机IP>:5555 unfreeze <包名>

# 查看当前默认桌面、已停用包与剩余内存水位
./scripts/monza_adb_tune.sh -s <车机IP>:5555 status
```

---

## 六、带回探测报告进入第二阶段深度适配

下车后把 `diagnostics_output/monza_<时间戳>/` 中的以下关键内容发给我（分享前可自行遮挡 VIN 与序列号）：
- `02_display_and_insets.txt`：确认精确分辨率、DPI、左侧常驻 Dock 真实像素宽度，以及左侧仪表盘是否暴露为独立 `Display`。
- `03_memory_profile.txt` + `04_packages_and_home.txt`：定制科鲁泽专属安全瘦身清单与原厂导航/音乐/电话一键对接。
- `05_car_service_and_mcu.txt` + `06_app_probe_report.txt`：确认换挡、车速、车门、空调、座椅加热走标准 VHAL 还是原厂私有 MCU 通道，并验证 `test-keys` 权限边界。
