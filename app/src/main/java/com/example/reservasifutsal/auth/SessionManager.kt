package com.example.reservasifutsal.auth

import android.content.Context

object SessionManager {
    private const val PREF_NAME = "reservasi_futsal_session"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_NAME = "name"
    private const val KEY_EMAIL = "email"
    private const val KEY_ROLE = "role"

    fun saveSession(context: Context, user: UserSession) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putInt(KEY_USER_ID, user.userId ?: -1)
            .putString(KEY_NAME, user.name)
            .putString(KEY_EMAIL, user.email)
            .putString(KEY_ROLE, user.role)
            .apply()
    }

    fun getSession(context: Context): UserSession? {
        val pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        if (!pref.getBoolean(KEY_IS_LOGGED_IN, false)) return null

        val userId = pref.getInt(KEY_USER_ID, -1).takeIf { it != -1 }
        val name = pref.getString(KEY_NAME, "").orEmpty()
        val email = pref.getString(KEY_EMAIL, "").orEmpty()
        val role = pref.getString(KEY_ROLE, "").orEmpty()

        return UserSession(
            userId = userId,
            name = name,
            email = email,
            role = role
        )
    }

    fun isLoggedIn(context: Context): Boolean = getSession(context) != null

    fun clearSession(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
