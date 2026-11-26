package com.example.tappay.security

import android.util.Base64
import java.nio.charset.StandardCharsets
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.PrivateKey
import java.security.Signature
import java.security.spec.ECGenParameterSpec

class CryptoManager {
    private val alias = "tappay-signing-key"
    private val keyStore: KeyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    fun ensureKeyPair() {
        if (keyStore.containsAlias(alias)) return
        val generator = KeyPairGenerator.getInstance("EC", "AndroidKeyStore")
        generator.initialize(ECGenParameterSpec("secp256r1"))
        generator.generateKeyPair()
    }
    fun publicKeyBase64(): String {
        ensureKeyPair()
        return Base64.encodeToString(keyStore.getCertificate(alias).publicKey.encoded, Base64.NO_WRAP)
    }
    fun sign(payload: String): String {
        ensureKeyPair()
        val privateKey = keyStore.getKey(alias, null) as PrivateKey
        return Signature.getInstance("SHA256withECDSA").apply { initSign(privateKey); update(payload.toByteArray(StandardCharsets.UTF_8)) }.sign().let { Base64.encodeToString(it, Base64.NO_WRAP) }
    }
}
