package com.example.santepriceindex.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// ── User Profile ─────────────────────────────────────────────────────────────
data class UserProfile(
    val name: String        = "Market Trader",
    val location: String    = "Sante Market, Bangalore",
    val phone: String       = "",
    val avatarEmoji: String = "👤"
)

val IndianCapitals = listOf(
    "Amaravati", "Itanagar", "Dispur", "Patna", "Raipur", "Panaji", "Gandhinagar", 
    "Chandigarh", "Shimla", "Ranchi", "Bangalore", "Thiruvananthapuram", "Bhopal", 
    "Mumbai", "Imphal", "Shillong", "Aizawl", "Kohima", "Bhubaneswar", "Jaipur", 
    "Gangtok", "Chennai", "Hyderabad", "Agartala", "Lucknow", "Dehradun", "Kolkata",
    "New Delhi"
).sorted()

// ── Alert / Notification Rule ─────────────────────────────────────────────────
data class PriceAlert(
    val id: String,
    val itemId: String,
    val itemName: String,
    val itemEmoji: String,
    val targetPrice: Double,
    val condition: AlertCondition,   // ABOVE or BELOW
    val isActive: Boolean = true,
    val createdAt: Long   = System.currentTimeMillis()
)

enum class AlertCondition(val label: String) {
    ABOVE("Price goes above ▲"),
    BELOW("Price goes below ▼")
}

// ── Inflation threshold alert ─────────────────────────────────────────────────
data class InflationAlert(
    val itemId: String,
    val itemName: String,
    val itemEmoji: String,
    val changePercent: Double,   // e.g. +12.5 means 12.5% rise
    val triggeredAt: Long = System.currentTimeMillis()
)

// ── App Settings ──────────────────────────────────────────────────────────────
data class AppSettings(
    val isDarkTheme: Boolean              = true,
    val inflationAlertThreshold: Double   = 10.0,  // % change triggers notification
    val notificationsEnabled: Boolean     = true,
    val currency: String                  = "₹ INR",
    val profile: UserProfile              = UserProfile()
)

// ── Preferences Manager (SharedPreferences wrapper) ──────────────────────────
class AppPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("sante_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun load(): AppSettings = AppSettings(
        isDarkTheme              = prefs.getBoolean("dark_theme", true),
        inflationAlertThreshold  = prefs.getFloat("inflation_threshold", 10f).toDouble(),
        notificationsEnabled     = prefs.getBoolean("notifications", true),
        currency                 = prefs.getString("currency", "₹ INR") ?: "₹ INR",
        profile = UserProfile(
            name         = prefs.getString("profile_name", "Market Trader")     ?: "Market Trader",
            location     = prefs.getString("profile_location", "Sante Market, Bangalore") ?: "Sante Market, Bangalore",
            phone        = prefs.getString("profile_phone", "")                 ?: "",
            avatarEmoji  = prefs.getString("profile_emoji", "👤")               ?: "👤"
        )
    )

    fun toggleTheme() {
        val new = !_settings.value.isDarkTheme
        prefs.edit().putBoolean("dark_theme", new).apply()
        _settings.value = _settings.value.copy(isDarkTheme = new)
    }

    fun setInflationThreshold(value: Double) {
        prefs.edit().putFloat("inflation_threshold", value.toFloat()).apply()
        _settings.value = _settings.value.copy(inflationAlertThreshold = value)
    }

    fun setNotificationsEnabled(v: Boolean) {
        prefs.edit().putBoolean("notifications", v).apply()
        _settings.value = _settings.value.copy(notificationsEnabled = v)
    }

    fun updateProfile(profile: UserProfile) {
        prefs.edit()
            .putString("profile_name",     profile.name)
            .putString("profile_location", profile.location)
            .putString("profile_phone",    profile.phone)
            .putString("profile_emoji",    profile.avatarEmoji)
            .apply()
        _settings.value = _settings.value.copy(profile = profile)
    }

    // ── Saved price alerts ────────────────────────────────────────────────────
    private val _alerts = MutableStateFlow<List<PriceAlert>>(emptyList())
    val alerts: StateFlow<List<PriceAlert>> = _alerts.asStateFlow()

    fun addAlert(alert: PriceAlert) {
        _alerts.value = _alerts.value + alert
    }

    fun removeAlert(id: String) {
        _alerts.value = _alerts.value.filter { it.id != id }
    }

    fun toggleAlert(id: String) {
        _alerts.value = _alerts.value.map {
            if (it.id == id) it.copy(isActive = !it.isActive) else it
        }
    }
}
