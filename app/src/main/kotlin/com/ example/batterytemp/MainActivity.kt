package com.example.batterytemp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.BatteryManager
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var tvTemp: TextView
    private lateinit var tvLevel: TextView
    private lateinit var tvStatus: TextView

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_BATTERY_CHANGED) {
                val rawTemp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1)
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)

                if (rawTemp >= 0) {
                    val tempCelsius = rawTemp / 10.0f
                    tvTemp.text = String.format("%.1f C", tempCelsius)
                    tvTemp.setTextColor(
                        if (tempCelsius >= 40.0f) Color.RED else Color.BLACK
                    )
                } else {
                    tvTemp.text = "No Sensor"
                }

                if (level >= 0 && scale > 0) {
                    val percent = (level * 100) / scale
                    tvLevel.text = "Battery: $percent%"
                }

                val statusText = when (status) {
                    BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
                    BatteryManager.BATTERY_STATUS_FULL -> "Full"
                    BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
                    BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not charging"
                    else -> "Unknown"
                }
                tvStatus.text = "Status: $statusText"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(64, 64, 64, 64)
        }

        val titleView = TextView(this).apply {
            text = "Battery Temperature"
            textSize = 20f
            setTextColor(Color.DKGRAY)
        }

        tvTemp = TextView(this).apply {
            text = "--.- C"
            textSize = 56f
            setTextColor(Color.BLACK)
            setPadding(0, 32, 0, 32)
        }

        tvLevel = TextView(this).apply {
            text = "Battery: --%"
            textSize = 20f
            setTextColor(Color.BLACK)
        }

        tvStatus = TextView(this).apply {
            text = "Status: Checking..."
            textSize = 18f
            setTextColor(Color.DKGRAY)
            setPadding(0, 16, 0, 0)
        }

        root.addView(titleView)
        root.addView(tvTemp)
        root.addView(tvLevel)
        root.addView(tvStatus)

        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(batteryReceiver)
    }
}
