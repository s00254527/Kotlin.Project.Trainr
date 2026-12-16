package com.example.kotlinproject.sensors

import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * Counts reps from accelerometer data.
 * Uses the phone's tilt angle: 0° = lying flat, 90° = upright.
 * One rep = tilt rises above [upAngle], then falls back below [downAngle].
 */
class RepCounter(
    var upAngle: Float = 60f,
    var downAngle: Float = 30f,
    private val minRepGapMs: Long = 500     // ignore bounces faster than this
) {
    private var smoothed = 0f
    private var isUp = false
    private var lastRepTime = 0L

    var currentAngle = 0f
        private set

    /** Feed one accelerometer reading. Returns true if a rep was just completed. */
    fun onSample(x: Float, y: Float, z: Float, timeMs: Long): Boolean {
        val angle = Math.toDegrees(atan2(y.toDouble(), z.toDouble())).toFloat()
        smoothed = 0.8f * smoothed + 0.2f * angle        // low-pass filter removes jitter
        currentAngle = smoothed

        if (!isUp && smoothed > upAngle) {
            isUp = true                                    // top of the rep
        } else if (isUp && smoothed < downAngle) {
            isUp = false                                   // back down: rep complete
            if (timeMs - lastRepTime >= minRepGapMs) {
                lastRepTime = timeMs
                return true
            }
        }
        return false
    }
}

/**
 * Detects when the phone has been put down, using the gyroscope.
 * Still = rotation speed below [stillThreshold] rad/s for [stillTimeMs].
 */
class RestDetector(
    private val stillThreshold: Float = 0.2f,
    private val stillTimeMs: Long = 2000
) {
    private var stillSince: Long? = null

    var isResting = false
        private set

    /** Feed one gyroscope reading. Returns true if resting started or stopped. */
    fun onGyroscope(x: Float, y: Float, z: Float, timeMs: Long): Boolean {
        val speed = sqrt(x * x + y * y + z * z)
        val wasResting = isResting
        if (speed < stillThreshold) {
            val since = stillSince ?: timeMs.also { stillSince = it }
            if (timeMs - since >= stillTimeMs) isResting = true
        } else {
            stillSince = null
            isResting = false
        }
        return wasResting != isResting
    }
}

