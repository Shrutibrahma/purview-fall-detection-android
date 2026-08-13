package com.example.fall

import android.widget.TextView

object UIHelper {

    fun updateAccelerometerUI(x: Float, y: Float, z: Float, textView: TextView) {
        textView.text = "Accelerometer: X: $x, Y: $y, Z: $z"
    }

    fun updateGyroscopeUI(x: Float, y: Float, z: Float, textView: TextView) {
        textView.text = "Gyroscope: X: $x, Y: $y, Z: $z"
    }

    fun updateMagnetometerUI(x: Float, y: Float, z: Float, textView: TextView) {
        textView.text = "Magnetometer: X: $x, Y: $y, Z: $z"
    }

    fun updateAccelerationMagnitudeUI(magnitude: Double, textView: TextView) {
        textView.text = "Acceleration Magnitude: $magnitude"
    }

    fun updateAngularVelocityUI(velocity: Double, textView: TextView) {
        textView.text = "Angular Velocity: $velocity"
    }

    fun updateOrientationChangeUI(change: Double, textView: TextView) {
        textView.text = "Orientation Change: $change"
    }

    fun updateFallStatusUI(fallDetected: Boolean, textView: TextView) {
        val status = if (fallDetected) "Fall Detected" else "No Fall Detected"
        textView.text = status
    }
}
