package com.example.fall

import kotlin.math.pow
import kotlin.math.sqrt
object SensorHelper {

    fun calculateAccelerationMagnitude(data: FloatArray): Double {
        val x = data[0].toDouble() // Convert to Double
        val y = data[1].toDouble() // Convert to Double
        val z = data[2].toDouble() // Convert to Double
        return sqrt(x.pow(2) + y.pow(2) + z.pow(2))
    }

    fun calculateAngularVelocity(data: FloatArray): Double {
        val x = data[0].toDouble() // Convert to Double
        val y = data[1].toDouble() // Convert to Double
        val z = data[2].toDouble() // Convert to Double
        return sqrt(x.pow(2) + y.pow(2) + z.pow(2))
    }

    fun calculateOrientationChange(data: FloatArray): Double {
        val x = data[0].toDouble() // Convert to Double
        val y = data[1].toDouble() // Convert to Double
        val z = data[2].toDouble() // Convert to Double
        return sqrt(x.pow(2) + y.pow(2) + z.pow(2))
    }
}
