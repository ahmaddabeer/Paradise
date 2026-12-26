package com.example.paradise.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.paradise.modal.StockItem
import com.example.paradise.presentation.ui_component.ListCard
import com.example.paradise.presentation.ui_component.ScreenHeader
import com.example.paradise.presentation.viewmodel.StockViewModel
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.AlertTriangle
import dev.seyfarth.tablericons.outlined.Minus
import dev.seyfarth.tablericons.outlined.Plus

@Composable
fun StockScreen(modifier: Modifier = Modifier, vm: StockViewModel = hiltViewModel()) {
    val items by vm.items.collectAsState()
    val low by vm.lowStock.collectAsState()
    var showAdd by remember { mutableStateOf(false) }

    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader("Stock", subtitle = "${items.size} cheezein")
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (low.isNotEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(TablerIcons.Outlined.AlertTriangle, null, tint = MaterialTheme.colorScheme.onErrorContainer)
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    "Kam stock: " + low.joinToString { it.name },
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                }
                items(items, key = { it.id }) { row ->
                    val max = maxOf(row.quantity, row.lowLimit * 4, 1L)
                    ListCard {
                        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(row.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        if (row.isLow) "Kam hai, mangwao" else "Theek hai",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (row.isLow) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(onClick = { if (row.quantity > 0) vm.stockOut(row.id, 1) }) {
                                    Icon(TablerIcons.Outlined.Minus, "Kam karo", Modifier.size(20.dp))
                                }
                                Text("${row.quantity} ${row.unit}", Modifier.widthIn(min = 64.dp), fontWeight = FontWeight.SemiBold)
                                IconButton(onClick = { vm.stockIn(row.id, 1, 0) }) {
                                    Icon(TablerIcons.Outlined.Plus, "Badhao", Modifier.size(20.dp))
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { (row.quantity.toFloat() / max).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(6.dp),
                                color = if (row.isLow) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            )
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { showAdd = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
        ) { Icon(TablerIcons.Outlined.Plus, "Nayi cheez") }
    }

    if (showAdd) {
        AddStockDialog(
            onDismiss = { showAdd = false },
            onSave = { vm.add(it.name,it.unit,it.quantity,it.lowLimit); showAdd = false },
        )
    }
}

@Composable
private fun AddStockDialog(onDismiss: () -> Unit, onSave: (StockItem) -> Unit) {
    var name by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("kg") }
    var qty by remember { mutableStateOf("") }
    var limit by remember { mutableStateOf("") }
    val num = KeyboardOptions(keyboardType = KeyboardType.Number)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nayi cheez") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Naam") }, singleLine = true)
                OutlinedTextField(unit, { unit = it }, label = { Text("Unit (kg, L, pcs)") }, singleLine = true)
                OutlinedTextField(qty, { qty = it.filter(Char::isDigit) }, label = { Text("Abhi kitna hai") }, singleLine = true, keyboardOptions = num)
                OutlinedTextField(limit, { limit = it.filter(Char::isDigit) }, label = { Text("Kam limit") }, singleLine = true, keyboardOptions = num)
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) onSave(
                    StockItem(
                        name = name.trim(),
                        unit = unit.trim(),
                        quantity = qty.toLongOrNull() ?: 0,
                        lowLimit = limit.toLongOrNull() ?: 0,
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}