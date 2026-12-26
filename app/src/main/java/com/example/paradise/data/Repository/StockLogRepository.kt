package com.example.paradise.data.repository

import com.example.paradise.modal.StockLog
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StockLogRepository @Inject constructor(db: FirebaseDatabase) :
    RealtimeRepository<StockLog>(db, "stockLogs", StockLog::class.java, { it.id }, { l, id -> l.copy(id = id) }, false) {

    fun observeFor(stockId: String): Flow<List<StockLog>> =
        observe(ref.orderByChild("stockId").equalTo(stockId))
}