package com.feedlothero.feedlot.ui.vet

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.feedlothero.feedlot.domain.VetSupply

class VetSupplyListScreen : Screen {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        var showAddDialog by remember { mutableStateOf(false) }

        // Mock Supplies
        val supplies = listOf(
            VetSupply(1, "Draxxin", "ml", 5.50, 500.0),
            VetSupply(2, "Bovi-Shield Gold", "dose", 2.25, 100.0)
        )

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Vet Supplies") },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Supply")
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                items(supplies) { supply ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(modifier = Modifier.padding(16.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(supply.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Stock: ${supply.currentInventory} ${supply.unit}", color = MaterialTheme.colorScheme.secondary)
                                Text("Cost: $${supply.costPerUnit}/${supply.unit}", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { /* Edit logic */ }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                            }
                        }
                    }
                }
            }

            if (showAddDialog) {
                AddSupplyDialog(onDismiss = { showAddDialog = false })
            }
        }
    }

    @Composable
    private fun AddSupplyDialog(onDismiss: () -> Unit) {
        var name by remember { mutableStateOf("") }
        var unit by remember { mutableStateOf("") }
        var cost by remember { mutableStateOf("") }
        var inventory by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Add New Supply") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Supply Name") })
                    OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unit (ml, dose, etc)") })
                    OutlinedTextField(value = cost, onValueChange = { cost = it }, label = { Text("Cost per Unit") })
                    OutlinedTextField(value = inventory, onValueChange = { inventory = it }, label = { Text("Starting Inventory") })
                }
            },
            confirmButton = {
                Button(onClick = onDismiss) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        )
    }
}
