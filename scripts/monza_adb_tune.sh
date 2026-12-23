#!/usr/bin/env bash
# ==============================================================================
# 2024 款雪佛兰科鲁泽车机 安全可逆 ADB 调优脚本
#
# 设计原则：
# - 所有系统调整均通过标准可逆的 user-0 ADB 命令实现，不修改 /system 分区，零变砖风险。
# - 冻结进程仅允许使用 `pm disable-user --user 0`（可一键 `unfreeze` 恢复），且内置关键系统包白名单保护。
# - 切换默认桌面时自动备份原厂 HOME 组件，可随时一键 `restore-home` 回滚。
#
# 用法：
#   ./scripts/monza_adb_tune.sh [-s IP:5555] install [apk路径]
#   ./scripts/monza_adb_tune.sh [-s IP:5555] grant
#   ./scripts/monza_adb_tune.sh [-s IP:5555] set-home
#   ./scripts/monza_adb_tune.sh [-s IP:5555] restore-home [原厂HOME组件]
#   ./scripts/monza_adb_tune.sh [-s IP:5555] freeze <包名>
#   ./scripts/monza_adb_tune.sh [-s IP:5555] unfreeze <包名>
#   ./scripts/monza_adb_tune.sh [-s IP:5555] freeze-bloat
#   ./scripts/monza_adb_tune.sh [-s IP:5555] unfreeze-bloat
#   ./scripts/monza_adb_tune.sh [-s IP:5555] status
# ==============================================================================
set -euo pipefail

PKG="com.vance.xin.my.chevrolet"
HOME_COMPONENT="$PKG/.ui.MainActivity"
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
BACKUP_DIR="$REPO_ROOT/diagnostics_output"
BACKUP_HOME_FILE="$BACKUP_DIR/original_home_component.txt"

# 关键系统核心包保护清单：严禁通过本脚本冻结，避免黑屏/失去倒车影像或语音/系统崩溃
PROTECTED_PREFIXES=(
  "android"
  "com.android.systemui"
  "com.android.settings"
  "com.android.car"
  "com.android.phone"
  "com.android.server.telecom"
  "com.android.providers."
  "com.android.inputmethod."
  "com.android.bluetooth"
  "com.android.packageinstaller"
  "com.google.android.packageinstaller"
  "$PKG"
)

# 实车核验可安全冻结的 4 个原厂预装影音/K歌应用（可随时 unfreeze-bloat 一键恢复）
# 不影响原厂蓝牙音乐、FM 收音机、USB 多媒体 (com.jsbd.multimedia)、CarPlay、高德与倒车影像
BLOAT_PACKAGES=(
  "cn.kuwo.kwmusiccar"   # 酷我音乐车机版（3 个常驻进程，停用后可立即释放约 58 MB RAM）
  "com.youku.car"        # 优酷视频车机版
  "com.changba.sd"       # 唱吧车机版
  "com.loostone.puremic" # 麦克风伴侣
)

ADB_SERIAL=""
if [[ "${1:-}" == "-s" ]]; then
  ADB_SERIAL="${2:-}"
  shift 2
fi

if [[ -n "$ADB_SERIAL" ]]; then
  ADB_CMD=(adb -s "$ADB_SERIAL")
else
  ADB_CMD=(adb)
fi

usage() {
  sed -n '10,21p' "$0"
  exit 1
}

check_adb() {
  if ! command -v adb >/dev/null 2>&1; then
    echo "[错误] 未找到 adb。" >&2
    exit 1
  fi
  "${ADB_CMD[@]}" get-state >/dev/null
}

is_protected_package() {
  local target="$1"
  for prefix in "${PROTECTED_PREFIXES[@]}"; do
    if [[ "$target" == "$prefix" ]] || [[ "$prefix" == *. && "$target" == "$prefix"* ]]; then
      return 0
    fi
  done
  return 1
}

cmd_install() {
  local apk="${1:-}"
  if [[ -z "$apk" ]]; then
    local debug_apk="$REPO_ROOT/automotive/build/outputs/apk/debug/automotive-debug.apk"
    local release_apk="$REPO_ROOT/automotive/build/outputs/apk/release/automotive-release.apk"
    if [[ -f "$debug_apk" ]]; then
      apk="$debug_apk"
    elif [[ -f "$release_apk" ]]; then
      apk="$release_apk"
    else
      echo "[错误] 未找到编译好的 APK，请先执行 ./gradlew :automotive:assembleDebug 或显式传入 APK 路径。" >&2
      exit 1
    fi
  fi
  echo "[安装] 正在安装 APK: $apk"
  "${ADB_CMD[@]}" install -r -d "$apk"
  echo "[完成] 安装成功。"
}

