package com.example.fall

object FallDetection {

    // Threshold constants for fall detection
    const val FALL_ACCELERATION_THRESHOLD = 9.8
    const val FALL_ANGULAR_VELOCITY_THRESHOLD = 2.0
    const val FALL_ORIENTATION_CHANGE_THRESHOLD = 20.0

    fun detectFall(
        accelerometerData: FloatArray,
        angularVelocity: Double,
        orientationChange: Double
    ): Boolean {
        val accelerationMagnitude = SensorHelper.calculateAccelerationMagnitude(accelerometerData)
        return accelerationMagnitude > FALL_ACCELERATION_THRESHOLD &&
                angularVelocity > FALL_ANGULAR_VELOCITY_THRESHOLD &&
                orientationChange > FALL_ORIENTATION_CHANGE_THRESHOLD
    }
}
