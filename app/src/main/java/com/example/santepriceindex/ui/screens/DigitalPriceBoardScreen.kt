package com.example.santepriceindex.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.santepriceindex.data.Category
import com.example.santepriceindex.ui.theme.*
import com.example.santepriceindex.viewmodel.PriceViewModel

@Composable
fun DigitalPriceBoardScreen(vm: PriceViewModel) {
    val state by vm.uiState.collectAsState()
    val grouped = state.items.groupBy { it.category }
    val c = appColors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
    ) {
        // Header
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text("Digital Price Board", style = MaterialTheme.typography.headlineMedium.copy(color = c.textPrimary))
            Text("Sante Market — Live Prices", style = MaterialTheme.typography.labelSmall.copy(color = c.primary))
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Category.entries.forEach { cat ->
                val catItems = grouped[cat] ?: return@forEach
                item {
                    // Category header
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(cat.emoji, fontSize = 18.sp)
                        Text(cat.label, style = MaterialTheme.typography.titleMedium.copy(color = c.accent, fontWeight = FontWeight.Bold))
                    }
                }
                item {
                    // Table header
                    BoardTableHeader()
                }
                items(catItems) { item ->
                    BoardRow(
                        emoji   = item.imageEmoji,
                        name    = item.name,
                        unit    = item.unit,
                        price   = item.currentPrice,
                        change  = item.priceChange,
                        pct     = item.priceChangePercent,
                        isUp    = item.isUp
                    )
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun BoardTableHeader() {
    val c = appColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
            .background(c.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Item", style = MaterialTheme.typography.labelSmall.copy(color = c.textSecondary), modifier = Modifier.weight(2f))
        Text("Price", style = MaterialTheme.typography.labelSmall.copy(color = c.textSecondary), modifier = Modifier.weight(1f))
        Text("Change", style = MaterialTheme.typography.labelSmall.copy(color = c.textSecondary), modifier = Modifier.weight(1f))
        Text("%", style = MaterialTheme.typography.labelSmall.copy(color = c.textSecondary), modifier = Modifier.weight(0.8f))
    }
}

@Composable
private fun BoardRow(
    emoji: String, name: String, unit: String,
    price: Double, change: Double, pct: Double, isUp: Boolean
) {
    val c = appColors
    val color = if (isUp) c.primary else c.negative
    val sign  = if (isUp) "+" else ""

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 0.5.dp, color = c.border)
            .background(c.surface)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(modifier = Modifier.weight(2f), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 16.sp)
            Column {
                Text(name, style = MaterialTheme.typography.labelSmall.copy(color = c.textPrimary, fontWeight = FontWeight.Medium), maxLines = 1)
                Text(unit, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = c.textSecondary))
            }
        }
        Text("₹${"%.0f".format(price)}", style = MaterialTheme.typography.labelSmall.copy(color = c.textPrimary, fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f))
        Text("$sign${"%.1f".format(change)}", style = MaterialTheme.typography.labelSmall.copy(color = color), modifier = Modifier.weight(1f))
        Text("$sign${"%.1f".format(pct)}%", style = MaterialTheme.typography.labelSmall.copy(color = color), modifier = Modifier.weight(0.8f))
    }
}
