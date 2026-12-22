package com.vance.xin.my.chevrolet.car

import kotlin.math.abs
import kotlin.math.roundToInt

enum class CarConnectionStatus(val label: String) {
    CONNECTING("连接车控中"),
    CONNECTED("车控已连接"),
    UNAVAILABLE("未检测到车控服务"),
    PERMISSION_DENIED("缺少车控权限"),
    ERROR("车控连接异常")
}

/**
 * 标准 AOSP android.car.VehicleGear 位掩码映射
 */
enum class GearPosition(
    val shortLabel: String,
    val chineseLabel: String,
    val rawCode: Int
) {
    UNKNOWN("--", "未知挡位", 0x0000),
    NEUTRAL("N", "空挡", 0x0001),
    REVERSE("R", "倒车挡", 0x0002),
    PARK("P", "驻车挡", 0x0004),
    DRIVE("D", "前进挡", 0x0008),
    FIRST("1", "1 挡", 0x0010),
    SECOND("2", "2 挡", 0x0020),
    THIRD("3", "3 挡", 0x0040),
    FOURTH("4", "4 挡", 0x0080),
    FIFTH("5", "5 挡", 0x0100),
    SIXTH("6", "6 挡", 0x0200),
    SEVENTH("7", "7 挡", 0x0400),
    EIGHTH("8", "8 挡", 0x0800),
    NINTH("9", "9 挡", 0x1000);

    val isKnown: Boolean
        get() = this != UNKNOWN
}

object GearMapper {

    private val codeMap: Map<Int, GearPosition> = GearPosition.values().associateBy { it.rawCode }

    fun fromRaw(rawCode: Int): GearPosition {
        return codeMap[rawCode] ?: GearPosition.UNKNOWN
    }

    /**
     * VHAL PERF_VEHICLE_SPEED 单位为 m/s（倒车时部分车型返回负值），统一换算为非负 km/h。
     */
    fun metersPerSecondToKmh(mps: Float): Float {
        if (mps.isNaN() || mps.isInfinite()) return 0f
        val kmh = abs(mps) * 3.6f
        return (kmh * 10f).roundToInt() / 10f
    }
}

data class VehicleState(
    val connectionStatus: CarConnectionStatus = CarConnectionStatus.CONNECTING,
    val statusDetail: String = "正在初始化 CarService",
    val gear: GearPosition = GearPosition.UNKNOWN,
    val speedKmh: Float? = null,
    val subscribedProperties: List<String> = emptyList(),
    val isDemoMode: Boolean = false,
    val isMockVhal: Boolean = false,
    val lastEventTimeMs: Long = 0L
)

data class CarPropertyProbeItem(
    val propertyId: Int,
    val name: String,
    val isVendor: Boolean,
    val access: String,
    val areaType: Int,
    val areaIds: List<Int>,
    val sampleValue: String
) {
    val hexId: String
        get() = String.format("0x%08X", propertyId)
}
