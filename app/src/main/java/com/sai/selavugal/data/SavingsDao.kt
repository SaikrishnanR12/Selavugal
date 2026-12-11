package com.sai.selavugal.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingsDao {
    @Query("SELECT * FROM savings_transactions ORDER BY epochDay DESC, createdAt DESC")
    fun getAll(): Flow<List<SavingsTransaction>>

    @Query("SELECT * FROM savings_transactions ORDER BY epochDay DESC, createdAt DESC")
    suspend fun getAllOnce(): List<SavingsTransaction>

    @Insert
    suspend fun insert(transaction: SavingsTransaction)

    @Insert
    suspend fun insertAll(transactions: List<SavingsTransaction>)
}
