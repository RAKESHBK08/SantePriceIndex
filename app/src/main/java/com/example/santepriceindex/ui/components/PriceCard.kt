package com.example.santepriceindex.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.santepriceindex.data.MarketItem
import com.example.santepriceindex.data.PricePoint
import com.example.santepriceindex.ui.theme.*

@Composable
fun PriceCard(
    item: MarketItem,
    chartPoints: List<PricePoint>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = appColors
    val changeColor = if (item.isUp) c.primary else c.negative
    val sign        = if (item.isUp) "▲" else "▼"
    val pct         = "%.2f".format(kotlin.math.abs(item.priceChangePercent))

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceVariant)
            .border(1.dp, c.border, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Column {
            // Header row
            Row(
                modifier            = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment   = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(item.imageEmoji, fontSize = 22.sp)
                    Column {
                        Text(item.name, style = MaterialTheme.typography.titleMedium.copy(color = c.textPrimary), maxLines = 1)
                        Text(item.unit, style = MaterialTheme.typography.labelSmall.copy(color = c.textSecondary))
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "₹${"%.0f".format(item.currentPrice)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = c.textPrimary)
                    )
                    Text(
                        "$sign $pct%",
                        style = MaterialTheme.typography.labelSmall.copy(color = changeColor)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Sparkline
            PriceChart(points = chartPoints, isPositive = item.isUp)
        }
    }
}
