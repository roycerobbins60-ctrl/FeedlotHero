package com.feedlothero.feedlot.ui.billing

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import com.feedlothero.feedlot.domain.Customer
import com.feedlothero.feedlot.util.InvoiceData
import com.feedlothero.feedlot.util.InvoiceLineItem
import com.feedlothero.feedlot.util.PdfGenerator
import kotlinx.datetime.*
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class BillingScreen : Screen {

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
    @Composable
    override fun Content() {
        var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
        var showCustomerPicker by remember { mutableStateOf(false) }
        
        // Mock Customers
        val customers = listOf(
            Customer(1, "John Doe", "555-0101", 0.45, "Premium yardage"),
            Customer(2, "Jane Smith", "555-0202", 0.40, "")
        )

        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        val startDate = today.minus(30, DateTimeUnit.DAY)
        
        // Mock calculated totals
        val yardageTotal = 1500.0
        val feedTotal = 4250.75
        val totalAmount = yardageTotal + feedTotal

        val lineItems = listOf(
            InvoiceLineItem(today.toString(), "Yardage - 30 days", 3000.0, 0.50, yardageTotal),
            InvoiceLineItem(today.toString(), "Ration #1 - Finishing", 12000.0, 0.35, feedTotal)
        )

        Scaffold(
            topBar = {
                TopAppBar(title = { Text("Billing & Invoices") })
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                // Customer Selection
                OutlinedCard(
                    onClick = { showCustomerPicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Select Customer", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = selectedCustomer?.name ?: "Tap to choose...",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (selectedCustomer != null) {
                            IconButton(onClick = {
                                selectedCustomer = null
                            }) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Date Range Info
                Text(
                    text = "Billing Period: $startDate to $today",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Summary Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SummaryRow("Yardage Subtotal", yardageTotal)
                        SummaryRow("Feed Subtotal", feedTotal)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("TOTAL AMOUNT", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("$" + totalAmount.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Preview List
                Text("Invoice Preview", style = MaterialTheme.typography.titleMedium)
                LazyColumn(modifier = Modifier.weight(1f)) {
                            items(lineItems) { item ->
                                ListItem(
                                    headlineContent = { Text(item.description) },
                                    supportingContent = { Text("Qty: ${item.quantity} @ ${item.rate}") },
                                    trailingContent = { Text("$" + item.amount.toString(), fontWeight = FontWeight.Bold) }
                                )
                                HorizontalDivider()
                            }
                }

                // Generate Button
                Button(
                    onClick = {
                        selectedCustomer?.let { customer ->
                            PdfGenerator().generateInvoicePdf(
                                InvoiceData(
                                    customer = customer,
                                    dateRange = "$startDate - $today",
                                    yardageTotal = yardageTotal,
                                    feedTotal = feedTotal,
                                    totalAmount = totalAmount,
                                    lineItems = lineItems
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = selectedCustomer != null
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("GENERATE PDF INVOICE")
                }
            }

            if (showCustomerPicker) {
                AlertDialog(
                    onDismissRequest = { showCustomerPicker = false },
                    title = { Text("Choose Customer") },
                    text = {
                        Column {
                            customers.forEach { customer ->
                                ListItem(
                                    headlineContent = { Text(customer.name) },
                                    modifier = Modifier.clickable {
                                        selectedCustomer = customer
                                        showCustomerPicker = false
                                    }
                                )
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showCustomerPicker = false }) { Text("Cancel") }
                    }
                )
            }
        }
    }

    @Composable
    private fun SummaryRow(label: String, amount: Double) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label)
            Text("$" + amount.toString(), fontWeight = FontWeight.Medium)
        }
    }
}
