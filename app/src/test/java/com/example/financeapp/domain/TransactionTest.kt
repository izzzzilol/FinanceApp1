
package com.example.financeapp.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionTest {

    @Test
    fun incomeHasPositiveSignedAmount() {
        val transaction = Transaction(
            id = 1L,
            amount = 1000L,
            type = TransactionType.INCOME,
            description = "Зарплата",
        )

        assertEquals(1000L, transaction.signedAmount)
    }

    @Test
    fun expenseHasNegativeSignedAmount() {
        val transaction = Transaction(
            id = 2L,
            amount = 500L,
            type = TransactionType.EXPENSE,
            description = "Покупка",
        )

        assertEquals(-500L, transaction.signedAmount)
    }

    @Test
    fun balanceSupportsLargeLongValues() {
        val transactions = listOf(
            Transaction(
                id = 1L,
                amount = 4_294_967_293L,
                type = TransactionType.INCOME,
                description = "Большой доход",
            ),
        )

        val balance = transactions.sumOf(Transaction::signedAmount)

        assertEquals(4_294_967_293L, balance)
    }
}
