package com.vance.xin.my.chevrolet.diagnostics

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Point
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Debug
import android.util.DisplayMetrics
import androidx.core.content.ContextCompat
import com.vance.xin.my.chevrolet.BuildConfig
import com.vance.xin.my.chevrolet.car.CarVehicleController
import com.vance.xin.my.chevrolet.utils.AppIconCache
import com.vance.xin.my.chevrolet.utils.BrightnessHelper
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MemorySnapshot(
    val totalMb: Long,
    val availMb: Long,
    val usedMb: Long,
    val lowMemory: Boolean,
    val appPssMb: Double,
    val iconCacheKb: Long
)

data class DiagnosticsReport(
    val generatedAt: String,
    val fullText: String,
    val summaryLine: String,
    val memory: MemorySnapshot
)

/**
 * 2024 款雪佛兰科鲁泽车机实机探测采集器
 *
 * 采集内容涵盖：
 * 1. 系统与构建信息（Android 版本、test-keys 标识、内核、默认桌面归属）
 * 2. 双联屏 Display 列表与真实分辨率/DPI/当前 WindowInsets
 * 3. 3GB RAM 实时内存水位与本应用 PSS 内存占用
 * 4. 车控权限状态与 CarPropertyManager 全量 VHAL/Vendor 属性扫描
 * 5. 原厂桌面与车载关联包名发现（辅助第二阶段精确适配与进程瘦身）
 */
object MonzaDiagnosticsCollector {

    private val OEM_KEYWORDS = listOf(
        "car", "chevrolet", "sgm", "saic", "gm.", "patac", "desay",
        "xiaoxue", "baidu", "carlife", "carplay", "hicar", "carlink",
        "mtk", "mediatek", "mcu", "ihu", "factory", "launcher", "systemui", "navi", "amap"
    )

    fun captureMemorySnapshot(context: Context): MemorySnapshot {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)

        val totalMb = memInfo.totalMem / (1024L * 1024L)
        val availMb = memInfo.availMem / (1024L * 1024L)
        val usedMb = (totalMb - availMb).coerceAtLeast(0L)

        val debugMem = Debug.MemoryInfo()
        Debug.getMemoryInfo(debugMem)
        val appPssMb = debugMem.totalPss / 1024.0
        val iconCacheKb = AppIconCache.currentSizeBytes() / 1024L

