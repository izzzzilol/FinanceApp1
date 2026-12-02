
package com.example.financeapp.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.financeapp.domain.TransactionType

@Suppress("FunctionName", "LongMethod")
@Composable
fun EditorScreen(state: EditorState, onIntent: (EditorIntent) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = "Новая операция")

        Text(text = "Тип операции")

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = {
                    onIntent(
                        EditorIntent.TypeChanged(TransactionType.INCOME),
                    )
                },
                enabled = state.status != EditorStatus.SAVING,
            ) {
                Text(
                    if (state.type == TransactionType.INCOME) {
                        "✓ Доход"
                    } else {
                        "Доход"
                    },
                )
            }

            OutlinedButton(
                onClick = {
                    onIntent(
                        EditorIntent.TypeChanged(TransactionType.EXPENSE),
                    )
                },
                enabled = state.status != EditorStatus.SAVING,
            ) {
                Text(
                    if (state.type == TransactionType.EXPENSE) {
                        "✓ Расход"
                    } else {
                        "Расход"
                    },
                )
            }
        }

        OutlinedTextField(
            value = state.amount,
            onValueChange = {
                onIntent(EditorIntent.AmountChanged(it))
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Сумма, ₽") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
            ),
            singleLine = true,
            enabled = state.status != EditorStatus.SAVING,
        )

        OutlinedTextField(
            value = state.description,
            onValueChange = {
                onIntent(EditorIntent.DescriptionChanged(it))
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Описание") },
            singleLine = true,
            enabled = state.status != EditorStatus.SAVING,
        )

        state.error?.let { error ->
            Text(text = error)
        }

        Button(
            onClick = {
                onIntent(EditorIntent.Save)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = state.status != EditorStatus.SAVING,
        ) {
            if (state.status == EditorStatus.SAVING) {
                CircularProgressIndicator()
            } else {
                Text("Сохранить")
            }
        }

        if (state.status == EditorStatus.SAVED) {
            Text("Операция сохранена")
        }
    }
}
