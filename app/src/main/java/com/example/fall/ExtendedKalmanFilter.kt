package com.example.fall

class ExtendedKalmanFilter(
    initialState: FloatArray,
    initialCovariance: FloatArray,
    processNoiseCovariance: FloatArray,
    measurementNoiseCovariance: FloatArray
) {
    private val state: FloatArray
    private var covariance: FloatArray
    private val processNoiseCovariance: FloatArray
    private val measurementNoiseCovariance: FloatArray
    private val I = floatArrayOf(1f, 0f, 0f, 1f)

    init {
        this.state = initialState
        this.covariance = initialCovariance
        this.processNoiseCovariance = processNoiseCovariance
        this.measurementNoiseCovariance = measurementNoiseCovariance
    }

    fun predict(dt: Float, angularVelocity: FloatArray) {
        // State transition function
        val F = floatArrayOf(
            1f, dt,
            0f, 1f
        )

        // Process noise covariance
        val Q = floatArrayOf(
            dt * dt * dt * dt / 4f, dt * dt * dt / 2f,
            dt * dt * dt / 2f, dt * dt
        )
        for (i in 0 until 2) {
            for (j in 0 until 2) {
                Q[i + j * 2] *= processNoiseCovariance[i + j * 2]
            }
        }

        // Update state and covariance
        state[0] += state[1] * dt
        state[1] += angularVelocity[0] * dt
        covariance = matrixAdd(matrixMultiply(F, matrixMultiply(covariance, F.transpose)), Q)
    }

    fun update(measurement: FloatArray): Pair<FloatArray, FloatArray> {
        // Measurement function
        val H = floatArrayOf(
            1f, 0f,
            0f, 0f
        )

        // Measurement noise covariance
        val R = floatArrayOf(
            0f, 0f,
            0f, measurementNoiseCovariance[1]
        )

        // Calculate Kalman gain
        val K = matrixMultiply(covariance, matrixMultiply(H.transpose, matrixInverse(matrixAdd(matrixMultiply(H, matrixMultiply(covariance, H.transpose)), R))))

        // Calculate residual (measurement prediction error)
        val y = matrixSubtract(measurement, matrixMultiply(H, state))

        // Update state and covariance using the Kalman gain
        val stateUpdate = matrixAdd(state, matrixMultiply(K, y))
        val covarianceUpdate = matrixMultiply(matrixSubtract(I, matrixMultiply(K, H)), covariance)

        // Return updated state and covariance
        return Pair(stateUpdate, covarianceUpdate)
    }



    fun getState(): FloatArray {
        return state
    }

    private fun matrixAdd(a: FloatArray, b: FloatArray): FloatArray {
        val result = FloatArray(4)
        for (i in 0 until 4) {
            result[i] = a[i] + b[i]
        }
        return result
    }

    private fun matrixSubtract(a: FloatArray, b: FloatArray): FloatArray {
        val result = FloatArray(2)
        for (i in 0 until 2) {
            result[i] = a[i] - b[i]
        }
        return result
    }

    private fun matrixMultiply(a: FloatArray, b: FloatArray): FloatArray {
        val result = FloatArray(4)
        for (i in 0 until 2) {
            for (j in 0 until 2) {
                result[i + j * 2] = a[i] * b[i + j * 2] + a[i + 2] * b[i + 1 + j * 2]
            }
        }
        return result
    }

    private fun matrixInverse(a: FloatArray): FloatArray {
        val det = a[0] * a[3] - a[1] * a[2]
        return floatArrayOf(
            a[3] / det, -a[1] / det,
            -a[2] / det, a[0] / det
        )
    }

    private val FloatArray.transpose: FloatArray
        get() {
            return floatArrayOf(
                this[0], this[2],
                this[1], this[3]
            )
        }
}
