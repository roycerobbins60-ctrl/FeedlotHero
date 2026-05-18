package com.feedlothero.feedlot.ui.mixing

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
@Composable
fun MixingScreen(
    onNavigateBack: () -> Unit,
    onMixingDone: (Long) -> Unit,
    viewModel: MixingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isDone) {
        LaunchedEffect(Unit) {
            uiState.loadMix?.id?.let { onMixingDone(it) }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mixing Load #${uiState.loadMix?.id ?: ""}") },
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
            Text("Target Total: ${uiState.loadMix?.totalTargetLbs?.toInt() ?: 0} lbs", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(uiState.ingredients) { mi ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(mi.ingredient.name, fontWeight = FontWeight.Bold)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Target: ${mi.targetLbs.toInt()} lbs")
                                OutlinedTextField(
                                    value = if (mi.actualLbs == 0.0) "" else mi.actualLbs.toInt().toString(),
                                    onValueChange = { viewModel.onActualLbsChange(mi.ingredient.id, it) },
                                    label = { Text("Actual Lbs") },
                                    modifier = Modifier.width(100.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.doneMixing() },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("DONE MIXING")
            }
        }
    }
}
