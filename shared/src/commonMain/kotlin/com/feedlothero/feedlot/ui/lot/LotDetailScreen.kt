package com.feedlothero.feedlot.ui.lot

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.feedlothero.feedlot.domain.Lot
import com.feedlothero.feedlot.domain.PerformanceCalculator
import kotlinx.datetime.*
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class LotDetailScreen(private val lotId: Long) : Screen {

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

        // Mock Lot Data
        val lot = remember { 
            Lot(lotId, 1, "L-101", 1L, today, 100, 600.0, "Steers")
        }

        // Mock accumulated performance
        val totalDMI = 45000.0
        val totalDaysInYard = 30
        val avgDMI = totalDMI / (lot.headCount * totalDaysInYard)
        val negMcalPerCwt = 62.0
        
        val estADG = PerformanceCalculator.estimateDailyGain(avgDMI, negMcalPerCwt)
        val estCurrentWeight = lot.estimatedStartWeightLbs + (estADG * totalDaysInYard)
        val fcr = PerformanceCalculator.calculateFCR(avgDMI / 0.65, estADG) // As-fed approx

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Lot ${lot.lotNumber} Details") },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Performance Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        StatRow("Estimated Current Weight", "${estCurrentWeight.toInt()} lbs")
                        StatRow("Cumulative DMI", "${totalDMI.toInt()} lbs")
                        StatRow("Avg Daily Gain", estADG.toString().take(4) + " lbs")
                        StatRow("Feed Conversion (FCR)", fcr.toString().take(4) + ":1")
                    }
                }
                
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Lot Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Head Count: ${lot.headCount}")
                        Text("Start Weight: ${lot.estimatedStartWeightLbs.toInt()} lbs")
                        Text("Arrival Date: ${lot.arrivalDate}")
                    }
                }
            }
        }
    }

    @Composable
    private fun StatRow(label: String, value: String) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label)
            Text(value, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}
