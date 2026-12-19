#!/usr/bin/env bash
# ==============================================================================
# 2024 款雪佛兰科鲁泽车机 (eemc21ap1_64_car / Android 10) 只读实机探测脚本
#
# 安全声明：本脚本仅执行只读查询命令，不会修改车机任何系统设置或文件。
# 输出保存在 diagnostics_output/monza_<时间戳>/（已加入 .gitignore，不会误提交）。
#
# 用法：
#   USB 直连：./scripts/monza_adb_probe.sh
#   WiFi ADB：./scripts/monza_adb_probe.sh 192.168.43.100:5555
# ==============================================================================
set -euo pipefail

TARGET="${1:-}"
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
TIMESTAMP="$(date +%Y%m%d_%H%M%S)"
OUT_DIR="$REPO_ROOT/diagnostics_output/monza_${TIMESTAMP}"

if ! command -v adb >/dev/null 2>&1; then
  echo "[错误] 未找到 adb，请先安装 Android platform-tools 或将其加入 PATH。" >&2
  exit 1
fi

if [[ -n "$TARGET" ]]; then
  echo "[1/7] 正在连接 WiFi ADB: $TARGET ..."
  adb connect "$TARGET"
  ADB_CMD=(adb -s "$TARGET")
else
  echo "[1/7] 检测已连接的 ADB 设备..."
  ADB_CMD=(adb)
fi

"${ADB_CMD[@]}" get-state >/dev/null
mkdir -p "$OUT_DIR"
echo "[信息] 探测数据输出目录: $OUT_DIR"

echo "[2/7] 采集系统属性与构建签名线索..."
{
  echo "=== 基本标识 ==="
  "${ADB_CMD[@]}" shell "id" || true
  "${ADB_CMD[@]}" shell "uname -a" || true
  echo ""
  echo "=== 关键 ro.* 属性 ==="
  "${ADB_CMD[@]}" shell "getprop | grep -E 'ro\.build\.|ro\.product\.|ro\.board\.|ro\.hardware|ro\.debuggable|ro\.secure|ro\.boot\.|persist\.sys\.|mtk|car|display'" || true
} > "$OUT_DIR/01_system_props.txt" 2>&1

echo "[3/7] 采集双联屏 Display 与窗口 Insets（识别左侧原厂 Dock 宽度与包名）..."
{
  echo "=== wm size / density ==="
  "${ADB_CMD[@]}" shell "wm size" || true
  "${ADB_CMD[@]}" shell "wm density" || true
  echo ""
  echo "=== dumpsys display ==="
  "${ADB_CMD[@]}" shell "dumpsys display | head -n 220" || true
  echo ""
  echo "=== 当前悬浮/常驻窗口列表（含左侧 Dock 与状态栏）==="
  "${ADB_CMD[@]}" shell "dumpsys window windows | grep -E 'Window #|mFrame=|mSystemUiVisibility|mBaseLayer|ty=|mDisplayId|isOnScreen'" || true
} > "$OUT_DIR/02_display_and_insets.txt" 2>&1

echo "[4/7] 采集 3GB RAM 内存占用排行（定位 2.2GB 后台内存大户）..."
{
  echo "=== /proc/meminfo ==="
  "${ADB_CMD[@]}" shell "head -n 25 /proc/meminfo" || true
  echo ""
  echo "=== dumpsys meminfo 汇总 ==="
  "${ADB_CMD[@]}" shell "dumpsys meminfo | head -n 120" || true
} > "$OUT_DIR/03_memory_profile.txt" 2>&1

echo "[5/7] 采集已安装应用、默认桌面与 HOME 候选项..."
{
  echo "=== 当前默认 HOME ==="
  "${ADB_CMD[@]}" shell "cmd package resolve-activity -a android.intent.action.MAIN -c android.intent.category.HOME" || true
  echo ""
  echo "=== 所有 HOME 候选 ==="
  "${ADB_CMD[@]}" shell "cmd package query-activities -a android.intent.action.MAIN -c android.intent.category.HOME" || true
  echo ""
  echo "=== 已停用包列表 ==="
  "${ADB_CMD[@]}" shell "pm list packages -d" || true
  echo ""
  echo "=== 全量包名与安装路径 ==="
  "${ADB_CMD[@]}" shell "pm list packages -f | sort" || true
} > "$OUT_DIR/04_packages_and_home.txt" 2>&1

echo "[6/7] 采集 CarService / VHAL 与厂家车载/MCU 服务..."
{
  echo "=== 系统注册服务（过滤 car/mcu/can/gm/sgm/chevrolet/mtk/hvac）==="
  "${ADB_CMD[@]}" shell "service list | grep -iE 'car|mcu|can|gm|sgm|chevy|chevrolet|vehicle|hvac|mtk|power|display|audio'" || true
  echo ""
  echo "=== 运行中的车载相关 Service ==="
  "${ADB_CMD[@]}" shell "dumpsys activity services | grep -iE 'ServiceRecord|car|mcu|can|gm|sgm|xiaoxue|baidu|desay|patac|launcher|dock|systemui' | head -n 180" || true
  echo ""
  echo "=== dumpsys car_service（前 260 行）==="
  "${ADB_CMD[@]}" shell "dumpsys car_service | head -n 260" || true
} > "$OUT_DIR/05_car_service_and_mcu.txt" 2>&1

echo "[7/7] 拉取 App 内置探针报告（如已在车机运行过导出）..."
APP_REPORT="/sdcard/Android/data/com.vance.xin.my.chevrolet/files/diagnostics/monza_probe_report.txt"
if "${ADB_CMD[@]}" shell "test -f '$APP_REPORT'" 2>/dev/null; then
  "${ADB_CMD[@]}" pull "$APP_REPORT" "$OUT_DIR/06_app_probe_report.txt"
else
  echo "[提示] 尚未检测到 App 内置导出报告（可打开 MyChevrolet -> 诊断与设置 -> 导出报告）。"
fi

echo ""
echo "=================================================================="
echo "采集完成！所有文件已保存到：$OUT_DIR"
echo "提示：分享给他人前请检查文件中是否含 VIN/序列号等个人车辆信息。"
echo "=================================================================="
ls -lh "$OUT_DIR"
