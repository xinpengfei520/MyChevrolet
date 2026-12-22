package com.vance.xin.my.chevrolet.media

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.view.KeyEvent
import com.vance.xin.my.chevrolet.service.CockpitMediaListenerService
import com.vance.xin.my.chevrolet.utils.LogUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class MediaCockpitState(
    val title: String = "",
    val artist: String = "",
    val sourcePackage: String = "",
    val sourceAppName: String = "",
    val isPlaying: Boolean = false,
    val albumArt: Bitmap? = null,
    val hasActiveSession: Boolean = false,
    val hasListenerAccess: Boolean = false
)

/**
 * 面向 2024 科鲁泽 Android 10 (API 29) 的双通道车机媒体控制器
 *
 * 1. 当已授权通知监听 (CockpitMediaListenerService) 时，直接通过 MediaSessionManager 获取实时歌名、歌手、
 *    专辑封面（安全降采样 <= 160px 控制 3GB 内存占用）与精确播放状态，并调用 TransportControls 控播；
 * 2. 未授权或原厂播放器未暴露 MediaSession 时，自动回退到零权限 AudioManager.dispatchMediaKeyEvent()，
 *    依然可稳定控制酷我音乐、蓝牙音乐与原厂多媒体切歌和暂停/播放。
 */
class MediaCockpitController(private val appContext: Context) {

    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val mediaSessionManager =
        appContext.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
    private val listenerComponent = ComponentName(appContext, CockpitMediaListenerService::class.java)
    private val mainHandler = Handler(Looper.getMainLooper())

    private var activeController: MediaController? = null
    private var isSessionListenerRegistered = false

    private val _mediaState = MutableStateFlow(MediaCockpitState())
    val mediaState: StateFlow<MediaCockpitState> = _mediaState.asStateFlow()

