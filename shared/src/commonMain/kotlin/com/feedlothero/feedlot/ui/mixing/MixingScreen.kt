package com.feedlothero.feedlot.ui.mixing

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.feedlothero.feedlot.domain.LoadMixIngredient
import com.feedlothero.feedlot.ui.feeding.FeedingScreen

data class IngredientStep(
    val id: Long,
    val name: String,
    val targetLbs: Double,
    var actualLbs: Double = 0.0
)

class MixingScreen(
    private val targetLbs: Double,
    private val rationId: Long,
    private val penIds: List<Long>
) : Screen {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        
        // Mock steps based on ration
        val steps = remember {
            mutableStateListOf(
                IngredientStep(1, "Corn", targetLbs * 0.6),
                IngredientStep(2, "Silage", targetLbs * 0.3),
                IngredientStep(3, "Supplement", targetLbs * 0.1)
            )
        }

        var currentStepIndex by remember { mutableStateOf(0) }
        var currentInput by remember { mutableStateOf("") }
        
        val cumulativeTarget = steps.take(currentStepIndex + 1).sumOf { it.targetLbs }
        val cumulativeActual = steps.take(currentStepIndex).sumOf { it.actualLbs } + (currentInput.toDoubleOrNull() ?: 0.0)

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Mixing Ration $rationId") },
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
                // Scale Display
                Card(
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Black)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = "${cumulativeActual.toInt()}",
                            color = Color.Green,
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Current Ingredient
                if (currentStepIndex < steps.size) {
                    val currentStep = steps[currentStepIndex]
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Next Ingredient", style = MaterialTheme.typography.labelLarge)
                            Text(currentStep.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Step Target", style = MaterialTheme.typography.labelSmall)
                                    Text("${currentStep.targetLbs.toInt()} lbs", style = MaterialTheme.typography.titleLarge)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Cumulative Target", style = MaterialTheme.typography.labelSmall)
                                    Text("${cumulativeTarget.toInt()} lbs", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = currentInput,
                        onValueChange = { if (it.all { c -> c.isDigit() }) currentInput = it },
                        label = { Text("Enter Scale Weight (Actual Cumulative)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val inputVal = currentInput.toDoubleOrNull() ?: 0.0
                            val actualForThisStep = inputVal - steps.take(currentStepIndex).sumOf { it.actualLbs }
                            steps[currentStepIndex] = steps[currentStepIndex].copy(actualLbs = actualForThisStep)
                            
                            if (currentStepIndex < steps.size - 1) {
                                currentStepIndex++
                                currentInput = ""
                            } else {
                                // Done Mixing
                                navigator.push(FeedingScreen(
                                    loadId = 123,
                                    penIds = penIds,
                                    totalLbs = cumulativeActual
                                ))
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Text(if (currentStepIndex == steps.size - 1) "DONE MIXING" else "NEXT INGREDIENT")
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // History
                Text("Mix Progress", style = MaterialTheme.typography.titleMedium)
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    itemsIndexed(steps) { index, step ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(step.name, modifier = Modifier.weight(1f))
                            if (index < currentStepIndex) {
                                Text("${step.actualLbs.toInt()} lbs", color = MaterialTheme.colorScheme.primary)
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            } else {
                                Text("Target: ${step.targetLbs.toInt()} lbs", color = MaterialTheme.colorScheme.outline)
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}
