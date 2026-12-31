package com.example.data

import android.content.Context

/**
 * Persists the logged-in session identifier so login stays active across app restarts
 * and clears strictly when the user logs out.
 */
class SessionPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSession(userId: Long, role: UserRole) {
        prefs.edit()
            .putLong(KEY_USER_ID, userId)
            .putString(KEY_USER_ROLE, role.dbValue)
            .apply()
    }

    fun getSavedUserId(): Long = prefs.getLong(KEY_USER_ID, -1L)

    fun getSavedUserRole(): UserRole? {
        val raw = prefs.getString(KEY_USER_ROLE, null) ?: return null
        return UserRole.entries.firstOrNull { it.dbValue == raw }
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_USER_ID)
            .remove(KEY_USER_ROLE)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "smart_edu_session"
        private const val KEY_USER_ID = "active_user_id"
        private const val KEY_USER_ROLE = "active_user_role"
    }
}
