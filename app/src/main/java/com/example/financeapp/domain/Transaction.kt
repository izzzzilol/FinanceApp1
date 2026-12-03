
package com.example.financeapp.domain

data class Transaction(
    val id: Long,
    val amount: Long,
    val type: TransactionType,
    val description: String,
) {
    val signedAmount: Long
        get() = when (type) {
            TransactionType.INCOME -> amount
            TransactionType.EXPENSE -> -amount
        }
}

enum class TransactionType {
    INCOME,
    EXPENSE,
}
