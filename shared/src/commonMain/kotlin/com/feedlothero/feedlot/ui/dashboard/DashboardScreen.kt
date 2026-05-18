package com.feedlothero.feedlot.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.feedlothero.feedlot.domain.LoadMix
import com.feedlothero.feedlot.ui.settings.SettingsScreen
import com.feedlothero.feedlot.domain.LoadMixStatus
import kotlinx.datetime.*
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class DashboardScreen : Screen {

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val uriHandler = LocalUriHandler.current
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        
        // Mock Data for UI demonstration
        val totalHeadYesterday = 1250
        val totalPlannedLbs = 45000.0
        val preMixedLoads = listOf(
            LoadMix(id = 1, mixDate = today, assignedFeedDate = today, rationId = 1, penIds = listOf(1L, 2L), totalTargetLbs = 5000.0, totalActualLbs = 5010.0, status = LoadMixStatus.MIXED),
            LoadMix(id = 2, mixDate = today, assignedFeedDate = today, rationId = 2, penIds = listOf(3L, 4L, 5L), totalTargetLbs = 8000.0, totalActualLbs = 7950.0, status = LoadMixStatus.MIXED)
        )
        
        val activeLots = 12
        val openInvoices = 4
        val pensNeedingFeed = 18

        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("FeedlotHero") },
                    actions = {
                        IconButton(onClick = { navigator.push(SettingsScreen()) }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    }
                )
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                // Offline Indicator
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CloudOff, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("OFFLINE MODE", style = MaterialTheme.typography.labelSmall)
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item { DashboardHeader(today.toString(), totalHeadYesterday) }
                    item { PlannedFeedCard(totalPlannedLbs) }

                    if (preMixedLoads.isNotEmpty()) {
                        item {
                            Text("Available Pre-mixed Loads", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                        items(preMixedLoads) { load ->
                            PreMixedLoadItem(load)
                        }
                    }

                    item { QuickStatsGrid(activeLots, openInvoices, pensNeedingFeed) }

                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Avg ADG", style = MaterialTheme.typography.labelSmall)
                                    Text("3.42 lbs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Avg FCR", style = MaterialTheme.typography.labelSmall)
                                    Text("6.2:1", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = { navigator.push(ReportsScreen()) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Icon(Icons.Default.Assessment, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("View All Reports")
                        }
                    }

                    item {
                        OutlinedButton(
                            onClick = { uriHandler.openUri("https://feedlot-hero.vercel.app") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.OpenInBrowser, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open Web Version (PWA)")
                        }
                    }
                }

                Button(
                    onClick = { /* Start Daily Feed Call logic */ },
                    modifier = Modifier.fillMaxWidth().height(80.dp).padding(16.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("START DAILY FEED CALL", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    @Composable
    private fun DashboardHeader(date: String, headFedYesterday: Int) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Today", style = MaterialTheme.typography.labelLarge)
                    Text(date, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Fed Yesterday", style = MaterialTheme.typography.labelLarge)
                    Text("$headFedYesterday head", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    @Composable
    private fun PlannedFeedCard(plannedLbs: Double) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Today's Total Feed Planned", style = MaterialTheme.typography.labelLarge)
                Text("${plannedLbs.toInt()} lbs", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
            }
        }
    }

    @Composable
    private fun PreMixedLoadItem(load: LoadMix) {
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Ration ID: ${load.rationId}", style = MaterialTheme.typography.titleMedium)
                    Text("${load.totalActualLbs.toInt()} lbs mixed")
                }
                Button(onClick = { }) { Text("USE") }
            }
        }
    }

    @Composable
    private fun QuickStatsGrid(activeLots: Int, openInvoices: Int, pensNeedingFeed: Int) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard(Modifier.weight(1f), "Lots", activeLots.toString(), Icons.Default.Groups, MaterialTheme.colorScheme.secondary)
            StatCard(Modifier.weight(1f), "Invoices", openInvoices.toString(), Icons.Default.ReceiptLong, MaterialTheme.colorScheme.tertiary)
            StatCard(Modifier.weight(1f), "Need Feed", pensNeedingFeed.toString(), Icons.Default.Warning, MaterialTheme.colorScheme.error)
        }
    }

    @Composable
    private fun StatCard(modifier: Modifier, title: String, value: String, icon: ImageVector, color: androidx.compose.ui.graphics.Color) {
        Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))) {
            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(icon, contentDescription = null, tint = color)
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
                Text(title, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
