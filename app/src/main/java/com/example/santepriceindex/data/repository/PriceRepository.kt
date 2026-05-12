package com.example.santepriceindex.data.repository
import com.example.santepriceindex.data.model.MandiPrice
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
class PriceRepository {
    fun getPrices(): Flow<List<MandiPrice>> = flow {
        delay(1000)
        emit(listOf(
            MandiPrice("Onion", 20.0, System.currentTimeMillis(), "UP"),
            MandiPrice("Tomato", 35.0, System.currentTimeMillis(), "STABLE"),
            MandiPrice("Potato", 15.0, System.currentTimeMillis(), "DOWN"),
            MandiPrice("Garlic", 120.0, System.currentTimeMillis(), "UP")
        ))
    }
}
