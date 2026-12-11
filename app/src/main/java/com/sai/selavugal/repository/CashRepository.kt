package com.sai.selavugal.repository

import com.sai.selavugal.data.CashInflow
import com.sai.selavugal.data.CashInflowDao
import kotlinx.coroutines.flow.Flow

class CashRepository(private val dao: CashInflowDao) {
    val allInflows: Flow<List<CashInflow>> = dao.getAll()
    suspend fun addInflow(inflow: CashInflow) = dao.insert(inflow)
}