        return MemorySnapshot(
            totalMb = totalMb,
            availMb = availMb,
            usedMb = usedMb,
            lowMemory = memInfo.lowMemory,
            appPssMb = appPssMb,
            iconCacheKb = iconCacheKb
        )
    }

    @Suppress("DEPRECATION")
    fun collect(
        context: Context,
        carController: CarVehicleController?,
        insetLeftPx: Int = 0,
        insetTopPx: Int = 0,
        insetRightPx: Int = 0,
        insetBottomPx: Int = 0
    ): DiagnosticsReport {
        val now = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(Date())
        val mem = captureMemorySnapshot(context)
        val sb = StringBuilder(4096)

        sb.appendLine("====================================================")
        sb.appendLine("MyChevrolet 实机探测报告 (Monza 2024 Diagnostics)")
        sb.appendLine("采集时间: $now")
        sb.appendLine("App版本: ${BuildConfig.VERSION_NAME} (code=${BuildConfig.VERSION_CODE})")
        sb.appendLine("====================================================")
        sb.appendLine()

        // 1. 系统与构建信息
        sb.appendLine("[1. 系统与构建信息]")
        sb.appendLine("MODEL        : ${Build.MODEL}")
        sb.appendLine("DEVICE/BOARD : ${Build.DEVICE} / ${Build.BOARD}")
        sb.appendLine("HARDWARE     : ${Build.HARDWARE}")
        sb.appendLine("MANUFACTURER : ${Build.MANUFACTURER} (${Build.BRAND})")
        sb.appendLine("ANDROID      : ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        sb.appendLine("BUILD TYPE   : ${Build.TYPE} | TAGS: ${Build.TAGS}")
        sb.appendLine("DISPLAY ID   : ${Build.DISPLAY}")
        sb.appendLine("FINGERPRINT  : ${Build.FINGERPRINT}")
        sb.appendLine("KERNEL       : ${System.getProperty("os.version").orEmpty()}")
        sb.appendLine("ABIS         : ${Build.SUPPORTED_ABIS.joinToString(", ")}")
        sb.appendLine("默认桌面     : ${resolveDefaultHome(context)}")
        sb.appendLine()

        // 2. 双联屏与显示参数
        sb.appendLine("[2. 屏幕与双联屏 Display 探测]")
        val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        val displays = displayManager.displays.orEmpty()
        sb.appendLine("逻辑屏幕总数 : ${displays.size}")
        val resConfig = context.resources.configuration
        val resDm = context.resources.displayMetrics
        sb.appendLine(
            "当前窗口配置 : ${resConfig.screenWidthDp}dp x ${resConfig.screenHeightDp}dp " +
                "(sw=${resConfig.smallestScreenWidthDp}dp, density=${resDm.density}, dpi=${resDm.densityDpi})"
        )
        sb.appendLine(
            "实测Insets(px): left=$insetLeftPx, top=$insetTopPx, right=$insetRightPx, bottom=$insetBottomPx"
        )
        displays.forEach { display ->
            val realSize = Point()
            val metrics = DisplayMetrics()
            runCatching {
                display.getRealSize(realSize)
                display.getRealMetrics(metrics)
            }
            sb.appendLine(
                "  - Display#${display.displayId} [${display.name}]: " +
                    "${realSize.x}x${realSize.y}px, dpi=${metrics.densityDpi}, " +
                    "refresh=${String.format(Locale.US, "%.1f", display.refreshRate)}Hz, state=${display.state}"
            )
        }
        sb.appendLine()

        // 3. 内存水位
        sb.appendLine("[3. 内存水位（3GB RAM 监控）]")
        sb.appendLine("系统总内存   : ${mem.totalMb} MB")
        sb.appendLine("系统已用/可用: ${mem.usedMb} MB / ${mem.availMb} MB (lowMemory=${mem.lowMemory})")
        sb.appendLine(String.format(Locale.US, "本应用 PSS   : %.1f MB", mem.appPssMb))
        sb.appendLine("图标 LRU 缓存: ${mem.iconCacheKb} KB")
        sb.appendLine()

        // 4. 权限与车控 VHAL 探测
        sb.appendLine("[4. 车控权限与 VHAL 属性探测]")
        val permissions = listOf(
            "android.car.permission.CAR_POWERTRAIN",
            "android.car.permission.CAR_SPEED",
            "android.car.permission.CAR_INFO"
        )
        permissions.forEach { perm ->
            val granted = ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
            sb.appendLine("  - $perm : ${if (granted) "已授权" else "未授权"}")
        }
        sb.appendLine(
            "  - WRITE_SETTINGS (系统亮度) : ${if (BrightnessHelper.canWriteSystemSettings(context)) "已授权" else "未授权"}"
        )
        sb.appendLine("  - 当前系统亮度 : ${BrightnessHelper.getCurrentBrightness(context)} / 255")

        val controller = carController ?: CarVehicleController(context.applicationContext)
        val shouldReleaseTemp = carController == null
        val (probeSummary, probeItems) = try {
            controller.probeAllCarProperties()
        } finally {
            if (shouldReleaseTemp) {
                controller.release()
            }
        }
        sb.appendLine("CarService状态: ${controller.vehicleState.value.connectionStatus.label} (${controller.vehicleState.value.statusDetail})")
        sb.appendLine("VHAL枚举结果  : $probeSummary")
        probeItems.forEach { item ->
            val tag = if (item.isVendor) "VENDOR" else "STD"
            sb.appendLine(
                "  [$tag] ${item.hexId} ${item.name} | access=${item.access} | areas=${item.areaIds} | val=${item.sampleValue}"
            )
        }
        sb.appendLine()

        // 5. 原厂桌面与关键车载包名
        sb.appendLine("[5. 桌面候选与原厂车载相关包名]")
        val pm = context.packageManager
        val homeCandidates = pm.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
            PackageManager.MATCH_DEFAULT_ONLY
        ).orEmpty()
        sb.appendLine("HOME 候选 (${homeCandidates.size}):")
        homeCandidates.forEach { info ->
            sb.appendLine("  - ${info.activityInfo.packageName}/${info.activityInfo.name} (${info.loadLabel(pm)})")
        }

        val oemApps = runCatching {
            pm.getInstalledPackages(0)
                .map { it.packageName }
                .filter { pkg -> OEM_KEYWORDS.any { kw -> pkg.lowercase(Locale.US).contains(kw) } }
                .sorted()
        }.getOrDefault(emptyList())
        sb.appendLine("疑似车载/原厂包名 (${oemApps.size}):")
        oemApps.forEach { pkg ->
            sb.appendLine("  - $pkg")
        }

        val summary = "Android ${Build.VERSION.RELEASE} | ${displays.size} 屏 | " +
            "可用内存 ${mem.availMb}/${mem.totalMb}MB | $probeSummary"

        return DiagnosticsReport(
            generatedAt = now,
            fullText = sb.toString(),
            summaryLine = summary,
            memory = mem
        )
    }

    /**
     * 导出诊断报告到应用专属外部存储目录（无需外部存储权限，直接可通过 adb pull 或文件管理器获取）
     */
    fun exportReport(context: Context, reportText: String): Result<File> {
        return runCatching {
            val dir = context.getExternalFilesDir("diagnostics")
                ?: File(context.filesDir, "diagnostics")
            if (!dir.exists()) {
                dir.mkdirs()
            }
            val file = File(dir, "monza_probe_report.txt")
            file.writeText(reportText, Charsets.UTF_8)
            file
        }
    }

    @Suppress("DEPRECATION")
    private fun resolveDefaultHome(context: Context): String {
        return runCatching {
            val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolved = context.packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            val ai = resolved?.activityInfo ?: return "未指定"
            "${ai.packageName}/${ai.name}"
        }.getOrDefault("查询失败")
    }
}
