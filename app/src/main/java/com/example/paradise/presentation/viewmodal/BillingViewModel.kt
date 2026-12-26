package com.example.paradise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.paradise.core.asState
import com.example.paradise.data.repository.BillRepository
import com.example.paradise.data.repository.CustomerRepository
import com.example.paradise.data.repository.MenuRepository
import com.example.paradise.data.repository.StockRepository
import com.example.paradise.modal.Bill
import com.example.paradise.modal.BillItem
import com.example.paradise.modal.MenuItem
import com.example.paradise.modal.PaymentType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class CartLine(val item: MenuItem, val qty: Int)

/** Max maan ke: 1 hot coffee me kitna lagta hai. Number badalne ho to sirf yahan badlo. */
private object CoffeeRecipe {
    const val COFFEE_NAME = "coffee powder"
    const val COFFEE_G = 5L

    const val MILK_NAME = "doodh"
    const val MILK_ML = 150L

    const val SUGAR_NAME = "chini"
    const val SUGAR_G = 10L
}

@HiltViewModel
class BillingViewModel @Inject constructor(
    menuRepo: MenuRepository,
    customerRepo: CustomerRepository,
    stockRepo: StockRepository,
    private val billRepo: BillRepository,
) : ViewModel() {

    val menu = menuRepo.observeAll()
        .map { list -> list.filter { it.active }.sortedBy { it.name.lowercase() } }
        .asState(viewModelScope, emptyList())

    val customers = customerRepo.observeAll()
        .map { it.sortedBy { c -> c.name.lowercase() } }
        .asState(viewModelScope, emptyList())

    // Eagerly: screen na bhi dikhe, tab bhi stock list taiyar rahe
    private val stockList = stockRepo.observeAll()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _cart = MutableStateFlow<Map<String, CartLine>>(emptyMap())
    val cart: StateFlow<Map<String, CartLine>> = _cart.asStateFlow()

    val total = _cart.map { c -> c.values.sumOf { it.item.price * it.qty } }
        .asState(viewModelScope, 0L)

    private val _payment = MutableStateFlow(PaymentType.CASH)
    val payment: StateFlow<String> = _payment.asStateFlow()

    private val _customerId = MutableStateFlow<String?>(null)
    val customerId: StateFlow<String?> = _customerId.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun setPayment(p: String) { _payment.value = p; _error.value = null }
    fun setCustomer(id: String?) { _customerId.value = id; _error.value = null }
    fun clearError() { _error.value = null }

    fun addItem(item: MenuItem) = _cart.update { c ->
        c + (item.id to CartLine(item, (c[item.id]?.qty ?: 0) + 1))
    }

    fun decrease(itemId: String) = _cart.update { c ->
        val line = c[itemId] ?: return@update c
        if (line.qty <= 1) c - itemId else c + (itemId to line.copy(qty = line.qty - 1))
    }

    fun clearCart() { _cart.value = emptyMap(); _customerId.value = null; _payment.value = PaymentType.CASH }

    /** Cart me jitne coffee cup hain, unke hisaab se stockId -> kitna kata. */
    private fun coffeeStockUsed(lines: List<CartLine>): Pair<Map<String, Long>, String?> {
        val cups = lines.filter { it.item.isCoffee }.sumOf { it.qty }.toLong()
        if (cups == 0L) return emptyMap<String, Long>() to null

        fun idOf(name: String) =
            stockList.value.firstOrNull { it.name.trim().equals(name, ignoreCase = true) }?.id

        val coffeeId = idOf(CoffeeRecipe.COFFEE_NAME)
        val milkId = idOf(CoffeeRecipe.MILK_NAME)
        val sugarId = idOf(CoffeeRecipe.SUGAR_NAME)

        val used = mutableMapOf<String, Long>()
        coffeeId?.let { used[it] = cups * CoffeeRecipe.COFFEE_G }
        milkId?.let { used[it] = cups * CoffeeRecipe.MILK_ML }
        sugarId?.let { used[it] = cups * CoffeeRecipe.SUGAR_G }

        val missing = buildList {
            if (coffeeId == null) add("Coffee powder")
            if (milkId == null) add("Doodh")
            if (sugarId == null) add("Chini")
        }
        val warning = if (missing.isEmpty()) null
        else "Bill ban gaya, par stock me ye nahi mila: ${missing.joinToString()}. Stock tab me jodo."
        return used to warning
    }

    /** true = save ho gaya. */
    fun saveBill(): Boolean {
        val lines = _cart.value.values.toList()
        if (lines.isEmpty()) { _error.value = "Cart khali hai"; return false }

        val pay = _payment.value
        val cid = _customerId.value
        if (pay == PaymentType.UDHAAR && cid == null) {
            _error.value = "Udhaar ke liye customer chuno"; return false
        }

        val (stockUsed, warning) = coffeeStockUsed(lines)

        billRepo.saveBill(
            Bill(
                items = lines.map { BillItem(it.item.name, it.item.price, it.qty.toLong()) },
                total = lines.sumOf { it.item.price * it.qty },
                paymentType = pay,
                customerId = if (pay == PaymentType.UDHAAR) cid else null,
                stockUsed = stockUsed,
            )
        )
        clearCart()
        _error.value = warning
        return true
    }
}