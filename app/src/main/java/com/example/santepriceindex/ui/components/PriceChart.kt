package com.example.santepriceindex.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.santepriceindex.data.PricePoint
import com.example.santepriceindex.ui.theme.*

/**
 * Minimalist sparkline chart — CoinDex style.
 * Draws a smooth polyline with gradient fill below.
 */
@Composable
fun PriceChart(
    points: List<PricePoint>,
    modifier: Modifier = Modifier,
    isPositive: Boolean = true
) {
    if (points.size < 2) return

    val lineColor = if (isPositive) ChartLineUp else ChartLineDown
    val fillColor = if (isPositive) ChartFillUp  else ChartFillDown

    Canvas(modifier = modifier.fillMaxWidth().height(80.dp)) {
        drawPriceChart(points, lineColor, fillColor)
    }
}

@Composable
fun PriceChartLarge(
    points: List<PricePoint>,
    modifier: Modifier = Modifier,
    isPositive: Boolean = true
) {
    if (points.size < 2) return
    val lineColor = if (isPositive) ChartLineUp else ChartLineDown
    val fillColor = if (isPositive) ChartFillUp  else ChartFillDown

    Canvas(modifier = modifier.fillMaxWidth().height(200.dp)) {
        drawPriceChart(points, lineColor, fillColor)
    }
}

private fun DrawScope.drawPriceChart(
    points: List<PricePoint>,
    lineColor: Color,
    fillColor: Color
) {
    val prices = points.map { it.price.toFloat() }
    val minP   = prices.min()
    val maxP   = prices.max()
    val range  = (maxP - minP).takeIf { it > 0f } ?: 1f

    val w = size.width
    val h = size.height
    val pad = 4.dp.toPx()

    fun xOf(i: Int) = pad + (i.toFloat() / (prices.size - 1)) * (w - 2 * pad)
    fun yOf(p: Float) = h - pad - ((p - minP) / range) * (h - 2 * pad)

    // Build path
    val path = Path().apply {
        moveTo(xOf(0), yOf(prices[0]))
        for (i in 1 until prices.size) {
            val cx = (xOf(i - 1) + xOf(i)) / 2
            cubicTo(cx, yOf(prices[i - 1]), cx, yOf(prices[i]), xOf(i), yOf(prices[i]))
        }
    }

    // Fill gradient
    val fillPath = Path().apply {
        addPath(path)
        lineTo(xOf(prices.size - 1), h)
        lineTo(xOf(0), h)
        close()
    }
    drawPath(
        path  = fillPath,
        brush = Brush.verticalGradient(
            colors     = listOf(fillColor, Color.Transparent),
            startY     = 0f,
            endY       = h
        )
    )

    // Line
    drawPath(
        path   = path,
        color  = lineColor,
        style  = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Last dot
    drawCircle(color = lineColor, radius = 4.dp.toPx(), center = Offset(xOf(prices.size - 1), yOf(prices.last())))
}
