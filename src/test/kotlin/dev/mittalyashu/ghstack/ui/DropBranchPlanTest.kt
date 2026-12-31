package com.github.mittalyashu.ghstack.ui

import com.github.mittalyashu.ghstack.GhStackBundle
import com.github.mittalyashu.ghstack.model.StackLayer
import com.github.mittalyashu.ghstack.model.StackView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DropBranchPlanTest {
    @Test
    fun removesTheDroppedBranchAndKeepsStackOrder() {
        val plan = buildDropBranchPlan("api", "main", listOf("auth", "api", "ui"))

        assertEquals(listOf("auth", "ui"), plan.remaining)
    }

    @Test
    fun buildsTheUnstackAndInitCommands() {
        val plan = buildDropBranchPlan("api", "main", listOf("auth", "api", "ui"))

        assertEquals("gh stack unstack --local", plan.unstackCommand)
        assertEquals("gh stack init --base main auth ui", plan.initCommand)
        assertEquals(
            listOf("gh stack unstack --local", "gh stack init --base main auth ui"),
            plan.commands,
        )
    }

    @Test
    fun droppingTheBottomBranchKeepsTheUpperBranches() {
        val plan = buildDropBranchPlan("auth", "main", listOf("auth", "api", "ui"))

        assertEquals("gh stack init --base main api ui", plan.initCommand)
    }

    @Test
    fun droppingTheTopBranchKeepsTheLowerBranches() {
        val plan = buildDropBranchPlan("ui", "main", listOf("auth", "api", "ui"))

        assertEquals("gh stack init --base main auth api", plan.initCommand)
    }

    @Test
    fun droppingTheLastBranchOnlyUnstacks() {
        val plan = buildDropBranchPlan("auth", "main", listOf("auth"))

        assertEquals(listOf("gh stack unstack --local"), plan.commands)
    }

    @Test
    fun tooltipShowsTheCommandsOnePerLine() {
        val view = StackView(
            trunk = "main",
            currentBranch = "api",
            branches = listOf(StackLayer("auth"), StackLayer("api", isCurrent = true), StackLayer("ui")),
        )

        assertEquals(
            "gh stack unstack --local\ngh stack init --base main auth ui",
            dropBranchCommands(view.branches[1], view),
        )
    }

    @Test
    fun descriptionPromisesNothingIsDeleted() {
        assertEquals(
            GhStackBundle.message("panel.drop.branch.description"),
            dropBranchDescription(StackLayer("auth")),
        )
    }

    @Test
    fun dropActionIsHiddenWhileTheFeatureFlagIsOff() {
        assertFalse(isDropBranchVisible(enabled = false, layer = StackLayer("auth")))
        assertFalse(isDropBranchVisible(enabled = false, layer = null))
    }

    @Test
    fun dropActionIsHiddenOnTheTrunkRowEvenWhenEnabled() {
        assertFalse(isDropBranchVisible(enabled = true, layer = null))
    }

    @Test
    fun dropActionIsVisibleForALayerWhenTheFeatureFlagIsOn() {
        assertTrue(isDropBranchVisible(enabled = true, layer = StackLayer("auth")))
    }

    @Test
    fun trunkRowAsksForALayerSelection() {
        val view = StackView(trunk = "main", currentBranch = "api", branches = listOf(StackLayer("api")))

        assertEquals(
            GhStackBundle.message("panel.drop.branch.no.layer"),
            dropBranchDescription(null),
        )
        assertNull(dropBranchCommands(null, view))
    }
}
