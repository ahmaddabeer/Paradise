package com.example.paradise.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.paradise.modal.MenuItem
import com.example.paradise.modal.PaymentType
import com.example.paradise.presentation.ui_component.ScreenHeader
import com.example.paradise.presentation.ui_component.rupee
import com.example.paradise.presentation.viewmodel.BillingViewModel
import com.example.paradise.presentation.viewmodel.CartLine
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Check
import dev.seyfarth.tablericons.outlined.Coffee
import dev.seyfarth.tablericons.outlined.Minus
import dev.seyfarth.tablericons.outlined.Plus

private val payments = listOf(
    PaymentType.CASH to "Cash",
    PaymentType.UPI to "UPI",
    PaymentType.UDHAAR to "Udhaar",
)

@Composable
fun BillingScreen(modifier: Modifier = Modifier, vm: BillingViewModel = hiltViewModel()) {
    val menu by vm.menu.collectAsState()
    val customers by vm.customers.collectAsState()
    val cart by vm.cart.collectAsState()
    val total by vm.total.collectAsState()
    val payment by vm.payment.collectAsState()
    val customerId by vm.customerId.collectAsState()
    val error by vm.error.collectAsState()

    var category by remember { mutableStateOf("Sab") }
    val categories = remember(menu) { listOf("Sab") + menu.map { it.category }.distinct() }
    val visible = menu.filter { category == "Sab" || it.category == category }

    Column(modifier.fillMaxSize()) {
        ScreenHeader("Naya bill", subtitle = "Item par tap karke bill me jodo")

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(categories) { c ->
                FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
            }
        }

        if (menu.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Pehle Menu me item jodo", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(visible, key = { it.id }) { item ->
                    ItemTile(item, cart[item.id]?.qty ?: 0) { vm.addItem(item) }
                }
            }
        }

        CartPanel(
            cart = cart,
            total = total,
            payment = payment,
            onPayment = vm::setPayment,
            customers = customers.map { it.id to it.name },
            customerId = customerId,
            onCustomer = vm::setCustomer,
            error = error,
            onMinus = vm::decrease,
            onPlus = { id -> menu.firstOrNull { it.id == id }?.let(vm::addItem) },
            onSave = { vm.saveBill() },
        )
    }
}

@Composable
private fun ItemTile(item: MenuItem, qty: Number, onClick: () -> Unit) {
    val selected = qty.toLong() > 0
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(TablerIcons.Outlined.Coffee, null, Modifier.size(26.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            Text(item.name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(item.price.rupee(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Box(Modifier.height(20.dp), contentAlignment = Alignment.Center) {
                if (selected) {
                    Text("x$qty", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun CartPanel(
    cart: Map<String, CartLine>,
    total: Long,
    payment: String,
    onPayment: (String) -> Unit,
    customers: List<Pair<String, String>>,
    customerId: String?,
    onCustomer: (String?) -> Unit,
    error: String?,
    onMinus: (String) -> Unit,
    onPlus: (String) -> Unit,
    onSave: () -> Unit,
) {
    Surface(tonalElevation = 3.dp, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (cart.isEmpty()) {
                Text("Cart khali hai", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Column(Modifier.heightIn(max = 120.dp).verticalScroll(rememberScrollState())) {
                    cart.entries.toList().forEach { (id, line) ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(line.item.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                            IconButton(onClick = { onMinus(id) }, Modifier.size(32.dp)) {
                                Icon(TablerIcons.Outlined.Minus, "Kam karo", Modifier.size(18.dp))
                            }
                            Text("${line.qty}", Modifier.widthIn(min = 24.dp), fontWeight = FontWeight.Medium)
                            IconButton(onClick = { onPlus(id) }, Modifier.size(32.dp)) {
                                Icon(TablerIcons.Outlined.Plus, "Badhao", Modifier.size(18.dp))
                            }
                            Text((line.item.price * line.qty).rupee(), Modifier.width(64.dp), fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                payments.forEach { (key, label) ->
                    FilterChip(selected = payment == key, onClick = { onPayment(key) }, label = { Text(label) })
                }
            }

            if (payment == PaymentType.UDHAAR) {
                if (customers.isEmpty()) {
                    Text("Udhaar tab me pehle customer jodo", color = MaterialTheme.colorScheme.error)
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(customers, key = { it.first }) { (id, name) ->
                            FilterChip(selected = customerId == id, onClick = { onCustomer(id) }, label = { Text(name) })
                        }
                    }
                }
            }

            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

            Button(
                onClick = onSave,
                enabled = cart.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(TablerIcons.Outlined.Check, null, Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Bill save karo  •  ${total.rupee()}", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}