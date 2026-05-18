package com.feedlothero.feedlot.ui.pen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.feedlothero.feedlot.domain.PerformanceCalculator
import com.feedlothero.feedlot.domain.Pen
import com.feedlothero.feedlot.domain.PenFeedingRecord
import kotlinx.datetime.*
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class PenHistoryScreen(private val penId: Long) : Screen {

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        
        // Mock data
        val pen = remember { Pen(id = penId, penNumber = "P-$penId", currentRationId = 1L) }
        val feedingRecords = remember {
            listOf(
                PenFeedingRecord(id = 1, feedDate = today, penId = penId, loadMixId = 100L, lbsFed = 1250.0, rationId = 1L),
                PenFeedingRecord(id = 2, feedDate = today.minus(1, DateTimeUnit.DAY), penId = penId, loadMixId = 99L, lbsFed = 1240.0, rationId = 1L),
                PenFeedingRecord(id = 3, feedDate = today.minus(2, DateTimeUnit.DAY), penId = penId, loadMixId = 98L, lbsFed = 1260.0, rationId = 1L)
            )
        }

        // Performance Calculations
        val totalFedLast3Days = feedingRecords.sumOf { it.lbsFed }
        val avgFed = if (feedingRecords.isNotEmpty()) totalFedLast3Days / feedingRecords.size else 0.0
        val dmPct = 0.65 // 65% DM
        val lbsDMIntake = avgFed * dmPct
        val negMcalPerCwt = 62.0 // Mock ration energy
        
        val estimatedADG = PerformanceCalculator.estimateDailyGain(lbsDMIntake, negMcalPerCwt)
        val fcr = PerformanceCalculator.calculateFCR(avgFed, estimatedADG)

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Pen ${pen.penNumber} History") },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                // Performance Summary
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        PerformanceStat("Avg Fed", "${avgFed.toInt()} lbs")
                        PerformanceStat("Est. ADG", (estimatedADG.toInt()).toString() + " lbs")
                        PerformanceStat("FCR (As-Fed)", (fcr.toInt()).toString() + ":1")
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text("Feeding History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(feedingRecords) { record ->
                        FeedingHistoryItem(record)
                    }
                }
            }
        }
    }

    @Composable
    private fun PerformanceStat(label: String, value: String) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }

    @Composable
    private fun FeedingHistoryItem(record: PenFeedingRecord) {
        OutlinedCard(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(record.feedDate.toString(), fontWeight = FontWeight.Bold)
                    Text("Ration ID: ${record.rationId}", style = MaterialTheme.typography.bodySmall)
                }
                Text("${record.lbsFed.toInt()} lbs", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
