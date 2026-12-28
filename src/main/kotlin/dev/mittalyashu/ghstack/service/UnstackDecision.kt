package com.github.mittalyashu.ghstack.service

import com.github.mittalyashu.ghstack.model.TrackedStack

internal sealed interface UnstackPlan {
    data class ByNumber(val number: Int) : UnstackPlan
    data object CurrentBranch : UnstackPlan
    data class CheckoutBranch(val branch: String, val restoreTo: String) : UnstackPlan
    data object Dangling : UnstackPlan
    data object NoBranch : UnstackPlan
    data object DetachedHead : UnstackPlan
}

/**
 * Decides how to unstack [stack] locally (`gh stack unstack --local`).
 *
 * Numbered stacks are targeted by number. Unnumbered stacks are resolved by the CLI from the checked-out branch,
 * so a layer of the target stack must be checked out first (and the original branch restored afterwards); a dangling
 * stack has no local branch to check out.
 */
internal fun unstackPlan(
    stack: TrackedStack,
    currentBranch: String?,
    localBranches: Set<String>,
): UnstackPlan {
    val number = stack.number
    if (number != null && number > 0) return UnstackPlan.ByNumber(number)
    if (stack.branches.isEmpty()) return UnstackPlan.NoBranch
    if (currentBranch != null && currentBranch in stack.branches) return UnstackPlan.CurrentBranch
    val existing = stack.branches.firstOrNull { it in localBranches }
    if (existing == null) return UnstackPlan.Dangling
    if (currentBranch == null) return UnstackPlan.DetachedHead
    return UnstackPlan.CheckoutBranch(branch = existing, restoreTo = currentBranch)
}
