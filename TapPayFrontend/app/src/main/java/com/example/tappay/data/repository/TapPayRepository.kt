package com.example.tappay.data.repository

import com.example.tappay.data.local.LocalTransaction
import com.example.tappay.data.local.TransactionDao
import com.example.tappay.data.network.*
import com.example.tappay.security.CryptoManager
import java.math.BigDecimal
import java.util.UUID

class TapPayRepository(private val api: TapPayApi, private val dao: TransactionDao, private val crypto: CryptoManager) {
    suspend fun login(phone: String, password: String) = api.login(LoginRequest(phone, password))
    suspend fun register(name: String, phone: String, password: String) = api.register(RegisterUserRequest(name, phone, "CUSTOMER", password))
    suspend fun wallet(userId: String) = api.getWallet(userId)
    suspend fun registerDevice(userId: String, identifier: String) = api.registerDevice(userId, RegisterDeviceRequest(identifier, crypto.publicKeyBase64()))
    suspend fun device(id: String) = api.getDevice(id)
    suspend fun deactivateDevice(id: String) = api.deactivateDevice(id)
    fun observeLocal() = dao.observeAll()
    suspend fun createOfflinePayment(senderId: String, receiverId: String, senderDeviceId: String, amount: BigDecimal): LocalTransaction {
        val txId = UUID.randomUUID().toString(); val nonce = UUID.randomUUID().toString(); val timestamp = System.currentTimeMillis()
        val payload = "$txId|$senderId|$receiverId|$amount|INR|$nonce|$timestamp"
        val signature = crypto.sign(payload)
        return LocalTransaction(txId, senderId, receiverId, senderDeviceId, amount.toPlainString(), "INR", nonce, timestamp, signature).also { dao.insert(it) }
    }
    suspend fun createOnlinePayment(tx: LocalTransaction) = api.createTransaction(CreateTransactionRequest(tx.txId, tx.senderId, tx.receiverId, tx.senderDeviceId, tx.amount.toBigDecimal(), tx.currency, tx.nonce, tx.timestamp, tx.signature))
    suspend fun syncPending(deviceId: String): SyncTransactionsResponse? {
        val pending = dao.pending(); if (pending.isEmpty()) return null
        val request = SyncTransactionsRequest(deviceId, pending.map { TransactionSyncItem(it.txId, it.senderId, it.receiverId, it.amount.toBigDecimal(), it.currency, it.nonce, it.timestamp, it.signature) })
        return api.sync(request).also { response -> response.results.forEach { r -> dao.updateStatus(r.txId, r.status, r.rejectionReason) } }
    }
    suspend fun senderTransactions(id: String) = api.senderTransactions(id)
    suspend fun receiverTransactions(id: String) = api.receiverTransactions(id)
    suspend fun adminDashboard() = api.adminDashboard()
}
