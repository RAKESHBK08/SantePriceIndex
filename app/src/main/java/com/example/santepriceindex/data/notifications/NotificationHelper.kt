package com.example.santepriceindex.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.santepriceindex.MainActivity
import com.example.santepriceindex.data.AlertCondition
import com.example.santepriceindex.data.InflationAlert
import com.example.santepriceindex.data.MarketItem
import com.example.santepriceindex.data.PriceAlert

object NotificationHelper {

    const val CHANNEL_PRICE_ALERTS  = "price_alerts"
    const val CHANNEL_INFLATION     = "inflation_alerts"
    const val CHANNEL_DAILY_SUMMARY = "daily_summary"

    private var notifIdCounter = 1000

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            listOf(
                NotificationChannel(CHANNEL_PRICE_ALERTS, "Price Alerts", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Alerts when an item reaches your target price"; enableVibration(true)
                },
                NotificationChannel(CHANNEL_INFLATION, "Inflation Alerts", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Alerts when market inflation spikes"; enableVibration(true)
                },
                NotificationChannel(CHANNEL_DAILY_SUMMARY, "Daily Market Summary", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "Daily price summary notification"
                }
            ).forEach { manager.createNotificationChannel(it) }
        }
    }

    fun showPriceAlert(context: Context, alert: PriceAlert, currentPrice: Double) {
        val dir = if (alert.condition == AlertCondition.ABOVE) "risen above" else "dropped below"
        postNotification(context, CHANNEL_PRICE_ALERTS,
            "${alert.itemEmoji} ${alert.itemName} Price Alert",
            "${alert.itemName} has $dir ₹${"%.0f".format(alert.targetPrice)}. Now: ₹${"%.0f".format(currentPrice)}")
    }

    fun showInflationAlert(context: Context, alerts: List<InflationAlert>) {
        if (alerts.isEmpty()) return
        if (alerts.size == 1) {
            val a = alerts.first()
            postNotification(context, CHANNEL_INFLATION,
                "⚠️ Inflation Alert — ${a.itemName}",
                "${a.itemEmoji} ${a.itemName} changed ${"%.1f".format(a.changePercent)}% today")
        } else {
            val names = alerts.take(3).joinToString(", ") { "${it.itemEmoji} ${it.itemName}" }
            postNotification(context, CHANNEL_INFLATION,
                "⚠️ Inflation Alert — ${alerts.size} items spiking",
                "$names and ${alerts.size - 3} more have big price swings today")
        }
    }

    fun showDailySummary(context: Context, topGainer: MarketItem, topLoser: MarketItem, total: Int) {
        postNotification(context, CHANNEL_DAILY_SUMMARY,
            "🛒 Sante Market — Daily Summary",
            "📈 ${topGainer.imageEmoji} ${topGainer.name} +${"%.1f".format(topGainer.priceChangePercent)}%\n" +
                    "📉 ${topLoser.imageEmoji} ${topLoser.name} ${"%.1f".format(topLoser.priceChangePercent)}%\n" +
                    "Tracking $total items")
    }

    private fun postNotification(context: Context, channelId: String, title: String, body: String) {
        val pi = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        try { NotificationManagerCompat.from(context).notify(notifIdCounter++, notif) }
        catch (_: SecurityException) { /* permission not granted */ }
    }
}
