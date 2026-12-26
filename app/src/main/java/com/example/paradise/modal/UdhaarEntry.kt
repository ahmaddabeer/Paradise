package com.example.paradise.modal

data class UdhaarEntry(
    val id: String = "",
    val customerId: String = "",
    val type: String = "",      // "GIVEN" ya "RECEIVED"
    val amount: Long = 0,
    val billId: String? = null,
    val createdAt: Long = 0,
)