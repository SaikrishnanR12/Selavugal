package com.sai.selavugal.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CashInflowDao {
    @Query("SELECT * FROM cash_inflows ORDER BY epochDay DESC, createdAt DESC")
    fun getAll(): Flow<List<CashInflow>>

    @Insert
    suspend fun insert(inflow: CashInflow)
}
