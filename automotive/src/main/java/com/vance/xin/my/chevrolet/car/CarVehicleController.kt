package com.vance.xin.my.chevrolet.car

import android.car.Car
import android.car.VehiclePropertyIds
import android.car.hardware.CarPropertyConfig
import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import com.vance.xin.my.chevrolet.utils.LogUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 面向 Android 10 AAOS (2024款雪佛兰科鲁泽 eemc21ap1_64_car) 的安全车控管理器
 *
 * 特性：
 * - 完整捕获非车机环境、CarService 返回 null、SecurityException 等异常，绝不因权限或硬件差异崩溃。
 * - 独立订阅 CURRENT_GEAR（挡位）与 PERF_VEHICLE_SPEED（车速），并精确记录每个属性的可用状态。
 * - 提供 [probeAllCarProperties] 全量枚举 VHAL（含厂商自定义 Vendor Property），供实机探测使用。
 */
class CarVehicleController(private val appContext: Context) {

    private var car: Car? = null
    private var carPropertyManager: CarPropertyManager? = null
    private var isCallbackRegistered = false
    private var isBroadcastRegistered = false
    private var gearBeforeReverse: GearPosition = GearPosition.PARK

    private val _vehicleState = MutableStateFlow(VehicleState())
    val vehicleState: StateFlow<VehicleState> = _vehicleState.asStateFlow()

    private val _gearShiftEvents = MutableSharedFlow<GearPosition>(extraBufferCapacity = 8)
    val gearShiftEvents: SharedFlow<GearPosition> = _gearShiftEvents.asSharedFlow()

