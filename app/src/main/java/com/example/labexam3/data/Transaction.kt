package com.example.labexam3.data

import java.util.Date

data class Transaction(
    val id: String,
    val title: String,
    val amount: Double,
    val category: String,
    val type: TransactionType,
    val date: Date
) 