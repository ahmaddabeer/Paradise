package com.example.paradise.modal

data class Bill(
    val id: String = "",
    val items: List<BillItem> = emptyList(),
    val total: Long = 0,
    val paymentType: String = PaymentType.CASH,
    val customerId: String? = null,
    val dayKey: String = "",
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
    val stockUsed: Map<String, Long> = emptyMap(), // stockId -> kitna kata
)