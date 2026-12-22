package com.vance.xin.my.chevrolet.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.vance.xin.my.chevrolet.utils.LogUtils

/**
 * 轻量化媒体会话通知监听服务
 *
 * 仅用于向 Android 系统声明 MediaSessionManager.getActiveSessions() 读取资格，
 * 使左侧 CarPlay 媒体卡片能实时展示酷我音乐、蓝牙音乐、QQ 音乐等的歌名、歌手与封面；
 * 不存储或拦截任何通知内容，几乎零内存开销。
 */
class CockpitMediaListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        isConnected = true
        LogUtils.d(TAG, "CockpitMediaListenerService connected")
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        isConnected = false
        LogUtils.d(TAG, "CockpitMediaListenerService disconnected")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) = Unit

    override fun onNotificationRemoved(sbn: StatusBarNotification?) = Unit

    companion object {
        private const val TAG = "CockpitMediaListener"

        @Volatile
        var isConnected: Boolean = false
            private set
    }
}
