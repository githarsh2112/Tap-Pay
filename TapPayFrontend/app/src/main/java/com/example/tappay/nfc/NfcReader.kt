package com.example.tappay.nfc

import android.app.Activity
import android.nfc.NfcAdapter
import android.nfc.tech.IsoDep
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class NfcReader(private val activity: Activity) {
    private var adapter: NfcAdapter? = NfcAdapter.getDefaultAdapter(activity)
    suspend fun tap(payload: String): Boolean = suspendCancellableCoroutine { cont ->
        val a = adapter ?: run { cont.resume(false); return@suspendCancellableCoroutine }
        val data = payload.toByteArray(Charsets.UTF_8)
        a.enableReaderMode(activity, { tag ->
            try {
                val iso = IsoDep.get(tag); iso.connect()
                val aid = hex("00A4040007F001020304050600")
                iso.transceive(aid)
                val chunkSize = 200
                var offset = 0
                while (offset < data.size) {
                    val end = minOf(offset + chunkSize, data.size); val last = end == data.size
                    val chunk = data.copyOfRange(offset, end); val apdu = byteArrayOf(0x00, if (last) 0x11 else 0x10, 0x00, 0x00, chunk.size.toByte()) + chunk
                    val response = iso.transceive(apdu)
                    if (last && !response.contentEquals("OK_RECEIVED".toByteArray() + byteArrayOf(0x90.toByte(),0x00.toByte()))) throw IllegalStateException("NFC receiver rejected")
                    offset = end
                }
                iso.close(); a.disableReaderMode(activity); if (cont.isActive) cont.resume(true)
            } catch (_: Exception) { runCatching { a.disableReaderMode(activity) }; if (cont.isActive) cont.resume(false) }
        }, NfcAdapter.FLAG_READER_NFC_A, null)
        cont.invokeOnCancellation { runCatching { a.disableReaderMode(activity) } }
    }
    private fun hex(s: String): ByteArray = s.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
