package com.example.santepriceindex.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.santepriceindex.data.*
import com.example.santepriceindex.notifications.NotificationHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.abs

data class PriceUiState(
    val items: List<MarketItem>              = emptyList(),
    val selectedCategory: Category?          = null,
    val selectedTimeScale: TimeScale         = TimeScale.ONE_WEEK,
    val isRefreshing: Boolean                = false,
    val searchQuery: String                  = "",
    val profitBuyPrice: String               = "",
    val profitSellPrice: String              = "",
    val profitQty: String                    = "",
    val lastUpdated: Long                    = 0L,
    val inflationAlerts: List<InflationAlert> = emptyList()
)

class PriceViewModel(application: Application) : AndroidViewModel(application) {

    val prefs      = AppPreferences(application)
    private val repository = MarketRepository()

    private val _uiState = MutableStateFlow(PriceUiState())
    val uiState: StateFlow<PriceUiState> = _uiState.asStateFlow()

    val settings: StateFlow<AppSettings>    = prefs.settings
    val savedAlerts: StateFlow<List<PriceAlert>> = prefs.alerts

    init {
        NotificationHelper.createChannels(application)
        loadItems()
        refreshPrices()
    }

    private fun loadItems() { _uiState.update { it.copy(items = repository.getAllItems()) } }

    fun refreshPrices() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            repository.refreshPrices(settings.value.profile.location)
            val items = repository.getAllItems()
            val threshold = settings.value.inflationAlertThreshold
            val spikes = items.filter { abs(it.priceChangePercent) >= threshold }
                .map { InflationAlert(it.id, it.name, it.imageEmoji, it.priceChangePercent) }
            if (spikes.isNotEmpty() && settings.value.notificationsEnabled)
                NotificationHelper.showInflationAlert(getApplication(), spikes)
            savedAlerts.value.filter { it.isActive }.forEach { alert ->
                val item = items.find { it.id == alert.itemId } ?: return@forEach
                val triggered = when (alert.condition) {
                    AlertCondition.ABOVE -> item.currentPrice >= alert.targetPrice
                    AlertCondition.BELOW -> item.currentPrice <= alert.targetPrice
                }
                if (triggered && settings.value.notificationsEnabled)
                    NotificationHelper.showPriceAlert(getApplication(), alert, item.currentPrice)
            }
            _uiState.update { it.copy(items = items, isRefreshing = false, lastUpdated = System.currentTimeMillis(), inflationAlerts = spikes) }
        }
    }

    fun selectCategory(c: Category?)   { _uiState.update { it.copy(selectedCategory = c) } }
    fun selectTimeScale(s: TimeScale)  { _uiState.update { it.copy(selectedTimeScale = s) } }
    fun updateSearchQuery(q: String)   { _uiState.update { it.copy(searchQuery = q) } }

    fun getFilteredItems(): List<MarketItem> {
        val s = _uiState.value
        return s.items
            .let { l -> if (s.selectedCategory != null) l.filter { it.category == s.selectedCategory } else l }
            .let { l -> if (s.searchQuery.isNotBlank()) l.filter { it.name.contains(s.searchQuery, true) } else l }
    }

    fun getChartPoints(item: MarketItem) = repository.getFilteredHistory(item, _uiState.value.selectedTimeScale)

    fun updateProfitBuyPrice(v: String)  { _uiState.update { it.copy(profitBuyPrice = v) } }
    fun updateProfitSellPrice(v: String) { _uiState.update { it.copy(profitSellPrice = v) } }
    fun updateProfitQty(v: String)       { _uiState.update { it.copy(profitQty = v) } }

    fun calcProfit(): Triple<Double, Double, Double>? {
        val buy  = _uiState.value.profitBuyPrice.toDoubleOrNull()  ?: return null
        val sell = _uiState.value.profitSellPrice.toDoubleOrNull() ?: return null
        val qty  = _uiState.value.profitQty.toDoubleOrNull()       ?: return null
        return Triple((sell - buy) * qty, if (buy != 0.0) ((sell - buy) / buy) * 100 else 0.0, buy * qty)
    }

    fun addPriceAlert(item: MarketItem, targetPrice: Double, condition: AlertCondition) {
        prefs.addAlert(PriceAlert(UUID.randomUUID().toString(), item.id, item.name, item.imageEmoji, targetPrice, condition))
    }
    fun removeAlert(id: String)              = prefs.removeAlert(id)
    fun toggleAlert(id: String)              = prefs.toggleAlert(id)
    fun toggleTheme()                        = prefs.toggleTheme()
    fun setInflationThreshold(v: Double)     = prefs.setInflationThreshold(v)
    fun setNotificationsEnabled(v: Boolean)  = prefs.setNotificationsEnabled(v)
    fun updateProfile(p: UserProfile)        = prefs.updateProfile(p)

    fun sendDailySummary() {
        val items = _uiState.value.items.ifEmpty { return }
        NotificationHelper.showDailySummary(getApplication(), items.maxByOrNull { it.priceChangePercent }!!, items.minByOrNull { it.priceChangePercent }!!, items.size)
    }
}
