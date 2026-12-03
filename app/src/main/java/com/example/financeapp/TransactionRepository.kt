
package com.example.financeapp

import android.content.Context
import android.database.sqlite.SQLiteException
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.financeapp.domain.TransactionType as DomainTransactionType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.concurrent.Executors

private const val DATABASE_LOG_TAG = "TransactionDatabase"

internal class TransactionRepository(context: Context) {

    private val database = TransactionDatabase.create(context)
    private val dao = database.transactionDao()
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun load(onResult: (List<Transaction>?) -> Unit) {
        executor.execute {
            val transactions = try {
                runBlocking {
                    dao.observeAll().first().map { entity ->
                        Transaction(
                            amount = entity.amount.toInt(),
                            type = when (entity.type) {
                                DomainTransactionType.INCOME ->
                                    TransactionType.INCOME

                                DomainTransactionType.EXPENSE ->
                                    TransactionType.EXPENSE
                            },
                            description = entity.description,
                        )
                    }
                }
            } catch (error: SQLiteException) {
                Log.e(DATABASE_LOG_TAG, "Could not load transactions", error)
                null
            }

            mainHandler.post {
                onResult(transactions)
            }
        }
    }

    fun save(transaction: Transaction, onResult: (Boolean) -> Unit) {
        executor.execute {
            val saved = try {
                runBlocking {
                    dao.insert(
                        TransactionEntity(
                            amount = transaction.amount.toLong(),
                            type = DomainTransactionType.valueOf(
                                transaction.type.name,
                            ),
                            description = transaction.description,
                        ),
                    )
                }
                true
            } catch (error: SQLiteException) {
                Log.e(DATABASE_LOG_TAG, "Could not save transactions", error)
                false
            }

            mainHandler.post {
                onResult(saved)
            }
        }
    }

    fun close() {
        executor.execute(database::close)
        executor.shutdown()
    }
}