cmd_grant() {
  echo "[授权] 授予系统亮度写入与悬浮窗权限 (WRITE_SETTINGS / SYSTEM_ALERT_WINDOW)..."
  "${ADB_CMD[@]}" shell appops set "$PKG" WRITE_SETTINGS allow || true
  "${ADB_CMD[@]}" shell appops set "$PKG" SYSTEM_ALERT_WINDOW allow || true

  echo "[授权] 安全启用全局悬浮返回无障碍服务（保留原厂已有服务）..."
  local back_service="$PKG/$PKG.service.FloatingBackAccessibilityService"
  local existing
  existing=$("${ADB_CMD[@]}" shell settings get secure enabled_accessibility_services | tr -d '\r\n')
  if [[ "$existing" == "null" || -z "$existing" ]]; then
    "${ADB_CMD[@]}" shell settings put secure enabled_accessibility_services "$back_service" || true
  elif [[ ":$existing:" != *":$back_service:"* ]]; then
    "${ADB_CMD[@]}" shell settings put secure enabled_accessibility_services "${existing}:${back_service}" || true
  fi
  "${ADB_CMD[@]}" shell settings put secure accessibility_enabled 1 || true
  echo "  [OK] $back_service"

  echo "[授权] 安全启用实时歌名/封面读取权限（NotificationListenerService，保留已有监听）..."
  local media_listener="$PKG/$PKG.service.CockpitMediaListenerService"
  local existing_listeners
  existing_listeners=$("${ADB_CMD[@]}" shell settings get secure enabled_notification_listeners | tr -d '\r\n')
  if [[ "$existing_listeners" == "null" || -z "$existing_listeners" ]]; then
    "${ADB_CMD[@]}" shell settings put secure enabled_notification_listeners "$media_listener" || true
  elif [[ ":$existing_listeners:" != *":$media_listener:"* ]]; then
    "${ADB_CMD[@]}" shell settings put secure enabled_notification_listeners "${existing_listeners}:${media_listener}" || true
  fi
  echo "  [OK] $media_listener"

  echo "[授权] 尝试授予车控权限（如为 signature|privileged 权限则视原厂签名策略而定）..."
  for perm in \
    "android.car.permission.CAR_POWERTRAIN" \
    "android.car.permission.CAR_SPEED" \
    "android.car.permission.CAR_INFO"; do
    if "${ADB_CMD[@]}" shell pm grant "$PKG" "$perm" 2>/dev/null; then
      echo "  [OK] ${perm}"
    else
      echo "  [跳过] ${perm}（系统未开放给第三方运行时授权，属正常现象）"
    fi
  done
}

cmd_set_home() {
  mkdir -p "$BACKUP_DIR"
  local current_home
  current_home=$("${ADB_CMD[@]}" shell "cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME | tail -n 1" | tr -d '\r')
  if [[ -n "$current_home" && "$current_home" != "$HOME_COMPONENT" ]]; then
    echo "$current_home" > "$BACKUP_HOME_FILE"
    echo "[备份] 已记录原厂默认桌面：$current_home -> $BACKUP_HOME_FILE"
  fi
  echo "[切换] 设置默认桌面为：$HOME_COMPONENT"
  "${ADB_CMD[@]}" shell cmd package set-home-activity "$HOME_COMPONENT"
  echo "[完成] 已切换默认桌面。如需随时恢复，请运行：./scripts/monza_adb_tune.sh restore-home"
}

cmd_restore_home() {
  local target_home="${1:-}"
  if [[ -z "$target_home" && -f "$BACKUP_HOME_FILE" ]]; then
    target_home="$(cat "$BACKUP_HOME_FILE" | tr -d '\r\n')"
  fi
  if [[ -z "$target_home" ]]; then
    echo "[错误] 未找到备份的原厂桌面记录，请显式传入组件名（可先运行 monza_adb_probe.sh 查看 04_packages_and_home.txt）。" >&2
    exit 1
  fi
  echo "[回滚] 恢复默认桌面为：$target_home"
  "${ADB_CMD[@]}" shell cmd package set-home-activity "$target_home"
  echo "[完成] 已恢复原厂默认桌面。"
}

