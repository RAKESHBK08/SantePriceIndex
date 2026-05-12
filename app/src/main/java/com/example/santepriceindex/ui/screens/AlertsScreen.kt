package com.example.santepriceindex.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.santepriceindex.data.*
import com.example.santepriceindex.ui.theme.*
import com.example.santepriceindex.viewmodel.PriceViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AlertsScreen(vm: PriceViewModel) {
    val state       by vm.uiState.collectAsState()
    val savedAlerts by vm.savedAlerts.collectAsState()
    val settings    by vm.settings.collectAsState()
    val c            = appColors

    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
    ) {
        // ── Header ─────────────────────────────────────────────────────
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Alerts & Notifications", style = MaterialTheme.typography.headlineMedium.copy(color = c.textPrimary))
                Text("Inflation threshold: ≥ ${settings.inflationAlertThreshold.toInt()}% change",
                    style = MaterialTheme.typography.labelSmall.copy(color = c.textSecondary))
            }
            FloatingActionButton(
                onClick           = { showAddDialog = true },
                containerColor    = c.primary,
                contentColor      = c.background,
                modifier          = Modifier.size(42.dp)
            ) { Icon(Icons.Filled.Add, "Add Alert", modifier = Modifier.size(20.dp)) }
        }

        LazyColumn(
            contentPadding      = PaddingValues(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // ── Active inflation alerts ─────────────────────────────────
            if (state.inflationAlerts.isNotEmpty()) {
                item {
                    Text("⚠️ Today's Inflation Spikes",
                        style = MaterialTheme.typography.titleMedium.copy(color = c.accent, fontWeight = FontWeight.Bold))
                }
                items(state.inflationAlerts) { alert ->
                    InflationAlertCard(alert, c)
                }
                item { Spacer(Modifier.height(8.dp)) }
            }

            // ── Saved price alerts ──────────────────────────────────────
            item {
                Text("🔔 My Price Alerts",
                    style = MaterialTheme.typography.titleMedium.copy(color = c.textPrimary, fontWeight = FontWeight.Bold))
            }
            if (savedAlerts.isEmpty()) {
                item {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.surfaceVariant)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🔕", fontSize = 36.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("No alerts set", style = MaterialTheme.typography.bodyMedium.copy(color = c.textSecondary))
                            Text("Tap + to add a price alert for any item",
                                style = MaterialTheme.typography.labelSmall.copy(color = c.textSecondary))
                        }
                    }
                }
            } else {
                items(savedAlerts, key = { it.id }) { alert ->
                    SavedAlertCard(alert, c,
                        onToggle = { vm.toggleAlert(alert.id) },
                        onDelete = { vm.removeAlert(alert.id) }
                    )
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    if (showAddDialog) {
        AddAlertDialog(
            items     = state.items,
            onAdd     = { item, price, cond ->
                vm.addPriceAlert(item, price, cond)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false },
            c         = c
        )
    }
}

@Composable
private fun InflationAlertCard(alert: InflationAlert, c: AppColors) {
    val isUp  = alert.changePercent > 0
    val color = if (isUp) c.negative else c.primary
    val sign  = if (isUp) "🔴 +" else "🟢 "

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(c.surfaceVariant)
            .border(1.dp, if (isUp) c.negative.copy(alpha = 0.4f) else c.primary.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(alert.itemEmoji, fontSize = 22.sp)
            Column {
                Text(alert.itemName, style = MaterialTheme.typography.bodyMedium.copy(color = c.textPrimary, fontWeight = FontWeight.SemiBold))
                Text("Inflation spike detected today", style = MaterialTheme.typography.labelSmall)
            }
        }
        Text("$sign${"%.1f".format(kotlin.math.abs(alert.changePercent))}%",
            style = MaterialTheme.typography.titleMedium.copy(color = color, fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun SavedAlertCard(alert: PriceAlert, c: AppColors, onToggle: () -> Unit, onDelete: () -> Unit) {
    val condColor = if (alert.condition == AlertCondition.ABOVE) c.negative else c.primary
    val fmt = SimpleDateFormat("dd MMM", Locale.getDefault())

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(alert.itemEmoji, fontSize = 20.sp)
            Column {
                Text(alert.itemName, style = MaterialTheme.typography.bodyMedium.copy(color = c.textPrimary, fontWeight = FontWeight.SemiBold))
                Text("${alert.condition.label} ₹${"%.0f".format(alert.targetPrice)}",
                    style = MaterialTheme.typography.labelSmall.copy(color = condColor))
                Text("Set on ${fmt.format(Date(alert.createdAt))}", style = MaterialTheme.typography.labelSmall)
            }
        }
        Switch(
            checked  = alert.isActive,
            onCheckedChange = { onToggle() },
            colors   = SwitchDefaults.colors(checkedThumbColor = c.primary, checkedTrackColor = c.primary.copy(alpha = 0.4f))
        )
        IconButton(onClick = onDelete) {
            Icon(Icons.Filled.Delete, "Delete", tint = c.negative, modifier = Modifier.size(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddAlertDialog(
    items: List<MarketItem>,
    onAdd: (MarketItem, Double, AlertCondition) -> Unit,
    onDismiss: () -> Unit,
    c: AppColors
) {
    var selectedItem  by remember { mutableStateOf(items.firstOrNull()) }
    var targetPrice   by remember { mutableStateOf("") }
    var condition     by remember { mutableStateOf(AlertCondition.ABOVE) }
    var showItemPicker by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(c.surface)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Add Price Alert", style = MaterialTheme.typography.headlineMedium.copy(color = c.textPrimary))

            // Item picker
            OutlinedButton(
                onClick = { showItemPicker = true },
                modifier = Modifier.fillMaxWidth(),
                border = ButtonDefaults.outlinedButtonBorder.copy()
            ) {
                Text(selectedItem?.let { "${it.imageEmoji} ${it.name}" } ?: "Select Item",
                    color = c.textPrimary)
                Spacer(Modifier.weight(1f))
                Icon(Icons.Filled.ArrowDropDown, null, tint = c.textSecondary)
            }

            // Condition toggle
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AlertCondition.entries.forEach { cond ->
                    FilterChip(
                        selected = condition == cond,
                        onClick  = { condition = cond },
                        label    = { Text(cond.label, style = MaterialTheme.typography.labelSmall) },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = c.primary,
                            selectedLabelColor     = c.background
                        )
                    )
                }
            }

            // Price input
            OutlinedTextField(
                value         = targetPrice,
                onValueChange = { targetPrice = it },
                label         = { Text("Target Price (₹)") },
                singleLine    = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor      = c.primary,
                    unfocusedBorderColor    = c.border,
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

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("Cancel", color = c.textSecondary)
                }
                Button(
                    onClick = {
                        val item  = selectedItem ?: return@Button
                        val price = targetPrice.toDoubleOrNull() ?: return@Button
                        onAdd(item, price, condition)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = c.primary)
                ) { Text("Set Alert", color = c.background) }
            }
        }
    }

    // Item picker dropdown dialog
    if (showItemPicker) {
        Dialog(onDismissRequest = { showItemPicker = false }) {
            Column(
                Modifier
                    .heightIn(max = 400.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.surface)
                    .padding(8.dp)
            ) {
                Text("Select Item", style = MaterialTheme.typography.titleMedium.copy(color = c.textPrimary),
                    modifier = Modifier.padding(8.dp))
                LazyColumn {
                    items(items) { item ->
                        TextButton(
                            onClick   = { selectedItem = item; showItemPicker = false },
                            modifier  = Modifier.fillMaxWidth()
                        ) {
                            Text("${item.imageEmoji} ${item.name}", color = c.textPrimary, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }
}
