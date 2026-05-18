package com.feedlothero.feedlot.ui.mixing

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feedlothero.feedlot.data.LoadMixIngredientEntity
import com.feedlothero.feedlot.domain.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MixingUiState(
    val loadMix: LoadMix? = null,
    val ration: Ration? = null,
    val ingredients: List<MixingIngredient> = emptyList(),
    val currentTotalActual: Double = 0.0,
    val isDone: Boolean = false,
    val showExtraDialog: Boolean = false
)

data class MixingIngredient(
    val ingredient: Ingredient,
    val targetLbs: Double,
    val actualLbs: Double = 0.0,
    val cumulativeTargetLbs: Double = 0.0
)

@HiltViewModel
class MixingViewModel @Inject constructor(
    private val repository: FeedCallRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val loadMixId: Long = checkNotNull(savedStateHandle["loadMixId"])

    private val _uiState = MutableStateFlow(MixingUiState())
    val uiState: StateFlow<MixingUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val loadMix = repository.getLoadMixById(loadMixId) ?: return@launch
            val ration = repository.getRationById(loadMix.rationId) ?: return@launch
            
            repository.getAllIngredients().take(1).collect { allIngredients ->
                val mixingIngredients = ration.mixOrder.map { ingredientId ->
                    val ingredient = allIngredients.find { it.id == ingredientId }!!
                    val rationIngredient = ration.ingredients.find { it.ingredientId == ingredientId }!!
                    val targetLbs = loadMix.totalTargetLbs * (rationIngredient.percentage / 100.0)
                    MixingIngredient(ingredient, targetLbs)
                }
                
                _uiState.update { 
                    it.copy(
                        loadMix = loadMix,
                        ration = ration,
                        ingredients = mixingIngredients
                    )
                }
                updateCumulativeTargets()
            }
        }
    }

    fun onActualLbsChange(ingredientId: Long, actualLbs: String) {
        val lbs = actualLbs.toDoubleOrNull() ?: 0.0
        _uiState.update { state ->
            state.copy(
                ingredients = state.ingredients.map {
                    if (it.ingredient.id == ingredientId) it.copy(actualLbs = lbs) else it
                }
            )
        }
        updateCumulativeTargets()
    }

    private fun updateCumulativeTargets() {
        _uiState.update { state ->
            var runningActual = 0.0
            val updatedIngredients = state.ingredients.map { mi ->
                val cumulativeTarget = runningActual + mi.targetLbs
                val updated = mi.copy(cumulativeTargetLbs = cumulativeTarget)
                runningActual += mi.actualLbs
                updated
            }
            state.copy(
                ingredients = updatedIngredients,
                currentTotalActual = runningActual
            )
        }
    }

    fun doneMixing() {
        val state = _uiState.value
        val loadMix = state.loadMix ?: return
        
        if (state.currentTotalActual > loadMix.totalTargetLbs + 10.0) { // Threshold for extra
            _uiState.update { it.copy(showExtraDialog = true) }
        } else {
            saveAndFinish()
        }
    }

    fun saveAndFinish() {
        val state = _uiState.value
        val loadMix = state.loadMix ?: return
        
        viewModelScope.launch {
            val updatedLoadMix = loadMix.copy(
                totalActualLbs = state.currentTotalActual,
                remainingLbs = state.currentTotalActual,
                status = LoadMixStatus.MIXED
            )
            repository.updateLoadMix(updatedLoadMix)
            
            val loadMixIngredients = state.ingredients.map { mi ->
                LoadMixIngredient(
                    loadMixId = loadMixId,
                    ingredientId = mi.ingredient.id,
                    targetLbs = mi.targetLbs,
                    actualLbs = mi.actualLbs
                )
            }
            repository.saveLoadMixIngredients(loadMixIngredients)
            
            _uiState.update { it.copy(isDone = true, showExtraDialog = false) }
        }
    }

    fun dismissExtraDialog() {
        _uiState.update { it.copy(showExtraDialog = false) }
    }
}
