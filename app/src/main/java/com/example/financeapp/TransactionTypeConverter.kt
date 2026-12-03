package com.example.financeapp

import androidx.room.TypeConverter
import com.example.financeapp.domain.TransactionType

internal class TransactionTypeConverter {
    @TypeConverter
    fun fromStoredVALUE(value: String): TransactionType = TransactionType.valueOf(value)

    @TypeConverter
    fun toStoredValue(type: TransactionType): String = type.name
}
