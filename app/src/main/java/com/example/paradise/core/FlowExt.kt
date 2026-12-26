package com.example.paradise.core

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn

fun <T> Flow<T>.asState(scope: CoroutineScope, initial: T): StateFlow<T> =
    catch { }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), initial)