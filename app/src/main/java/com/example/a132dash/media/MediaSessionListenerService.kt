package com.example.a132dash.media

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat

/**
 * Being a notification listener is what grants this app access to other apps' media sessions
 * (Android requires it for [android.media.session.MediaSessionManager.getActiveSessions]).
 * It does not read or act on notifications; the media session APIs are used directly instead.
 */
class MediaSessionListenerService : NotificationListenerService() {
    override fun onListenerConnected() = Unit
    override fun onNotificationPosted(sbn: StatusBarNotification?) = Unit
    override fun onNotificationRemoved(sbn: StatusBarNotification?) = Unit
    override fun onListenerDisconnected() = Unit

    companion object {
        fun isGranted(context: android.content.Context): Boolean =
            NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
    }
}