cmd_freeze() {
  local target="${1:-}"
  if [[ -z "$target" ]]; then
    echo "[错误] 请指定要停用的包名。" >&2
    exit 1
  fi
  if is_protected_package "$target"; then
    echo "[拒绝] $target 属于核心系统受保护包，禁止通过本脚本冻结！" >&2
    exit 1
  fi
  echo "[停用] 正在安全停用（可逆）：$target"
  "${ADB_CMD[@]}" shell pm disable-user --user 0 "$target"
  echo "[提示] 如需恢复：./scripts/monza_adb_tune.sh unfreeze $target"
}

cmd_unfreeze() {
  local target="${1:-}"
  if [[ -z "$target" ]]; then
    echo "[错误] 请指定要恢复的包名。" >&2
    exit 1
  fi
  echo "[恢复] 正在重新启用：$target"
  "${ADB_CMD[@]}" shell pm enable "$target"
}

cmd_freeze_bloat() {
  echo "[一键冻结] 开始安全停用 4 个实车核验的原厂预装影音/K歌应用（100% 可逆）..."
  local ok=0
  local skipped=0
  for pkg in "${BLOAT_PACKAGES[@]}"; do
    if is_protected_package "$pkg"; then
      echo "  [拒绝] $pkg 在受保护清单中，已跳过" >&2
      skipped=$((skipped + 1))
      continue
    fi
    if "${ADB_CMD[@]}" shell pm disable-user --user 0 "$pkg" >/dev/null 2>&1; then
      echo "  [已停用] $pkg"
      ok=$((ok + 1))
    else
      echo "  [跳过] $pkg（设备未安装或已不可用）"
      skipped=$((skipped + 1))
    fi
  done
  echo "[完成] 成功停用 ${ok} 个，跳过 ${skipped} 个。"
  echo "[提示] 如需随时全部恢复：./scripts/monza_adb_tune.sh${ADB_SERIAL:+ -s $ADB_SERIAL} unfreeze-bloat"
}

cmd_unfreeze_bloat() {
  echo "[一键恢复] 开始重新启用 4 个原厂预装影音/K歌应用..."
  local ok=0
  local skipped=0
  for pkg in "${BLOAT_PACKAGES[@]}"; do
    if "${ADB_CMD[@]}" shell pm enable "$pkg" >/dev/null 2>&1; then
      echo "  [已恢复] $pkg"
      ok=$((ok + 1))
    else
      echo "  [跳过] $pkg（设备未安装或无需恢复）"
      skipped=$((skipped + 1))
    fi
  done
  echo "[完成] 成功恢复 ${ok} 个，跳过 ${skipped} 个。"
}

cmd_status() {
  echo "=== 当前默认桌面 (HOME) ==="
  "${ADB_CMD[@]}" shell "cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME | tail -n 1" || true
  echo ""
  echo "=== 当前已停用的包 (disabled) ==="
  "${ADB_CMD[@]}" shell "pm list packages -d" || true
  echo ""
  echo "=== 系统可用内存 ==="
  "${ADB_CMD[@]}" shell "grep -E 'MemTotal|MemAvailable|MemFree' /proc/meminfo" || true
  echo ""
  echo "=== MyChevrolet 内存占用 ==="
  "${ADB_CMD[@]}" shell "dumpsys meminfo $PKG | grep -E 'TOTAL PSS|TOTAL:' | head -n 3" || true
}

SUBCMD="${1:-}"
[[ -z "$SUBCMD" ]] && usage
shift

check_adb
case "$SUBCMD" in
  install)      cmd_install "${1:-}" ;;
  grant)        cmd_grant ;;
  set-home)     cmd_set_home ;;
  restore-home) cmd_restore_home "${1:-}" ;;
  freeze)         cmd_freeze "${1:-}" ;;
  unfreeze)       cmd_unfreeze "${1:-}" ;;
  freeze-bloat)   cmd_freeze_bloat ;;
  unfreeze-bloat) cmd_unfreeze_bloat ;;
  status)         cmd_status ;;
  *)            usage ;;
esac
