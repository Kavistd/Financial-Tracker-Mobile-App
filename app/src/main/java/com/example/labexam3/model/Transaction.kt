package com.example.labexam3.model

import java.util.Date

data class Transaction(
    val id: String = System.currentTimeMillis().toString(),
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val category: String,
    val date: Date = Date(),
    val currency: String = "USD"
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as Transaction
        return id == other.id
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }
}

enum class TransactionType {
    INCOME, EXPENSE
}