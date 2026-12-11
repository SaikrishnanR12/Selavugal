package com.sai.selavugal.data

import android.content.Context

/**
 * Tracks the last calendar day (epochDay) that has already had its leftover-vs-budget
 * difference rolled into savings, so we never double-count a day and so we can "catch up"
 * on any days that were missed while the app wasn't opened.
 */
class AppPrefs(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("selavugal_prefs", Context.MODE_PRIVATE)

    var lastSavingsRolloverEpochDay: Long?
        get() = prefs.getLong(KEY_LAST_ROLLOVER, Long.MIN_VALUE).let { if (it == Long.MIN_VALUE) null else it }
        set(value) {
            prefs.edit().apply {
                if (value == null) remove(KEY_LAST_ROLLOVER) else putLong(KEY_LAST_ROLLOVER, value)
            }.apply()
        }

    companion object {
        private const val KEY_LAST_ROLLOVER = "last_savings_rollover_epoch_day"
    }
}
