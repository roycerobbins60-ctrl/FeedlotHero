package com.feedlothero.feedlot.ui.lot

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LotListScreen(
    onLotClick: (Long) -> Unit,
    onAddLot: () -> Unit,
    viewModel: LotViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Lots") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddLot) {
                Icon(Icons.Default.Add, contentDescription = "Add Lot")
            }
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.lots) { lotWithCustomer ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLotClick(lotWithCustomer.lot.id) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Lot #${lotWithCustomer.lot.lotNumber}", style = MaterialTheme.typography.titleLarge)
                            Text("Customer: ${lotWithCustomer.customer?.name ?: "Unknown"}", style = MaterialTheme.typography.bodyMedium)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Heads: ${lotWithCustomer.lot.headCount}", style = MaterialTheme.typography.labelSmall)
                                Text("Arrival: ${lotWithCustomer.lot.arrivalDate}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
