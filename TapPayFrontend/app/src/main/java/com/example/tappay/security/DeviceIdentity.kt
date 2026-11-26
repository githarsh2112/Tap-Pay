package com.example.tappay.security

import android.content.Context
import android.os.Build
import java.util.UUID

class DeviceIdentity(context: Context) {
    private val prefs = context.getSharedPreferences("tappay_device", Context.MODE_PRIVATE)
    val identifier: String get() = prefs.getString("identifier", null) ?: UUID.randomUUID().toString().also { prefs.edit().putString("identifier", it).apply() }
    var deviceId: String?
        get() = prefs.getString("deviceId", null)
        set(value) = prefs.edit().putString("deviceId", value).apply()
    val model: String get() = "${Build.MANUFACTURER} ${Build.MODEL}"
}
