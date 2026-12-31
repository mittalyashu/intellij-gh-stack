package com.github.mittalyashu.ghstack.settings

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GhStackSettingsTest {
    @Test
    fun dropBranchIsDisabledByDefault() {
        assertFalse(GhStackSettings.State().dropBranchEnabled)
        assertFalse(GhStackSettings().dropBranchEnabled)
    }

    @Test
    fun dropBranchSettingSurvivesASaveAndLoadRoundTrip() {
        val settings = GhStackSettings().apply { dropBranchEnabled = true }
        val restored = GhStackSettings().apply { loadState(settings.getState()) }

        assertTrue(restored.dropBranchEnabled)
    }
}
