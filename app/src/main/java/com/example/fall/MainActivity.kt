package com.example.fall

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.RelativeLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.fall.databinding.ActivityMainBinding
import kotlin.math.pow
import kotlin.math.sqrt

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var binding: ActivityMainBinding

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var gyroscope: Sensor? = null
    private var magnetometer: Sensor? = null

    // Threshold constants for fall detection
    private val FALL_ACCELERATION_THRESHOLD = 15
    private val FALL_ANGULAR_VELOCITY_THRESHOLD = 4.0
    private val FALL_ORIENTATION_CHANGE_THRESHOLD = 30.0

    // Variables to store previous values
    private var previousAcceleration = FloatArray(3)
    private var previousAngularVelocity = 0.0
    private var previousOrientationChange = 0.0

    private val CALL_PERMISSION_REQUEST_CODE = 1
    private val EMERGENCY_CONTACTS = arrayOf("8919568249", "9392108880")
    private var currentContactIndex = 0
    private lateinit var handler: Handler
    private lateinit var runnable: Runnable

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize the handler
        handler = Handler(Looper.getMainLooper())

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        // Register sensor listeners
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL)
        sensorManager.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_NORMAL)
        sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_NORMAL)

        binding.configButton.setOnClickListener {
            showLoginDialog()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Unregister sensor listeners to prevent memory leaks
        sensorManager.unregisterListener(this)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Handle accuracy changes if needed
    }

    override fun onSensorChanged(event: SensorEvent) {
        try {
            when (event.sensor.type) {
                Sensor.TYPE_ACCELEROMETER -> {
                    val accelerometerData = event.values
                    previousAcceleration = accelerometerData
                }
                Sensor.TYPE_GYROSCOPE -> {
                    val gyroscopeData = event.values
                    val angularVelocity = calculateAngularVelocity(gyroscopeData)
                    previousAngularVelocity = angularVelocity
                    detectFall(previousAcceleration, angularVelocity, previousOrientationChange)
                }
                Sensor.TYPE_MAGNETIC_FIELD -> {
                    val magnetometerData = event.values

                    val orientationChange = calculateOrientationChange(magnetometerData)

                    previousOrientationChange = orientationChange
                    detectFall(previousAcceleration, previousAngularVelocity, orientationChange)
                }
            }
        } catch (e: Exception) {
            Log.e("SensorError", "Error processing sensor data: ${e.message}")
        }
    }



    private fun showLoginDialog() {
        // Inflate the login layout
        val inflater = LayoutInflater.from(this)
        val loginView = inflater.inflate(R.layout.activity_login_details, null)

        // Create the AlertDialog
        val dialogBuilder = AlertDialog.Builder(this)
            .setView(loginView)
            .setTitle("Login") // Set your desired title here

        // Add any additional configurations to the dialog if needed

        // Create and show the dialog
        val dialog = dialogBuilder.create()
        dialog.show()

        // Optionally, you can set listeners or perform actions on the loginView elements
        val saveButton = loginView.findViewById<Button>(R.id.save_button)
        saveButton.setOnClickListener {
            // Perform actions when the save button in the login dialog is clicked
            // For example, you can save the user's input or validate the data
            // Then dismiss the dialog
            dialog.dismiss()
        }
    }

    private fun updateFallStatusUI(fallDetected: Boolean) {
        val status = if (fallDetected) "Fall Detected" else "No Fall Detected"
        binding.fallDetectTextView.text = status
    }

    // Sensor data processing functions
    private fun calculateAccelerationMagnitude(data: FloatArray): Double {
        val x = data[0].toDouble() // Convert to Double
        val y = data[1].toDouble() // Convert to Double
        val z = data[2].toDouble() // Convert to Double
        return sqrt(x.pow(2) + y.pow(2) + z.pow(2))
    }

    private fun calculateAngularVelocity(data: FloatArray): Double {
        val x = data[0].toDouble() // Convert to Double
        val y = data[1].toDouble() // Convert to Double
        val z = data[2].toDouble() // Convert to Double
        return sqrt(x.pow(2) + y.pow(2) + z.pow(2))
    }

    private fun calculateOrientationChange(data: FloatArray): Double {
        val x = data[0].toDouble() // Convert to Double
        val y = data[1].toDouble() // Convert to Double
        val z = data[2].toDouble() // Convert to Double
        return sqrt(x.pow(2) + y.pow(2) + z.pow(2))
    }

    // Fall detection function
    private fun detectFall(
        accelerometerData: FloatArray,
        angularVelocity: Double,
        orientationChange: Double
    ) {
        val accelerationMagnitude = calculateAccelerationMagnitude(accelerometerData)
        val fallDetected = accelerationMagnitude > FALL_ACCELERATION_THRESHOLD &&
                angularVelocity > FALL_ANGULAR_VELOCITY_THRESHOLD &&
                orientationChange > FALL_ORIENTATION_CHANGE_THRESHOLD

        // Update UI with fall detection status
        updateFallStatusUI(fallDetected)

        // If fall is detected, initiate emergency call
        if (fallDetected) {
            initiateEmergencyCall()
        }
    }

    // Emergency call function
    private fun initiateEmergencyCall() {
        // Check if permission to make phone calls is granted
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CALL_PHONE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Request permission to make phone calls
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CALL_PHONE),
                CALL_PERMISSION_REQUEST_CODE
            )
        } else {
            // Permission is already granted, show confirmation dialog and beep
            showConfirmationDialog()
        }
    }

    private fun showConfirmationDialog() {
        val dialog = AlertDialog.Builder(this)
            .setTitle("Emergency Call")
            .setMessage("Are you okay? The app will call emergency contacts in 10 seconds if no response.")
            .setPositiveButton("I am fine") { _, _ ->
                handler.removeCallbacks(runnable) // Cancel the call if user is fine
            }
            .setCancelable(false)
            .create()

        dialog.show()

        // Start beeping and the 10-second timer
        runnable = Runnable {
            dialog.dismiss()
            makeEmergencyCalls()
        }

        handler.postDelayed(runnable, 10000) // 10-second delay
        startBeeping()
    }

    private fun startBeeping() {
        val toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 100)
        toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 10000)
    }

    private fun makeEmergencyCalls() {
        if (currentContactIndex < EMERGENCY_CONTACTS.size) {
            val emergencyNumber = EMERGENCY_CONTACTS[currentContactIndex]
            val callIntent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$emergencyNumber"))

            // Check again if permission is granted before making the call
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.CALL_PHONE
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                startActivity(callIntent)
                currentContactIndex++

                // Make the next call after a short delay
                handler.postDelayed({
                    makeEmergencyCalls()
                }, 5000) // Delay between calls
            } else {
                // If permission was somehow removed, request it again
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.CALL_PHONE),
                    CALL_PERMISSION_REQUEST_CODE
                )
            }
        } else {
            // Reset the index after all calls are made
            currentContactIndex = 0
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CALL_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, initiate the emergency call
                showConfirmationDialog()
            } else {
                // Permission denied, inform the user
                Toast.makeText(this, "Permission denied to make phone calls", Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        private const val CALL_PERMISSION_REQUEST_CODE = 101
    }
}