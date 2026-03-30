package com.example.myapplication

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class AppUser(
    val name: String,
    val email: String,
    val password: String,
    val role: String
)

object UserRepository {

    private const val PREFS_NAME = "sitmatch_users"
    private const val KEY_USERS = "users_json"

    private lateinit var prefs: SharedPreferences

    private val users = mutableMapOf<String, AppUser>()

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        loadFromPrefs()
    }

    fun registerUser(name: String, email: String, password: String, role: String): Boolean {
        if (users.containsKey(email)) return false

        users[email] = AppUser(
            name = name,
            email = email,
            password = password,
            role = role
        )
        saveToPrefs()
        return true
    }

    fun getUserByEmail(email: String): AppUser? {
        return users[email]
    }

    fun getNameByEmail(email: String): String? {
        return users[email]?.name
    }

    private fun loadFromPrefs() {
        users.clear()

        val jsonStr = prefs.getString(KEY_USERS, "[]") ?: "[]"
        val arr = JSONArray(jsonStr)

        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)

            val user = AppUser(
                name = obj.optString("name", ""),
                email = obj.optString("email", ""),
                // backward compatible: old users have no password saved -> empty string
                password = obj.optString("password", ""),
                role = obj.optString("role", "")
            )

            if (user.email.isNotBlank()) {
                users[user.email] = user
            }
        }
    }

    private fun saveToPrefs() {
        val arr = JSONArray()
        users.values.forEach { u ->
            val obj = JSONObject()
            obj.put("name", u.name)
            obj.put("email", u.email)
            obj.put("password", u.password) // save password
            obj.put("role", u.role)
            arr.put(obj)
        }
        prefs.edit().putString(KEY_USERS, arr.toString()).apply()
    }
}
