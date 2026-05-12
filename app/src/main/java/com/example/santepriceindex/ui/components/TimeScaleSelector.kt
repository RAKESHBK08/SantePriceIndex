package com.example.santepriceindex.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.santepriceindex.data.TimeScale
import com.example.santepriceindex.ui.theme.*

@Composable
fun TimeScaleSelector(
    selected: TimeScale,
    onSelect: (TimeScale) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = appColors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(c.surfaceVariant)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        TimeScale.entries.forEach { scale ->
            val isSelected = scale == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) c.primary else androidx.compose.ui.graphics.Color.Transparent)
                    .clickable { onSelect(scale) }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text  = scale.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) c.background else c.textSecondary
                )
            }
        }
    }
}
