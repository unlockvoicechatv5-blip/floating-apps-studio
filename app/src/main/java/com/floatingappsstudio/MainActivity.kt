package com.floatingappsstudio

import android.app.ActivityOptions
import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class AppEntry(val label: String, val packageName: String)

class MainActivity : ComponentActivity() {
    private fun installedApps(): List<AppEntry> {
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            .mapNotNull { resolveInfo ->
                val name = resolveInfo.loadLabel(packageManager)?.toString() ?: return@mapNotNull null
                AppEntry(name, resolveInfo.activityInfo.packageName)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    private fun launchApp(packageName: String, tryFloating: Boolean) {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent == null) {
            Toast.makeText(this, "This app does not provide a launch screen.", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            if (tryFloating) {
                // Android honors launch bounds only on devices/configurations that support freeform windows.
                val bounds = Rect(36, 120, 900, 1500)
                val options = ActivityOptions.makeBasic().setLaunchBounds(bounds)
                startActivity(launchIntent, options.toBundle())
                Toast.makeText(this, "Requested a floating window. Android/device support may vary.", Toast.LENGTH_LONG).show()
            } else {
                startActivity(launchIntent)
            }
        } catch (_: Exception) {
            if (tryFloating) {
                try {
                    startActivity(launchIntent)
                    Toast.makeText(this, "Freeform launch isn't available here; opened normally.", Toast.LENGTH_LONG).show()
                } catch (_: Exception) {
                    Toast.makeText(this, "Couldn't open this app.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Couldn't open this app.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("floating_apps_studio", MODE_PRIVATE)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(
                primary = Color(0xFF4659D8),
                background = Color(0xFFF6F7FB),
                surface = Color.White
            )) {
                var apps by remember { mutableStateOf(installedApps()) }
                var query by remember { mutableStateOf("") }
                var favoritesOnly by remember { mutableStateOf(false) }
                var favorites by remember {
                    mutableStateOf(prefs.getStringSet("favorite_apps", emptySet())?.toSet() ?: emptySet())
                }
                val overlayAllowed = Settings.canDrawOverlays(this)
                val visibleApps = apps.filter {
                    it.label.contains(query, true) && (!favoritesOnly || favorites.contains(it.packageName))
                }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Floating Apps Studio") },
                            actions = {
                                IconButton(onClick = { apps = installedApps() }) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Refresh apps")
                                }
                            }
                        )
                    }
                ) { padding ->
                    Column(
                        Modifier.fillMaxSize().background(Color(0xFFF6F7FB))
                            .padding(padding).padding(16.dp)
                    ) {
                        Text("Your multitasking space", style = MaterialTheme.typography.headlineSmall)
                        Text("Choose apps from your phone and try opening them in Android freeform windows.", color = Color.Gray)
                        Spacer(Modifier.height(12.dp))

                        if (!overlayAllowed) {
                            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFECEFFF))) {
                                Column(Modifier.padding(14.dp)) {
                                    Text("Allow display over other apps")
                                    Text("This permission is for Floating Apps Studio's own mini-windows, not for embedding other apps.", style = MaterialTheme.typography.bodySmall)
                                    Button(onClick = {
                                        startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                                    }) { Text("Grant permission") }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { openMiniWindow("Notes") }, enabled = overlayAllowed) { Text("Open Notes") }
                            OutlinedButton(onClick = { openMiniWindow("Calculator") }, enabled = overlayAllowed) { Text("Calculator") }
                        }
                        Spacer(Modifier.height(14.dp))

                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            placeholder = { Text("Search all launchable apps") },
                            singleLine = true
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Apps on your phone", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            TextButton(onClick = { favoritesOnly = !favoritesOnly }) {
                                Text(if (favoritesOnly) "Show all" else "My apps ★")
                            }
                        }
                        Text("Tap Open for normal launch, or Try floating for a system freeform window when your device supports it.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Spacer(Modifier.height(6.dp))

                        if (visibleApps.isEmpty()) {
                            Text(
                                if (favoritesOnly) "No saved apps yet. Tap ★ beside an app to add it here." else "No matching apps found.",
                                color = Color.Gray,
                                modifier = Modifier.padding(12.dp)
                            )
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                items(visibleApps, key = { it.packageName }) { app ->
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(Modifier.padding(10.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Apps, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                                Spacer(Modifier.width(10.dp))
                                                Text(app.label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                                                TextButton(onClick = {
                                                    val updated = favorites.toMutableSet()
                                                    if (!updated.add(app.packageName)) updated.remove(app.packageName)
                                                    favorites = updated
                                                    prefs.edit().putStringSet("favorite_apps", updated).apply()
                                                }) {
                                                    Text(if (favorites.contains(app.packageName)) "★" else "☆")
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                OutlinedButton(
                                                    onClick = { launchApp(app.packageName, false) },
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(Icons.Default.OpenInNew, contentDescription = null)
                                                    Spacer(Modifier.width(5.dp))
                                                    Text("Open")
                                                }
                                                Button(
                                                    onClick = { launchApp(app.packageName, true) },
                                                    modifier = Modifier.weight(1f)
                                                ) { Text("Try floating") }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun openMiniWindow(kind: String) {
        startService(Intent(this, FloatingWindowService::class.java).putExtra("kind", kind))
    }
}
