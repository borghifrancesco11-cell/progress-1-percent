package com.progressone.nativeapp.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SocialUtilsTest {

    @Test
    fun calculateScoreReturnsNullWhenEmptyOrZeroLimits() {
        assertNull(SocialUtils.calculateScore(emptyList()))
        assertNull(SocialUtils.calculateScore(listOf(10 to 0, 5 to -10)))
    }

    @Test
    fun calculateScoreReturns100WhenAllWithinLimits() {
        val score = SocialUtils.calculateScore(listOf(15 to 30, 30 to 30, 0 to 20))
        assertEquals(100, score)
    }

    @Test
    fun calculateScoreDropsProportionallyWhenOverLimit() {
        // 45/30 -> 50% (exceeded by 50% of limit); 60/30 -> 0% (exceeded by 100% of limit)
        val score = SocialUtils.calculateScore(listOf(45 to 30, 60 to 30))
        assertEquals(25, score)
    }

    @Test
    fun focusPresetsAlwaysKeepCoreModulesAndProvideDistinctScopes() {
        assertTrue(ModulePreferences.presets.size >= 4)
        ModulePreferences.presets.forEach { preset ->
            assertTrue("Preset ${preset.id} must include track", ModulePreferences.TRACK in preset.enabledModules)
            assertTrue("Preset ${preset.id} must include today", "today" in preset.enabledModules)
        }
        val essential = ModulePreferences.presets.first { it.id == "essential" }
        val full = ModulePreferences.presets.first { it.id == "full" }
        assertTrue(essential.enabledModules.size < full.enabledModules.size)
    }
}
