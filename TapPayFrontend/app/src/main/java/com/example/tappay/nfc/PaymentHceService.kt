package com.example.tappay.nfc

import android.nfc.cardemulation.HostApduService
import android.os.Bundle
import java.io.ByteArrayOutputStream

class PaymentHceService : HostApduService() {
    private val buffer = ByteArrayOutputStream()
    override fun processCommandApdu(commandApdu: ByteArray?, extras: Bundle?): ByteArray {
        val c = commandApdu ?: return sw(0x6F00)
        if (c.size < 5) return sw(0x6700)
        val ins = c[1].toInt() and 0xFF
        val data = c.copyOfRange(5, c.size)
        when (ins) { 0x10 -> buffer.write(data); 0x11 -> { buffer.write(data); val payload = buffer.toByteArray().toString(Charsets.UTF_8); buffer.reset(); NfcInbox.save(this, payload); return "OK_RECEIVED".toByteArray() + sw(0x9000) } else -> return sw(0x6D00) }
        return sw(0x9000)
    }
    override fun onDeactivated(reason: Int) { buffer.reset() }
    private fun sw(value: Int) = byteArrayOf((value shr 8).toByte(), value.toByte())
}
