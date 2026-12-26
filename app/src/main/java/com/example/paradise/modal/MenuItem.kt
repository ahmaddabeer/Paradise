package com.example.paradise.modal

data class MenuItem(
    val id: String = "",
    val name: String = "",
    val category: String = "",
    val price: Long = 0,
    val active: Boolean = true,
    val isCoffee: Boolean = false, // true ho to bikne par coffee/doodh/chini kategi
)