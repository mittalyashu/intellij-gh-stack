package com.github.mittalyashu.ghstack.service

/**
 * The branch to check out after dropping [droppedBranch], keeping the user on the branch they started on.
 * `gh stack init` checks out the top branch, so the original branch is restored unless it was the dropped one.
 * When the stack had a single branch nothing is re-initialized, HEAD never moves, and there is nothing to restore.
 */
internal fun branchToRestoreAfterDrop(
    originalBranch: String?,
    droppedBranch: String,
    reinitialized: Boolean,
): String? = when {
    originalBranch == null -> null
    !reinitialized -> null
    originalBranch == droppedBranch -> null
    else -> originalBranch
}
