package com.feedlothero.feedlot.ui.vet

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.datetime.*
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
@Composable
fun TreatmentScreen(
    onNavigateToSupplies: () -> Unit,
    viewModel: VetViewModel = hiltViewModel()
) {
    val uiState by viewModel.treatmentUiState.collectAsState()
    var showLogTreatment by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Herd Health") },
                actions = {
                    IconButton(onClick = onNavigateToSupplies) {
                        Icon(Icons.Default.MedicalServices, contentDescription = "Supplies")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showLogTreatment = true }) {
                Icon(Icons.Default.Add, contentDescription = "Log Treatment")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Treatment History", style = MaterialTheme.typography.titleMedium)
            }
            
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(uiState.treatments) { item ->
                    ListItem(
                        headlineContent = { Text("Lot ${item.lot?.lotNumber ?: "N/A"}") },
                        supportingContent = { Text("${item.treatment.date}: ${item.treatment.notes}") },
                        trailingContent = { Text("${item.treatment.totalUnits} ${item.supply?.unit ?: "units"}", fontWeight = FontWeight.Bold) }
                    )
                    HorizontalDivider()
                }
            }
        }

        if (showLogTreatment) {
            LogTreatmentDialog(
                uiState = uiState,
                onDismiss = { showLogTreatment = false },
                onDateChange = viewModel::onDateChange,
                onLotChange = viewModel::onLotChange,
                onSupplyChange = viewModel::onSupplyChange,
                onDoseChange = viewModel::onDoseChange,
                onTotalUnitsChange = viewModel::onTotalUnitsChange,
                onNotesChange = viewModel::onNotesChange,
                onSave = { 
                    viewModel.logTreatment()
                    showLogTreatment = false
                }
            )
        }
    }
}

@Composable
fun LogTreatmentDialog(
    uiState: TreatmentUiState,
    onDismiss: () -> Unit,
    onDateChange: (LocalDate) -> Unit,
    onLotChange: (Long) -> Unit,
    onSupplyChange: (Long) -> Unit,
    onDoseChange: (String) -> Unit,
    onTotalUnitsChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log New Treatment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Simplified fields for demo
                Text("Select Date: ${uiState.selectedDate}")
                
                var lotExpanded by remember { mutableStateOf(false) }
                Box {
                    OutlinedButton(onClick = { lotExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        val lot = uiState.availableLots.find { it.id == uiState.selectedLotId }
                        Text(lot?.lotNumber ?: "Select Lot")
                    }
                    DropdownMenu(expanded = lotExpanded, onDismissRequest = { lotExpanded = false }) {
                        uiState.availableLots.forEach { lot ->
                            DropdownMenuItem(
                                text = { Text(lot.lotNumber) },
                                onClick = { onLotChange(lot.id); lotExpanded = false }
                            )
                        }
                    }
                }

                var supplyExpanded by remember { mutableStateOf(false) }
                Box {
                    OutlinedButton(onClick = { supplyExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        val supply = uiState.availableSupplies.find { it.id == uiState.selectedSupplyId }
                        Text(supply?.name ?: "Select Supply")
                    }
                    DropdownMenu(expanded = supplyExpanded, onDismissRequest = { supplyExpanded = false }) {
                        uiState.availableSupplies.forEach { supply ->
                            DropdownMenuItem(
                                text = { Text(supply.name) },
                                onClick = { onSupplyChange(supply.id); supplyExpanded = false }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = uiState.dosePerHead,
                    onValueChange = onDoseChange,
                    label = { Text("Dose per Head") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.totalUnits,
                    onValueChange = onTotalUnitsChange,
                    label = { Text("Total Units Used") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.notes,
                    onValueChange = onNotesChange,
                    label = { Text("Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = onSave, enabled = uiState.selectedLotId != null && uiState.selectedSupplyId != null) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
