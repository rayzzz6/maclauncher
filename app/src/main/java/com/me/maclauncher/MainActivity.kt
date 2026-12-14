package com.me.maclauncher

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BarColor = Color(0x66000000)
private val DockColor = Color(0x40FFFFFF)
private val Wallpaper = Brush.linearGradient(
    colors = listOf(Color(0xFF1B1464), Color(0xFF6B2F9E), Color(0xFFE0457B), Color(0xFFFF9966))
)

// Packages shown first in the dock (if installed). Add your own.
private val PreferredPackages = listOf(
    "com.winlator",
    "com.android.chrome",
    "com.termux",
    "com.android.settings",
    "com.google.android.apps.photos"
)

data class AppItem(val label: String, val pkg: String, val icon: ImageBitmap)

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
    var apps by remember { mutableStateOf(emptyList<AppItem>()) }
    var showLaunchpad by remember { mutableStateOf(false) }
    var clock by remember { mutableStateOf("") }
    var level by remember { mutableIntStateOf(100) }
    var charging by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.Default) { loadApps(context) }
    }

    LaunchedEffect(Unit) {
        while (true) {
            clock = SimpleDateFormat("EEE MMM d   HH:mm", Locale.getDefault()).format(Date())
            val (l, c) = readBattery(context)
            level = l
            charging = c
            delay(1000)
        }
    }

    BackHandler(enabled = showLaunchpad) { showLaunchpad = false }

    val pinned = remember(apps) {
        (PreferredPackages.mapNotNull { p -> apps.firstOrNull { it.pkg == p } } + apps)
            .distinctBy { it.pkg }
            .take(5)
    }

    Box(modifier = Modifier.fillMaxSize().background(Wallpaper)) {
        MenuBar(
            clock = clock,
            level = level,
            charging = charging,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        Dock(
            apps = pinned,
            onLaunch = { launchApp(context, it.pkg) },
            onLaunchpad = { showLaunchpad = true },
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        if (showLaunchpad) {
            Launchpad(
                apps = apps,
                onLaunch = {
                    showLaunchpad = false
                    launchApp(context, it.pkg)
                },
                onClose = { showLaunchpad = false }
            )
        }
    }
}

@Composable
fun MenuBar(clock: String, level: Int, charging: Boolean, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(BarColor)
            .statusBarsPadding()
            .height(30.dp)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("\uD83C\uDF4E", fontSize = 14.sp)
            Spacer(Modifier.width(14.dp))
            Text("Finder", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.width(14.dp))
            Text("File", fontSize = 13.sp, color = Color.White)
            Spacer(Modifier.width(12.dp))
            Text("Edit", fontSize = 13.sp, color = Color.White)
            Spacer(Modifier.width(12.dp))
            Text("View", fontSize = 13.sp, color = Color.White)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            BatteryIcon(level = level, charging = charging)
            Spacer(Modifier.width(4.dp))
            Text("$level%", fontSize = 12.sp, color = Color.White)
            Spacer(Modifier.width(12.dp))
            Text(clock, fontSize = 13.sp, color = Color.White)
        }
    }
}

@Composable
fun BatteryIcon(level: Int, charging: Boolean) {
    val color = if (level <= 15 && !charging) Color(0xFFFF5555) else Color.White
    Canvas(modifier = Modifier.size(24.dp, 12.dp)) {
        val stroke = 1.2.dp.toPx()
        val nubW = 2.dp.toPx()
        val bodyW = size.width - nubW
        val h = size.height
        drawRoundRect(
            color = color,
            topLeft = Offset(stroke / 2, stroke / 2),
            size = Size(bodyW - stroke, h - stroke),
            cornerRadius = CornerRadius(3.dp.toPx()),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(bodyW, h * 0.3f),
            size = Size(nubW, h * 0.4f),
            cornerRadius = CornerRadius(1.dp.toPx())
        )
        val pad = stroke + 1.dp.toPx()
        val fillW = (bodyW - pad * 2) * level.coerceIn(0, 100) / 100f
        if (fillW > 0f) {
            drawRoundRect(
                color = if (charging) Color(0xFF4CD964) else color,
                topLeft = Offset(pad, pad),
                size = Size(fillW, h - pad * 2),
                cornerRadius = CornerRadius(1.dp.toPx())
            )
        }
    }
}

@Composable
fun Dock(
    apps: List<AppItem>,
    onLaunch: (AppItem) -> Unit,
    onLaunchpad: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(bottom = 14.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(DockColor)
            .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(26.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LaunchpadButton(onClick = onLaunchpad)
        apps.forEach { app ->
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onLaunch(app) }
            )
        }
    }
}

@Composable
fun LaunchpadButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF4A4A4F), Color(0xFF2A2A2E))))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(30.dp)) {
            val cell = size.width / 3f
            for (r in 0..2) {
                for (c in 0..2) {
                    drawCircle(
                        color = Color.White,
                        radius = cell * 0.22f,
                        center = Offset(cell * c + cell / 2, cell * r + cell / 2)
                    )
                }
            }
        }
    }
}

@Composable
fun Launchpad(apps: List<AppItem>, onLaunch: (AppItem) -> Unit, onClose: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE6101018))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClose() }
    ) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Spacer(Modifier.height(36.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.fillMaxSize().navigationBarsPadding(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                items(apps) { app ->
                    Column(
                        modifier = Modifier
                            .clickable { onLaunch(app) }
                            .padding(horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            bitmap = app.icon,
                            contentDescription = app.label,
                            modifier = Modifier.size(58.dp).clip(RoundedCornerShape(15.dp))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = app.label,
                            fontSize = 11.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

private fun loadApps(context: Context): List<AppItem> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(intent, 0)
        .filter { it.activityInfo.packageName != context.packageName }
        .distinctBy { it.activityInfo.packageName }
        .map {
            AppItem(
                label = it.loadLabel(pm).toString(),
                pkg = it.activityInfo.packageName,
                icon = it.loadIcon(pm).toBitmap(144, 144).asImageBitmap()
            )
        }
        .sortedBy { it.label.lowercase() }
}

private fun launchApp(context: Context, pkg: String) {
    context.packageManager.getLaunchIntentForPackage(pkg)?.let {
        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(it)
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
