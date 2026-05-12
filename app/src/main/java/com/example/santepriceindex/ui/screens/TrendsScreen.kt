package com.example.santepriceindex.ui.screens

import androidx.compose.foundation.background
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
import com.example.santepriceindex.ui.components.*
import com.example.santepriceindex.ui.theme.*
import com.example.santepriceindex.viewmodel.PriceViewModel

@Composable
fun TrendsScreen(vm: PriceViewModel) {
    val state by vm.uiState.collectAsState()
    val all    = state.items
    val c      = appColors

    val gainers = all.sortedByDescending { it.priceChangePercent }.take(10)
    val losers  = all.sortedBy { it.priceChangePercent }.take(10)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
    ) {
        // Header
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Price Trends", style = MaterialTheme.typography.headlineMedium.copy(color = c.textPrimary))
            TimeScaleSelector(selected = state.selectedTimeScale, onSelect = { vm.selectTimeScale(it) })
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SectionHeader("🚀 Top Gainers", c.primary)
            }
            items(gainers) { item ->
                TrendRow(item = item, chartPoints = vm.getChartPoints(item))
            }
            item {
                Spacer(Modifier.height(8.dp))
                SectionHeader("📉 Top Losers", c.negative)
            }
            items(losers) { item ->
                TrendRow(item = item, chartPoints = vm.getChartPoints(item))
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SectionHeader(title: String, color: androidx.compose.ui.graphics.Color) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = color)
    )
}

@Composable
private fun TrendRow(item: com.example.santepriceindex.data.MarketItem, chartPoints: List<com.example.santepriceindex.data.PricePoint>) {
    val c      = appColors
    val color  = if (item.isUp) c.primary else c.negative
    val sign   = if (item.isUp) "▲" else "▼"
    val pct    = "$sign ${"%.2f".format(kotlin.math.abs(item.priceChangePercent))}%"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(c.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: emoji + name
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            Text(item.imageEmoji, fontSize = 20.sp)
            Column {
                Text(item.name, style = MaterialTheme.typography.bodyMedium.copy(color = c.textPrimary, fontWeight = FontWeight.SemiBold), maxLines = 1)
                Text(item.category.label, style = MaterialTheme.typography.labelSmall.copy(color = c.textSecondary))
            }
        }
        // Middle: mini chart
        Box(modifier = Modifier.width(80.dp)) {
            PriceChart(points = chartPoints, isPositive = item.isUp, modifier = Modifier.height(40.dp))
        }
        // Right: price + pct
        Column(horizontalAlignment = Alignment.End) {
            Text("₹${"%.0f".format(item.currentPrice)}", style = MaterialTheme.typography.titleMedium.copy(color = c.textPrimary, fontWeight = FontWeight.Bold))
            Text(pct, style = MaterialTheme.typography.labelSmall.copy(color = color))
        }
    }
}
