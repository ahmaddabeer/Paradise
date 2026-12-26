package com.example.paradise.data.repository

import com.example.paradise.modal.MenuItem
import com.google.firebase.database.FirebaseDatabase
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MenuRepository @Inject constructor(db: FirebaseDatabase) :
    RealtimeRepository<MenuItem>(db, "menu", MenuItem::class.java, { it.id }, { m, id -> m.copy(id = id) }, true)