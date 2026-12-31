package com.github.mittalyashu.ghstack.ui

import com.github.mittalyashu.ghstack.GhStackBundle
import com.github.mittalyashu.ghstack.cli.initStackArgs
import com.github.mittalyashu.ghstack.model.StackLayer
import com.github.mittalyashu.ghstack.model.StackView

/**
 * The `gh stack` commands that remove [branch] from its stack: unstack the stack, then re-initialize it with the
 * remaining branches in the same order. `gh stack modify` is TUI-only, so this unstack / init sequence is the
 * non-interactive equivalent.
 */
internal data class DropBranchPlan(
    val branch: String,
    val trunk: String,
    val branches: List<String>,
) {
    /** The stack's branches with [branch] removed, still in bottom-to-top order. */
    val remaining: List<String> get() = branches.filterNot { it == branch }
    val unstackCommand: String get() = "gh stack unstack --local"
    val initCommand: String get() = "gh ${initStackArgs(remaining, trunk).joinToString(" ")}"

    /** The commands that will run; a single-branch stack is only unstacked, so there is no re-init. */
    val commands: List<String>
        get() = if (remaining.isEmpty()) listOf(unstackCommand) else listOf(unstackCommand, initCommand)
}

/** Builds the plan for dropping [branch] from a stack of [branches] based on [trunk]. */
internal fun buildDropBranchPlan(branch: String, trunk: String, branches: List<String>): DropBranchPlan =
    DropBranchPlan(branch = branch, trunk = trunk, branches = branches)

/**
 * The commands shown in the drop action's tooltip, one per line, or null when the action cannot act (the trunk
 * row or an unloaded stack).
 */
internal fun dropBranchCommands(layer: StackLayer?, view: StackView?): String? =
    if (layer == null || view == null) {
        null
    } else {
        buildDropBranchPlan(layer.name, view.trunk, view.branches.map { it.name })
            .commands
            .joinToString("\n")
    }

/** Whether the drop action belongs in the context menu: only when the feature flag is on and a layer (not the trunk row) is selected. */
internal fun isDropBranchVisible(enabled: Boolean, layer: StackLayer?): Boolean = enabled && layer != null

/** The popup description for the drop action; a null layer means the trunk row was right-clicked. */
internal fun dropBranchDescription(layer: StackLayer?): String = when {
    layer == null -> GhStackBundle.message("panel.drop.branch.no.layer")
    else -> GhStackBundle.message("panel.drop.branch.description")
}
