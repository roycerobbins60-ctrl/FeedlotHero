package com.feedlothero.feedlot.ui.ration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feedlothero.feedlot.data.Ingredient
import com.feedlothero.feedlot.data.Ration
import com.feedlothero.feedlot.data.RationIngredient
import com.feedlothero.feedlot.domain.RationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RationCreatorUiState(
    val name: String = "",
    val targetNEG: String = "",
    val targetMinCP: String = "",
    val selectedIngredients: List<RationIngredient> = emptyList(),
    val availableIngredients: List<Ingredient> = emptyList(),
    val mixOrder: List<Long> = emptyList(),
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false
)

data class RationSummary(
    val totalCostPerCwt: Double = 0.0,
    val achievedNEG: Double = 0.0,
    val achievedCP: Double = 0.0,
    val achievedNDF: Double = 0.0,
    val achievedDM: Double = 0.0,
    val totalPercentage: Double = 0.0
)

@HiltViewModel
class RationCreatorViewModel @Inject constructor(
    private val repository: RationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RationCreatorUiState())
    val uiState: StateFlow<RationCreatorUiState> = _uiState.asStateFlow()

    val summary: StateFlow<RationSummary> = _uiState.map { state ->
        calculateSummary(state)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RationSummary())

    init {
        viewModelScope.launch {
            repository.getActiveIngredients().collect { ingredients ->
                _uiState.update { it.copy(availableIngredients = ingredients) }
            }
        }
    }

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun onTargetNEGChange(value: String) {
        _uiState.update { it.copy(targetNEG = value) }
    }

    fun onTargetCPChange(value: String) {
        _uiState.update { it.copy(targetMinCP = value) }
    }

    fun addIngredient(ingredient: Ingredient) {
        if (_uiState.value.selectedIngredients.any { it.ingredientId == ingredient.id }) return
        
        val newRationIngredient = RationIngredient(
            ingredientId = ingredient.id,
            percentage = 0.0,
            minPct = 0.0,
            maxPct = 100.0
        )
        _uiState.update { state ->
            state.copy(
                selectedIngredients = state.selectedIngredients + newRationIngredient,
                mixOrder = state.mixOrder + ingredient.id
            )
        }
    }

    fun removeIngredient(ingredientId: Long) {
        _uiState.update { state ->
            state.copy(
                selectedIngredients = state.selectedIngredients.filter { it.ingredientId != ingredientId },
                mixOrder = state.mixOrder.filter { it != ingredientId }
            )
        }
    }

    fun updateIngredientDetails(ingredientId: Long, percentage: Double, minPct: Double, maxPct: Double) {
        _uiState.update { state ->
            state.copy(
                selectedIngredients = state.selectedIngredients.map {
                    if (it.ingredientId == ingredientId) {
                        it.copy(percentage = percentage, minPct = minPct, maxPct = maxPct)
                    } else it
                }
            )
        }
    }

    fun moveIngredient(fromIndex: Int, toIndex: Int) {
        _uiState.update { state ->
            val newList = state.mixOrder.toMutableList()
            val item = newList.removeAt(fromIndex)
            newList.add(toIndex, item)
            state.copy(mixOrder = newList)
        }
    }

    fun saveRation() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val ration = Ration(
                name = state.name,
                targetNEG = state.targetNEG.toDoubleOrNull() ?: 0.0,
                targetMinCP = state.targetMinCP.toDoubleOrNull() ?: 0.0,
                ingredients = state.selectedIngredients,
                mixOrder = state.mixOrder
            )
            repository.saveRation(ration)
            _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
        }
    }

    fun optimizeLowestCost() {
        // Placeholder for optimization logic
        // For now, just set equal percentages to all selected ingredients as a simple demo
        val count = _uiState.value.selectedIngredients.size
        if (count == 0) return
        val equalPct = 100.0 / count
        _uiState.update { state ->
            state.copy(
                selectedIngredients = state.selectedIngredients.map {
                    it.copy(percentage = equalPct)
                }
            )
        }
    }

    private fun calculateSummary(state: RationCreatorUiState): RationSummary {
        var cost = 0.0
        var neg = 0.0
        var cp = 0.0
        var ndf = 0.0
        var dm = 0.0
        var totalPct = 0.0

        state.selectedIngredients.forEach { ri ->
            val ingredient = state.availableIngredients.find { it.id == ri.ingredientId }
            if (ingredient != null) {
                val fraction = ri.percentage / 100.0
                cost += ingredient.costPerCwt * fraction
                neg += ingredient.negMcalPerCwt * fraction
                cp += ingredient.crudeProteinPct * fraction
                ndf += ingredient.ndfPct * fraction
                dm += ingredient.dmPct * fraction
                totalPct += ri.percentage
            }
        }

        return RationSummary(
            totalCostPerCwt = cost,
            achievedNEG = neg,
            achievedCP = cp,
            achievedNDF = ndf,
            achievedDM = dm,
            totalPercentage = totalPct
        )
    }
}
