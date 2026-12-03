
package com.example.financeapp.ui.editor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.domain.TransactionType
import kotlinx.coroutines.launch
import android.util.Log
import android.database.sqlite.SQLiteException

enum class EditorStatus {
    EDITING,
    SAVING,
    SAVED,
    SAVE_FAILED,
}

data class EditorState(
    val amount: String = "",
    val description: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val status: EditorStatus = EditorStatus.EDITING,
    val error: String? = null,
)

sealed interface EditorIntent {
    data class AmountChanged(val value: String) : EditorIntent
    data class DescriptionChanged(val value: String) : EditorIntent
    data class TypeChanged(val type: TransactionType) : EditorIntent
    data object Save : EditorIntent
}

class EditorViewModel(
    private val repository: TransactionRepository,
) : ViewModel() {

    var state by mutableStateOf(EditorState())
        private set

    fun onIntent(intent: EditorIntent) {
        when (intent) {
            is EditorIntent.AmountChanged -> {
                state = state.copy(
                    amount = intent.value,
                    error = null,
                    status = EditorStatus.EDITING,
                )
            }

            is EditorIntent.DescriptionChanged -> {
                state = state.copy(
                    description = intent.value,
                    error = null,
                    status = EditorStatus.EDITING,
                )
            }

            is EditorIntent.TypeChanged -> {
                state = state.copy(
                    type = intent.type,
                    error = null,
                    status = EditorStatus.EDITING,
                )
            }

            EditorIntent.Save -> save()
        }
    }

    private fun save() {
        if (state.status == EditorStatus.SAVING) return

        val amount = validateAmount(state.amount)
        val description = validateDescription(state.description)

        if (amount == null || description == null) {
            state = state.copy(
                error = when {
                    amount == null -> "Введите сумму больше нуля"
                    description == null -> "Введите описание операции"
                    else -> null
                },
            )
            return
        }

        val transaction = Transaction(
            id = 0L,
            amount = amount,
            type = state.type,
            description = description,
        )

        state = state.copy(
            status = EditorStatus.SAVING,
            error = null,
        )

        viewModelScope.launch {
            try {
                repository.add(transaction)
                state = state.copy(status = EditorStatus.SAVED)
            } catch (e: SQLiteException) {
                Log.e("EditorViewModel", "Save failed", e)
                state = state.copy(
                    status = EditorStatus.SAVE_FAILED,
                    error = "Не удалось сохранить операцию",
                )
            }
        }
    }

    private fun validateAmount(value: String): Long? {
        val amount = value.trim().toLongOrNull()
        return amount?.takeIf { it > 0 }
    }

    private fun validateDescription(value: String): String? = value.trim().takeIf { it.isNotEmpty() }
}
