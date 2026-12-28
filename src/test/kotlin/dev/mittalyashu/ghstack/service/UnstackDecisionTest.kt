package com.github.mittalyashu.ghstack.service

import com.github.mittalyashu.ghstack.model.TrackedStack
import org.junit.Assert.assertEquals
import org.junit.Test

class UnstackDecisionTest {
    @Test
    fun numberedStackIsUnstackedByNumberEvenWhenCurrentBranchIsElsewhere() {
        val stack = TrackedStack(number = 7, trunk = "main", branches = listOf("feature-a", "feature-b"))

        assertEquals(UnstackPlan.ByNumber(7), unstackPlan(stack, "main", setOf("main", "feature-a", "feature-b")))
    }

    @Test
    fun numberedStackWithEmptyBranchesIsStillUnstackedByNumber() {
        val stack = TrackedStack(number = 7, trunk = "main", branches = emptyList())

        assertEquals(UnstackPlan.ByNumber(7), unstackPlan(stack, "main", setOf("main")))
    }

    @Test
    fun unnumberedStackContainingCurrentBranchUsesCurrentBranch() {
        val stack = TrackedStack(number = null, trunk = "main", branches = listOf("feature-a", "feature-b"))

        assertEquals(
            UnstackPlan.CurrentBranch,
            unstackPlan(stack, "feature-b", setOf("main", "feature-a", "feature-b")),
        )
    }

    @Test
    fun unnumberedStackFromAnotherBranchChecksOutFirstExistingBranchAndRestores() {
        val stack = TrackedStack(number = null, trunk = "main", branches = listOf("gone", "feature-a", "feature-b"))

        assertEquals(
            UnstackPlan.CheckoutBranch(branch = "feature-a", restoreTo = "main"),
            unstackPlan(stack, "main", setOf("main", "feature-a", "feature-b")),
        )
    }

    @Test
    fun unnumberedStackWithNoLocalBranchIsDangling() {
        val stack = TrackedStack(number = null, trunk = "main", branches = listOf("gone-a", "gone-b"))

        assertEquals(UnstackPlan.Dangling, unstackPlan(stack, "main", setOf("main")))
    }

    @Test
    fun unnumberedStackWithEmptyBranchesHasNoBranch() {
        val stack = TrackedStack(number = null, trunk = "main", branches = emptyList())

        assertEquals(UnstackPlan.NoBranch, unstackPlan(stack, "main", setOf("main")))
    }

    @Test
    fun unnumberedStackNeedingCheckoutWithDetachedHeadIsDetachedHead() {
        val stack = TrackedStack(number = null, trunk = "main", branches = listOf("feature-a"))

        assertEquals(
            UnstackPlan.DetachedHead,
            unstackPlan(stack, null, setOf("main", "feature-a")),
        )
    }
}