    /**
     * 监听 2024 科鲁泽 JSBD 原厂倒车服务 (com.jsbd.rvcservice) 发出的开放系统广播：
     * Action = "vehicle.system.broadcast"
     * Extras: notification="backcar_view", status="valid"(挂入 R 挡) / "invalid"(退出 R 挡)
     */
    private val vehicleBroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != ACTION_MONZA_VEHICLE_BROADCAST) return
            val notification = intent.getStringExtra(EXTRA_NOTIFICATION)
            val status = intent.getStringExtra(EXTRA_STATUS)
            LogUtils.d(TAG, "vehicle.system.broadcast: notification=$notification, status=$status")
            if (notification == NOTIFICATION_BACKCAR_VIEW) {
                val now = System.currentTimeMillis()
                when (status) {
                    STATUS_VALID -> {
                        val current = _vehicleState.value.gear
                        if (current.isKnown && current != GearPosition.REVERSE) {
                            gearBeforeReverse = current
                        }
                        _vehicleState.update {
                            it.copy(
                                gear = GearPosition.REVERSE,
                                isDemoMode = false,
                                lastEventTimeMs = now
                            )
                        }
                        _gearShiftEvents.tryEmit(GearPosition.REVERSE)
                    }

                    STATUS_INVALID -> {
                        val speed = _vehicleState.value.speedKmh ?: 0f
                        val restored = if (speed > 1.5f) {
                            GearPosition.DRIVE
                        } else {
                            gearBeforeReverse.takeIf { it.isKnown && it != GearPosition.REVERSE }
                                ?: GearPosition.PARK
                        }
                        _vehicleState.update {
                            it.copy(
                                gear = restored,
                                isDemoMode = false,
                                lastEventTimeMs = now
                            )
                        }
                        _gearShiftEvents.tryEmit(restored)
                    }
                }
            }
        }
    }

    private val propertyCallback = object : CarPropertyManager.CarPropertyEventCallback {
        override fun onChangeEvent(value: CarPropertyValue<Any>) {
            val now = System.currentTimeMillis()
            when (value.propertyId) {
                VehiclePropertyIds.CURRENT_GEAR,
                VehiclePropertyIds.GEAR_SELECTION -> {
                    val raw = (value.value as? Number)?.toInt() ?: return
                    val gear = GearMapper.fromRaw(raw)
                    LogUtils.d(TAG, "Standard gear (${String.format("0x%08X", value.propertyId)}) changed: raw=$raw -> $gear")
                    _vehicleState.update {
                        it.copy(
                            gear = gear,
                            isDemoMode = false,
                            lastEventTimeMs = now
                        )
                    }
                    if (gear.isKnown) {
                        _gearShiftEvents.tryEmit(gear)
                    }
                }

                PROP_MONZA_MCU_RVC -> {
                    val bytes = value.value as? ByteArray ?: return
                    val inReverse = bytes.firstOrNull()?.toInt() == 1
                    val nextGear = if (inReverse) GearPosition.REVERSE else gearBeforeReverse
                    LogUtils.d(TAG, "Monza MCU RVC changed: inReverse=$inReverse")
                    _vehicleState.update {
                        it.copy(gear = nextGear, isDemoMode = false, lastEventTimeMs = now)
                    }
                    _gearShiftEvents.tryEmit(nextGear)
                }

                VehiclePropertyIds.PERF_VEHICLE_SPEED -> {
                    val mps = (value.value as? Number)?.toFloat() ?: return
                    val kmh = GearMapper.metersPerSecondToKmh(mps)
                    _vehicleState.update {
                        it.copy(
                            speedKmh = kmh,
                            isDemoMode = false,
                            lastEventTimeMs = now
                        )
                    }
                }
            }
        }

        override fun onErrorEvent(propId: Int, zone: Int) {
            LogUtils.w(TAG, "CarProperty error: propId=${String.format("0x%08X", propId)}, zone=$zone")
        }
    }

    fun connect() {
        registerMonzaBroadcastReceiver()
        if (car != null) return
        try {
            val createdCar = Car.createCar(appContext)
            if (createdCar == null) {
                _vehicleState.update {
                    it.copy(
                        connectionStatus = CarConnectionStatus.UNAVAILABLE,
                        statusDetail = "Car.createCar returned null (non-AAOS or CarService not ready)"
                    )
                }
                return
            }
            car = createdCar

            val manager = createdCar.getCarManager(Car.PROPERTY_SERVICE) as? CarPropertyManager
            if (manager == null) {
                _vehicleState.update {
                    it.copy(
                        connectionStatus = CarConnectionStatus.UNAVAILABLE,
                        statusDetail = "CarPropertyManager unavailable"
                    )
                }
                return
            }
            carPropertyManager = manager

            val subscribed = mutableListOf<String>()
            val notes = mutableListOf<String>()
            var hasPermissionDenied = false

            // 1. 订阅当前挡位与换挡杆位置
            subscribeProperty(
                manager = manager,
                propId = VehiclePropertyIds.CURRENT_GEAR,
                rate = CarPropertyManager.SENSOR_RATE_ONCHANGE,
                name = "CURRENT_GEAR",
                subscribed = subscribed,
                notes = notes,
                onPermissionDenied = { hasPermissionDenied = true }
            )
            subscribeProperty(
                manager = manager,
                propId = VehiclePropertyIds.GEAR_SELECTION,
                rate = CarPropertyManager.SENSOR_RATE_ONCHANGE,
                name = "GEAR_SELECTION",
                subscribed = subscribed,
                notes = notes,
                onPermissionDenied = { hasPermissionDenied = true }
            )

            // 2. 订阅车速
            subscribeProperty(
                manager = manager,
                propId = VehiclePropertyIds.PERF_VEHICLE_SPEED,
                rate = CarPropertyManager.SENSOR_RATE_UI,
                name = "PERF_VEHICLE_SPEED",
                subscribed = subscribed,
                notes = notes,
                onPermissionDenied = { hasPermissionDenied = true }
            )

            // 3. 尝试订阅 2024 科鲁泽 Vendor RVC（仅在具备 CAR_VENDOR_EXTENSION 时生效，无权限自动安全跳过）
            runCatching {
                if (manager.registerCallback(propertyCallback, PROP_MONZA_MCU_RVC, CarPropertyManager.SENSOR_RATE_ONCHANGE)) {
                    subscribed.add("ID_MCU_VEHICLE_RVC")
                }
            }

            isCallbackRegistered = subscribed.isNotEmpty()

            // 检测当前车机标准 VHAL 是否为 AOSP 默认模拟桩（INFO_MAKE == "Toy Vehicle"）
            val vehicleMake = runCatching {
                manager.getProperty<String>(VehiclePropertyIds.INFO_MAKE, 0)?.value
            }.getOrNull().orEmpty()
            val isMockVhal = vehicleMake.equals("Toy Vehicle", ignoreCase = true)

            // 尝试读取初始挡位与车速
            val initialGear = readInitialGear(manager)
            val initialSpeed = readInitialSpeed(manager)

            val status = when {
                subscribed.isNotEmpty() -> CarConnectionStatus.CONNECTED
                hasPermissionDenied -> CarConnectionStatus.PERMISSION_DENIED
                else -> CarConnectionStatus.UNAVAILABLE
            }
            val detail = when {
                isMockVhal -> "Standard VHAL is AOSP mock (INFO_MAKE=Toy Vehicle); listening to RVC broadcast"
                subscribed.isNotEmpty() -> "Subscribed: ${subscribed.joinToString(", ")}" +
                    if (notes.isNotEmpty()) " | ${notes.joinToString("; ")}" else ""
                notes.isNotEmpty() -> notes.joinToString("; ")
                else -> "CarService connected, no standard properties registered"
            }

            _vehicleState.update {
                it.copy(
                    connectionStatus = status,
                    statusDetail = detail,
                    gear = initialGear ?: it.gear,
                    speedKmh = initialSpeed ?: it.speedKmh,
                    subscribedProperties = subscribed,
                    isMockVhal = isMockVhal,
                    lastEventTimeMs = System.currentTimeMillis()
                )
            }
        } catch (se: SecurityException) {
            LogUtils.w(TAG, "CarService SecurityException: ${se.message}")
            _vehicleState.update {
                it.copy(
                    connectionStatus = CarConnectionStatus.PERMISSION_DENIED,
                    statusDetail = "Permission denied: ${se.message ?: "SecurityException"}"
                )
            }
        } catch (t: Throwable) {
            LogUtils.w(TAG, "CarService unavailable: ${t.javaClass.simpleName}: ${t.message}")
            _vehicleState.update {
                it.copy(
                    connectionStatus = CarConnectionStatus.ERROR,
                    statusDetail = "${t.javaClass.simpleName}: ${t.message ?: "CarService connection failed"}"
                )
            }
        }
    }

    private fun subscribeProperty(
        manager: CarPropertyManager,
        propId: Int,
        rate: Float,
        name: String,
        subscribed: MutableList<String>,
        notes: MutableList<String>,
        onPermissionDenied: () -> Unit
    ) {
        try {
            val ok = manager.registerCallback(propertyCallback, propId, rate)
            if (ok) {
                subscribed.add(name)
            } else {
                notes.add("$name registerCallback=false")
            }
        } catch (se: SecurityException) {
            onPermissionDenied()
            notes.add("$name SecurityException")
        } catch (e: Exception) {
            notes.add("$name ${e.javaClass.simpleName}")
        }
    }

    private fun readInitialGear(manager: CarPropertyManager): GearPosition? {
        return runCatching {
            val raw = manager.getIntProperty(VehiclePropertyIds.CURRENT_GEAR, 0)
            GearMapper.fromRaw(raw)
        }.getOrNull()
    }

    private fun readInitialSpeed(manager: CarPropertyManager): Float? {
        return runCatching {
            val mps = manager.getFloatProperty(VehiclePropertyIds.PERF_VEHICLE_SPEED, 0)
            GearMapper.metersPerSecondToKmh(mps)
        }.getOrNull()
    }

    /**
     * 演示/调试用：模拟换挡与车速变化，方便未上车时验证 HUD 视觉与交互
     */
    fun simulateGearShift(gear: GearPosition, speedKmh: Float? = null) {
        _vehicleState.update {
            it.copy(
                gear = gear,
                speedKmh = speedKmh ?: when (gear) {
                    GearPosition.PARK, GearPosition.NEUTRAL -> 0f
                    GearPosition.REVERSE -> 6.5f
                    GearPosition.DRIVE -> 42.0f
                    else -> it.speedKmh ?: 0f
                },
                isDemoMode = true,
                lastEventTimeMs = System.currentTimeMillis()
            )
        }
        _gearShiftEvents.tryEmit(gear)
    }

    /**
     * 实机探测：列出 CarPropertyManager 暴露的全部 VHAL 属性（标准属性 + 厂家自定义 Vendor 属性）
     */
    fun probeAllCarProperties(): Pair<String, List<CarPropertyProbeItem>> {
        val manager = carPropertyManager
        if (manager == null) {
            // 如果尚未连接则尝试一次按需连接
            connect()
        }
        val activeManager = carPropertyManager
            ?: return Pair(
                "CarPropertyManager 不可用 (${_vehicleState.value.statusDetail})",
                emptyList()
            )

        return try {
            val configs = activeManager.propertyList.orEmpty()
            val items = configs.map { config ->
                val propId = config.propertyId
                val isVendor = (propId and VENDOR_GROUP_MASK) == VENDOR_GROUP_VALUE
                val name = runCatching { VehiclePropertyIds.toString(propId) }
                    .getOrElse { if (isVendor) "VENDOR_PROP" else "UNKNOWN_PROP" }
                val accessStr = when (config.access) {
                    CarPropertyConfig.VEHICLE_PROPERTY_ACCESS_READ -> "R"
                    CarPropertyConfig.VEHICLE_PROPERTY_ACCESS_WRITE -> "W"
                    CarPropertyConfig.VEHICLE_PROPERTY_ACCESS_READ_WRITE -> "RW"
                    else -> "NONE"
                }
                val areas = config.areaIds?.toList().orEmpty()
                val sampleValue = if (
                    config.access == CarPropertyConfig.VEHICLE_PROPERTY_ACCESS_READ ||
                    config.access == CarPropertyConfig.VEHICLE_PROPERTY_ACCESS_READ_WRITE
                ) {
                    val areaId = areas.firstOrNull() ?: 0
                    try {
                        val propVal = activeManager.getProperty<Any>(propId, areaId)
                        propVal?.value?.toString() ?: "null"
                    } catch (_: SecurityException) {
                        "<DENIED>"
                    } catch (e: Exception) {
                        "<${e.javaClass.simpleName}>"
                    }
                } else {
                    "<WRITE_ONLY>"
                }

                CarPropertyProbeItem(
                    propertyId = propId,
                    name = name,
                    isVendor = isVendor,
                    access = accessStr,
                    areaType = config.areaType,
                    areaIds = areas,
                    sampleValue = sampleValue
                )
            }.sortedWith(compareBy<CarPropertyProbeItem> { it.isVendor }.thenBy { it.propertyId })

            Pair("共发现 ${items.size} 项 VHAL 属性（其中 Vendor 属性 ${items.count { it.isVendor }} 项）", items)
        } catch (se: SecurityException) {
            Pair("枚举 propertyList 权限不足: ${se.message}", emptyList())
        } catch (t: Throwable) {
            Pair("枚举 propertyList 异常: ${t.javaClass.simpleName}: ${t.message}", emptyList())
        }
    }

    private fun registerMonzaBroadcastReceiver() {
        if (isBroadcastRegistered) return
        runCatching {
            appContext.registerReceiver(
                vehicleBroadcastReceiver,
                IntentFilter(ACTION_MONZA_VEHICLE_BROADCAST)
            )
            isBroadcastRegistered = true
        }.onFailure { err ->
            LogUtils.w(TAG, "Failed to register vehicle.system.broadcast receiver: ${err.message}")
        }
    }

    fun release() {
        if (isBroadcastRegistered) {
            runCatching { appContext.unregisterReceiver(vehicleBroadcastReceiver) }
            isBroadcastRegistered = false
        }
        runCatching {
            if (isCallbackRegistered) {
                carPropertyManager?.unregisterCallback(propertyCallback)
                isCallbackRegistered = false
            }
        }
        runCatching {
            car?.disconnect()
        }
        carPropertyManager = null
        car = null
    }

    companion object {
        private const val TAG = "CarVehicleController"
        private const val VENDOR_GROUP_MASK = 0xF0000000.toInt()
        private const val VENDOR_GROUP_VALUE = 0x20000000
        private const val PROP_MONZA_MCU_RVC = 0x2870002B
        private const val ACTION_MONZA_VEHICLE_BROADCAST = "vehicle.system.broadcast"
        private const val EXTRA_NOTIFICATION = "notification"
        private const val EXTRA_STATUS = "status"
        private const val NOTIFICATION_BACKCAR_VIEW = "backcar_view"
        private const val STATUS_VALID = "valid"
        private const val STATUS_INVALID = "invalid"
    }
}
