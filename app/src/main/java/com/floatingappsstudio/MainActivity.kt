package com.floatingappsstudio

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .mapNotNull {
                val name = it.loadLabel(packageManager)?.toString() ?: return@mapNotNull null
                AppEntry(name, it.activityInfo.packageName)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(
                primary = Color(0xFF4659D8),
                background = Color(0xFFF6F7FB),
                surface = Color.White
            )) {
                var apps by remember { mutableStateOf(installedApps()) }
                var query by remember { mutableStateOf("") }
                val overlayAllowed = Settings.canDrawOverlays(this)
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Floating Apps Studio") },
                            actions = {
                                IconButton(onClick = { apps = installedApps() }) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Refresh")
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
                        Text("Launch installed apps or open your floating mini-tools.", color = Color.Gray)
                        Spacer(Modifier.height(14.dp))
                        if (!overlayAllowed) {
                            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFECEFFF))) {
                                Column(Modifier.padding(14.dp)) {
                                    Text("Allow display over other apps")
                                    Text("Required for floating mini-app windows.", style = MaterialTheme.typography.bodySmall)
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
                            value = query, onValueChange = { query = it },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            placeholder = { Text("Search installed apps") },
                            singleLine = true
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Installed apps", style = MaterialTheme.typography.titleMedium)
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(apps.filter { it.label.contains(query, true) }) { app ->
                                Card(modifier = Modifier.fillMaxWidth().clickable {
                                    packageManager.getLaunchIntentForPackage(app.packageName)?.let { startActivity(it) }
                                }) {
                                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Apps, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(12.dp))
                                        Text(app.label, modifier = Modifier.weight(1f))
                                        Icon(Icons.Default.OpenInNew, contentDescription = "Launch", tint = Color.Gray)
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
