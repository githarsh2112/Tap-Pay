package com.example.tappay.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.tappay.data.local.TapPayDatabase
import com.example.tappay.data.network.ApiClient
import com.example.tappay.data.repository.TapPayRepository
import com.example.tappay.security.CryptoManager
import com.example.tappay.security.DeviceIdentity
import com.example.tappay.security.SessionStore

class SyncWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val session = SessionStore(applicationContext); val deviceId = DeviceIdentity(applicationContext).deviceId ?: return Result.success()
        if (!session.loggedIn) return Result.success()
        ApiClient.token = session.token
        return try { TapPayRepository(ApiClient.api, TapPayDatabase.get(applicationContext).transactionDao(), CryptoManager()).syncPending(deviceId); Result.success() } catch (_: Exception) { Result.retry() }
    }
}
