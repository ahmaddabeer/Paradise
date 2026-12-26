package com.example.paradise.data.repository

import com.example.paradise.modal.Customer
import com.example.paradise.modal.UdhaarEntry
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UdhaarRepository @Inject constructor(db: FirebaseDatabase) :
    RealtimeRepository<UdhaarEntry>(db, "udhaarEntries", UdhaarEntry::class.java, { it.id }, { e, id -> e.copy(id = id) }, false) {

    fun observeFor(customerId: String): Flow<List<UdhaarEntry>> =
        observe(ref.orderByChild("customerId").equalTo(customerId))

    /** "Paisa mila": entry likho aur balance ghatao, dono ek saath. */
    fun receivePayment(customerId: String, amount: Long) {
        val key = ref.push().key!!
        val entry = UdhaarEntry(
            id = key, customerId = customerId, type = "RECEIVED",
            amount = amount, createdAt = System.currentTimeMillis(),
        )
        db.reference.updateChildren(
            mapOf(
                "udhaarEntries/$key" to entry,
                "customers/$customerId/balance" to ServerValue.increment(-amount),
            )
        )
    }

    /** Naya customer. Purana udhaar ho to uski entry bhi banti hai, taaki history aur balance match karein. */
    fun addCustomerWithOpening(name: String, phone: String, openingDue: Long) {
        val cid = db.getReference("customers").push().key!!
        val updates = mutableMapOf<String, Any?>(
            "customers/$cid" to Customer(id = cid, name = name, phone = phone, balance = openingDue),
        )
        if (openingDue > 0) {
            val eid = ref.push().key!!
            updates["udhaarEntries/$eid"] = UdhaarEntry(
                id = eid, customerId = cid, type = "GIVEN",
                amount = openingDue, billId = null, createdAt = System.currentTimeMillis(),
            )
        }
        db.reference.updateChildren(updates)
    }
}