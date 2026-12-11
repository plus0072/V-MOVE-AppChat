package com.example.util

import android.content.Context

object NotificationPrefs {
    private const val PREFS_NAME = "vmove_chat_notification_prefs"
    private const val KEY_ENABLED = "notifications_enabled"
    private const val KEY_LAST_MAX_ROW = "last_seen_max_row"
    private const val KEY_LAST_CHECKED_MS = "last_checked_time_ms"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isNotificationsEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ENABLED, true)

    fun setNotificationsEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun getLastSeenMaxRow(context: Context): Int =
        prefs(context).getInt(KEY_LAST_MAX_ROW, 0)

    fun setLastSeenMaxRow(context: Context, row: Int) {
        prefs(context).edit().putInt(KEY_LAST_MAX_ROW, row).apply()
    }

    fun getLastCheckedTimeMs(context: Context): Long =
        prefs(context).getLong(KEY_LAST_CHECKED_MS, 0L)

    fun setLastCheckedTimeMs(context: Context, timeMs: Long) {
        prefs(context).edit().putLong(KEY_LAST_CHECKED_MS, timeMs).apply()
    }
}
