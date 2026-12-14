package com.me.maclauncher
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.text.*
import androidx.compose.ui.unit.*

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@ExperimentalMaterial3Api
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MacLauncherTheme {
                DesktopScreen()
            }
        }
    }
}

@Composable
fun DesktopScreen() {
    val timeDate by remember { mutableStateOf(TimeDateState()) }
    val batteryLevel by remember { mutableStateOf(BatteryState()) }

    // Update time/date every second
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    val context = androidx.compose.ui.platform.LocalContext.current

    androidx.compose.runtime.LaunchedEffect(lifecycleOwner.lifecycle) {
        val job = lifecycleOwner.lifecycleScope.launch {
            while (true) {
                timeDate.update()
                batteryLevel.update(context)
                kotlinx.coroutines.delay(1000)
            }
        }
        onDispose { job.cancel() }
    }

    Box(
        modifier = androidx.compose.ui.Modifier
            .fillMaxSize()
            .background(MacLauncherTheme.colorScheme.background)
    ) {
        // Full-screen dark wallpaper/background
        Box(
            modifier = androidx.compose.ui.Modifier
                .fillMaxSize()
                .background(MacLauncherTheme.colorScheme.background)
        )

        // Top Panel
        TopPanel(
            timeText = timeDate.time,
            dateText = timeDate.date,
            batteryLevel = batteryLevel.level,
            isCharging = batteryLevel.isCharging
        )

        // Bottom Dock Placeholder
        DockPlaceholder()
    }
}

@Composable
fun TopPanel(
    timeText: String,
    dateText: String,
    batteryLevel: Int,
    isCharging: Boolean
) {
    androidx.compose.material3.Surface(
        modifier = androidx.compose.ui.Modifier
            .fillMaxWidth()
            .height(48.dp),
        color = androidx.compose.ui.graphics.Color(0xE0FFFFFF),
        tonalElevation = 0.dp
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = androidx.compose.ui.Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            // Left: Time
            androidx.compose.material3.Text(
                text = timeText,
                fontSize = 14.sp,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                color = MacLauncherTheme.colorScheme.onSurface,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Normal
            )

            // Center: Date
            androidx.compose.material3.Text(
                text = dateText,
                fontSize = 13.sp,
                color = MacLauncherTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                fontWeight = androidx.compose.ui.text.font.FontWeight.Normal
            )

            // Right: Battery
            BatteryIndicator(level = batteryLevel, isCharging = isCharging)
        }
    }
}

@Composable
fun BatteryIndicator(level: Int, isCharging: Boolean) {
    val batteryColor = if (level <= 15) androidx.compose.ui.graphics.Color.Red else MacLauncherTheme.colorScheme.onSurface

    androidx.compose.foundation.layout.Row(
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
    ) {
        // Battery icon
        androidx.compose.ui.graphics.Canvas(
            modifier = androidx.compose.ui.Modifier.size(24.dp, 14.dp)
        ) {
            val strokeWidth = 1.5f
            val cornerRadius = 2f
            val inset = strokeWidth / 2
            val width = size.width
            val height = size.height
            val terminalWidth = 2f
            val terminalHeight = 6f
            val terminalX = width - terminalWidth
            val terminalY = (height - terminalHeight) / 2

            // Battery body
            val bodyRect = androidx.compose.ui.graphics.Rect(
                left = inset,
                top = inset,
                right = width - terminalWidth - inset,
                bottom = height - inset
            )
            drawRoundRect(
                color = batteryColor,
                topLeftCornerRadius = cornerRadius,
                topRightCornerRadius = cornerRadius,
                bottomLeftCornerRadius = cornerRadius,
                bottomRightCornerRadius = cornerRadius,
                style = androidx.compose.ui.graphics.Stroke(width = strokeWidth),
                size = bodyRect.size,
                topLeft = bodyRect.topLeft
            )

            // Battery terminal
            val terminalRect = androidx.compose.ui.graphics.Rect(
                left = terminalX,
                top = terminalY,
                right = terminalX + terminalWidth,
                bottom = terminalY + terminalHeight
            )
            drawRoundRect(
                color = batteryColor,
                cornerRadius = 1f,
                style = androidx.compose.ui.graphics.Fill,
                size = terminalRect.size,
                topLeft = terminalRect.topLeft
            )

            // Battery fill level
            if (level > 0) {
                val fillWidth = ((bodyRect.width() - 2) * level / 100).coerceAtLeast(2f)
                val fillRect = androidx.compose.ui.graphics.Rect(
                    left = bodyRect.left + 1,
                    top = bodyRect.top + 1,
                    right = bodyRect.left + 1 + fillWidth,
                    bottom = bodyRect.bottom - 1
                )
                drawRoundRect(
                    color = batteryColor,
                    topLeftCornerRadius = cornerRadius - 0.5f,
                    topRightCornerRadius = if (fillWidth > bodyRect.width() - 4) cornerRadius - 0.5f else 0f,
                    bottomLeftCornerRadius = cornerRadius - 0.5f,
                    bottomRightCornerRadius = if (fillWidth > bodyRect.width() - 4) cornerRadius - 0.5f else 0f,
                    style = androidx.compose.ui.graphics.Fill,
                    size = fillRect.size,
                    topLeft = fillRect.topLeft
                )
            }

            // Charging indicator
            if (isCharging) {
                val boltPath = androidx.compose.ui.graphics.Path().apply {
                    moveTo(width * 0.3f, height * 0.2f)
                    lineTo(width * 0.55f, height * 0.55f)
                    lineTo(width * 0.4f, height * 0.55f)
                    lineTo(width * 0.7f, height * 0.85f)
                    lineTo(width * 0.45f, height * 0.5f)
                    lineTo(width * 0.6f, height * 0.5f)
                    close()
                }
                drawPath(boltPath, batteryColor, style = androidx.compose.ui.graphics.Fill)
            }
        }

        // Battery percentage text
        androidx.compose.material3.Text(
            text = "$level%",
            fontSize = 12.sp,
            color = batteryColor,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
        )
    }
}

@Composable
fun DockPlaceholder() {
    androidx.compose.material3.Surface(
        modifier = androidx.compose.ui.Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp, start = 24.dp, end = 24.dp)
            .height(80.dp),
        color = androidx.compose.ui.graphics.Color(0xE0FFFFFF),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
        tonalElevation = 0.dp
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = androidx.compose.ui.Modifier
                .fillMaxSize(),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            androidx.compose.material3.Text(
                text = "Dock (empty placeholder)",
                fontSize = 14.sp,
                color = MacLauncherTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}

data class TimeDateState(
    var time: String = "",
    var date: String = ""
) {
    fun update() {
        val now = Date()
        time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
        date = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(now)
    }
}

data class BatteryState(
    var level: Int = 100,
    var isCharging: Boolean = false
) {
    fun update(context: Context) {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val batteryStatus = context.registerReceiver(null, filter)
        if (batteryStatus != null) {
            level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, 100)
            val scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            level = (level * 100 / scale).coerceIn(0, 100)
            val status = batteryStatus.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                         status == BatteryManager.BATTERY_STATUS_FULL
        }
    }
}
