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

## 二、进入车机工程模式并触发 WiFi ADB 授权

> 完整实车踩坑与排障指南（含 macOS `No route to host`、iPhone 热点 DNS 死锁修复等）见 [MONZA_2024_REAL_CAR_DEBUG_NOTES.md](./MONZA_2024_REAL_CAR_DEBUG_NOTES.md)。

1. 打开车机原厂**电话拨号盘**，输入 **`*#111#*`** 并点击**拨号键**进入工程模式。
2. 点击 **`WIFI ADB`**，车机将短暂卡顿并自动重启。
3. 再次拨号 **`*#111#*`** → **`原生设置入口`** → `更多` → `系统` → `关于` → 连点版本号 8 次开启开发者选项，确认 **`USB 调试`** 开启，并下滑打开 **`模拟辅助显示设备` → `480P (安全)`**（屏幕出现小窗）。
4. 手机开热点，车机与电脑（或手机端「甲壳虫 ADB 助手」）连入同一热点，执行 `adb connect <车机IP>:5555`。
5. **双指缩放车机上的模拟辅助显示小窗**触发桌面重载，即可弹出「允许 USB 调试吗？」弹窗，勾选一律允许并确定（若未弹出请先 `adb kill-server && adb start-server` 后重试）。
6. 授权成功后关闭模拟显示小窗：`adb -s <车机IP>:5555 shell settings put global overlay_display_devices null`。

---

## 三、安装桌面、授权并做一次完整只读探测

```bash
# 1. 安装 MyChevrolet 桌面（WiFi ADB 时加上 -s <车机IP>:5555）
./scripts/monza_adb_tune.sh -s <车机IP>:5555 install

# 2. 一键安全授权（系统全局亮度 + 悬浮窗 + 悬浮返回无障碍服务 + 实时歌名监听；保留原厂已有服务）
#    注意：请勿在 grant 后执行 am force-stop，否则 Android 10 会注销该包的无障碍服务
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

## 五、安全可逆的 3GB 内存瘦身（一键冻结 / 恢复原厂预装影音应用）

2024 款科鲁泽原厂系统常态已占用约 `2.2 / 3.0 GB` RAM（可用仅约 `800–1180 MB`），**请勿盲目停用未知系统包**。
经实车全量探测核验（`03_memory_profile.txt` 与 `04_packages_and_home.txt`），以下 **4 个原厂预装影音 / K 歌应用**位于 `/system/app/` 独立目录，与底层车机核心服务完全解耦，使用 `pm disable-user --user 0` 停用后 **100% 可逆**，**不影响原厂蓝牙音乐、FM 收音机、USB 多媒体（`com.jsbd.multimedia`）、Apple CarPlay、高德地图及倒车影像**：

| 应用名称 | 包名（Package） | 实车预装路径 | 停用收益与安全说明 |
| --- | --- | --- | --- |
| 酷我音乐车机版 | `cn.kuwo.kwmusiccar` | `/system/app/kuwo/kuwo.apk` | 实测后台常驻 3 个进程（主进程 21.8 MB + `:loc` 19.1 MB + `:remote` 17.5 MB），停用立即释放 **~58 MB RAM** |
| 优酷视频车机版 | `com.youku.car` | `/system/app/youku/youku.apk` | 独立视频 App，停用后图标隐藏且不再自启 |
| 唱吧车机版 | `com.changba.sd` | `/system/app/changbahd/changbahd.apk` | 车载 K 歌 App，停用无副作用 |
| 麦克风伴侣 | `com.loostone.puremic` | `/system/app/puremic/puremic.apk` | 车载 K 歌外接麦克风配套工具，不影响原厂免提通话与语音识别麦克风 |

### 方式一：使用项目自带脚本一键冻结 / 恢复（推荐）

```bash
# 一键安全冻结上述 4 个原厂预装影音/K歌应用（可逆，不删 /system 分区）
./scripts/monza_adb_tune.sh -s <车机IP>:5555 freeze-bloat

# 随时一键全部恢复
./scripts/monza_adb_tune.sh -s <车机IP>:5555 unfreeze-bloat

# 按需单独冻结 / 恢复任意非核心应用（脚本内置白名单，禁止冻结 SystemUI/Car/Phone 等核心包）
./scripts/monza_adb_tune.sh -s <车机IP>:5555 freeze <确认安全的包名>
./scripts/monza_adb_tune.sh -s <车机IP>:5555 unfreeze <包名>

# 查看当前默认桌面、已停用包清单与剩余内存水位
./scripts/monza_adb_tune.sh -s <车机IP>:5555 status
```

### 方式二：直接复制 ADB 命令（兼容手机端「甲壳虫 ADB 助手」命令行）

```bash
# 一键冻结 4 个应用
for p in cn.kuwo.kwmusiccar com.youku.car com.changba.sd com.loostone.puremic; do
  adb -s <车机IP>:5555 shell pm disable-user --user 0 "$p"
done

# 一键恢复 4 个应用
for p in cn.kuwo.kwmusiccar com.youku.car com.changba.sd com.loostone.puremic; do
  adb -s <车机IP>:5555 shell pm enable "$p"
done
```

> **提示**：切勿使用 `pm uninstall --user 0` 以外的 root 删包方式，也不建议停用 `com.jsbd.multimedia`（原厂蓝牙音乐/收音机核心）。使用 `pm disable-user --user 0` 停用后，若某天想重新使用，一条 `unfreeze-bloat` 或 `pm enable` 即可秒级恢复原状。

---

## 六、连接手机热点时第三方 App 提示「网络不佳」的快速修复

实车验证：若连 iPhone 热点后第三方 App 报 `UnknownHostException` / 网络不佳，并非车机封网，而是 iPhone 热点下发的 IPv6 链路本地 DNS 触发了 Android 10 `dnsresolver` 故障锁定。可启用系统原生加密 DNS 一键修复（内置 4G 与 Wi-Fi 热点双网实测可用）：

```bash
adb -s <车机IP>:5555 shell settings put global private_dns_mode hostname
adb -s <车机IP>:5555 shell settings put global private_dns_specifier dns.alidns.com
```

更多实车踩坑记录与排障细节请查阅 [MONZA_2024_REAL_CAR_DEBUG_NOTES.md](./MONZA_2024_REAL_CAR_DEBUG_NOTES.md)。
