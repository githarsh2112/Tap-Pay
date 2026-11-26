package com.example.tappay.security

import android.content.Context
import org.json.JSONObject

class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("tappay_session", Context.MODE_PRIVATE)
    fun save(userId: String, name: String, phone: String, role: String, token: String?) = prefs.edit().putString("userId", userId).putString("name", name).putString("phone", phone).putString("role", role).putString("token", token).apply()
    fun clear() = prefs.edit().clear().apply()
    val userId get() = prefs.getString("userId", null)
    val name get() = prefs.getString("name", null)
    val phone get() = prefs.getString("phone", null)
    val role get() = prefs.getString("role", null)
    val token get() = prefs.getString("token", null)
    val loggedIn get() = userId != null
}
