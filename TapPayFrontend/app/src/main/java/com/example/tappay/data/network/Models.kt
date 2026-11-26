package com.example.tappay.data.network

import java.math.BigDecimal

data class LoginRequest(val phoneNumber: String, val password: String)
data class RegisterUserRequest(val name: String, val phoneNumber: String, val role: String = "CUSTOMER", val password: String)
data class AuthResponse(val userId: String, val name: String, val phoneNumber: String, val role: String, val token: String?, val message: String?)
data class WalletResponse(val userId: String, val availableBalance: BigDecimal, val offlineLimit: BigDecimal, val offlineUsed: BigDecimal)
data class RegisterDeviceRequest(val deviceIdentifier: String, val publicKey: String, val keyAlgorithm: String = "EC")
data class DeviceResponse(val deviceId: String, val userId: String, val active: Boolean, val registeredAt: String?, val lastSeenAt: String?)
data class CreateTransactionRequest(val txId: String, val senderId: String, val receiverId: String, val senderDeviceId: String, val amount: BigDecimal, val currency: String, val nonce: String, val timestamp: Long, val signature: String)
data class TransactionResponse(val txId: String, val senderId: String, val receiverId: String, val amount: BigDecimal, val currency: String, val status: String, val receivedAt: String?, val settledAt: String?, val rejectionReason: String?)
data class TransactionSyncItem(val txId: String, val senderId: String, val receiverId: String, val amount: BigDecimal, val currency: String, val nonce: String, val timestamp: Long, val signature: String)
data class SyncTransactionsRequest(val deviceId: String, val transactions: List<TransactionSyncItem>)
data class TransactionSyncResult(val txId: String, val status: String, val rejectionReason: String?, val settlementReference: String?)
data class SyncTransactionsResponse(val batchId: String, val results: List<TransactionSyncResult>)
data class AdminDashboardResponse(val totalUsers: Long, val totalDevices: Long, val totalTransactions: Long, val settledTransactions: Long, val rejectedTransactions: Long)
