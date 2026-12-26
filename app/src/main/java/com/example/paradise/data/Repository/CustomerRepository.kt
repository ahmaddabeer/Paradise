package com.example.paradise.data.repository

import com.example.paradise.modal.Customer
import com.google.firebase.database.FirebaseDatabase
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CustomerRepository @Inject constructor(db: FirebaseDatabase) :
    RealtimeRepository<Customer>(db, "customers", Customer::class.java, { it.id }, { c, id -> c.copy(id = id) }, true) {

    /** Naam aur phone badalne ke liye (balance ko nahi chhedta). */
    fun updateInfo(id: String, name: String, phone: String) {
        ref.child(id).updateChildren(mapOf("name" to name, "phone" to phone))
    }
}