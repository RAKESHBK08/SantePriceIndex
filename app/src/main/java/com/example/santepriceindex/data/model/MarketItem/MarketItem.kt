package com.example.santepriceindex.data

data class MarketItem(
    val id: String,
    val name: String,
    val category: Category,
    val unit: String,           // e.g. "per kg", "per dozen", "per piece"
    val currentPrice: Double,
    val previousPrice: Double,
    val priceHistory: List<PricePoint>,
    val imageEmoji: String
) {
    val priceChange: Double get() = currentPrice - previousPrice
    val priceChangePercent: Double get() = if (previousPrice != 0.0) (priceChange / previousPrice) * 100 else 0.0
    val isUp: Boolean get() = priceChange >= 0
}

data class PricePoint(
    val timestamp: Long,  // epoch millis
    val price: Double
)

enum class Category(val label: String, val emoji: String) {
    VEGETABLES("Vegetables", "🥦"),
    FRUITS("Fruits", "🍎"),
    LEAFY_GREENS("Leafy Greens", "🥬"),
    ROOTS_TUBERS("Roots & Tubers", "🥕"),
    GRAINS_PULSES("Grains & Pulses", "🌾"),
    DAIRY_EGGS("Dairy & Eggs", "🥚"),
    SPICES("Spices & Herbs", "🌶️"),
    SEAFOOD("Seafood", "🐟"),
    MEAT("Meat & Poultry", "🍗")
}

enum class TimeScale(val label: String, val days: Int) {
    ONE_DAY("1D", 1),
    FIVE_DAYS("5D", 5),
    ONE_WEEK("1W", 7),
    ONE_MONTH("1M", 30)
}
