package com.example.santepriceindex.domain.usecase
import kotlin.math.roundToLong
class CalculateProfitUseCase {
    fun calculateRRP(mandiPrice: Double, transportCost: Double, wastePercent: Double, profitPercent: Double): Double {
        val baseCost = mandiPrice + transportCost
        val costAfterWaste = baseCost / (1.0 - (wastePercent / 100.0))
        val finalPrice = costAfterWaste * (1.0 + (profitPercent / 100.0))
        return (finalPrice * 100.0).roundToLong() / 100.0
    }
    fun calculateNetProfit(mandiPrice: Double, transportCost: Double, wastePercent: Double, profitPercent: Double): Double {
        val rrp = calculateRRP(mandiPrice, transportCost, wastePercent, profitPercent)
        val baseCost = mandiPrice + transportCost
        val realCost = baseCost / (1.0 - (wastePercent / 100.0))
        val profit = rrp - realCost
        return (profit * 100.0).roundToLong() / 100.0
    }
}
