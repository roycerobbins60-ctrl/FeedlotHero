package com.feedlothero.feedlot.ui.vet

import androidx.compose.foundation.clickable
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
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.feedlothero.feedlot.domain.Lot
import com.feedlothero.feedlot.domain.Treatment
import com.feedlothero.feedlot.domain.VetSupply
import kotlinx.datetime.*
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class TreatmentScreen : Screen {

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val today = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date }

        var selectedLot by remember { mutableStateOf<Lot?>(null) }
        var showLotPicker by remember { mutableStateOf(false) }
        var showLogTreatment by remember { mutableStateOf(false) }

        // Mock Data
        val lots = listOf(
            Lot(1, 1, "L-101", 1L, today, 50, 600.0, "Steers"),
            Lot(2, 1, "L-202", 2L, today, 40, 550.0, "Heifers")
        )
        val treatments = listOf(
            Treatment(1, today, 1, 1, 2.0, 100.0, "Mass treatment on arrival")
        )

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Herd Health") },
                    actions = {
                        IconButton(onClick = { navigator.push(VetSupplyListScreen()) }) {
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
                // Lot Selection
                OutlinedCard(
                    onClick = { showLotPicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Active Lot", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = selectedLot?.lotNumber ?: "Select Lot to View Health",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Treatment History", style = MaterialTheme.typography.titleMedium)
                }
                
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(treatments.filter { selectedLot == null || it.lotId == selectedLot?.id }) { treatment ->
                        ListItem(
                            headlineContent = { Text("Treatment for Lot ${treatment.lotId}") },
                            supportingContent = { Text("${treatment.date}: ${treatment.notes}") },
                            trailingContent = { Text("${treatment.totalUnits} units", fontWeight = FontWeight.Bold) }
                        )
                        HorizontalDivider()
                    }
                }
            }

            if (showLotPicker) {
                LotPickerDialog(lots, onDismiss = { showLotPicker = false }, onSelect = { selectedLot = it })
            }
            
            if (showLogTreatment) {
                LogTreatmentDialog(
                    selectedLot = selectedLot,
                    lots = lots,
                    onDismiss = { showLogTreatment = false }
                )
            }
        }
    }

    @Composable
    private fun LotPickerDialog(lots: List<Lot>, onDismiss: () -> Unit, onSelect: (Lot) -> Unit) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Select Lot") },
            text = {
                Column {
                    lots.forEach { lot ->
                        ListItem(
                            headlineContent = { Text("Lot ${lot.lotNumber}") },
                            supportingContent = { Text("${lot.headCount} head") },
                            modifier = Modifier.clickable {
                                onSelect(lot)
                                onDismiss()
                            }
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
        )
    }

    @Composable
    private fun LogTreatmentDialog(selectedLot: Lot?, lots: List<Lot>, onDismiss: () -> Unit) {
        var currentLot by remember { mutableStateOf(selectedLot ?: lots.firstOrNull()) }
        var selectedSupply by remember { mutableStateOf<VetSupply?>(null) }
        var dose by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }

        // Mock Supplies
        val supplies = listOf(
            VetSupply(1, "Draxxin", "ml", 5.50, 500.0),
            VetSupply(2, "Bovi-Shield Gold", "dose", 2.25, 100.0)
        )

        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Log New Treatment") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Lot: ${currentLot?.lotNumber ?: "N/A"}", style = MaterialTheme.typography.bodyLarge)
                    
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(selectedSupply?.name ?: "Select Supply")
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            supplies.forEach { supply ->
                                DropdownMenuItem(
                                    text = { Text("${supply.name} (${supply.currentInventory} ${supply.unit} left)") },
                                    onClick = {
                                        selectedSupply = supply
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = dose,
                        onValueChange = { dose = it },
                        label = { Text("Dose per Head (${selectedSupply?.unit ?: ""})") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = { onDismiss() }) { Text("Save Treatment") }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        )
    }
}
