package com.example.paradise.data.repository

import com.example.paradise.modal.StockItem
import com.example.paradise.modal.StockLog
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

@Singleton
class StockRepository @Inject constructor(db: FirebaseDatabase) :
    RealtimeRepository<StockItem>(db, "stock", StockItem::class.java, { it.id }, { s, id -> s.copy(id = id) }, true) {

    /** Naam, unit, limit badalne ke liye (quantity ko chhedta nahi). */
    fun updateDetails(id: String, name: String, unit: String, lowLimit: Long) {
        ref.child(id).updateChildren(mapOf("name" to name, "unit" to unit, "lowLimit" to lowLimit))
    }

    /** delta > 0: maal aaya, delta < 0: use hua. */
    fun changeStock(stockId: String, delta: Long, cost: Long = 0) {
        val logKey = db.getReference("stockLogs").push().key!!
        val log = StockLog(
            id = logKey, stockId = stockId, type = if (delta >= 0) "IN" else "OUT",
            quantity = abs(delta), cost = cost, createdAt = System.currentTimeMillis(),
        )
        db.reference.updateChildren(
            mapOf(
                "stock/$stockId/quantity" to ServerValue.increment(delta),
                "stockLogs/$logKey" to log,
            )
        )
    }
}