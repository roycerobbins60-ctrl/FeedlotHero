package com.feedlothero.feedlot.ui.billing

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.feedlothero.feedlot.data.Customer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillingScreen(
    viewModel: BillingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Open Balances", "Generate Invoice")

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Billing & Invoicing") })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            when (selectedTab) {
                0 -> OpenBalancesTab()
                1 -> GenerateInvoiceTab(uiState, viewModel)
            }
        }
    }
}

@Composable
fun OpenBalancesTab() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Calculated Open Balances will appear here.")
    }
}

@Composable
fun GenerateInvoiceTab(uiState: BillingUiState, viewModel: BillingViewModel) {
    val context = LocalContext.current
    var showCustomerDropdown by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        // Customer Selector
        Box {
            OutlinedTextField(
                value = uiState.customers.find { it.id == uiState.selectedCustomerId }?.name ?: "Select Customer",
                onValueChange = {},
                readOnly = true,
                label = { Text("Customer") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = { showCustomerDropdown = true }) {
                        Icon(Icons.Default.ArrowDropDown, null)
                    }
                }
            )
            DropdownMenu(expanded = showCustomerDropdown, onDismissRequest = { showCustomerDropdown = false }) {
                uiState.customers.forEach { customer ->
                    DropdownMenuItem(
                        text = { Text(customer.name) },
                        onClick = {
                            viewModel.onCustomerSelected(customer.id)
                            showCustomerDropdown = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Date Range (Simple placeholders for now)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = uiState.startDate.toString(),
                onValueChange = {},
                label = { Text("From") },
                readOnly = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = uiState.endDate.toString(),
                onValueChange = {},
                label = { Text("To") },
                readOnly = true,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        uiState.invoicePreview?.let { details ->
            Text("Invoice Summary", style = MaterialTheme.typography.titleLarge)
            
            Card(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(vertical = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                LazyColumn(modifier = Modifier.padding(16.dp)) {
                    item {
                        SummaryRow("Yardage Total", "$${"%.2f".format(details.yardageTotal)}")
                        SummaryRow("Feed Total", "$${"%.2f".format(details.feedTotal)}")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        SummaryRow("Grand Total", "$${"%.2f".format(details.grandTotal)}", isBold = true)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Breakdown by Lot:", style = MaterialTheme.typography.titleSmall)
                    }
                    items(details.lotSummaries) { ls ->
                        ListItem(
                            headlineContent = { Text("Lot #${ls.lot.lotNumber}") },
                            supportingContent = { Text("${ls.daysOnFeed} days | ${ls.feedLbs.toInt()} lbs fed") },
                            trailingContent = { Text("$${"%.2f".format(ls.yardageCost + ls.feedCost)}") }
                        )
                    }
                }
            }

            Button(
                onClick = { viewModel.generatePdfInvoice(context) },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Icon(Icons.Default.PictureAsPdf, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("GENERATE PDF INVOICE")
            }
        } ?: Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Text("Select a customer to see invoice preview")
        }
    }
}

@Composable
fun SummaryRow(label: String, value: String, isBold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Text(value, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal)
    }
}
