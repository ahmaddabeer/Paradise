package com.example.paradise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.paradise.core.asState
import com.example.paradise.data.repository.CustomerRepository
import com.example.paradise.data.repository.UdhaarRepository
import com.example.paradise.modal.Customer
import com.example.paradise.modal.UdhaarEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class UdhaarViewModel @Inject constructor(
    private val customerRepo: CustomerRepository,
    private val udhaarRepo: UdhaarRepository,
) : ViewModel() {

    val customers = customerRepo.observeAll()
        .map { it.sortedByDescending { c -> c.balance } }
        .asState(viewModelScope, emptyList())

    val totalDue = customers.map { list -> list.sumOf { it.balance } }
        .asState(viewModelScope, 0L)

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    fun clearError() { _error.value = null }

    fun addCustomer(name: String, phone: String, openingDue: Long = 0) =
        udhaarRepo.addCustomerWithOpening(name.trim(), phone, openingDue)

    fun updateInfo(id: String, name: String, phone: String) =
        customerRepo.updateInfo(id, name.trim(), phone)

    /** true = save ho gaya. Baaki se zyada amount ho to rok deta hai. */
    fun receivePayment(customer: Customer, amount: Long): Boolean {
        if (amount > customer.balance) {
            _error.value = "Baaki sirf ₹${customer.balance} hai"
            return false
        }
        udhaarRepo.receivePayment(customer.id, amount)
        _error.value = null
        return true
    }

    fun deleteCustomer(customer: Customer) {
        if (customer.balance != 0L) {
            _error.value = "Pehle baaki hisaab chukta karo, phir delete karo"
        } else customerRepo.delete(customer.id)
    }

    fun history(customerId: String): Flow<List<UdhaarEntry>> =
        udhaarRepo.observeFor(customerId).map { it.sortedByDescending { e -> e.createdAt } }
}