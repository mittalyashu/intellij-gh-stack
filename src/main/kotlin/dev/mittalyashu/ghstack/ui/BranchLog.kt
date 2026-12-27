package com.github.mittalyashu.ghstack.ui

import com.intellij.notification.NotificationType
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.vcs.log.VcsLogFilterCollection
import com.intellij.vcs.log.impl.VcsProjectLog
import com.intellij.vcs.log.visible.filters.VcsLogFilterObject
import com.github.mittalyashu.ghstack.GhStackBundle

/**
 * The filters for a branch's log: the branch itself, scoped to [root] when known so a multi-root project
 * does not mix identically named branches from different repositories.
 */
internal fun branchLogFilters(branch: String, root: VirtualFile?): VcsLogFilterCollection =
    VcsLogFilterObject.collection(
        VcsLogFilterObject.fromBranch(branch),
        root?.let { VcsLogFilterObject.fromRoot(it) },
    )

/** Opens a new Git Log tab filtered to [branch]. Call from the EDT. */
internal fun openBranchLog(project: Project, root: VirtualFile?, branch: String) {
    val filters = branchLogFilters(branch, root)
    VcsProjectLog.runWhenLogIsReady(project) {
        if (VcsProjectLog.getInstance(project).openLogTab(filters) == null) {
            notifyLogUnavailable(project)
        }
    }
}

/** Shows a warning when the Git Log tool window cannot open a tab. */
internal fun notifyLogUnavailable(project: Project) {
    notifyGhStack(
        project,
        GhStackBundle.message("panel.show.commits.unavailable"),
        NotificationType.WARNING,
    )
}
