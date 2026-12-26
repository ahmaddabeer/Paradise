package com.example.paradise.data.repository

import com.example.paradise.core.DayKey
import com.example.paradise.modal.Bill
import com.example.paradise.modal.PaymentType
import com.example.paradise.modal.StockLog
import com.example.paradise.modal.UdhaarEntry
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BillRepository @Inject constructor(db: FirebaseDatabase) :
    RealtimeRepository<Bill>(db, "bills", Bill::class.java, { it.id }, { b, id -> b.copy(id = id) }, false) {

    fun observeRange(fromDay: String, toDay: String): Flow<List<Bill>> =
        observe(ref.orderByChild("dayKey").startAt(fromDay).endAt(toDay))

    fun saveBill(bill: Bill): String {
        val key = ref.push().key!!
        val now = System.currentTimeMillis()
        val saved = bill.copy(id = key, dayKey = DayKey.today(), createdAt = now, updatedAt = now)

        val updates = mutableMapOf<String, Any?>("bills/$key" to saved)
        val cid = saved.customerId
        if (saved.paymentType == PaymentType.UDHAAR && cid != null) {
            // entry ki id = bill ki id, taki delete karte waqt mil jaye
            updates["udhaarEntries/$key"] = UdhaarEntry(
                id = key, customerId = cid, type = "GIVEN",
                amount = saved.total, billId = key, createdAt = now,
            )
            updates["customers/$cid/balance"] = ServerValue.increment(saved.total)
        }
        changeStock(updates, saved.stockUsed, type = "OUT", sign = -1, now = now)
        db.reference.updateChildren(updates)
        return key
    }

    /** Bill edit nahi hota (hisaab na bigde). Galti ho to delete karke naya bill banao. */
    fun deleteBill(bill: Bill) {
        val updates = mutableMapOf<String, Any?>("bills/${bill.id}" to null)
        val cid = bill.customerId
        if (bill.paymentType == PaymentType.UDHAAR && cid != null) {
            updates["udhaarEntries/${bill.id}"] = null
            updates["customers/$cid/balance"] = ServerValue.increment(-bill.total)
        }
        // bill hata to jo material kata tha wo wapas jod do
        changeStock(updates, bill.stockUsed, type = "IN", sign = 1, now = System.currentTimeMillis())
        db.reference.updateChildren(updates)
    }

    private fun changeStock(
        updates: MutableMap<String, Any?>,
        used: Map<String, Long>,
        type: String,
        sign: Long,
        now: Long,
    ) {
        used.forEach { (stockId, qty) ->
            updates["stock/$stockId/quantity"] = ServerValue.increment(sign * qty)
            val logKey = db.getReference("stockLogs").push().key!!
            updates["stockLogs/$logKey"] = StockLog(
                id = logKey, stockId = stockId, type = type,
                quantity = qty, cost = 0, createdAt = now,
            )
        }
    }
}