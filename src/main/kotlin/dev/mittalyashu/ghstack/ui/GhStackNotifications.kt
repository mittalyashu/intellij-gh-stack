package com.github.mittalyashu.ghstack.ui

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.project.Project

internal const val GH_STACK_NOTIFICATION_GROUP = "GH Stack"

internal fun notifyGhStack(project: Project, message: String, type: NotificationType) {
    NotificationGroupManager.getInstance()
        .getNotificationGroup(GH_STACK_NOTIFICATION_GROUP)
        .createNotification(message, type)
        .notify(project)
}
