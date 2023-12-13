package com.vance.xin.my.chevrolet.ui

import android.car.Car
import android.car.VehiclePropertyIds
import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.drake.brv.BindingAdapter
import com.drake.brv.utils.bindingAdapter
import com.drake.brv.utils.grid
import com.drake.brv.utils.setDifferModels
import com.drake.brv.utils.setup
import com.vance.xin.my.chevrolet.R
import com.vance.xin.my.chevrolet.databinding.ItemAppBinding
import com.vance.xin.my.chevrolet.entity.AppInfoEntity
import com.vance.xin.my.chevrolet.ext.gone
import com.vance.xin.my.chevrolet.ext.onThrottledClick
import com.vance.xin.my.chevrolet.ext.visible
import com.vance.xin.my.chevrolet.utils.LogUtils
import com.vance.xin.my.chevrolet.vm.AppListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * A simple activity that demonstrates connecting to car API and processing car property change
 * events.
 *
 * <p>Please see https://developer.android.com/reference/android/car/packages for API documentation.
 */
class MainActivity : AppCompatActivity() {
    companion object {
        private const val TAG = "MainActivity"

        private const val GEAR_UNKNOWN = "GEAR_UNKNOWN"

        // Values are taken from android.car.hardware.CarSensorEvent class.
        private val VEHICLE_GEARS = mapOf(
            0x0000 to GEAR_UNKNOWN,
            0x0001 to "GEAR_NEUTRAL",
            0x0002 to "GEAR_REVERSE",
            0x0004 to "GEAR_PARK",
            0x0008 to "GEAR_DRIVE"
        )
    }

    private val viewModel by viewModels<AppListViewModel>()

    private lateinit var currentGearTextView: TextView
    private lateinit var recyclerView: RecyclerView

    /** Car API. */
    private lateinit var car: Car

    /**
     * An API to read VHAL (vehicle hardware access layer) properties. List of vehicle properties
     * can be found in {@link VehiclePropertyIds}.
     *
     * <p>https://developer.android.com/reference/android/car/hardware/property/CarPropertyManager
     */
    private lateinit var carPropertyManager: CarPropertyManager

    private var carPropertyListener = object : CarPropertyManager.CarPropertyEventCallback {
        override fun onChangeEvent(value: CarPropertyValue<Any>) {
            Log.d(TAG, "Received on changed car property event")
            // value.value type changes depending on the vehicle property.
            val gear = VEHICLE_GEARS.getOrDefault(value.value as Int, GEAR_UNKNOWN)
            showGear(gear)
        }

        override fun onErrorEvent(propId: Int, zone: Int) {
            Log.w(TAG, "Received error car property event, propId=$propId")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        currentGearTextView = findViewById(R.id.currentGearTextView)
        recyclerView = findViewById(R.id.recyclerView)
        initView()
        initObserver()

        // createCar() returns a "Car" object to access car service APIs. It can return null if
        // car service is not yet ready but that is not a common case and can happen on rare cases
        // (for example car service crashes) so the receiver should be ready for a null car object.
        //
        // Other variants of this API allows more control over car service functionality (such as
        // handling car service crashes graciously). Please see the SDK documentation for this.
        car = Car.createCar(this)

        carPropertyManager = car.getCarManager(Car.PROPERTY_SERVICE) as CarPropertyManager

        // Subscribes to the gear change events.
        carPropertyManager.registerCallback(
            carPropertyListener,
            VehiclePropertyIds.CURRENT_GEAR,
            CarPropertyManager.SENSOR_RATE_ONCHANGE
        )

        viewModel.getLocalAppList()
    }

    private fun initView() {
        recyclerView.grid(6).setup {
            addType<AppInfoEntity>(R.layout.item_app)
            addType<String>(R.layout.item_app)
            onBind {
                val binding = getBindingOrNull<ItemAppBinding>()
                binding?.let {
                    onBindAppList(it)
                }
            }
        }
    }

    private fun BindingAdapter.BindingViewHolder.onBindAppList(binding: ItemAppBinding) {
        val model = getModel<AppInfoEntity>()
        binding.tvName.text = model.name
        binding.ivIcon.setImageDrawable(model.icon)
        binding.root.onThrottledClick {
            runCatching {
                val intent = Intent()
                intent.component = ComponentName(model.packageName, model.activityName)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
            }.onFailure {
            }
        }
    }

    private fun initObserver() {
        lifecycleScope.launch {
            viewModel.appInfoFlow
                .collect { list ->
                    LogUtils.e(TAG, "appInfoFlow collectLatest ${list.size} ")
                    recyclerView.bindingAdapter.models = list
                }
        }
    }

    private fun showGear(gear: String) {
        currentGearTextView.visible()
        currentGearTextView.text = gear
        lifecycleScope.launch(Dispatchers.IO) {
            delay(1200)
            lifecycleScope.launch(Dispatchers.Main) {
                currentGearTextView.gone()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        car.disconnect()
    }
}
