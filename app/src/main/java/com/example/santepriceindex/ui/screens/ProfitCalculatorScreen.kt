package com.example.santepriceindex.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.santepriceindex.ui.theme.*
import com.example.santepriceindex.viewmodel.PriceViewModel
import kotlin.math.abs

@Composable
fun ProfitCalculatorScreen(vm: PriceViewModel) {
    val state  by vm.uiState.collectAsState()
    val result  = vm.calcProfit()
    val c       = appColors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Profit Calculator", style = MaterialTheme.typography.headlineMedium)
        Text("Estimate your market profit margin", style = MaterialTheme.typography.bodyMedium)

        Spacer(Modifier.height(4.dp))

        CalcField("Buy Price (₹/unit)", state.profitBuyPrice, vm::updateProfitBuyPrice)
        CalcField("Sell Price (₹/unit)", state.profitSellPrice, vm::updateProfitSellPrice)
        CalcField("Quantity (kg / dozen / piece)", state.profitQty, vm::updateProfitQty)

        // Result card
        if (result != null) {
            val (profit, pct, investment) = result
            val isProfit = profit >= 0
            val color    = if (isProfit) c.primary else c.negative

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.surfaceVariant)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Result", style = MaterialTheme.typography.titleMedium.copy(color = c.textSecondary))
                Divider(color = c.border)
                ResultRow("Total Investment", "₹${"%.2f".format(investment)}", c.textPrimary)
                ResultRow("Total Revenue",    "₹${"%.2f".format(investment + profit)}", c.textPrimary)
                ResultRow(if (isProfit) "Net Profit" else "Net Loss", "₹${"%.2f".format(abs(profit))}", color)
                ResultRow("Margin", "${"%.1f".format(abs(pct))}%", color)
                // Visual bar
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress   = (abs(pct).toFloat() / 100f).coerceIn(0f, 1f),
                    modifier   = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color      = color,
                    trackColor = c.border
                )
            }
        }

        // Quick ref: today's top 5 prices
        Spacer(Modifier.height(8.dp))
        Text("Today's Reference Prices", style = MaterialTheme.typography.titleMedium)
        state.items.take(12).forEach { item ->
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${item.imageEmoji} ${item.name}", style = MaterialTheme.typography.bodyMedium.copy(color = c.textPrimary))
                Text("₹${"%.0f".format(item.currentPrice)} ${item.unit}", style = MaterialTheme.typography.bodyMedium.copy(color = if (item.isUp) c.primary else c.negative))
            }
            Divider(color = c.border, thickness = 0.5.dp)
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun CalcField(label: String, value: String, onValueChange: (String) -> Unit) {
    val c = appColors
    OutlinedTextField(
        value         = value,
        onValueChange = onValueChange,
        label         = { Text(label, style = MaterialTheme.typography.labelSmall) },
        singleLine    = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor      = c.primary,
            unfocusedBorderColor    = c.border,
            cursorColor             = c.primary,
            focusedTextColor        = c.textPrimary,
            unfocusedTextColor      = c.textPrimary,
            focusedContainerColor   = c.surfaceVariant,
            unfocusedContainerColor = c.surfaceVariant,
            focusedLabelColor       = c.primary,
            unfocusedLabelColor     = c.textSecondary
        ),
        shape    = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ResultRow(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = color))
    }
}
