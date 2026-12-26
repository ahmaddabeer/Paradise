@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.paradise.presentation.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.paradise.modal.Customer
import com.example.paradise.modal.UdhaarEntry
import com.example.paradise.presentation.ui_component.ListCard
import com.example.paradise.presentation.ui_component.ScreenHeader
import com.example.paradise.presentation.ui_component.rupee
import com.example.paradise.presentation.viewmodel.UdhaarViewModel
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Edit
import dev.seyfarth.tablericons.outlined.Plus
import dev.seyfarth.tablericons.outlined.Trash
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun UdhaarScreen(modifier: Modifier = Modifier, vm: UdhaarViewModel = hiltViewModel()) {
    val customers by vm.customers.collectAsState()
    val totalDue by vm.totalDue.collectAsState()
    val error by vm.error.collectAsState()

    var selectedId by remember { mutableStateOf<String?>(null) }
    var receiveId by remember { mutableStateOf<String?>(null) }
    var showEdit by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }

    val selected = customers.firstOrNull { it.id == selectedId }
    val receiveCustomer = customers.firstOrNull { it.id == receiveId }

    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader("Udhaar khata", subtitle = "${customers.size} log")
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Card(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Text("Total baaki", color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text(
                                totalDue.rupee(),
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
                items(customers, key = { it.id }) { c ->
                    ListCard {
                        Row(
                            Modifier
                                .clickable { vm.clearError(); selectedId = c.id }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.size(42.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        c.name.take(1).uppercase(),
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(c.name, style = MaterialTheme.typography.titleMedium)
                                Text(c.phone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    c.balance.rupee(),
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (c.balance > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                                )
                                if (c.balance > 0) {
                                    TextButton(
                                        onClick = { vm.clearError(); receiveId = c.id },
                                        contentPadding = PaddingValues(0.dp),
                                    ) { Text("Paisa mila") }
                                }
                            }
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { showAdd = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
        ) { Icon(TablerIcons.Outlined.Plus, "Naya customer") }
    }

    // ---------- Customer ka poora hisaab ----------
    if (selected != null) {
        val history by remember(selected.id) { vm.history(selected.id) }.collectAsState(emptyList())
        ModalBottomSheet(
            onDismissRequest = { vm.clearError(); selectedId = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            CustomerSheetContent(
                customer = selected,
                history = history,
                error = error,
                onReceive = { vm.clearError(); receiveId = selected.id },
                onEdit = { showEdit = true },
                onDelete = { showDelete = true },
            )
        }
    }

    receiveCustomer?.let { c ->
        AmountDialog(
            title = "${c.name} se paisa mila",
            error = error,
            onDismiss = { vm.clearError(); receiveId = null },
            onSave = { amt -> if (vm.receivePayment(c, amt)) receiveId = null },
        )
    }

    if (showEdit && selected != null) {
        EditCustomerDialog(
            initial = selected,
            onDismiss = { showEdit = false },
            onSave = { name, phone -> vm.updateInfo(selected.id, name, phone); showEdit = false },
        )
    }

    if (showDelete && selected != null) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("${selected.name} ko delete karein?") },
            text = { Text("Ye customer list se hat jaayega.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteCustomer(selected)
                    showDelete = false
                    selectedId = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("Cancel") } },
        )
    }

    if (showAdd) {
        AddCustomerDialog(
            onDismiss = { showAdd = false },
            onSave = { name, phone, due -> vm.addCustomer(name, phone, due); showAdd = false },
        )
    }
}

@Composable
private fun CustomerSheetContent(
    customer: Customer,
    history: List<UdhaarEntry>,
    error: String?,
    onReceive: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    val given = history.filter { it.type == "GIVEN" }.sumOf { it.amount }
    val received = history.filter { it.type == "RECEIVED" }.sumOf { it.amount }

    Column(
        Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.85f)
            .padding(horizontal = 16.dp),
    ) {
        Text(customer.name, style = MaterialTheme.typography.titleLarge)
        Text(
            customer.phone,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniStat("Kul udhaar", given.rupee(), Modifier.weight(1f))
            MiniStat("Kul mila", received.rupee(), Modifier.weight(1f))
            MiniStat("Baaki", customer.balance.rupee(), Modifier.weight(1f))
        }

        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(12.dp))
        if (customer.balance > 0) {
            Button(
                onClick = onReceive,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
            ) { Text("Paisa mila") }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(TablerIcons.Outlined.Edit, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Edit")
                }
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(TablerIcons.Outlined.Trash, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(8.dp))
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("Hisaab ki history", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            if (history.isEmpty()) {
                item {
                    Text("Abhi koi entry nahi", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(history, key = { it.id }) { e ->
                val isReceived = e.type == "RECEIVED"
                val label = when {
                    isReceived -> "Paisa mila"
                    e.billId != null -> "Bill se udhaar"
                    else -> "Purana udhaar"
                }
                ListCard {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(label, style = MaterialTheme.typography.titleSmall)
                            Text(
                                dateFmt.format(e.createdAt),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            (if (isReceived) "- " else "+ ") + e.amount.rupee(),
                            fontWeight = FontWeight.SemiBold,
                            color = if (isReceived) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun AmountDialog(title: String, error: String?, onDismiss: () -> Unit, onSave: (Long) -> Unit) {
    var amount by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    amount, { amount = it.filter(Char::isDigit) },
                    label = { Text("Amount (₹)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(onClick = { amount.toLongOrNull()?.takeIf { it > 0 }?.let(onSave) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun EditCustomerDialog(initial: Customer, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var name by remember { mutableStateOf(initial.name) }
    var phone by remember { mutableStateOf(initial.phone) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Customer edit karo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Naam") }, singleLine = true)
                OutlinedTextField(
                    phone, { phone = it.filter(Char::isDigit) },
                    label = { Text("Phone") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                )
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onSave(name.trim(), phone) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun AddCustomerDialog(onDismiss: () -> Unit, onSave: (String, String, Long) -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var due by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Naya customer") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Naam") }, singleLine = true)
                OutlinedTextField(
                    phone, { phone = it.filter(Char::isDigit) },
                    label = { Text("Phone") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                )
                OutlinedTextField(
                    due, { due = it.filter(Char::isDigit) },
                    label = { Text("Purana udhaar (₹)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) onSave(name.trim(), phone, due.toLongOrNull() ?: 0L)
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}