package com.github.mittalyashu.ghstack.ui

import com.github.mittalyashu.ghstack.GhStackBundle

/** What the "Checkout" action runs for the selected row. */
internal sealed interface CheckoutTarget {
    /** Check out a stack layer with `gh stack checkout <branch>`. */
    data class Branch(val name: String) : CheckoutTarget

    /** Check out the stack's trunk with `gh stack trunk`. */
    data object Trunk : CheckoutTarget
}

/**
 * The checkout action for the selected row, or null when there is nothing to check out.
 * The current branch is excluded, matching the native Git panel where "Check out" is disabled on the checked-out branch.
 */
internal fun checkoutTargetFor(row: StackRow?, currentBranch: String?): CheckoutTarget? = when (row) {
    null -> null
    is StackRow.Trunk -> CheckoutTarget.Trunk.takeIf { currentBranch != row.branchName }
    is StackRow.Layer -> row.layer.takeIf { !it.isCurrent }?.name?.let(CheckoutTarget::Branch)
}

/** What the selected row's "Checkout" action does, or null when there is nothing to check out. */
internal fun checkoutDescriptionFor(target: CheckoutTarget?): String? =
    target?.let { GhStackBundle.message("panel.checkout.description") }

/** The `gh stack` command the selected row's "Checkout" action runs, or null when there is nothing to check out. */
internal fun checkoutCommandFor(target: CheckoutTarget?): String? =
    when (target) {
        null -> null
        CheckoutTarget.Trunk -> GhStackBundle.message("panel.checkout.trunk.command")
        is CheckoutTarget.Branch -> GhStackBundle.message("panel.checkout.command", target.name)
    }
