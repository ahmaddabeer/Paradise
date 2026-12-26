package com.example.paradise.modal

import com.google.firebase.database.Exclude

data class StockItem(
    val id: String = "",
    val name: String = "",
    val unit: String = "",
    val quantity: Long = 0,
    val lowLimit: Long = 0,
) {
    @get:Exclude
    val isLow: Boolean get() = quantity <= lowLimit
}