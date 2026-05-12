package com.example.santepriceindex.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import java.util.Calendar

/**
 * MarketRepository — single source of truth for all price data.
 *
 * Strategy for daily price updates:
 *   1. On each app launch, call [refreshPrices] from the ViewModel.
 *   2. [refreshPrices] builds a Google Custom Search / SerpAPI query per
 *      item (e.g. "tomato price today Bangalore market kg rupees") and
 *      parses the first numeric mention in the snippet.
 *   3. If parsing fails or network is unavailable the local seed price is kept.
 *
 * IMPORTANT: Replace SERPAPI_KEY with your real SerpAPI key (free tier = 100 searches/month).
 * Alternatively swap the URL builder to use Google Custom Search JSON API.
 */
class MarketRepository {

    companion object {
        // ── Replace with your key from https://serpapi.com ──
        private const val SERPAPI_KEY = "YOUR_SERPAPI_KEY_HERE"
        private const val BASE_URL = "https://serpapi.com/search.json"
    }

    private val _items: MutableList<MarketItem> = PriceDataSource.getAllItems().toMutableList()

    fun getAllItems(): List<MarketItem> = _items.toList()

    fun getItemsByCategory(category: Category): List<MarketItem> =
        _items.filter { it.category == category }

    fun getItem(id: String): MarketItem? = _items.find { it.id == id }

    fun getFilteredHistory(item: MarketItem, scale: TimeScale): List<PricePoint> {
        val cutoff = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -scale.days)
        }.timeInMillis
        return item.priceHistory.filter { it.timestamp >= cutoff }
    }

    /**
     * Attempts to refresh prices for all items via web search.
     * Silently keeps existing price if fetch/parse fails.
     */
    suspend fun refreshPrices(location: String = "India") = withContext(Dispatchers.IO) {
        if (SERPAPI_KEY == "YOUR_SERPAPI_KEY_HERE") return@withContext // skip if no key

        _items.forEachIndexed { idx, item ->
            try {
                // Optimization: Use specific city if provided for more accurate local pricing
                val query = "${item.name}+price+today+$location+market+${item.unit}+rupees"
                val url = "$BASE_URL?q=$query&api_key=$SERPAPI_KEY&num=3&hl=en&gl=in"
                val response = URL(url).readText()
                val json = JSONObject(response)
                val results = json.optJSONArray("organic_results") ?: return@forEachIndexed
                val snippet = results.getJSONObject(0).optString("snippet", "")
                val extracted = extractPrice(snippet)
                if (extracted != null && extracted > 0) {
                    val updated = item.copy(
                        previousPrice = item.currentPrice,
                        currentPrice = extracted,
                        priceHistory = item.priceHistory + PricePoint(System.currentTimeMillis(), extracted)
                    )
                    _items[idx] = updated
                }
            } catch (_: Exception) {
                // network error or parse error — keep existing price
            }
        }
    }

    /**
     * Naively extracts the first ₹XX or Rs.XX or plain numeric pattern from text.
     */
    private fun extractPrice(text: String): Double? {
        val patterns = listOf(
            Regex("""₹\s*(\d+(?:\.\d+)?)"""),
            Regex("""Rs\.?\s*(\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE),
            Regex("""(\d+(?:\.\d+)?)\s*/\s*kg""", RegexOption.IGNORE_CASE),
            Regex("""(\d+(?:\.\d+)?)\s*per\s*kg""", RegexOption.IGNORE_CASE)
        )
        for (p in patterns) {
            val match = p.find(text)
            if (match != null) return match.groupValues[1].toDoubleOrNull()
        }
        return null
    }
}
