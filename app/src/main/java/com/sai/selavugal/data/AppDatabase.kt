package com.sai.selavugal.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Expense::class, MonthlyBudget::class, SavingsTransaction::class, CashInflow::class, BudgetRevision::class],
    version = 6,
    exportSchema = false
)
@androidx.room.TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun budgetDao(): BudgetDao
    abstract fun savingsDao(): SavingsDao
    abstract fun cashInflowDao(): CashInflowDao
    abstract fun budgetRevisionDao(): BudgetRevisionDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "selavugal.db"
                )
                    // New db file name (was kharcha_bahi.db) so this ships clean with the new
                    // budgets table; destructive fallback covers any future schema bumps too.
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
    }
}
