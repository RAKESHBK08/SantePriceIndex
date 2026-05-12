package com.example.santepriceindex.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.santepriceindex.data.Category
import com.example.santepriceindex.data.MarketItem
import com.example.santepriceindex.ui.components.*
import com.example.santepriceindex.ui.theme.*
import com.example.santepriceindex.viewmodel.PriceViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PriceWatchScreen(vm: PriceViewModel) {
    val state by vm.uiState.collectAsState()
    val items  = vm.getFilteredItems()
    var detailItem by remember { mutableStateOf<MarketItem?>(null) }
    val c = appColors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
    ) {
        // ── App bar ──────────────────────────────────────────────────
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Sante Market", style = MaterialTheme.typography.displayLarge.copy(fontSize = 22.sp, color = c.textPrimary))
                if (state.lastUpdated > 0L) {
                    val fmt = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
                    Text("Updated ${fmt.format(Date(state.lastUpdated))}", style = MaterialTheme.typography.labelSmall.copy(color = c.textSecondary))
                }
            }
            IconButton(onClick = { vm.refreshPrices() }) {
                if (state.isRefreshing) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = c.primary, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Filled.Refresh, "Refresh", tint = c.primary)
                }
            }
        }

        // ── Search ───────────────────────────────────────────────────
        OutlinedTextField(
            value         = state.searchQuery,
            onValueChange = { vm.updateSearchQuery(it) },
            placeholder   = { Text("Search items…", color = c.textSecondary) },
            leadingIcon   = { Icon(Icons.Filled.Search, null, tint = c.textSecondary) },
            singleLine    = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor   = c.primary,
                unfocusedBorderColor = c.border,
                cursorColor          = c.primary,
                focusedTextColor     = c.textPrimary,
                unfocusedTextColor   = c.textPrimary,
                focusedContainerColor   = c.surfaceVariant,
                unfocusedContainerColor = c.surfaceVariant
            ),
            shape    = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(12.dp))

        // ── Category chips ───────────────────────────────────────────
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CategoryChip(label = "All", emoji = "🛒", selected = state.selectedCategory == null) { vm.selectCategory(null) }
            Category.entries.forEach { cat ->
                CategoryChip(label = cat.label, emoji = cat.emoji, selected = state.selectedCategory == cat) { vm.selectCategory(cat) }
            }
        }

        Spacer(Modifier.height(12.dp))

        // ── Grid ─────────────────────────────────────────────────────
        LazyVerticalGrid(
            columns              = GridCells.Fixed(2),
            modifier             = Modifier.fillMaxSize(),
            contentPadding       = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement  = Arrangement.spacedBy(10.dp)
        ) {
            items(items) { item ->
                PriceCard(
                    item        = item,
                    chartPoints = vm.getChartPoints(item),
                    onClick     = { detailItem = item }
                )
            }
            item(span = { GridItemSpan(2) }) { Spacer(Modifier.height(12.dp)) }
        }
    }

    // ── Detail dialog ────────────────────────────────────────────────
    detailItem?.let { item ->
        ItemDetailDialog(
            item         = item,
            vm           = vm,
            onDismiss    = { detailItem = null }
        )
    }
}

@Composable
private fun CategoryChip(label: String, emoji: String, selected: Boolean, onClick: () -> Unit) {
    val c = appColors
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) c.primary else c.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("$emoji $label", style = MaterialTheme.typography.labelSmall.copy(color = if (selected) c.background else c.textSecondary, fontWeight = FontWeight.SemiBold))
    }
}

@Composable
private fun ItemDetailDialog(item: MarketItem, vm: PriceViewModel, onDismiss: () -> Unit) {
    val state  by vm.uiState.collectAsState()
    val points  = vm.getChartPoints(item)
    val sign    = if (item.isUp) "▲" else "▼"
    val c = appColors
    val color   = if (item.isUp) c.primary else c.negative

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(c.surface)
                .padding(20.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(item.imageEmoji, fontSize = 32.sp)
                Column {
                    Text(item.name, style = MaterialTheme.typography.headlineMedium.copy(color = c.textPrimary))
                    Text(item.unit, style = MaterialTheme.typography.labelSmall.copy(color = c.textSecondary))
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text("₹${"%.2f".format(item.currentPrice)}", style = MaterialTheme.typography.displayLarge.copy(color = c.textPrimary))
                Text("$sign ${"%.2f".format(kotlin.math.abs(item.priceChange))} (${"%.1f".format(kotlin.math.abs(item.priceChangePercent))}%)",
                    style = MaterialTheme.typography.bodyMedium.copy(color = color))
            }
            Spacer(Modifier.height(16.dp))
            TimeScaleSelector(selected = state.selectedTimeScale, onSelect = { vm.selectTimeScale(it) })
            Spacer(Modifier.height(12.dp))
            PriceChartLarge(points = points, isPositive = item.isUp)
            Spacer(Modifier.height(16.dp))
            // Stats row
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                if (points.isNotEmpty()) {
                    StatBox("High", "₹${"%.0f".format(points.maxOf { it.price })}")
                    StatBox("Low",  "₹${"%.0f".format(points.minOf { it.price })}")
                    StatBox("Open", "₹${"%.0f".format(points.first().price)}")
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = c.primary)) {
                Text("Close", color = c.background)
            }
        }
    }
}

@Composable
private fun StatBox(label: String, value: String) {
    val c = appColors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = c.textSecondary))
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = c.textPrimary))
    }
}