    private val sessionChangedListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            bindBestController(controllers.orEmpty())
        }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            publishCurrentControllerState()
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            publishCurrentControllerState()
        }

        override fun onSessionDestroyed() {
            refreshSessions()
        }
    }

    fun start() {
        refreshSessions()
        if (!isSessionListenerRegistered && isNotificationListenerEnabled(appContext)) {
            runCatching {
                mediaSessionManager.addOnActiveSessionsChangedListener(
                    sessionChangedListener,
                    listenerComponent,
                    mainHandler
                )
                isSessionListenerRegistered = true
            }.onFailure { err ->
                LogUtils.w(TAG, "addOnActiveSessionsChangedListener skipped: ${err.message}")
            }
        }
    }

    fun refreshSessions() {
        val granted = isNotificationListenerEnabled(appContext)
        if (!granted) {
            unbindActiveController()
            _mediaState.value = MediaCockpitState(
                isPlaying = runCatching { audioManager.isMusicActive }.getOrDefault(false),
                hasActiveSession = false,
                hasListenerAccess = false
            )
            return
        }

        runCatching {
            val controllers = mediaSessionManager.getActiveSessions(listenerComponent).orEmpty()
            bindBestController(controllers)
        }.onFailure { err ->
            LogUtils.w(TAG, "getActiveSessions failed: ${err.message}")
            unbindActiveController()
            _mediaState.value = MediaCockpitState(
                isPlaying = runCatching { audioManager.isMusicActive }.getOrDefault(false),
                hasActiveSession = false,
                hasListenerAccess = false
            )
        }
    }

    fun skipPrevious() {
        val controller = activeController
        if (controller != null) {
            runCatching { controller.transportControls.skipToPrevious() }
                .onFailure { dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) }
        } else {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        }
        scheduleFallbackStateSync()
    }

    fun togglePlayPause() {
        val controller = activeController
        if (controller != null) {
            val playing = isControllerPlaying(controller)
            runCatching {
                if (playing) {
                    controller.transportControls.pause()
                } else {
                    controller.transportControls.play()
                }
            }.onFailure {
                dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            }
        } else {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        }
        scheduleFallbackStateSync()
    }

    fun skipNext() {
        val controller = activeController
        if (controller != null) {
            runCatching { controller.transportControls.skipToNext() }
                .onFailure { dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) }
        } else {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
        }
        scheduleFallbackStateSync()
    }

    fun release() {
        mainHandler.removeCallbacksAndMessages(null)
        if (isSessionListenerRegistered) {
            runCatching { mediaSessionManager.removeOnActiveSessionsChangedListener(sessionChangedListener) }
            isSessionListenerRegistered = false
        }
        unbindActiveController()
    }

    private fun bindBestController(controllers: List<MediaController>) {
        val preferred = controllers.firstOrNull { isControllerPlaying(it) }
            ?: controllers.firstOrNull { it.metadata != null }
            ?: controllers.firstOrNull()

        if (activeController?.sessionToken != preferred?.sessionToken) {
            unbindActiveController()
            activeController = preferred
            preferred?.let {
                runCatching { it.registerCallback(controllerCallback, mainHandler) }
            }
        }
        publishCurrentControllerState()
    }

    private fun unbindActiveController() {
        activeController?.let {
            runCatching { it.unregisterCallback(controllerCallback) }
        }
        activeController = null
    }

    private fun publishCurrentControllerState() {
        val granted = isNotificationListenerEnabled(appContext)
        val controller = activeController
        if (controller == null) {
            _mediaState.value = MediaCockpitState(
                isPlaying = runCatching { audioManager.isMusicActive }.getOrDefault(false),
                hasActiveSession = false,
                hasListenerAccess = granted
            )
            return
        }

        val meta = controller.metadata
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty().trim()
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
            ?: ""
        val pkg = controller.packageName.orEmpty()
        val appName = resolveAppLabel(pkg)
        val rawBitmap = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
        val scaledArt = rawBitmap?.let { downscaleArtSafely(it, MAX_ART_PX) }

        val playing = isControllerPlaying(controller) ||
            runCatching { audioManager.isMusicActive }.getOrDefault(false)

        _mediaState.value = MediaCockpitState(
            title = title,
            artist = artist.trim(),
            sourcePackage = pkg,
            sourceAppName = appName,
            isPlaying = playing,
            albumArt = scaledArt,
            hasActiveSession = true,
            hasListenerAccess = granted
        )
    }

    private fun dispatchMediaKey(keyCode: Int) {
        val now = SystemClock.uptimeMillis()
        runCatching {
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        }.onFailure { err ->
            LogUtils.w(TAG, "dispatchMediaKey($keyCode) failed: ${err.message}")
        }
    }

    private fun scheduleFallbackStateSync() {
        mainHandler.postDelayed({
            if (activeController == null) {
                _mediaState.value = _mediaState.value.copy(
                    isPlaying = runCatching { audioManager.isMusicActive }.getOrDefault(false)
                )
            } else {
                publishCurrentControllerState()
            }
        }, 350L)
    }

    private fun isControllerPlaying(controller: MediaController): Boolean {
        val state = controller.playbackState?.state ?: return false
        return state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING
    }

    private fun resolveAppLabel(packageName: String): String {
        if (packageName.isBlank()) return ""
        return runCatching {
            val pm = appContext.packageManager
            val appInfo = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(appInfo)?.toString().orEmpty()
        }.getOrDefault("")
    }

    private fun downscaleArtSafely(src: Bitmap, maxSizePx: Int): Bitmap {
        if (src.width <= maxSizePx && src.height <= maxSizePx) return src
        val ratio = minOf(maxSizePx.toFloat() / src.width, maxSizePx.toFloat() / src.height)
        val dstW = (src.width * ratio).toInt().coerceAtLeast(1)
        val dstH = (src.height * ratio).toInt().coerceAtLeast(1)
        return runCatching { Bitmap.createScaledBitmap(src, dstW, dstH, true) }.getOrDefault(src)
    }

    companion object {
        private const val TAG = "MediaCockpitController"
        private const val MAX_ART_PX = 160

        fun isNotificationListenerEnabled(context: Context): Boolean {
            val flat = runCatching {
                Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            }.getOrNull().orEmpty()
            if (flat.isBlank()) return false
            val target = ComponentName(context, CockpitMediaListenerService::class.java)
            return flat.split(":").any { entry ->
                ComponentName.unflattenFromString(entry.trim()) == target
            }
        }
    }
}
