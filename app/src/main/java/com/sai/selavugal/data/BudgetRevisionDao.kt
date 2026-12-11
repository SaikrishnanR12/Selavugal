package com.sai.selavugal.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetRevisionDao {
    @Query("SELECT * FROM budget_revisions ORDER BY createdAt DESC")
    fun getAll(): Flow<List<BudgetRevision>>

    @Insert
    suspend fun insert(revision: BudgetRevision)
}
