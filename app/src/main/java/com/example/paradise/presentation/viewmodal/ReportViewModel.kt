package com.example.paradise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.paradise.core.DayKey
import com.example.paradise.core.asState
import com.example.paradise.data.repository.BillRepository
import com.example.paradise.data.repository.ExpenseRepository
import com.example.paradise.modal.Bill
import com.example.paradise.modal.Expense
import com.example.paradise.modal.PaymentType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject

enum class Period { AAJ, HAFTA, MAHINA }

data class ReportState(
    val sale: Long = 0, val expense: Long = 0, val itemsSold: Long = 0,
    val cash: Long = 0, val upi: Long = 0, val udhaar: Long = 0,
    val topItems: List<Pair<String, Long>> = emptyList(),
) {
    val profit: Long get() = sale - expense
}

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val billRepo: BillRepository,
    private val expenseRepo: ExpenseRepository,
) : ViewModel() {

    private val _period = MutableStateFlow(Period.AAJ)
    val period: StateFlow<Period> = _period.asStateFlow()
    fun setPeriod(p: Period) { _period.value = p }

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<ReportState> = _period.flatMapLatest { p ->
        val to = DayKey.today()
        val from = when (p) {
            Period.AAJ -> to
            Period.HAFTA -> DayKey.daysAgo(6)
            Period.MAHINA -> DayKey.monthStart()
        }
        combine(billRepo.observeRange(from, to), expenseRepo.observeRange(from, to)) { bills, exps ->
            compute(bills, exps)
        }
    }.asState(viewModelScope, ReportState())

    private fun compute(bills: List<Bill>, expenses: List<Expense>) = ReportState(
        sale = bills.sumOf { it.total },
        expense = expenses.sumOf { it.amount },
        itemsSold = bills.sumOf { b -> b.items.sumOf { it.qty } },
        cash = bills.filter { it.paymentType == PaymentType.CASH }.sumOf { it.total },
        upi = bills.filter { it.paymentType == PaymentType.UPI }.sumOf { it.total },
        udhaar = bills.filter { it.paymentType == PaymentType.UDHAAR }.sumOf { it.total },
        topItems = bills.flatMap { it.items }
            .groupBy { it.name }
            .map { (name, list) -> name to list.sumOf { it.qty } }
            .sortedByDescending { it.second }
            .take(5),
    )

    fun deleteBill(bill: Bill) = billRepo.deleteBill(bill)
}