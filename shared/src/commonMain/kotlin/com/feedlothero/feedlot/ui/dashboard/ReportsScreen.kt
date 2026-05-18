package com.feedlothero.feedlot.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow

class ReportsScreen : Screen {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Reports & Analytics") },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    ReportCategoryCard(
                        title = "Ingredient Usage",
                        description = "Total usage and cost analysis for the last 30 days.",
                        onExport = { /* Export CSV/PDF */ }
                    )
                }

                item {
                    ReportCategoryCard(
                        title = "Customer Billing Summary",
                        description = "Overview of yardage and feed charges across all active customers.",
                        onExport = { /* Export CSV/PDF */ }
                    )
                }

                item {
                    ReportCategoryCard(
                        title = "Performance Report",
                        description = "Feed conversion rates (FCR), ADG, and weight gain estimates by lot.",
                        onExport = { /* Export CSV/PDF */ }
                    )
                }

                item {
                    ReportCategoryCard(
                        title = "Inventory Audit",
                        description = "Reconciliation of vet supplies and feed ingredients.",
                        onExport = { /* Export CSV/PDF */ }
                    )
                }
            }
        }
    }

    @Composable
    private fun ReportCategoryCard(
        title: String,
        description: String,
        onExport: () -> Unit
    ) {
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onExport) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export PDF")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = onExport) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("CSV")
                    }
                }
            }
        }
    }
}
