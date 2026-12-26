package com.example.paradise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.paradise.core.asState
import com.example.paradise.data.repository.StockLogRepository
import com.example.paradise.data.repository.StockRepository
import com.example.paradise.modal.StockItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class StockViewModel @Inject constructor(
    private val repo: StockRepository,
    private val logRepo: StockLogRepository,
) : ViewModel() {

    val items = repo.observeAll()
        .map { it.sortedBy { s -> s.name.lowercase() } }
        .asState(viewModelScope, emptyList())

    val lowStock = items.map { list -> list.filter { it.isLow } }
        .asState(viewModelScope, emptyList())

    fun add(name: String, unit: String, quantity: Long, lowLimit: Long) {
        val key = repo.add(StockItem(name = name.trim(), unit = unit, lowLimit = lowLimit))
        if (quantity > 0) repo.changeStock(key, quantity)
    }

    fun updateDetails(id: String, name: String, unit: String, lowLimit: Long) =
        repo.updateDetails(id, name.trim(), unit, lowLimit)

    fun delete(id: String) = repo.delete(id)

    /** Maal aaya (cost = kitne ka kharida). */
    fun stockIn(id: String, qty: Long, cost: Long = 0) = repo.changeStock(id, qty, cost)

    /** Maal use hua. */
    fun stockOut(id: String, qty: Long) = repo.changeStock(id, -qty)

    fun logs(stockId: String): Flow<List<com.example.paradise.modal.StockLog>> =
        logRepo.observeFor(stockId).map { it.sortedByDescending { l -> l.createdAt } }
}