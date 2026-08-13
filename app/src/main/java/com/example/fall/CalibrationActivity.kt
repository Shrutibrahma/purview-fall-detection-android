package com.example.fall

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class CalibrationActivity : AppCompatActivity() {
    private lateinit var sensorManager: SensorManager
    private lateinit var accelerometer: Sensor
    private lateinit var gyroscope: Sensor
    private lateinit var magnetometer: Sensor

    private val accelerometerData = mutableListOf<FloatArray>()
    private val gyroscopeData = mutableListOf<FloatArray>()
    private val magnetometerData = mutableListOf<FloatArray>()

    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calibration)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            ?: throw RuntimeException("Accelerometer not supported")
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
            ?: throw RuntimeException("Gyroscope not supported")
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
            ?: throw RuntimeException("Magnetometer not supported")

        sensorManager.registerListener(
            accelerometerListener,
            accelerometer,
            SensorManager.SENSOR_DELAY_NORMAL
        )
        sensorManager.registerListener(
            gyroscopeListener,
            gyroscope,
            SensorManager.SENSOR_DELAY_NORMAL
        )
        sensorManager.registerListener(
            magnetometerListener,
            magnetometer,
            SensorManager.SENSOR_DELAY_NORMAL
        )

        findViewById<TextView>(R.id.start_calibration_button).setOnClickListener {
            startCalibration()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(accelerometerListener)
        sensorManager.unregisterListener(gyroscopeListener)
        sensorManager.unregisterListener(magnetometerListener)
    }

    private val accelerometerListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            accelerometerData.add(event.values)
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    private val gyroscopeListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            gyroscopeData.add(event.values)
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    private val magnetometerListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            magnetometerData.add(event.values)
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    private fun startCalibration() {
        accelerometerData.clear()
        gyroscopeData.clear()
        magnetometerData.clear()

        findViewById<TextView>(R.id.start_calibration_button).isEnabled = false
        findViewById<TextView>(R.id.calibration_instructions).text =
            "Perform movements for 10 seconds..."

        handler.postDelayed({
            analyzeData()
        }, 10000)
    }

    private fun analyzeData() {
        // Analyze the collected data to determine optimal thresholds
        // You can use statistical methods, machine learning, or other techniques to find the best thresholds

        // For example, you can calculate the mean and standard deviation of the sensor data and use them as thresholds

        // Save the calculated thresholds to SharedPreferences or another storage method

        findViewById<TextView>(R.id.calibration_instructions).text = "Calibration complete!"
        findViewById<TextView>(R.id.start_calibration_button).isEnabled = true
    }
}
