package com.github.mittalyashu.ghstack.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DropDecisionTest {
    @Test
    fun noOriginalBranchMeansNothingToRestore() {
        assertNull(branchToRestoreAfterDrop(null, "auth", reinitialized = true))
    }

    @Test
    fun droppedCurrentBranchIsNotRestored() {
        // `gh stack init` checks out the new top branch; the dropped branch must not be switched back to.
        assertNull(branchToRestoreAfterDrop("auth", "auth", reinitialized = true))
    }

    @Test
    fun anotherCurrentBranchIsRestoredAsIs() {
        assertEquals("api", branchToRestoreAfterDrop("api", "auth", reinitialized = true))
    }

    @Test
    fun singleBranchStackIsNotReinitializedSoNothingMoves() {
        assertNull(branchToRestoreAfterDrop("auth", "auth", reinitialized = false))
        assertNull(branchToRestoreAfterDrop("main", "auth", reinitialized = false))
    }
}
