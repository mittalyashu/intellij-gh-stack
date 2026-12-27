package com.github.mittalyashu.ghstack.ui

import com.github.mittalyashu.ghstack.GhStackBundle
import com.intellij.notification.Notification
import com.intellij.notification.NotificationType
import com.intellij.notification.NotificationsManager
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class BranchLogNotificationTest : BasePlatformTestCase() {
    fun testShowsWarningWhenGitLogIsNotAvailable() {
        notifyLogUnavailable(project)

        val notification = NotificationsManager.getNotificationsManager()
            .getNotificationsOfType(Notification::class.java, project)
            .single { it.groupId == GH_STACK_NOTIFICATION_GROUP }

        assertEquals(NotificationType.WARNING, notification.type)
        assertEquals(GhStackBundle.message("panel.show.commits.unavailable"), notification.content)
    }
}
