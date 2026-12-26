package com.example.paradise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.paradise.core.asState
import com.example.paradise.data.repository.MenuRepository
import com.example.paradise.modal.MenuItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class MenuViewModel @Inject constructor(private val repo: MenuRepository) : ViewModel() {

    val items = repo.observeAll()
        .map { list -> list.filter { it.active }.sortedBy { it.name.lowercase() } }
        .asState(viewModelScope, emptyList())

    fun add(name: String, category: String, price: Long, isCoffee: Boolean) {
        repo.add(MenuItem(name = name.trim(), category = category, price = price, isCoffee = isCoffee))
    }

    fun update(item: MenuItem) = repo.update(item)

    /** Delete ki jagah band kiya jata hai, taaki purane bills ka hisaab na bigde. */
    fun delete(item: MenuItem) = repo.update(item.copy(active = false))
}