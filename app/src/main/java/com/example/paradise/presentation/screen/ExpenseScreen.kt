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
import com.example.paradise.modal.Expense
import com.example.paradise.presentation.ui_component.ListCard
import com.example.paradise.presentation.ui_component.ScreenHeader
import com.example.paradise.presentation.ui_component.rupee
import com.example.paradise.presentation.viewmodel.ExpenseViewModel
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.ArrowLeft
import dev.seyfarth.tablericons.outlined.Trash

private val categories = listOf("Saaman", "Bill", "Salary", "Rent", "Other")

@Composable
fun ExpenseScreen(onBack: () -> Unit, modifier: Modifier = Modifier, vm: ExpenseViewModel = hiltViewModel()) {
    val expenses by vm.today.collectAsState()
    val total by vm.total.collectAsState()

    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(categories.first()) }

    Column(modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Kharcha",
            subtitle = "Aaj ka total ${total.rupee()}",
            leading = { IconButton(onClick = onBack) { Icon(TablerIcons.Outlined.ArrowLeft, "Wapas") } },
        )
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Naya kharcha", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Kis cheez ka") }, singleLine = true)
                        OutlinedTextField(
                            amount, { amount = it.filter(Char::isDigit) }, Modifier.fillMaxWidth(),
                            label = { Text("Amount (₹)") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            categories.take(3).forEach { c -> FilterChip(category == c, { category = c }, label = { Text(c) }) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            categories.drop(3).forEach { c -> FilterChip(category == c, { category = c }, label = { Text(c) }) }
                        }
                        Button(
                            onClick = {
                                val a = amount.toLongOrNull()
                                if (name.isNotBlank() && a != null) {
                                    vm.add(name.trim(),category,a)

                                    name = ""; amount = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                        ) { Text("Save kharcha") }
                    }
                }
            }
            item { Text("Aaj ke kharche", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp)) }
            items(expenses, key = { it.id }) { e ->
                ListCard {
                    Row(Modifier.padding(start = 16.dp, top = 4.dp, bottom = 4.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(e.name, style = MaterialTheme.typography.titleMedium)
                            Text(e.category, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(e.amount.rupee(), fontWeight = FontWeight.SemiBold)
                        IconButton(onClick = { vm.delete(e.toString()) }) {
                            Icon(TablerIcons.Outlined.Trash, "Delete", Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}