
package com.example.financeapp.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.financeapp.domain.Transaction

@Suppress("FunctionName", "LongMethod")
@Composable
fun HistoryScreen(state: HistoryState, onRetry: () -> Unit, onAddTransaction: () -> Unit) {
    when (state) {
        HistoryState.Loading -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                CircularProgressIndicator()
                Text(
                    text = "Загрузка истории...",
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        }

        HistoryState.LoadFailed -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("Не удалось загрузить историю операций")

                Button(
                    onClick = onRetry,
                    modifier = Modifier.padding(top = 12.dp),
                ) {
                    Text("Повторить")
                }
            }
        }

        is HistoryState.Ready -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
            ) {
                Text(
                    text = "Баланс: ${state.balance} ₽",
                    style = MaterialTheme.typography.headlineSmall,
                )

                Button(
                    onClick = onAddTransaction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                ) {
                    Text("Добавить операцию")
                }

                if (state.transactions.isEmpty()) {
                    Text(
                        text = "Операций пока нет",
                        modifier = Modifier.padding(top = 16.dp),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(
                            items = state.transactions,
                            key = { transaction -> transaction.id },
                        ) { transaction ->
                            TransactionItem(transaction)
                        }
                    }
                }
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun TransactionItem(transaction: Transaction) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
    ) {
        Text(
            text = transaction.description,
            style = MaterialTheme.typography.titleMedium,
        )

        Text(
            text = "${transaction.signedAmount} ₽",
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
