package com.feedlothero.feedlot.ui.customer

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
import com.feedlothero.feedlot.domain.Customer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerListScreen(
    customers: List<Customer>,
    isLoading: Boolean,
    onCustomerClick: (Long) -> Unit,
    onAddCustomer: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Customers") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddCustomer) {
                Icon(Icons.Default.Add, contentDescription = "Add Customer")
            }
        }
    ) { padding ->
        if (isLoading) {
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
                items(customers) { customer ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCustomerClick(customer.id) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(customer.name, style = MaterialTheme.typography.titleLarge)
                            Text(customer.contactInfo, style = MaterialTheme.typography.bodyMedium)
                            Text("Rate: $${customer.yardageRate}/day", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}
