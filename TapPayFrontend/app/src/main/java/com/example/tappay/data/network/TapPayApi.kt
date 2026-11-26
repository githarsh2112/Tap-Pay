package com.example.tappay.data.network

import retrofit2.http.*
import java.math.BigDecimal

interface TapPayApi {
    @POST("api/auth/register") suspend fun register(@Body request: RegisterUserRequest): AuthResponse
    @POST("api/auth/login") suspend fun login(@Body request: LoginRequest): AuthResponse
    @POST("api/devices/user/{userId}/register") suspend fun registerDevice(@Path("userId") userId: String, @Body request: RegisterDeviceRequest): DeviceResponse
    @GET("api/devices/{deviceId}") suspend fun getDevice(@Path("deviceId") id: String): DeviceResponse
    @GET("api/devices/{deviceId}/active") suspend fun getActiveDevice(@Path("deviceId") id: String): DeviceResponse
    @PUT("api/devices/{deviceId}/deactivate") suspend fun deactivateDevice(@Path("deviceId") id: String)
    @POST("api/transactions") suspend fun createTransaction(@Body request: CreateTransactionRequest): TransactionResponse
    @GET("api/transactions/{transactionId}") suspend fun getTransaction(@Path("transactionId") id: String): TransactionResponse
    @GET("api/transactions/sender/{senderId}") suspend fun senderTransactions(@Path("senderId") id: String): List<TransactionResponse>
    @GET("api/transactions/receiver/{receiverId}") suspend fun receiverTransactions(@Path("receiverId") id: String): List<TransactionResponse>
    @GET("api/transactions/status/{status}") suspend fun statusTransactions(@Path("status") status: String): List<TransactionResponse>
    @POST("api/wallets/user/{userId}") suspend fun createWallet(@Path("userId") id: String): WalletResponse
    @GET("api/wallets/user/{userId}") suspend fun getWallet(@Path("userId") id: String): WalletResponse
    @POST("api/wallets/user/{userId}/balance/add") suspend fun addBalance(@Path("userId") id: String, @Query("amount") amount: BigDecimal): WalletResponse
    @POST("api/wallets/user/{userId}/balance/deduct") suspend fun deductBalance(@Path("userId") id: String, @Query("amount") amount: BigDecimal): WalletResponse
    @POST("api/wallets/user/{userId}/offline/reserve") suspend fun reserveOffline(@Path("userId") id: String, @Query("amount") amount: BigDecimal): WalletResponse
    @POST("api/wallets/user/{userId}/offline/release") suspend fun releaseOffline(@Path("userId") id: String, @Query("amount") amount: BigDecimal): WalletResponse
    @POST("api/sync/transactions") suspend fun sync(@Body request: SyncTransactionsRequest): SyncTransactionsResponse
    @GET("api/admin/dashboard") suspend fun adminDashboard(): AdminDashboardResponse
}
