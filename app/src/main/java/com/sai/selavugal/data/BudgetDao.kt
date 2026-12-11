package com.sai.selavugal.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Query("SELECT * FROM monthly_budgets")
    fun getAll(): Flow<List<MonthlyBudget>>

    @Query("SELECT * FROM monthly_budgets")
    suspend fun getAllOnce(): List<MonthlyBudget>

    @Query("SELECT * FROM monthly_budgets WHERE yearMonth = :yearMonth LIMIT 1")
    suspend fun findByMonth(yearMonth: String): MonthlyBudget?

    @Upsert
    suspend fun upsert(budget: MonthlyBudget)
}
