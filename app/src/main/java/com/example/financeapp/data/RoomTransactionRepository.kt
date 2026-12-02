
package com.example.financeapp.data

import android.content.Context
import com.example.financeapp.TransactionDatabase
import com.example.financeapp.TransactionEntity
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomTransactionRepository(
    context: Context,
) : TransactionRepository {

    private val database = TransactionDatabase.create(context)
    private val dao = database.transactionDao()

    override fun observeTransactions(): Flow<List<Transaction>> = dao.observeAll().map { entities ->
        entities.map(TransactionEntity::toTransaction)
    }

    override suspend fun add(transaction: Transaction) {
        dao.insert(TransactionEntity.fromTransaction(transaction))
    }

    fun close() {
        database.close()
    }
}
