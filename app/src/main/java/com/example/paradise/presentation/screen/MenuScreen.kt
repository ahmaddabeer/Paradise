@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.paradise.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.example.paradise.modal.MenuItem
import com.example.paradise.presentation.ui_component.ListCard
import com.example.paradise.presentation.ui_component.ScreenHeader
import com.example.paradise.presentation.ui_component.rupee
import com.example.paradise.presentation.viewmodel.MenuViewModel
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Burger
import dev.seyfarth.tablericons.outlined.Coffee
import dev.seyfarth.tablericons.outlined.Cookie
import dev.seyfarth.tablericons.outlined.Edit
import dev.seyfarth.tablericons.outlined.Plus
import dev.seyfarth.tablericons.outlined.Search
import dev.seyfarth.tablericons.outlined.Smoking

private val categories = listOf("Hot-Drink", "Snacks", "Smoking", "Cookies")

@Composable
fun MenuScreen(modifier: Modifier = Modifier, vm: MenuViewModel = hiltViewModel()) {
    val items by vm.items.collectAsState()
    var query by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<MenuItem?>(null) }
    val filtered = items.filter { it.name.contains(query, ignoreCase = true) }

    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader("Menu", subtitle = "${items.size} items")
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text("Item dhundo") },
                leadingIcon = { Icon(TablerIcons.Outlined.Search, null, Modifier.size(20.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
            )
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(filtered, key = { it.id }) { row ->
                    ListCard {
                        Row(
                            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    val icon = when (row.category) {
                                        "Snacks" -> TablerIcons.Outlined.Burger
                                        "Smoking" -> TablerIcons.Outlined.Smoking
                                        "Cookies" -> TablerIcons.Outlined.Cookie
                                        else -> TablerIcons.Outlined.Coffee // Hot-Drink aur purani categories
                                    }
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(row.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    row.category,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(row.price.rupee(), fontWeight = FontWeight.SemiBold)
                            IconButton(onClick = { editing = row; showDialog = true }) {
                                Icon(TablerIcons.Outlined.Edit, "Edit", Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { editing = null; showDialog = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
        ) { Icon(TablerIcons.Outlined.Plus, "Naya item") }
    }

    if (showDialog) {
        ItemDialog(
            initial = editing,
            onDismiss = { showDialog = false },
            onSave = { name, category, price, isCoffee ->
                val old = editing
                if (old == null) vm.add(name, category, price, isCoffee)
                else vm.update(old.copy(name = name, category = category, price = price, isCoffee = isCoffee))
                showDialog = false
            },
            onDelete = { editing?.let(vm::delete); showDialog = false },
        )
    }
}

@Composable
private fun ItemDialog(
    initial: MenuItem?,
    onDismiss: () -> Unit,
    onSave: (String, String, Long, Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var price by remember { mutableStateOf(initial?.price?.toString() ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: categories.first()) }
    var isCoffee by remember { mutableStateOf(initial?.isCoffee ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Naya item" else "Item edit karo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Naam") }, singleLine = true)
                OutlinedTextField(
                    price, { price = it.filter(Char::isDigit) },
                    label = { Text("Price (₹)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { c ->
                        FilterChip(category == c, { category = c }, label = { Text(c) })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Ye coffee hai (stock kategi)", Modifier.weight(1f))
                    Switch(checked = isCoffee, onCheckedChange = { isCoffee = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val p = price.toLongOrNull()
                if (name.isNotBlank() && p != null) onSave(name.trim(), category, p, isCoffee)
            }) { Text("Save") }
        },
        dismissButton = {
            Row {
                if (initial != null) {
                    TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )
}