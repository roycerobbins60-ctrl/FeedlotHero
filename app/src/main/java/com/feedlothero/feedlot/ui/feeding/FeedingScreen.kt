package com.feedlothero.feedlot.ui.feeding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.datetime.LocalDate
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
@Composable
fun FeedingScreen(
    onNavigateBack: () -> Unit,
    onFeedingDone: () -> Unit,
    viewModel: FeedingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isDone) {
        LaunchedEffect(Unit) {
            onFeedingDone()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Feeding Load #${uiState.loadMix?.id ?: ""}") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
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
            Text("Remaining: ${uiState.remainingLbs.toInt()} lbs", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(uiState.penDeliveries) { delivery ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = if (delivery.isFed) CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant) else CardDefaults.cardColors()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Pen ${delivery.pen.penNumber}", fontWeight = FontWeight.Bold)
                                Text("Target: ${delivery.targetLbs.toInt()} lbs")
                                if (!delivery.isFed) {
                                    OutlinedTextField(
                                        value = if (delivery.actualLbs == 0.0) "" else delivery.actualLbs.toInt().toString(),
                                        onValueChange = { viewModel.onActualLbsChange(delivery.pen.id, it) },
                                        label = { Text("Actual Fed") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else {
                                    Text("Fed: ${delivery.actualLbs.toInt()} lbs", color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            if (!delivery.isFed) {
                                IconButton(onClick = { viewModel.markAsFed(delivery.pen.id) }) {
                                    Icon(Icons.Default.Check, contentDescription = "Confirm")
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.doneFeeding() },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("FINISH FEEDING")
            }
        }

        if (uiState.showLeftoverDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissLeftoverDialog() },
                title = { Text("Leftover Feed") },
                text = { Text("${uiState.remainingLbs.toInt()} lbs left. Save for next feeding?") },
                confirmButton = {
                    Button(onClick = { viewModel.saveAndFinish() }) { Text("Yes") }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.saveAndFinish() }) { Text("Discard") }
                }
            )
        }
    }
}
