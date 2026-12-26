package com.example.paradise.data.repository

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Query
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

abstract class RealtimeRepository<T : Any>(
    protected val db: FirebaseDatabase,
    path: String,
    private val clazz: Class<T>,
    private val idOf: (T) -> String,
    private val withId: (T, String) -> T,
    keepSynced: Boolean,
) {
    protected val ref: DatabaseReference = db.getReference(path).also {
        if (keepSynced) it.keepSynced(true) // chhoti list: hamesha phone me cache rakho
    }

    protected fun observe(query: Query): Flow<List<T>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.children.mapNotNull { it.getValue(clazz) })
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        query.addValueEventListener(listener)
        awaitClose { query.removeEventListener(listener) }
    }

    fun observeAll(): Flow<List<T>> = observe(ref)

    /** Offline me bhi turant chalta hai, net aate hi server par chala jata hai. */
    fun add(item: T): String {
        val key = ref.push().key!!
        ref.child(key).setValue(withId(item, key))
        return key
    }

    fun update(item: T) { ref.child(idOf(item)).setValue(item) }

    fun delete(id: String) { ref.child(id).removeValue() }
}