package com.example.paradise.modal

data class Expense(
    val id: String = "",
    val name: String = "",
    val category: String = "",
    val amount: Long = 0,
    val dayKey: String = "",
    val createdAt: Long = 0,
)