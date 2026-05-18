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
import androidx.hilt.navigation.compose.hiltViewModel
import com.feedlothero.feedlot.data.*
import kotlinx.datetime.*
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
@Composable
fun DailyFeedCallScreen(
    onNavigateBack: () -> Unit,
    onNavigateToMixing: (Long) -> Unit,
    onNavigateToFeeding: (Long) -> Unit,
    onNavigateToPreMixed: () -> Unit,
    onNavigateToPenHistory: (Long) -> Unit,
    viewModel: FeedCallViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val allPreMixed by viewModel.allPreMixedLoads.collectAsState()
    val today = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date }

    LaunchedEffect(uiState.navigateToLoadId) {
        uiState.navigateToLoadId?.let {
            onNavigateToMixing(it)
            viewModel.onNavigated()
        }
    }

    LaunchedEffect(uiState.navigateToFeedingId) {
        uiState.navigateToFeedingId?.let {
            onNavigateToFeeding(it)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daily Feed Call") },
                actions = {
                    IconButton(onClick = onNavigateToPreMixed) {
                        BadgedBox(badge = {
                            if (allPreMixed.isNotEmpty()) {
                                Badge { Text(allPreMixed.size.toString()) }
                            }
                        }) {
                            Icon(Icons.Default.RadioButtonUnchecked, contentDescription = "Pre-Mixed")
                        }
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
            LazyColumn(modifier = Modifier.weight(1f)) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Select Pens to Feed", style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = { /* Date Picker */ }) {
                            Text(uiState.selectedDate.toString())
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                
                items(uiState.penFeedCalls) { call ->
                    val isSelected = uiState.selectedPenIds.contains(call.pen.id)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.togglePenSelection(call.pen.id) }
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
                            Text("Pen ${call.pen.penNumber}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                            Text("Planned: ${call.plannedLbs.toInt()} lbs | Ration: ${call.ration?.name ?: "None"}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                if (uiState.existingLoadMixes.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                        Text("Recent Loads", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    items(uiState.existingLoadMixes) { load ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Load #${load.id}", fontWeight = FontWeight.Bold)
                                    Text("Status: ${load.status}")
                                }
                                when (load.status) {
                                    LoadMixStatus.MIXING -> Button(onClick = { onNavigateToMixing(load.id) }) { Text("Resume") }
                                    LoadMixStatus.MIXED -> Button(onClick = { onNavigateToFeeding(load.id) }) { Text("Feed") }
                                    else -> {}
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
                        Text("${uiState.loadSizeToMix.toInt()} lbs", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = if (uiState.loadSizeToMix == 0.0) "" else uiState.loadSizeToMix.toInt().toString(),
                        onValueChange = { viewModel.onLoadSizeChange(it) },
                        label = { Text("Override Total Load (lbs)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("TOTAL TO MIX:", style = MaterialTheme.typography.titleLarge)
                        Text("${uiState.loadSizeToMix.toInt()} lbs", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.startMixing() },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = uiState.selectedPenIds.isNotEmpty()
            ) {
                Text("START MIXING")
            }
        }
    }
}
