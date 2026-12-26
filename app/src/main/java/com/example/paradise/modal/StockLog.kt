package com.example.paradise.modal

data class StockLog(
    val id: String = "",
    val stockId: String = "",
    val type: String = "",      // "IN" ya "OUT"
    val quantity: Long = 0,
    val cost: Long = 0,
    val createdAt: Long = 0,
)