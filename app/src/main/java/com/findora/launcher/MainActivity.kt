package com.findora.launcher

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val Background = Color(0xFF11111B)
private val Panel = Color(0xFF211F2D)
private val Accent = Color(0xFFB9A5FF)
private val SecondaryText = Color(0xFFBEB9CD)

data class LaunchApp(val label: String, val packageName: String, val launchIntent: Intent)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FindoraLauncher() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FindoraLauncher() {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var apps by remember { mutableStateOf(loadLaunchableApps(context)) }
    var showAll by remember { mutableStateOf(false) }

    val visibleApps = remember(query, apps, showAll) {
        val filtered = if (query.isBlank()) apps else apps.filter {
            it.label.contains(query.trim(), ignoreCase = true) ||
                it.packageName.contains(query.trim(), ignoreCase = true)
        }
        if (query.isBlank() && !showAll) filtered.take(12) else filtered
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            onPrimary = Background,
            background = Background,
            surface = Panel,
            onSurface = Color(0xFFF5F1FF),
            secondary = Color(0xFF9DD9D2)
        )
    ) {
        Scaffold(containerColor = Background) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = Accent.copy(alpha = .15f), shape = RoundedCornerShape(15.dp)) {
                        Icon(Icons.Default.Search, null, tint = Accent,
                            modifier = Modifier.padding(12.dp).size(27.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("FINDORA", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp)
                        Text("Your search-first home", color = SecondaryText,
                            style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { apps = loadLaunchableApps(context) }) {
                        Icon(Icons.Default.Refresh, "Refresh apps", tint = SecondaryText)
                    }
                }

                Spacer(Modifier.height(24.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search apps on your phone…") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, "Clear")
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Accent,
                        unfocusedBorderColor = Color(0xFF514B62),
                        cursorColor = Accent
                    )
                )

                Spacer(Modifier.height(18.dp))
                Text("QUICK SETTINGS", color = Accent, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(10.dp))
                val settings = listOf(
                    Triple("Wi-Fi", Icons.Default.Wifi, Settings.ACTION_WIFI_SETTINGS),
                    Triple("Bluetooth", Icons.Default.Bluetooth, Settings.ACTION_BLUETOOTH_SETTINGS),
                    Triple("Display", Icons.Default.BrightnessMedium, Settings.ACTION_DISPLAY_SETTINGS),
                    Triple("Battery", Icons.Default.BatteryFull, Settings.ACTION_BATTERY_SAVER_SETTINGS),
                    Triple("Storage", Icons.Default.Storage, Settings.ACTION_INTERNAL_STORAGE_SETTINGS),
                    Triple("Apps", Icons.Default.Apps, Settings.ACTION_APPLICATION_SETTINGS)
                )
                settings.chunked(3).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        rowItems.forEach { (label, icon, action) ->
                            Card(
                                modifier = Modifier.weight(1f).padding(bottom = 8.dp)
                                    .clickable { openSettings(context, action) },
                                colors = CardDefaults.cardColors(containerColor = Panel),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    Modifier.fillMaxWidth().padding(vertical = 13.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(icon, null, tint = Accent)
                                    Spacer(Modifier.height(5.dp))
                                    Text(label, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (query.isBlank()) "YOUR APPS" else "SEARCH RESULTS",
                        color = Accent, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.weight(1f))
                    if (query.isBlank()) {
                        TextButton(onClick = { showAll = !showAll }) {
                            Text(if (showAll) "Show less" else "See all")
                        }
                    }
                }

                if (visibleApps.isEmpty()) {
                    Column(
                        Modifier.fillMaxWidth().padding(top = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.SearchOff, null, tint = SecondaryText,
                            modifier = Modifier.size(38.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("No matching apps", fontWeight = FontWeight.SemiBold)
                        Text("Try another app name.", color = SecondaryText)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        items(visibleApps, key = { it.packageName }) { app ->
                            AppRow(app) {
                                try { context.startActivity(app.launchIntent) }
                                catch (_: ActivityNotFoundException) { }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("FINDORA LAUNCHER • MVP 0.1", color = SecondaryText,
                        style = MaterialTheme.typography.labelSmall)
                    TextButton(onClick = {
                        val intent = Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://www.google.com/search?q=" + Uri.encode(query)))
                        try { context.startActivity(intent) } catch (_: Exception) { }
                    }) {
                        Icon(Icons.Default.Public, null)
                        Spacer(Modifier.width(4.dp))
                        Text("Web")
                    }
                }
            }
        }
    }
}

@Composable
private fun AppRow(app: LaunchApp, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Accent.copy(alpha = .13f), shape = CircleShape) {
                Icon(Icons.Default.Apps, null, tint = Accent,
                    modifier = Modifier.padding(10.dp).size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(app.label, fontWeight = FontWeight.SemiBold)
                Text(app.packageName, color = SecondaryText,
                    style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
            Icon(Icons.Default.ChevronRight, null, tint = SecondaryText)
        }
    }
}

private fun loadLaunchableApps(context: Context): List<LaunchApp> {
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    @Suppress("DEPRECATION")
    val activities = context.packageManager.queryIntentActivities(intent, 0)
    return activities.mapNotNull { info ->
        val packageName = info.activityInfo.packageName
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            ?: return@mapNotNull null
        LaunchApp(
            info.loadLabel(context.packageManager).toString(),
            packageName,
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }.distinctBy { it.packageName }
        .sortedBy { it.label.lowercase(Locale.ROOT) }
}

private fun openSettings(context: Context, action: String) {
    try {
        context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: ActivityNotFoundException) {
        try {
            context.startActivity(
                Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Exception) { }
    }
}

