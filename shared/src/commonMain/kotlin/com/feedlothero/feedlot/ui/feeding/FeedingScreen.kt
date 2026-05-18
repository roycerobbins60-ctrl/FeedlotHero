package com.feedlothero.feedlot.ui.feeding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow

class FeedingScreen(
    private val loadId: Long,
    private val penIds: List<Long>,
    private val totalLbs: Double
) : Screen {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        
        var currentWeightOnTruck by remember { mutableStateOf(totalLbs) }
        var currentInput by remember { mutableStateOf("") }
        val remainingPens = remember { penIds.toMutableStateList() }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Feeding Load $loadId") },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = null)
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                // Scale (Countdown)
                Card(
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Black)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Weight Remaining", color = Color.Gray, style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = "${currentWeightOnTruck.toInt()}",
                            color = if (currentWeightOnTruck < 0) Color.Red else Color.Green,
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("lbs", color = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (remainingPens.isNotEmpty()) {
                    val currentPen = remainingPens.first()
                    
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Next Pen to Feed", style = MaterialTheme.typography.labelLarge)
                            Text("PEN $currentPen", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            OutlinedTextField(
                                value = currentInput,
                                onValueChange = { if (it.all { c -> c.isDigit() }) currentInput = it },
                                label = { Text("Scale weight after feeding") },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                                )
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Button(
                                onClick = {
                                    val newWeight = currentInput.toDoubleOrNull() ?: currentWeightOnTruck
                                    val fedAmount = currentWeightOnTruck - newWeight
                                    
                                    // Record feeding for currentPen (Mock repo call)
                                    // repo.saveFeedingRecord(PenFeedingRecord(..., lbsFed = fedAmount))
                                    
                                    currentWeightOnTruck = newWeight
                                    remainingPens.removeAt(0)
                                    currentInput = ""
                                    
                                    if (remainingPens.isEmpty()) {
                                        // Done feeding
                                        navigator.popUntilRoot()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(56.dp)
                            ) {
                                Text("CONFIRM PEN $currentPen FED")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text("Upcoming Pens", style = MaterialTheme.typography.titleMedium)
                LazyColumn {
                    items(remainingPens.drop(1)) { penId ->
                        ListItem(
                            headlineContent = { Text("Pen $penId") },
                            trailingContent = { Text("Pending", color = MaterialTheme.colorScheme.outline) }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}
