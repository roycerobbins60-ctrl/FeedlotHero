package com.feedlothero.feedlot.ui.lot

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
fun LotDetailScreen(
    lotId: Long,
    onNavigateBack: () -> Unit,
    viewModel: LotViewModel = hiltViewModel()
) {
    val uiState by viewModel.detailUiState.collectAsState()

    LaunchedEffect(lotId) {
        viewModel.loadLot(lotId)
    }

    if (uiState.saveSuccess) {
        LaunchedEffect(Unit) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (lotId == -1L) "New Lot" else "Edit Lot") },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Customer Selection
            var expanded by remember { mutableStateOf(false) }
            Box {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val customer = uiState.customers.find { it.id == uiState.customerId }
                    Text(customer?.name ?: "Select Customer")
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    uiState.customers.forEach { customer ->
                        DropdownMenuItem(
                            text = { Text(customer.name) },
                            onClick = {
                                viewModel.onCustomerChange(customer.id)
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = uiState.lotNumber,
                onValueChange = { viewModel.onLotNumberChange(it) },
                label = { Text("Lot Number") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = uiState.headCount,
                    onValueChange = { viewModel.onHeadCountChange(it) },
                    label = { Text("Head Count") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = uiState.estimatedStartWeight,
                    onValueChange = { viewModel.onWeightChange(it) },
                    label = { Text("Avg Start Weight") },
                    modifier = Modifier.weight(1f)
                )
            }

            // Date Picker (Simplified)
            OutlinedButton(
                onClick = { /* Handle Date Selection */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Arrival Date: ${uiState.arrivalDate}")
            }

            OutlinedTextField(
                value = uiState.notes,
                onValueChange = { viewModel.onNotesChange(it) },
                label = { Text("Notes") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { viewModel.saveLot(lotId) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = !uiState.isSaving && uiState.customerId != null && uiState.lotNumber.isNotBlank()
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("SAVE LOT")
                }
            }
        }
    }
}
