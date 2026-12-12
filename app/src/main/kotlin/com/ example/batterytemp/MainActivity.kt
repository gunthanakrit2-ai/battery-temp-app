package com.example.batterytemp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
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
                    tvTemp.text = String.format("%.1f °C", tempCelsius)
                } else {
                    tvTemp.text = "ไม่พบเซ็นเซอร์"
                }

                if (level >= 0 && scale > 0) {
                    val percent = (level * 100) / scale
                    tvLevel.text = "แบตเตอรี่: $percent%"
                }

                val statusText = when (status) {
                    BatteryManager.BATTERY_STATUS_CHARGING -> "กำลังชาร์จไฟ"
                    BatteryManager.BATTERY_STATUS_FULL -> "แบตเตอรี่เต็มแล้ว"
                    BatteryManager.BATTERY_STATUS_DISCHARGING -> "กำลังใช้งานแบตเตอรี่"
                    BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "ไม่ได้ชาร์จไฟ"
                    else -> "ไม่ทราบสถานะ"
                }
                tvStatus.text = "สถานะ: $statusText"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvTemp = findViewById(R.id.tvTemp)
        tvLevel = findViewById(R.id.tvLevel)
        tvStatus = findViewById(R.id.tvStatus)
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
