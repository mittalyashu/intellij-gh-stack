package com.github.mittalyashu.ghstack.ui

import com.github.mittalyashu.ghstack.model.StackLayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CheckoutTargetTest {
    @Test
    fun nonCurrentLayerIsCheckoutTarget() {
        assertEquals(
            CheckoutTarget.Branch("feature-b"),
            checkoutTargetFor(StackRow.Layer(StackLayer(name = "feature-b")), "feature-a"),
        )
    }

    @Test
    fun currentLayerHasNoTarget() {
        assertNull(checkoutTargetFor(StackRow.Layer(StackLayer(name = "feature-b", isCurrent = true)), "feature-b"))
    }

    @Test
    fun trunkRowChecksOutTheTrunk() {
        assertEquals(CheckoutTarget.Trunk, checkoutTargetFor(StackRow.Trunk("main"), "feature-b"))
    }

    @Test
    fun currentTrunkHasNoTarget() {
        assertNull(checkoutTargetFor(StackRow.Trunk("main"), "main"))
    }

    @Test
    fun nothingSelectedHasNoTarget() {
        assertNull(checkoutTargetFor(null, "feature-b"))
    }

    @Test
    fun branchTargetDescriptionShowsWhatItDoes() {
        assertEquals("Check out this branch.", checkoutDescriptionFor(CheckoutTarget.Branch("feature-b")))
    }

    @Test
    fun branchTargetCommandShowsTheCommand() {
        assertEquals("gh stack checkout feature-b", checkoutCommandFor(CheckoutTarget.Branch("feature-b")))
    }

    @Test
    fun trunkTargetCommandUsesTheTrunkCommand() {
        assertEquals("gh stack trunk", checkoutCommandFor(CheckoutTarget.Trunk))
        assertEquals("Check out this branch.", checkoutDescriptionFor(CheckoutTarget.Trunk))
    }

    @Test
    fun noTargetHasNoDescriptionOrCommand() {
        assertNull(checkoutDescriptionFor(null))
        assertNull(checkoutCommandFor(null))
    }
}
