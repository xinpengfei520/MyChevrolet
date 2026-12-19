package com.vance.xin.my.chevrolet.car

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GearMapperTest {

    @Test
    fun mapsStandardAospGearCodes() {
        assertEquals(GearPosition.UNKNOWN, GearMapper.fromRaw(0x0000))
        assertEquals(GearPosition.NEUTRAL, GearMapper.fromRaw(0x0001))
        assertEquals(GearPosition.REVERSE, GearMapper.fromRaw(0x0002))
        assertEquals(GearPosition.PARK, GearMapper.fromRaw(0x0004))
        assertEquals(GearPosition.DRIVE, GearMapper.fromRaw(0x0008))
        assertEquals(GearPosition.FIRST, GearMapper.fromRaw(0x0010))
        assertEquals(GearPosition.SIXTH, GearMapper.fromRaw(0x0200))
    }

    @Test
    fun mapsUnknownCodeSafely() {
        val gear = GearMapper.fromRaw(0x9999)
        assertEquals(GearPosition.UNKNOWN, gear)
        assertFalse(gear.isKnown)
        assertTrue(GearPosition.DRIVE.isKnown)
    }

    @Test
    fun convertsMetersPerSecondToKmhIncludingReverseAndInvalidValues() {
        assertEquals(0f, GearMapper.metersPerSecondToKmh(0f), 0.01f)
        assertEquals(36.0f, GearMapper.metersPerSecondToKmh(10f), 0.01f)
        assertEquals(18.0f, GearMapper.metersPerSecondToKmh(-5f), 0.01f)
        assertEquals(0f, GearMapper.metersPerSecondToKmh(Float.NaN), 0.01f)
        assertEquals(0f, GearMapper.metersPerSecondToKmh(Float.POSITIVE_INFINITY), 0.01f)
    }
}
