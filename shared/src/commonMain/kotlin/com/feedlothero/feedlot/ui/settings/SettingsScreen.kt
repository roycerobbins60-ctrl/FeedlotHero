package com.feedlothero.feedlot.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.feedlothero.feedlot.data.SyncManager
import org.koin.compose.koinInject

class SettingsScreen : Screen {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val syncManager = koinInject<SyncManager>()
        
        var feedlotName by remember { mutableStateOf("Main Street Feedlot") }
        var cloudSyncEnabled by remember { mutableStateOf(false) }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Settings") },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text("General Configuration", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = feedlotName,
                        onValueChange = { feedlotName = it },
                        label = { Text("Feedlot Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Enable Cloud Sync (Supabase)")
                        Switch(
                            checked = cloudSyncEnabled,
                            onCheckedChange = { 
                                cloudSyncEnabled = it
                                syncManager.setCloudSyncEnabled(it)
                            }
                        )
                    }
                }

                item {
                    Text("Branding", style = MaterialTheme.typography.titleMedium)
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(64.dp).padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(48.dp))
                            }
                            Column {
                                Text("Feedlot Logo", style = MaterialTheme.typography.bodyLarge)
                                TextButton(onClick = { /* Upload Logic */ }) {
                                    Text("UPLOAD LOGO")
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Data & Backup", style = MaterialTheme.typography.titleMedium)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { /* Export CSV */ },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("EXPORT DATABASE (CSV/JSON)")
                        }
                        
                        OutlinedButton(
                            onClick = { /* Restore Logic */ },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("RESTORE FROM BACKUP")
                        }
                    }
                }

                item {
                    HorizontalDivider()
                    TextButton(
                        onClick = { navigator.push(HelpScreen()) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Help, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("HELP & QUICK START GUIDE")
                    }
                }
            }
        }
    }
}

class HelpScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Help & Quick Start") },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                item {
                    Text("Welcome to FeedlotHero!", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    HelpSection("Daily Workflow", "1. Dashboard checks\n2. Run 'Daily Feed Call'\n3. Load & Mix ingredients\n4. Deliver to pens")
                    HelpSection("Cattle Health", "Log treatments immediately in the 'Health' tab to maintain accurate inventory and withdrawal dates.")
                    HelpSection("Billing", "Invoices can be generated at any time from the Billing tab based on actual feed and yardage recorded.")
                }
            }
        }
    }

    @Composable
    private fun HelpSection(title: String, content: String) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(content, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
