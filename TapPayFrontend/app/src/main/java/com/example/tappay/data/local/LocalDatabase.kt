package com.example.tappay.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "offline_transactions")
data class LocalTransaction(
    @PrimaryKey val txId: String,
    val senderId: String,
    val receiverId: String,
    val senderDeviceId: String,
    val amount: String,
    val currency: String,
    val nonce: String,
    val timestamp: Long,
    val signature: String,
    val status: String = "PENDING_SYNC",
    val rejectionReason: String? = null
)

@Dao interface TransactionDao {
    @Query("SELECT * FROM offline_transactions ORDER BY timestamp DESC") fun observeAll(): Flow<List<LocalTransaction>>
    @Query("SELECT * FROM offline_transactions WHERE status = 'PENDING_SYNC' ORDER BY timestamp ASC") suspend fun pending(): List<LocalTransaction>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(tx: LocalTransaction)
    @Query("UPDATE offline_transactions SET status = :status, rejectionReason = :reason WHERE txId = :id") suspend fun updateStatus(id: String, status: String, reason: String?)
}

@Database(entities = [LocalTransaction::class], version = 1, exportSchema = false)
abstract class TapPayDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    companion object { @Volatile private var INSTANCE: TapPayDatabase? = null
        fun get(context: Context): TapPayDatabase = INSTANCE ?: synchronized(this) { INSTANCE ?: Room.databaseBuilder(context.applicationContext, TapPayDatabase::class.java, "tappay.db").build().also { INSTANCE = it } }
    }
}
