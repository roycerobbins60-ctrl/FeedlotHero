package com.feedlothero.feedlot.ui.feedcall

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.koin.getScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.feedlothero.feedlot.domain.DailyFeedPlan
import com.feedlothero.feedlot.domain.LoadMix
import com.feedlothero.feedlot.domain.LoadMixStatus
import com.feedlothero.feedlot.ui.mixing.MixingScreen
import kotlinx.datetime.*
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class DailyFeedCallScreen : Screen {

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val today = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date }
        
        // Mock data for UI development
        val pens = remember {
            listOf(
                DailyFeedPlan(id = 1, feedDate = today, penId = 1, rationId = 1, plannedAsFedLbs = 1200.0),
                DailyFeedPlan(id = 2, feedDate = today, penId = 2, rationId = 1, plannedAsFedLbs = 1500.0),
                DailyFeedPlan(id = 3, feedDate = today, penId = 3, rationId = 2, plannedAsFedLbs = 2000.0),
                DailyFeedPlan(id = 4, feedDate = today, penId = 4, rationId = 2, plannedAsFedLbs = 1800.0)
            )
        }
        
        val preMixedLoads = remember {
            listOf(
                LoadMix(id = 10, mixDate = today, assignedFeedDate = today, rationId = 1, penIds = listOf(10L), totalTargetLbs = 5000.0, totalActualLbs = 5000.0, status = LoadMixStatus.MIXED)
            )
        }

        var selectedPens by remember { mutableStateOf(setOf<Long>()) }
        var extraLbs by remember { mutableStateOf("0") }
        
        val totalSelectedLbs = pens.filter { it.id in selectedPens }.sumOf { it.plannedAsFedLbs }
        val targetTotal = totalSelectedLbs + (extraLbs.toDoubleOrNull() ?: 0.0)

        Scaffold(
            topBar = {
                TopAppBar(title = { Text("Daily Feed Call") })
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    item {
                        Text("Select Pens to Feed", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    items(pens) { plan ->
                        val isSelected = plan.id in selectedPens
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedPens = if (isSelected) selectedPens - plan.id else selectedPens + plan.id
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Pen ${plan.penId}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                Text("Planned: ${plan.plannedAsFedLbs.toInt()} lbs", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    if (preMixedLoads.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(24.dp))
                            Text("Pre-mixed Available Today", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        items(preMixedLoads) { load ->
                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Ration ${load.rationId}", fontWeight = FontWeight.Bold)
                                        Text("${load.totalActualLbs.toInt()} lbs available")
                                    }
                                    Button(onClick = { /* Handle Use Pre-mixed */ }) {
                                        Text("USE")
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Planned Total:")
                            Text("${totalSelectedLbs.toInt()} lbs", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = extraLbs,
                            onValueChange = { if (it.all { char -> char.isDigit() }) extraLbs = it },
                            label = { Text("Extra Load to Mix (lbs)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("TOTAL LOAD:", style = MaterialTheme.typography.titleLarge)
                            Text("${targetTotal.toInt()} lbs", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { 
                        if (selectedPens.isNotEmpty()) {
                            navigator.push(MixingScreen(
                                targetLbs = targetTotal,
                                rationId = 1, // Simplified for now, should be based on selection
                                penIds = selectedPens.toList()
                            ))
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = selectedPens.isNotEmpty()
                ) {
                    Text("START MIXING")
                }
            }
        }
    }
}
