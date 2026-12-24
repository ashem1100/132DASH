package com.example.a132dash.media

import android.content.ComponentName
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import androidx.core.app.NotificationManagerCompat
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/**
 * Controls whichever media app last played audio on the device (Spotify, YouTube Music, ...).
 *
 * Android exposes active media sessions through [MediaSessionManager]; the first active session is
 * the one most recently used, which is the app the user expects to control. Requires notification
 * listener access, granted by the user for [MediaSessionListenerService].
 */
class MediaSessionController(context: android.content.Context, private val holder: Holder) {
    private val appContext = context.applicationContext
    private val sessionManager = context.getSystemService(android.content.Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
    // Must name the service declared with BIND_NOTIFICATION_LISTENER_SERVICE in the manifest,
    // otherwise getActiveSessions() throws a SecurityException.
    private val componentName = ComponentName(context, MediaSessionListenerService::class.java)
    private var controller: MediaController? = null
    private var callback: MediaController.Callback? = null

    private val sessionListener = MediaSessionManager.OnActiveSessionsChangedListener { refresh() }
    private var listenerRegistered = false

    /** Tracks the active session and bumps [revision] whenever its state or metadata changes. */
    class Holder {
        var current by androidx.compose.runtime.mutableStateOf<MediaController?>(null)
        var revision by androidx.compose.runtime.mutableIntStateOf(0)
            private set

        fun notifyChanged() {
            revision++
        }
    }

    fun start() {
        if (!NotificationManagerCompat.getEnabledListenerPackages(appContext).contains(appContext.packageName)) {
            holder.current = null
            holder.notifyChanged()
            return
        }
        if (!listenerRegistered) {
            try {
                sessionManager.addOnActiveSessionsChangedListener(sessionListener, componentName)
                listenerRegistered = true
            } catch (_: SecurityException) {
                holder.current = null
                holder.notifyChanged()
                return
            }
        }
        refresh()
    }

    fun release() {
        if (listenerRegistered) {
            runCatching { sessionManager.removeOnActiveSessionsChangedListener(sessionListener) }
            listenerRegistered = false
        }
        setController(null)
    }

    /**
     * Returns the tracked session. Reading [Holder.revision] here subscribes the calling composable to
     * playback and metadata changes, so the music card re-renders whenever the session updates.
     */
    fun current(): MediaController? {
        holder.revision
        return holder.current
    }

    private fun refresh() {
        val active = try {
            sessionManager.getActiveSessions(componentName)
        } catch (_: SecurityException) {
            emptyList()
        }
        val target = active.firstOrNull()
        // MediaController.tag only exists from API 30, so compare package + session binder identity instead.
        val sameSession = target != null && controller != null &&
            target.packageName == controller?.packageName && target.sessionToken == controller?.sessionToken
        if (!sameSession) {
            setController(target)
        } else {
            holder.notifyChanged()
        }
    }

    private fun setController(newController: MediaController?) {
        destroyController(controller, callback)
        callback = null
        controller = newController
        holder.current = newController
        holder.notifyChanged()
        if (newController != null) {
            callback = object : MediaController.Callback() {
                override fun onMetadataChanged(metadata: android.media.MediaMetadata?) = holder.notifyChanged()
                override fun onPlaybackStateChanged(state: PlaybackState?) = holder.notifyChanged()
                override fun onSessionDestroyed() = holder.notifyChanged()
            }.also { newController.registerCallback(it) }
        }
    }

    /** MediaController has no public release(); unregister the callback and drop our reference. */
    private fun destroyController(old: MediaController?, oldCallback: MediaController.Callback?) {
        if (old != null && oldCallback != null) {
            runCatching { old.unregisterCallback(oldCallback) }
        }
    }


    fun play() = dispatchKey(android.view.KeyEvent.KEYCODE_MEDIA_PLAY)
    fun pause() = dispatchKey(android.view.KeyEvent.KEYCODE_MEDIA_PAUSE)
    fun playPause() = dispatchKey(android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
    fun next() = dispatchKey(android.view.KeyEvent.KEYCODE_MEDIA_NEXT)
    fun previous() = dispatchKey(android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS)

    fun canSeek(): Boolean = controller?.playbackState?.actions?.let {
        (it and PlaybackState.ACTION_SEEK_TO) != 0L
    } == true

    fun seekTo(positionMs: Long) {
        val target = controller ?: return
        if (!canSeek()) return
        runCatching { target.transportControls.seekTo(positionMs.coerceAtLeast(0L)) }
    }

    private fun likeAction(): PlaybackState.CustomAction? = controller?.playbackState?.customActions
        ?.firstOrNull { action ->
            "${action.action} ${action.name}".containsAny("like", "heart", "favorite", "favourite", "thumb")
        }

    fun canLike(): Boolean = likeAction() != null || controller?.playbackState?.actions?.let {
        (it and PlaybackState.ACTION_SET_RATING) != 0L
    } == true

    fun liked(): Boolean {
        val action = likeAction()
        if (action != null) {
            val description = "${action.action} ${action.name}".lowercase()
            if ("unlike" in description || "remove favorite" in description || "remove from favorite" in description || "remove from liked" in description) return true
            if ("like" in description || "add favorite" in description || "add to favorite" in description) return false
        }
        val rating = controller?.metadata?.getRating(android.media.MediaMetadata.METADATA_KEY_USER_RATING)
        return rating?.isRated == true && rating.hasHeart()
    }

    fun toggleLike() {
        val target = controller ?: return
        val action = likeAction()
        if (action != null) {
            runCatching { target.transportControls.sendCustomAction(action.action, action.extras) }
            return
        }
        if (!canLike()) return
        runCatching {
            target.transportControls.setRating(android.media.Rating.newHeartRating(!liked()))
        }
    }

    private fun String.containsAny(vararg values: String): Boolean = values.any { contains(it, ignoreCase = true) }

    /**
     * Media key events are the most compatible way to drive third-party players:
     * every music app already handles them, unlike transport controls which some apps ignore.
     */
    private fun dispatchKey(keyCode: Int) {
        val target = controller ?: return
        runCatching {
            target.dispatchMediaButtonEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, keyCode))
            target.dispatchMediaButtonEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, keyCode))
        }
    }

    companion object {
        fun isPlaying(controller: MediaController?): Boolean {
            val state = controller?.playbackState?.state ?: return false
            return state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING
        }

        fun title(controller: MediaController?): String {
            val metadata = controller?.metadata ?: return ""
            return metadata.getString(android.media.MediaMetadata.METADATA_KEY_TITLE).orEmpty()
        }

        fun artist(controller: MediaController?): String {
            val metadata = controller?.metadata ?: return ""
            return metadata.getString(android.media.MediaMetadata.METADATA_KEY_ARTIST).orEmpty()
        }

        fun cover(controller: MediaController?): android.graphics.Bitmap? {
            val metadata = controller?.metadata ?: return null
            return runCatching {
                metadata.getBitmap(android.media.MediaMetadata.METADATA_KEY_ART)
                    ?: metadata.getBitmap(android.media.MediaMetadata.METADATA_KEY_ALBUM_ART)
            }.getOrNull()
        }

        fun appIcon(context: android.content.Context, controller: MediaController?): android.graphics.Bitmap? {
            controller ?: return null
            return runCatching {
                val drawable = context.packageManager.getApplicationIcon(controller.packageName)
                val width = drawable.intrinsicWidth.coerceAtLeast(1).coerceAtMost(192)
                val height = drawable.intrinsicHeight.coerceAtLeast(1).coerceAtMost(192)
                android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888).also { bitmap ->
                    val canvas = android.graphics.Canvas(bitmap)
                    drawable.setBounds(0, 0, width, height)
                    drawable.draw(canvas)
                }
            }.getOrNull()
        }

        fun position(controller: MediaController?): Long {
            val state = controller?.playbackState ?: return 0L
            return state.position
        }

        fun duration(controller: MediaController?): Long {
            val metadata = controller?.metadata ?: return 0L
            return metadata.getLong(android.media.MediaMetadata.METADATA_KEY_DURATION)
        }

        fun appLabel(context: android.content.Context, controller: MediaController?): String? {
            controller ?: return null
            return runCatching {
                val manager = context.packageManager
                manager.getApplicationLabel(manager.getApplicationInfo(controller.packageName, 0)).toString()
            }.getOrNull()
        }
    }
}
