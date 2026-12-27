package com.github.mittalyashu.ghstack.ui

import com.intellij.vcs.log.VcsLogFilterCollection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BranchLogTest {
    @Test
    fun filtersByLayerBranch() {
        val filters = branchLogFilters("feature-b", null)
        assertEquals(
            listOf("feature-b"),
            filters.get(VcsLogFilterCollection.BRANCH_FILTER)?.textPresentation,
        )
        assertNull(filters.get(VcsLogFilterCollection.ROOT_FILTER))
    }
}
