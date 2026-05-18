package com.feedlothero.feedlot.ui.pen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedHistoryScreen(
    onNavigateBack: () -> Unit,
    viewModel: FeedHistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pen ${uiState.pen?.penNumber ?: ""} History") },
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(uiState.history) { record ->
                val ration = uiState.rations.find { it.id == record.rationId }
                FeedingHistoryItem(record = record, rationName = ration?.name ?: "Unknown")
            }
        }
    }
}

@Composable
fun FeedingHistoryItem(record: com.feedlothero.feedlot.data.PenFeedingRecord, rationName: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(record.feedDate.toString(), style = MaterialTheme.typography.labelSmall)
                Text(rationName, fontWeight = FontWeight.Bold)
            }
            Text("${record.lbsFed.toInt()} lbs", style = MaterialTheme.typography.headlineSmall)
        }
    }
}
