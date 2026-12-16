package com.example.kotlinproject

import com.example.kotlinproject.sensors.RepCounter
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.cos
import kotlin.math.sin

class RepCounterTest {

    /** Feeds the counter a steady tilt for a number of samples; returns reps counted. */
    private fun RepCounter.feed(angleDeg: Double, startMs: Long, samples: Int = 20, stepMs: Long = 20): Int {
        val rad = Math.toRadians(angleDeg)
        val y = (9.81 * sin(rad)).toFloat()
        val z = (9.81 * cos(rad)).toFloat()
        var reps = 0
        repeat(samples) { i -> if (onSample(0f, y, z, startMs + i * stepMs)) reps++ }
        return reps
    }

    @Test
    fun oneFullMovement_countsOneRep() {
        val counter = RepCounter()
        var reps = counter.feed(0.0, 0)
        reps += counter.feed(80.0, 1_000)
        reps += counter.feed(0.0, 2_000)
        assertEquals(1, reps)
    }

    @Test
    fun threeMovements_countThreeReps() {
        val counter = RepCounter()
        var reps = counter.feed(0.0, 0)
        for (i in 1..3) {
            reps += counter.feed(80.0, i * 2_000L)
            reps += counter.feed(0.0, i * 2_000L + 1_000)
        }
        assertEquals(3, reps)
    }

    @Test
    fun smallWobble_doesNotCount() {
        val counter = RepCounter()
        var reps = 0
        for (i in 0..5) {
            reps += counter.feed(20.0, i * 2_000L)
            reps += counter.feed(45.0, i * 2_000L + 1_000)
        }
        assertEquals(0, reps)
    }

    @Test
    fun repsTooCloseTogether_areIgnored() {
        val counter = RepCounter()
        var reps = 0
        var t = 1_000L
        repeat(2) {
            reps += counter.feed(0.0, t, stepMs = 1); t += 20
            reps += counter.feed(80.0, t, stepMs = 1); t += 20
        }
        reps += counter.feed(0.0, t, stepMs = 1)
        assertEquals(1, reps)
    }

    @Test
    fun currentAngle_followsTilt() {
        val counter = RepCounter()
        counter.feed(80.0, 0)
        assertEquals(80.0, counter.currentAngle.toDouble(), 2.0)
    }
}