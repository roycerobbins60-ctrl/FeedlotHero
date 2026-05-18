package com.feedlothero.feedlot.ui.ration

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.feedlothero.feedlot.data.Ingredient
import com.feedlothero.feedlot.data.RationIngredient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RationCreatorScreen(
    onNavigateBack: () -> Unit,
    viewModel: RationCreatorViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val summary by viewModel.summary.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ration Creator") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Button(
                        onClick = { viewModel.saveRation() },
                        enabled = !uiState.isSaving && uiState.name.isNotBlank() && summary.totalPercentage > 0
                    ) {
                        if (uiState.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Save")
                        }
                    }
                }
            )
        }
    ) { padding ->
        BoxWithConstraints(modifier = Modifier.padding(padding).fillMaxSize()) {
            val isExpanded = maxWidth > 600.dp
            
            if (isExpanded) {
                Row(modifier = Modifier.fillMaxSize()) {
                    AvailableIngredientsList(
                        ingredients = uiState.availableIngredients,
                        onAdd = { viewModel.addIngredient(it) },
                        modifier = Modifier.weight(1f).fillMaxHeight().padding(8.dp)
                    )
                    Column(modifier = Modifier.weight(2f).fillMaxHeight().padding(8.dp)) {
                        RationFormulationSection(viewModel, uiState, summary)
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                    // On small screens, maybe use tabs or a bottom sheet for available ingredients?
                    // For now, just stack them with the list being smaller
                    RationFormulationSection(viewModel, uiState, summary, modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.height(8.dp))
                    AvailableIngredientsList(
                        ingredients = uiState.availableIngredients,
                        onAdd = { viewModel.addIngredient(it) },
                        modifier = Modifier.height(200.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RationFormulationSection(
    viewModel: RationCreatorViewModel,
    uiState: RationCreatorUiState,
    summary: RationSummary,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        RationHeader(
            name = uiState.name,
            onNameChange = { viewModel.onNameChange(it) },
            targetNEG = uiState.targetNEG,
            onTargetNEGChange = { viewModel.onTargetNEGChange(it) },
            targetCP = uiState.targetMinCP,
            onTargetCPChange = { viewModel.onTargetCPChange(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Formulation", style = MaterialTheme.typography.titleMedium)

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(uiState.mixOrder) { index, ingredientId ->
                val rationIngredient = uiState.selectedIngredients.find { it.ingredientId == ingredientId }
                val ingredient = uiState.availableIngredients.find { it.id == ingredientId }

                if (rationIngredient != null && ingredient != null) {
                    RationIngredientItem(
                        ingredient = ingredient,
                        rationIngredient = rationIngredient,
                        onUpdate = { p, min, max ->
                            viewModel.updateIngredientDetails(ingredientId, p, min, max)
                        },
                        onRemove = { viewModel.removeIngredient(ingredientId) },
                        onMoveUp = if (index > 0) {
                            { viewModel.moveIngredient(index, index - 1) }
                        } else null,
                        onMoveDown = if (index < uiState.mixOrder.size - 1) {
                            { viewModel.moveIngredient(index, index + 1) }
                        } else null
                    )
                }
            }
        }

        SummarySection(
            summary = summary,
            onOptimize = { viewModel.optimizeLowestCost() }
        )
    }
}

@Composable
fun AvailableIngredientsList(
    ingredients: List<Ingredient>,
    onAdd: (Ingredient) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text("Available Ingredients", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn {
                items(ingredients) { ingredient ->
                    ListItem(
                        headlineContent = { Text(ingredient.name) },
                        supportingContent = { 
                            Text("Cost: $${ingredient.costPerCwt}/cwt | CP: ${ingredient.crudeProteinPct}%")
                        },
                        trailingContent = {
                            IconButton(onClick = { onAdd(ingredient) }) {
                                Icon(Icons.Default.Add, contentDescription = "Add")
                            }
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun RationHeader(
    name: String,
    onNameChange: (String) -> Unit,
    targetNEG: String,
    onTargetNEGChange: (String) -> Unit,
    targetCP: String,
    onTargetCPChange: (String) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Ration Name") },
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = targetNEG,
                    onValueChange = onTargetNEGChange,
                    label = { Text("Target NEG (Mcal/cwt)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = targetCP,
                    onValueChange = onTargetCPChange,
                    label = { Text("Min CP %") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun RationIngredientItem(
    ingredient: Ingredient,
    rationIngredient: RationIngredient,
    onUpdate: (Double, Double, Double) -> Unit,
    onRemove: () -> Unit,
    onMoveUp: (() -> Unit)?,
    onMoveDown: (() -> Unit)?
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(ingredient.name, fontWeight = FontWeight.Bold)
                    Text("Cost: $${ingredient.costPerCwt}", fontSize = 12.sp)
                }
                
                Column {
                    onMoveUp?.let { 
                        IconButton(onClick = it, modifier = Modifier.size(24.dp)) { 
                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Move Up") 
                        } 
                    }
                    onMoveDown?.let { 
                        IconButton(onClick = it, modifier = Modifier.size(24.dp)) { 
                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Move Down") 
                        } 
                    }
                }

                IconButton(onClick = onRemove) {
                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                }
            }
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DetailField("Target %", rationIngredient.percentage.toString()) { 
                    onUpdate(it.toDoubleOrNull() ?: 0.0, rationIngredient.minPct, rationIngredient.maxPct) 
                }
                DetailField("Min %", rationIngredient.minPct.toString()) { 
                    onUpdate(rationIngredient.percentage, it.toDoubleOrNull() ?: 0.0, rationIngredient.maxPct) 
                }
                DetailField("Max %", rationIngredient.maxPct.toString()) { 
                    onUpdate(rationIngredient.percentage, rationIngredient.minPct, it.toDoubleOrNull() ?: 100.0) 
                }
            }
        }
    }
}

@Composable
fun DetailField(label: String, value: String, onValueChange: (String) -> Unit) {
    var text by remember(value) { mutableStateOf(value) }
    OutlinedTextField(
        value = text,
        onValueChange = { 
            text = it
            onValueChange(it)
        },
        label = { Text(label, fontSize = 10.sp) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.width(80.dp)
    )
}

@Composable
fun SummarySection(
    summary: RationSummary,
    onOptimize: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Summary", style = MaterialTheme.typography.titleMedium)
                Button(onClick = onOptimize, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) {
                    Text("Optimize Lowest Cost")
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SummaryItem("Total Cost", "$${"%.2f".format(summary.totalCostPerCwt)}/cwt", Modifier.weight(1f))
                SummaryItem("Total %", "${"%.1f".format(summary.totalPercentage)}%", Modifier.weight(1f))
                SummaryItem("NEG", "%.2f".format(summary.achievedNEG), Modifier.weight(1f))
                SummaryItem("CP %", "${"%.1f".format(summary.achievedCP)}%", Modifier.weight(1f))
                SummaryItem("NDF %", "${"%.1f".format(summary.achievedNDF)}%", Modifier.weight(1f))
                SummaryItem("DM %", "${"%.1f".format(summary.achievedDM)}%", Modifier.weight(1f))
            }
            
            if (summary.totalPercentage != 100.0 && summary.totalPercentage > 0) {
                Text(
                    "Warning: Total percentage is ${summary.totalPercentage}% (should be 100%)",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun SummaryItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Text(value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
    }
}
