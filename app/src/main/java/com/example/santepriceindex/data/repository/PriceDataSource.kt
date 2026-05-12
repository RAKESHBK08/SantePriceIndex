package com.example.santepriceindex.data

import java.util.Calendar
import kotlin.random.Random
import kotlin.math.sin

object PriceDataSource {

    /**
     * Generates a realistic price history list for a given number of days,
     * seeded from a base price with slight daily variance.
     */
    private fun generateHistory(
        basePrice: Double,
        days: Int = 30,
        volatility: Double = 0.04
    ): List<PricePoint> {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -days)
        val points = mutableListOf<PricePoint>()
        var price = basePrice * (0.90 + Random.nextDouble(0.0, 0.10))
        repeat(days) { day ->
            // add slight sine wave + random noise for realism
            val wave = sin(day * 0.4) * volatility * basePrice
            val noise = (Random.nextDouble(-1.0, 1.0)) * volatility * basePrice
            price = (price + wave + noise).coerceAtLeast(basePrice * 0.50)
            points.add(PricePoint(cal.timeInMillis, price))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        // last point = today
        points.add(PricePoint(System.currentTimeMillis(), basePrice))
        return points
    }

    fun getAllItems(): List<MarketItem> = listOf(

        // ── VEGETABLES ──────────────────────────────────────────────
        MarketItem("tomato", "Tomato", Category.VEGETABLES, "per kg", 35.0, 32.0, generateHistory(35.0), "🍅"),
        MarketItem("onion", "Onion", Category.VEGETABLES, "per kg", 28.0, 30.0, generateHistory(28.0), "🧅"),
        MarketItem("potato", "Potato", Category.VEGETABLES, "per kg", 22.0, 20.0, generateHistory(22.0), "🥔"),
        MarketItem("brinjal", "Brinjal (Eggplant)", Category.VEGETABLES, "per kg", 30.0, 28.0, generateHistory(30.0), "🍆"),
        MarketItem("capsicum", "Capsicum", Category.VEGETABLES, "per kg", 55.0, 50.0, generateHistory(55.0), "🫑"),
        MarketItem("cabbage", "Cabbage", Category.VEGETABLES, "per kg", 20.0, 18.0, generateHistory(20.0), "🥬"),
        MarketItem("cauliflower", "Cauliflower", Category.VEGETABLES, "per piece", 40.0, 38.0, generateHistory(40.0), "🥦"),
        MarketItem("okra", "Okra (Ladies Finger)", Category.VEGETABLES, "per kg", 45.0, 42.0, generateHistory(45.0), "🫛"),
        MarketItem("bittergourd", "Bitter Gourd", Category.VEGETABLES, "per kg", 35.0, 38.0, generateHistory(35.0), "🥒"),
        MarketItem("ridgegourd", "Ridge Gourd", Category.VEGETABLES, "per kg", 25.0, 22.0, generateHistory(25.0), "🥒"),
        MarketItem("snakegourd", "Snake Gourd", Category.VEGETABLES, "per kg", 28.0, 26.0, generateHistory(28.0), "🥒"),
        MarketItem("ashgourd", "Ash Gourd", Category.VEGETABLES, "per kg", 18.0, 16.0, generateHistory(18.0), "🎃"),
        MarketItem("pumpkin", "Pumpkin", Category.VEGETABLES, "per kg", 20.0, 18.0, generateHistory(20.0), "🎃"),
        MarketItem("drumstick", "Drumstick (Moringa)", Category.VEGETABLES, "per bunch", 15.0, 12.0, generateHistory(15.0), "🌿"),
        MarketItem("rawbanana", "Raw Banana", Category.VEGETABLES, "per kg", 30.0, 28.0, generateHistory(30.0), "🍌"),
        MarketItem("rawjackfruit", "Raw Jackfruit", Category.VEGETABLES, "per kg", 25.0, 22.0, generateHistory(25.0), "🍈"),
        MarketItem("rawmango", "Raw Mango", Category.VEGETABLES, "per kg", 40.0, 38.0, generateHistory(40.0), "🥭"),
        MarketItem("corn", "Corn (Sweet)", Category.VEGETABLES, "per piece", 15.0, 12.0, generateHistory(15.0), "🌽"),
        MarketItem("beans", "French Beans", Category.VEGETABLES, "per kg", 50.0, 48.0, generateHistory(50.0), "🫘"),
        MarketItem("peas", "Green Peas", Category.VEGETABLES, "per kg", 60.0, 55.0, generateHistory(60.0), "🫛"),

        // ── LEAFY GREENS ─────────────────────────────────────────────
        MarketItem("spinach", "Spinach", Category.LEAFY_GREENS, "per bunch", 10.0, 8.0, generateHistory(10.0), "🥬"),
        MarketItem("methi", "Fenugreek (Methi)", Category.LEAFY_GREENS, "per bunch", 8.0, 10.0, generateHistory(8.0), "🌿"),
        MarketItem("curry_leaf", "Curry Leaves", Category.LEAFY_GREENS, "per bunch", 5.0, 5.0, generateHistory(5.0), "🍃"),
        MarketItem("coriander", "Coriander Leaves", Category.LEAFY_GREENS, "per bunch", 8.0, 6.0, generateHistory(8.0), "🌿"),
        MarketItem("mint", "Mint Leaves", Category.LEAFY_GREENS, "per bunch", 8.0, 7.0, generateHistory(8.0), "🌿"),
        MarketItem("amaranth", "Amaranth Leaves (Mulai Keerai)", Category.LEAFY_GREENS, "per bunch", 6.0, 5.0, generateHistory(6.0), "🥬"),
        MarketItem("agathi", "Agathi Keerai", Category.LEAFY_GREENS, "per bunch", 7.0, 6.0, generateHistory(7.0), "🌿"),

        // ── ROOTS & TUBERS ────────────────────────────────────────────
        MarketItem("carrot", "Carrot", Category.ROOTS_TUBERS, "per kg", 40.0, 38.0, generateHistory(40.0), "🥕"),
        MarketItem("beetroot", "Beetroot", Category.ROOTS_TUBERS, "per kg", 30.0, 28.0, generateHistory(30.0), "🫐"),
        MarketItem("tapioca", "Tapioca (Cassava)", Category.ROOTS_TUBERS, "per kg", 20.0, 18.0, generateHistory(20.0), "🥔"),
        MarketItem("sweet_potato", "Sweet Potato", Category.ROOTS_TUBERS, "per kg", 30.0, 28.0, generateHistory(30.0), "🍠"),
        MarketItem("yam", "Yam (Senai)", Category.ROOTS_TUBERS, "per kg", 35.0, 32.0, generateHistory(35.0), "🍠"),
        MarketItem("colocasia", "Colocasia (Taro)", Category.ROOTS_TUBERS, "per kg", 28.0, 25.0, generateHistory(28.0), "🥔"),
        MarketItem("ginger", "Ginger", Category.ROOTS_TUBERS, "per kg", 80.0, 75.0, generateHistory(80.0), "🫚"),
        MarketItem("garlic", "Garlic", Category.ROOTS_TUBERS, "per kg", 120.0, 110.0, generateHistory(120.0), "🧄"),
        MarketItem("shallot", "Shallots (Small Onion)", Category.ROOTS_TUBERS, "per kg", 60.0, 55.0, generateHistory(60.0), "🧅"),

        // ── FRUITS ───────────────────────────────────────────────────
        MarketItem("banana", "Banana (Nendram)", Category.FRUITS, "per dozen", 50.0, 48.0, generateHistory(50.0), "🍌"),
        MarketItem("banana_poovan", "Banana (Poovan)", Category.FRUITS, "per dozen", 30.0, 28.0, generateHistory(30.0), "🍌"),
        MarketItem("mango", "Mango (Alphonso)", Category.FRUITS, "per kg", 150.0, 140.0, generateHistory(150.0), "🥭"),
        MarketItem("mango_totapuri", "Mango (Totapuri)", Category.FRUITS, "per kg", 60.0, 55.0, generateHistory(60.0), "🥭"),
        MarketItem("papaya", "Papaya", Category.FRUITS, "per kg", 30.0, 28.0, generateHistory(30.0), "🍈"),
        MarketItem("guava", "Guava", Category.FRUITS, "per kg", 40.0, 38.0, generateHistory(40.0), "🍈"),
        MarketItem("watermelon", "Watermelon", Category.FRUITS, "per kg", 20.0, 18.0, generateHistory(20.0), "🍉"),
        MarketItem("pineapple", "Pineapple", Category.FRUITS, "per piece", 60.0, 55.0, generateHistory(60.0), "🍍"),
        MarketItem("coconut", "Coconut", Category.FRUITS, "per piece", 22.0, 20.0, generateHistory(22.0), "🥥"),
        MarketItem("jackfruit", "Jackfruit", Category.FRUITS, "per kg", 40.0, 38.0, generateHistory(40.0), "🍈"),
        MarketItem("sapota", "Sapota (Chikku)", Category.FRUITS, "per kg", 60.0, 55.0, generateHistory(60.0), "🍂"),
        MarketItem("pomegranate", "Pomegranate", Category.FRUITS, "per kg", 120.0, 110.0, generateHistory(120.0), "🍎"),
        MarketItem("grapes", "Grapes", Category.FRUITS, "per kg", 80.0, 75.0, generateHistory(80.0), "🍇"),
        MarketItem("apple", "Apple", Category.FRUITS, "per kg", 130.0, 120.0, generateHistory(130.0), "🍎"),
        MarketItem("orange", "Orange (Nagpur)", Category.FRUITS, "per kg", 60.0, 55.0, generateHistory(60.0), "🍊"),
        MarketItem("mosambi", "Mosambi (Sweet Lime)", Category.FRUITS, "per kg", 50.0, 48.0, generateHistory(50.0), "🍋"),
        MarketItem("lime", "Lime", Category.FRUITS, "per dozen", 20.0, 18.0, generateHistory(20.0), "🍋"),
        MarketItem("gooseberry", "Gooseberry (Amla)", Category.FRUITS, "per kg", 50.0, 45.0, generateHistory(50.0), "🫐"),
        MarketItem("starfruit", "Star Fruit (Averrhoa)", Category.FRUITS, "per kg", 45.0, 40.0, generateHistory(45.0), "⭐"),

        // ── GRAINS & PULSES ───────────────────────────────────────────
        MarketItem("rice_raw", "Raw Rice (Sona Masoori)", Category.GRAINS_PULSES, "per kg", 48.0, 46.0, generateHistory(48.0), "🌾"),
        MarketItem("rice_boiled", "Boiled Rice", Category.GRAINS_PULSES, "per kg", 42.0, 40.0, generateHistory(42.0), "🍚"),
        MarketItem("toor_dal", "Toor Dal", Category.GRAINS_PULSES, "per kg", 110.0, 105.0, generateHistory(110.0), "🫘"),
        MarketItem("moong_dal", "Moong Dal", Category.GRAINS_PULSES, "per kg", 100.0, 95.0, generateHistory(100.0), "🫘"),
        MarketItem("urad_dal", "Urad Dal", Category.GRAINS_PULSES, "per kg", 120.0, 115.0, generateHistory(120.0), "🫘"),
        MarketItem("chana_dal", "Chana Dal", Category.GRAINS_PULSES, "per kg", 80.0, 78.0, generateHistory(80.0), "🫘"),
        MarketItem("groundnut", "Groundnut", Category.GRAINS_PULSES, "per kg", 90.0, 88.0, generateHistory(90.0), "🥜"),
        MarketItem("wheat", "Wheat Flour (Atta)", Category.GRAINS_PULSES, "per kg", 38.0, 36.0, generateHistory(38.0), "🌾"),

        // ── DAIRY & EGGS ──────────────────────────────────────────────
        MarketItem("cow_milk", "Cow Milk", Category.DAIRY_EGGS, "per litre", 52.0, 50.0, generateHistory(52.0), "🥛"),
        MarketItem("buffalo_milk", "Buffalo Milk", Category.DAIRY_EGGS, "per litre", 60.0, 58.0, generateHistory(60.0), "🥛"),
        MarketItem("curd", "Curd (Dahi)", Category.DAIRY_EGGS, "per kg", 55.0, 52.0, generateHistory(55.0), "🍶"),
        MarketItem("eggs", "Eggs (Farm)", Category.DAIRY_EGGS, "per dozen", 72.0, 70.0, generateHistory(72.0), "🥚"),
        MarketItem("butter", "Butter", Category.DAIRY_EGGS, "per 100g", 55.0, 52.0, generateHistory(55.0), "🧈"),
        MarketItem("paneer", "Paneer", Category.DAIRY_EGGS, "per kg", 320.0, 310.0, generateHistory(320.0), "🧀"),

        // ── SPICES ────────────────────────────────────────────────────
        MarketItem("chilli_red", "Red Chilli", Category.SPICES, "per kg", 180.0, 175.0, generateHistory(180.0), "🌶️"),
        MarketItem("chilli_green", "Green Chilli", Category.SPICES, "per kg", 60.0, 55.0, generateHistory(60.0), "🫑"),
        MarketItem("turmeric", "Turmeric", Category.SPICES, "per kg", 90.0, 85.0, generateHistory(90.0), "🟡"),
        MarketItem("cumin", "Cumin (Jeera)", Category.SPICES, "per kg", 300.0, 290.0, generateHistory(300.0), "🌿"),
        MarketItem("coriander_seed", "Coriander Seeds", Category.SPICES, "per kg", 120.0, 115.0, generateHistory(120.0), "🌿"),
        MarketItem("pepper", "Black Pepper", Category.SPICES, "per kg", 600.0, 580.0, generateHistory(600.0), "⚫"),
        MarketItem("cardamom", "Cardamom", Category.SPICES, "per kg", 1800.0, 1750.0, generateHistory(1800.0), "💚"),
        MarketItem("mustard", "Mustard Seeds", Category.SPICES, "per kg", 70.0, 68.0, generateHistory(70.0), "🟡"),
        MarketItem("fenugreek_seed", "Fenugreek Seeds", Category.SPICES, "per kg", 80.0, 78.0, generateHistory(80.0), "🟤"),
        MarketItem("tamarind", "Tamarind", Category.SPICES, "per kg", 90.0, 88.0, generateHistory(90.0), "🟫"),

        // ── SEAFOOD ───────────────────────────────────────────────────
        MarketItem("sardine", "Sardine (Mathi)", Category.SEAFOOD, "per kg", 80.0, 75.0, generateHistory(80.0), "🐟"),
        MarketItem("mackerel", "Mackerel (Ayala)", Category.SEAFOOD, "per kg", 150.0, 140.0, generateHistory(150.0), "🐠"),
        MarketItem("seer", "Seer Fish (Vanjaram)", Category.SEAFOOD, "per kg", 450.0, 420.0, generateHistory(450.0), "🐡"),
        MarketItem("prawn", "Prawn", Category.SEAFOOD, "per kg", 400.0, 380.0, generateHistory(400.0), "🦐"),
        MarketItem("crab", "Crab", Category.SEAFOOD, "per kg", 350.0, 330.0, generateHistory(350.0), "🦀"),
        MarketItem("squid", "Squid (Kanava)", Category.SEAFOOD, "per kg", 200.0, 190.0, generateHistory(200.0), "🦑"),
        MarketItem("pomfret", "Pomfret (Avoli)", Category.SEAFOOD, "per kg", 500.0, 480.0, generateHistory(500.0), "🐟"),
        MarketItem("tilapia", "Tilapia", Category.SEAFOOD, "per kg", 120.0, 115.0, generateHistory(120.0), "🐠"),
        MarketItem("tuna", "Tuna (Choora)", Category.SEAFOOD, "per kg", 180.0, 170.0, generateHistory(180.0), "🐟"),

        // ── MEAT & POULTRY ────────────────────────────────────────────
        MarketItem("chicken", "Chicken (Broiler)", Category.MEAT, "per kg", 180.0, 175.0, generateHistory(180.0), "🍗"),
        MarketItem("chicken_country", "Country Chicken (Nattu Kozhi)", Category.MEAT, "per kg", 380.0, 360.0, generateHistory(380.0), "🐓"),
        MarketItem("mutton", "Mutton", Category.MEAT, "per kg", 750.0, 720.0, generateHistory(750.0), "🥩"),
        MarketItem("beef", "Beef", Category.MEAT, "per kg", 280.0, 265.0, generateHistory(280.0), "🥩"),
        MarketItem("pork", "Pork", Category.MEAT, "per kg", 300.0, 285.0, generateHistory(300.0), "🥩"),
        MarketItem("duck", "Duck", Category.MEAT, "per kg", 320.0, 300.0, generateHistory(320.0), "🦆")
    )
}
