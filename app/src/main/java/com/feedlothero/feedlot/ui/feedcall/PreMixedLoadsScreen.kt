package com.feedlothero.feedlot.ui.feedcall

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.feedlothero.feedlot.data.LoadMix
import com.feedlothero.feedlot.data.Ration
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreMixedLoadsScreen(
    onNavigateBack: () -> Unit,
    viewModel: FeedCallViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val preMixedLoads by viewModel.allPreMixedLoads.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pre-Mixed Inventory") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(preMixedLoads, key = { it.id }) { load ->
                val ration = uiState.rations.find { it.id == load.rationId }
                PreMixedLoadCard(
                    load = load,
                    ration = ration,
                    onDiscard = { viewModel.discardLoad(load.id) },
                    onReassign = { /* Implement date reassign dialog */ }
                )
            }
        }
    }
}

@Composable
fun PreMixedLoadCard(
    load: LoadMix,
    ration: Ration?,
    onDiscard: () -> Unit,
    onReassign: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = ration?.name ?: "Unknown Ration",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Mixed on: ${load.mixDate}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                IconButton(onClick = onDiscard) {
                    Icon(Icons.Default.Delete, contentDescription = "Discard", tint = MaterialTheme.colorScheme.error)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Inventory Amount", style = MaterialTheme.typography.labelSmall)
                    Text(
                        "${load.remainingLbs.toInt()} lbs",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Feed Date", style = MaterialTheme.typography.labelSmall)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            load.assignedFeedDate.toString(),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = onReassign) {
                            Icon(Icons.Default.CalendarToday, contentDescription = "Change Date", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
