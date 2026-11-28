package com.goodgirl.accounting

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** Verifies that every saved palette identifier resolves to the approved shared blue identity. */
class MainActivityPaletteTest {

    @Test
    fun legacyAndUnknownPaletteIdsUseTheApprovedLightPalette() {
        val approved = appPaletteFor(isDark = false, paletteId = "ocean")

        listOf("ocean", "mint", "rose", "invalid", "").forEach { savedId ->
            assertEquals(approved, appPaletteFor(isDark = false, paletteId = savedId))
        }
    }

    @Test
    fun legacyAndUnknownPaletteIdsUseTheApprovedDarkPalette() {
        val approved = appPaletteFor(isDark = true, paletteId = "ocean")

        listOf("ocean", "mint", "rose", "invalid", "").forEach { savedId ->
            assertEquals(approved, appPaletteFor(isDark = true, paletteId = savedId))
        }
    }

    @Test
    fun lightAndDarkModesKeepTheirDistinctApprovedSurfaces() {
        val light = appPaletteFor(isDark = false, paletteId = "ocean")
        val dark = appPaletteFor(isDark = true, paletteId = "ocean")

        assertNotEquals(light.background, dark.background)
        assertNotEquals(light.cardSurface, dark.cardSurface)
        assertNotEquals(light.brandBlue, dark.brandBlue)
    }
}
