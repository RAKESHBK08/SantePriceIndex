package com.example.santepriceindex.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.santepriceindex.ui.theme.appColors
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    val c = appColors
    var progress by remember { mutableStateOf(0f) }
    
    // 5-second timer with progress updates
    LaunchedEffect(Unit) {
        val duration = 5000L
        val intervals = 100
        val step = duration / intervals
        for (i in 1..intervals) {
            delay(step)
            progress = i / intervals.toFloat()
        }
        onTimeout()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // SMI Logo
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(c.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "SMI",
                color = c.background,
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Welcome to Sante Price Index",
            style = MaterialTheme.typography.headlineMedium.copy(color = c.textPrimary)
        )
        
        Text(
            text = "Wait a sec while loading...",
            style = MaterialTheme.typography.bodyMedium.copy(color = c.textSecondary)
        )

        Spacer(Modifier.height(32.dp))

        // Loading Meter
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(8.dp)
                .clip(CircleShape),
            color = c.primary,
            trackColor = c.surfaceVariant
        )
    }
}
