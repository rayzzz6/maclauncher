package com.me.maclauncher

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PanelColor = Color(0xCC1E1E1E)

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
    val context = LocalContext.current
    var time by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var level by remember { mutableIntStateOf(100) }
    var charging by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            val now = Date()
            time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
            date = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(now)
            val (l, c) = readBattery(context)
            level = l
            charging = c
            delay(1000)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MacLauncherTheme.colorScheme.background)
    ) {
        TopPanel(
            timeText = time,
            dateText = date,
            batteryLevel = level,
            isCharging = charging,
            modifier = Modifier.align(Alignment.TopCenter)
        )
        DockPlaceholder(modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
fun TopPanel(
    timeText: String,
    dateText: String,
    batteryLevel: Int,
    isCharging: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = PanelColor
    ) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .height(40.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = timeText,
                fontSize = 14.sp,
                fontFamily = FontFamily.Monospace,
                color = MacLauncherTheme.colorScheme.onSurface
            )
            Text(
                text = dateText,
                fontSize = 13.sp,
                color = MacLauncherTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            BatteryIndicator(level = batteryLevel, isCharging = isCharging)
        }
    }
}

@Composable
fun BatteryIndicator(level: Int, isCharging: Boolean) {
    val batteryColor =
        if (level <= 15) Color.Red else MacLauncherTheme.colorScheme.onSurface
    val boltColor = MacLauncherTheme.colorScheme.background

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Canvas(modifier = Modifier.size(26.dp, 14.dp)) {
            val stroke = 1.5.dp.toPx()
            val termW = 2.dp.toPx()
            val termH = size.height * 0.4f
            val bodyW = size.width - termW
            val h = size.height
            val oneDp = 1.dp.toPx()

            // Body outline
            drawRoundRect(
                color = batteryColor,
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(bodyW - stroke, h - stroke),
                cornerRadius = CornerRadius(3.dp.toPx()),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
            )

            // Terminal nub
            drawRoundRect(
                color = batteryColor,
                topLeft = Offset(bodyW, (h - termH) / 2),
                size = Size(termW, termH),
                cornerRadius = CornerRadius(oneDp)
            )

            // Fill level
            val pad = stroke + oneDp
            val fillW = (bodyW - pad * 2) * level.coerceIn(0, 100) / 100f
            if (fillW > 0f) {
                drawRoundRect(
                    color = batteryColor,
                    topLeft = Offset(pad, pad),
                    size = Size(fillW, h - pad * 2),
                    cornerRadius = CornerRadius(oneDp)
                )
            }

            // Charging bolt
            if (isCharging) {
                val cx = bodyW / 2
                val bolt = Path().apply {
                    moveTo(cx + oneDp, h * 0.15f)
                    lineTo(cx - 3 * oneDp, h * 0.55f)
                    lineTo(cx, h * 0.55f)
                    lineTo(cx - oneDp, h * 0.85f)
                    lineTo(cx + 3 * oneDp, h * 0.45f)
                    lineTo(cx, h * 0.45f)
                    close()
                }
                drawPath(bolt, boltColor)
            }
        }

        Text(
            text = "$level%",
            fontSize = 12.sp,
            color = batteryColor,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun DockPlaceholder(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 16.dp, start = 24.dp, end = 24.dp)
            .height(80.dp),
        color = PanelColor,
        shape = RoundedCornerShape(28.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Dock (empty placeholder)",
                fontSize = 14.sp,
                color = MacLauncherTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}

private fun readBattery(context: Context): Pair<Int, Boolean> {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        ?: return 100 to false
    val raw = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 100)
    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
        status == BatteryManager.BATTERY_STATUS_FULL
    return (raw * 100 / scale).coerceIn(0, 100) to charging
}
