package com.example.kotlinproject

import com.example.kotlinproject.sensors.RestDetector
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RestDetectorTest {

    private fun RestDetector.feed(x: Float, fromMs: Long, toMs: Long) {
        var t = fromMs
        while (t <= toMs) { onGyroscope(x, x, x, t); t += 100 }
    }

    @Test
    fun stillForTwoSeconds_startsRest() {
        val d = RestDetector()
        d.feed(0f, 0, 2_500)
        assertTrue(d.isResting)
    }

    @Test
    fun stillForOneSecond_isNotRestYet() {
        val d = RestDetector()
        d.feed(0f, 0, 1_000)
        assertFalse(d.isResting)
    }

    @Test
    fun movement_endsRest() {
        val d = RestDetector()
        d.feed(0f, 0, 2_500)
        d.feed(1.5f, 2_600, 3_000)
        assertFalse(d.isResting)
    }
}