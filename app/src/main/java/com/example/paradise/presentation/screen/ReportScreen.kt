@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.paradise.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.paradise.presentation.ui_component.ListCard
import com.example.paradise.presentation.ui_component.ScreenHeader
import com.example.paradise.presentation.ui_component.StatCard
import com.example.paradise.presentation.ui_component.rupee
import com.example.paradise.presentation.viewmodel.ReportViewModel
import com.example.paradise.presentation.viewmodel.Period
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Plus



private fun Period.label() = when (this) {
    Period.AAJ -> "Aaj"
    Period.HAFTA -> "Hafta"
    Period.MAHINA -> "Mahina"
}


@Composable
fun ReportScreen(
    onAddExpense: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    vm: ReportViewModel = hiltViewModel(),
) {
    val period by vm.period.collectAsState()
    val s by vm.state.collectAsState()
    val maxCount = (s.topItems.maxOfOrNull { it.second } ?: 1L).coerceAtLeast(1L)

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ScreenHeader("Hisab", subtitle = "Sale, kharcha aur profit")
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Period.entries.forEach { p ->
                FilterChip(selected = period == p, onClick = { vm.setPeriod(p) }, label = { Text(p.label()) })
            }
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Sale", s.sale.rupee(), Modifier.weight(1f))
                StatCard("Kharcha", s.expense.rupee(), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Profit", s.profit.rupee(), Modifier.weight(1f), valueColor = MaterialTheme.colorScheme.secondary)
                StatCard("Cups", "${s.itemsSold}", Modifier.weight(1f))
            }

            ListCard {
                Row(Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    PayColumn("Cash", s.cash)
                    PayColumn("UPI", s.upi)
                    PayColumn("Udhaar", s.udhaar)
                }
            }

            Text("Item-wise bikri", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
            ListCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (s.topItems.isEmpty()) {
                        Text("Abhi koi bikri nahi", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    s.topItems.forEach { (name, count) ->
                        Column {
                            Row {
                                Text(name, Modifier.weight(1f))
                                Text("$count", fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { count.toFloat() / maxCount },
                                modifier = Modifier.fillMaxWidth().height(6.dp),
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onAddExpense,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(TablerIcons.Outlined.Plus, null, Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Kharcha add karo")
            }
            TextButton(onClick = onLogout, Modifier.align(Alignment.CenterHorizontally)) {
                Text("Logout", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun PayColumn(label: String, amount: Long) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(amount.rupee(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}