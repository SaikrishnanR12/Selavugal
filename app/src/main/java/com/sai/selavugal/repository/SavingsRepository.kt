package com.sai.selavugal.repository

import com.sai.selavugal.data.SavingsDao
import com.sai.selavugal.data.SavingsTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SavingsRepository(private val dao: SavingsDao) {
    val allTransactions: Flow<List<SavingsTransaction>> = dao.getAll()
    val balance: Flow<Double> = allTransactions.map { list -> list.sumOf { it.amount } }

    suspend fun add(transaction: SavingsTransaction) = dao.insert(transaction)
    suspend fun addAll(transactions: List<SavingsTransaction>) {
        if (transactions.isNotEmpty()) dao.insertAll(transactions)
    }
    suspend fun currentBalanceOnce(): Double = dao.getAllOnce().sumOf { it.amount }
}
