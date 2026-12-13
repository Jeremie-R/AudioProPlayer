package com.roberrini.audiopro.net

import android.content.Context
import android.net.Uri
import com.google.android.gms.cast.MediaInfo
import com.google.android.gms.cast.MediaLoadRequestData
import com.google.android.gms.cast.MediaMetadata
import com.google.android.gms.cast.framework.CastContext
import com.google.android.gms.cast.framework.CastSession
import com.google.android.gms.cast.framework.SessionManagerListener
import com.google.android.gms.common.images.WebImage

/**
 * Casts radio streams to a Google Cast device or speaker group. Google keeps a group in sync,
 * which the speaker's own LinkPlay grouping can't do with Google speakers.
 */
class CastController(
    context: Context,
    private val log: (String) -> Unit,
    /** The cast device's name while a session is open, null otherwise. */
    private val onDevice: (String?) -> Unit,
) {
    private val castContext: CastContext? = try {
        @Suppress("DEPRECATION")
        CastContext.getSharedInstance(context.applicationContext)
    } catch (e: Exception) {
        log("Cast unavailable: ${e.describe()}")
        null
    }

    private val listener = object : SessionManagerListener<CastSession> {
        override fun onSessionStarted(session: CastSession, sessionId: String) = opened(session)
        override fun onSessionResumed(session: CastSession, wasSuspended: Boolean) = opened(session)
        override fun onSessionEnded(session: CastSession, error: Int) = onDevice(null)
        override fun onSessionStartFailed(session: CastSession, error: Int) = log("Cast failed to start (error $error)")
        override fun onSessionResumeFailed(session: CastSession, error: Int) = onDevice(null)
        override fun onSessionSuspended(session: CastSession, reason: Int) {}
        override fun onSessionStarting(session: CastSession) {}
        override fun onSessionEnding(session: CastSession) {}
        override fun onSessionResuming(session: CastSession, sessionId: String) {}
    }

    init {
        castContext?.sessionManager?.let { manager ->
            manager.addSessionManagerListener(listener, CastSession::class.java)
            manager.currentCastSession?.let(::opened)
        }
    }

    val isCasting: Boolean get() = castContext?.sessionManager?.currentCastSession?.isConnected == true

    private fun opened(session: CastSession) {
        val name = session.castDevice?.friendlyName ?: "cast device"
        log("Casting to $name")
        onDevice(name)
    }

    /** Returns false when no cast session is open, so the caller plays on the speaker instead. */
    fun play(title: String, url: String, imageUrl: String?): Boolean {
        val client = castContext?.sessionManager?.currentCastSession?.remoteMediaClient ?: return false
        val metadata = MediaMetadata(MediaMetadata.MEDIA_TYPE_MUSIC_TRACK).apply {
            putString(MediaMetadata.KEY_TITLE, title)
            imageUrl?.takeIf { it.startsWith("http") }?.let { addImage(WebImage(Uri.parse(it))) }
        }
        val info = MediaInfo.Builder(url)
            .setStreamType(MediaInfo.STREAM_TYPE_LIVE)
            .setContentType(contentType(url))
            .setMetadata(metadata)
            .build()
        client.load(MediaLoadRequestData.Builder().setMediaInfo(info).setAutoplay(true).build())
            .setResultCallback { result ->
                if (!result.status.isSuccess) log("Cast couldn't play $title: ${result.status}")
            }
        return true
    }

    fun stop() {
        castContext?.sessionManager?.endCurrentSession(true)
    }

    fun release() {
        castContext?.sessionManager?.removeSessionManagerListener(listener, CastSession::class.java)
    }

    private fun contentType(url: String): String {
        val path = url.substringBefore('?').lowercase()
        return when {
            path.endsWith(".m3u8") -> "application/x-mpegURL"
            path.endsWith(".aac") -> "audio/aac"
            else -> "audio/mpeg"
        }
    }
}
