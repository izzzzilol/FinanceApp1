
package com.example.financeapp.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val repository: TransactionRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<HistoryState>(
        HistoryState.Loading,
    )

    val state: StateFlow<HistoryState> = _state

    private var observeJob: Job? = null

    init {
        observeTransactions()
    }

    fun onIntent(intent: HistoryIntent) {
        when (intent) {
            HistoryIntent.Retry -> observeTransactions()
        }
    }

    private fun observeTransactions() {
        observeJob?.cancel()

        observeJob = viewModelScope.launch {
            _state.value = HistoryState.Loading

            repository.observeTransactions()
                .catch {
                    _state.value = HistoryState.LoadFailed
                }
                .collect { transactions ->
                    val balance = transactions.sumOf(
                        Transaction::signedAmount,
                    )

                    _state.value = HistoryState.Ready(
                        transactions = transactions,
                        balance = balance,
                    )
                }
        }
    }
}
