package com.example.paradise.data.repository

import com.example.paradise.modal.Expense
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepository @Inject constructor(db: FirebaseDatabase) :
    RealtimeRepository<Expense>(db, "expenses", Expense::class.java, { it.id }, { e, id -> e.copy(id = id) }, false) {

    fun observeRange(fromDay: String, toDay: String): Flow<List<Expense>> =
        observe(ref.orderByChild("dayKey").startAt(fromDay).endAt(toDay))
}