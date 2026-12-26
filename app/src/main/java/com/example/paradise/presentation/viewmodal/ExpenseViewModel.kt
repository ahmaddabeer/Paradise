package com.example.paradise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.paradise.core.DayKey
import com.example.paradise.core.asState
import com.example.paradise.data.repository.ExpenseRepository
import com.example.paradise.modal.Expense
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class ExpenseViewModel @Inject constructor(private val repo: ExpenseRepository) : ViewModel() {

    val today = repo.observeRange(DayKey.today(), DayKey.today())
        .map { it.sortedByDescending { e -> e.createdAt } }
        .asState(viewModelScope, emptyList())

    val total = today.map { list -> list.sumOf { it.amount } }
        .asState(viewModelScope, 0L)

    fun add(name: String, category: String, amount: Long) {
        repo.add(
            Expense(
                name = name.trim(), category = category, amount = amount,
                dayKey = DayKey.today(), createdAt = System.currentTimeMillis(),
            )
        )
    }

    fun update(expense: Expense) = repo.update(expense)
    fun delete(id: String) = repo.delete(id)
}