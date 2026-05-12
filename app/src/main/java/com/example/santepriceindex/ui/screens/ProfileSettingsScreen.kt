package com.example.santepriceindex.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.santepriceindex.data.IndianCapitals
import com.example.santepriceindex.data.UserProfile
import com.example.santepriceindex.ui.theme.*
import com.example.santepriceindex.viewmodel.PriceViewModel

@Composable
fun ProfileSettingsScreen(vm: PriceViewModel) {
    val settings by vm.settings.collectAsState()
    val c         = appColors

    // Local editable profile state
    var name     by remember { mutableStateOf(settings.profile.name) }
    var location by remember { mutableStateOf(settings.profile.location) }
    var phone    by remember { mutableStateOf(settings.profile.phone) }
    var emoji    by remember { mutableStateOf(settings.profile.avatarEmoji) }
    var saved    by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .verticalScroll(rememberScrollState())
    ) {
        // ── App Logo Header ───────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.surface)
                .padding(vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Logo circle
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(c.surfaceVariant)
                        .border(2.dp, c.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🛒", fontSize = 28.sp)
                        Text("📈", fontSize = 16.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Sante Price Index", style = MaterialTheme.typography.headlineMedium.copy(
                    color = c.textPrimary, fontWeight = FontWeight.Bold))
                Text("Market Intelligence Platform", style = MaterialTheme.typography.labelSmall.copy(color = c.primary))
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Profile Avatar Selector ───────────────────────────────────
        Column(Modifier.padding(horizontal = 16.dp)) {
            SectionLabel("👤 Profile", c)
            Spacer(Modifier.height(8.dp))

            // Avatar row
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.surfaceVariant)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(c.surface)
                        .border(2.dp, c.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Text(emoji, fontSize = 28.sp) }

                Column(Modifier.weight(1f)) {
                    Text(name.ifBlank { "Your Name" },
                        style = MaterialTheme.typography.titleMedium.copy(color = c.textPrimary, fontWeight = FontWeight.Bold))
                    Text(location.ifBlank { "Location" },
                        style = MaterialTheme.typography.labelSmall.copy(color = c.textSecondary))
                }
            }

            Spacer(Modifier.height(12.dp))

            // Avatar emoji picker
            Text("Choose Avatar", style = MaterialTheme.typography.labelSmall.copy(color = c.textSecondary))
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("👤","👨‍🌾","👩‍🌾","🧑‍💼","👨‍💼","👩‍💼","🧑‍🍳").forEach { e ->
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (emoji == e) c.primary.copy(alpha = 0.2f) else c.surfaceVariant)
                            .border(if (emoji == e) 2.dp else 1.dp, if (emoji == e) c.primary else c.border, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        TextButton(onClick = { emoji = e }, modifier = Modifier.fillMaxSize()) {
                            Text(e, fontSize = 18.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            ProfileField("Full Name", name, Icons.Filled.Person, c) { name = it }
            Spacer(Modifier.height(10.dp))
            
            // Location Picker
            var showLocationPicker by remember { mutableStateOf(false) }
            OutlinedButton(
                onClick = { showLocationPicker = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = c.textPrimary)
            ) {
                Icon(Icons.Filled.LocationOn, null, tint = c.textSecondary)
                Spacer(Modifier.width(12.dp))
                Text(location.ifBlank { "Select Market Location" })
                Spacer(Modifier.weight(1f))
                Icon(Icons.Filled.ArrowDropDown, null, tint = c.textSecondary)
            }

            if (showLocationPicker) {
                androidx.compose.ui.window.Dialog(onDismissRequest = { showLocationPicker = false }) {
                    Card(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 450.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = c.surface)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Select City", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                            Spacer(Modifier.height(8.dp))
                            androidx.compose.foundation.lazy.LazyColumn {
                                items(IndianCapitals.size) { index ->
                                    val city = IndianCapitals[index]
                                    TextButton(
                                        onClick = { location = city; showLocationPicker = false },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(city, color = c.textPrimary, modifier = Modifier.fillMaxWidth())
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            ProfileField("Phone Number", phone, Icons.Filled.Phone, c, KeyboardType.Phone) { phone = it }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    vm.updateProfile(UserProfile(name, location, phone, emoji))
                    saved = true
                },
                modifier = Modifier.fillMaxWidth(),
                colors   = ButtonDefaults.buttonColors(containerColor = c.primary)
            ) { Text("Save Profile", color = c.background) }
            if (saved) {
                Text("✅ Profile saved!", style = MaterialTheme.typography.labelSmall.copy(color = c.primary),
                    modifier = Modifier.padding(top = 4.dp))
            }
        }

        Spacer(Modifier.height(24.dp))
        Divider(color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(24.dp))

        // ── Appearance ────────────────────────────────────────────────
        Column(Modifier.padding(horizontal = 16.dp)) {
            SectionLabel("🎨 Appearance", c)
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.surfaceVariant)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (settings.isDarkTheme) "🌙" else "☀️", fontSize = 22.sp)
                    Column {
                        Text(if (settings.isDarkTheme) "Dark Theme" else "Light Theme",
                            style = MaterialTheme.typography.bodyMedium.copy(color = c.textPrimary, fontWeight = FontWeight.SemiBold))
                        Text("Tap to switch", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Switch(
                    checked  = settings.isDarkTheme,
                    onCheckedChange = { vm.toggleTheme() },
                    colors   = SwitchDefaults.colors(checkedThumbColor = c.primary, checkedTrackColor = c.primary.copy(0.4f),
                        uncheckedThumbColor = c.accent, uncheckedTrackColor = c.accent.copy(0.4f))
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Divider(color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(24.dp))

        // ── Notification Settings ─────────────────────────────────────
        Column(Modifier.padding(horizontal = 16.dp)) {
            SectionLabel("🔔 Notifications", c)
            Spacer(Modifier.height(12.dp))

            SettingsToggleRow(
                icon    = Icons.Filled.Notifications,
                label   = "Enable Notifications",
                sub     = "Price alerts & inflation warnings",
                checked = settings.notificationsEnabled,
                c       = c,
                onToggle = { vm.setNotificationsEnabled(it) }
            )

            Spacer(Modifier.height(10.dp))

            // Inflation threshold slider
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.surfaceVariant)
                    .padding(16.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("⚠️ Inflation Alert Threshold", style = MaterialTheme.typography.bodyMedium.copy(color = c.textPrimary))
                    Text("${settings.inflationAlertThreshold.toInt()}%",
                        style = MaterialTheme.typography.titleMedium.copy(color = c.accent, fontWeight = FontWeight.Bold))
                }
                Text("Alert when price changes by this % or more",
                    style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(8.dp))
                Slider(
                    value         = settings.inflationAlertThreshold.toFloat(),
                    onValueChange = { vm.setInflationThreshold(it.toDouble()) },
                    valueRange    = 2f..50f,
                    steps         = 47,
                    colors        = SliderDefaults.colors(
                        thumbColor       = c.accent,
                        activeTrackColor = c.accent
                    )
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("2%", style = MaterialTheme.typography.labelSmall)
                    Text("50%", style = MaterialTheme.typography.labelSmall)
                }
            }

            Spacer(Modifier.height(10.dp))

            // Test notification button
            OutlinedButton(
                onClick  = { vm.sendDailySummary() },
                modifier = Modifier.fillMaxWidth(),
                border   = ButtonDefaults.outlinedButtonBorder
            ) {
                Icon(Icons.Filled.Notifications, null, tint = c.primary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Send Test Daily Summary", color = c.primary)
            }
        }

        Spacer(Modifier.height(24.dp))
        Divider(color = c.border, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(16.dp))

        // ── App Info ──────────────────────────────────────────────────
        Column(Modifier.padding(horizontal = 16.dp)) {
            SectionLabel("ℹ️ App Info", c)
            Spacer(Modifier.height(8.dp))
            InfoRow("Version", "2.0.0", c)
            InfoRow("Market", "Sante Market, Bangalore", c)
            InfoRow("Data Source", "SerpAPI / Google Market Data", c)
            InfoRow("Items Tracked", "80+ vegetables, fruits, grains & more", c)
        }

        Spacer(Modifier.height(80.dp))
    }
}

@Composable
private fun SectionLabel(label: String, c: AppColors) {
    Text(label, style = MaterialTheme.typography.titleMedium.copy(color = c.textPrimary, fontWeight = FontWeight.Bold))
}

@Composable
private fun ProfileField(
    label: String, value: String,
    icon: ImageVector, c: AppColors,
    keyboardType: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value         = value,
        onValueChange = onValueChange,
        label         = { Text(label) },
        leadingIcon   = { Icon(icon, null, tint = c.textSecondary) },
        singleLine    = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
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
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector, label: String, sub: String,
    checked: Boolean, c: AppColors, onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceVariant)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = c.primary, modifier = Modifier.size(22.dp))
            Column {
                Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = c.textPrimary, fontWeight = FontWeight.SemiBold))
                Text(sub, style = MaterialTheme.typography.labelSmall)
            }
        }
        Switch(
            checked  = checked,
            onCheckedChange = onToggle,
            colors   = SwitchDefaults.colors(checkedThumbColor = c.primary, checkedTrackColor = c.primary.copy(0.4f))
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String, c: AppColors) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = c.textSecondary))
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(color = c.textPrimary, fontWeight = FontWeight.Medium))
    }
    Divider(color = c.border, thickness = 0.5.dp)
}
