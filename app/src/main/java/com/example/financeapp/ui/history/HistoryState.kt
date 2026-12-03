
package com.example.financeapp.ui.history

import com.example.financeapp.domain.Transaction

sealed interface HistoryState {

    data object Loading : HistoryState

    data class Ready(
        val transactions: List<Transaction>,
        val balance: Long,
    ) : HistoryState

    data object LoadFailed : HistoryState
}

sealed interface HistoryIntent {

    data object Retry : HistoryIntent
}
