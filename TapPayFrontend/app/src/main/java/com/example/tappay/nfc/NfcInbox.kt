package com.example.tappay.nfc

import android.content.Context
import android.content.Intent

object NfcInbox {
    const val ACTION_PAYMENT_RECEIVED = "com.example.tappay.PAYMENT_RECEIVED"
    const val EXTRA_PAYLOAD = "payload"
    fun save(context: Context, payload: String) { context.getSharedPreferences("nfc_inbox", Context.MODE_PRIVATE).edit().putString("payload", payload).apply(); context.sendBroadcast(Intent(ACTION_PAYMENT_RECEIVED).putExtra(EXTRA_PAYLOAD, payload)) }
    fun consume(context: Context): String? = context.getSharedPreferences("nfc_inbox", Context.MODE_PRIVATE).getString("payload", null)?.also { context.getSharedPreferences("nfc_inbox", Context.MODE_PRIVATE).edit().remove("payload").apply() }
}
