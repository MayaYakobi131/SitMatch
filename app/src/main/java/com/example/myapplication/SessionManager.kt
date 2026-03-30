package com.example.myapplication

import android.content.Context
import android.content.SharedPreferences

object SessionManager {

    private const val PREFS_NAME = "sitmatch_session"
    private const val KEY_EMAIL = "current_email"
    private const val KEY_ROLE = "current_role"

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun login(email: String, role: String) {
        prefs.edit()
            .putString(KEY_EMAIL, email)
            .putString(KEY_ROLE, role)
            .apply()
    }

    fun logout() {
        prefs.edit()
            .remove(KEY_EMAIL)
            .remove(KEY_ROLE)
            .apply()
    }

    fun isLoggedIn(): Boolean {
        return !getEmail().isNullOrBlank() && !getRole().isNullOrBlank()
    }

    fun getEmail(): String? = prefs.getString(KEY_EMAIL, null)

    fun getRole(): String? = prefs.getString(KEY_ROLE, null)
}
