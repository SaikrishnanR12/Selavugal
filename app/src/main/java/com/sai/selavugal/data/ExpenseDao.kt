package com.sai.selavugal.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY createdAt ASC")
    fun getAll(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses ORDER BY createdAt ASC")
    suspend fun getAllOnce(): List<Expense>

    @Insert
    suspend fun insert(expense: Expense)

    @Delete
    suspend fun delete(expense: Expense)
}
