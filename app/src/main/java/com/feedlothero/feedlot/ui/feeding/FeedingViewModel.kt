package com.feedlothero.feedlot.ui.feeding

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feedlothero.feedlot.domain.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock as DClock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

data class FeedingUiState(
    val loadMix: LoadMix? = null,
    val ration: Ration? = null,
    val penDeliveries: List<PenDelivery> = emptyList(),
    val remainingLbs: Double = 0.0,
    val isDone: Boolean = false,
    val showLeftoverDialog: Boolean = false
)

data class PenDelivery(
    val pen: Pen,
    val targetLbs: Double,
    val actualLbs: Double = 0.0,
    val isFed: Boolean = false,
    val cumulativeRemainingLbs: Double = 0.0
)

@OptIn(ExperimentalTime::class)
@HiltViewModel
class FeedingViewModel @Inject constructor(
    private val repository: FeedCallRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val loadMixId: Long = checkNotNull(savedStateHandle["loadMixId"])

    private val _uiState = MutableStateFlow(FeedingUiState())
    val uiState: StateFlow<FeedingUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val loadMix = repository.getLoadMixById(loadMixId) ?: return@launch
            val ration = repository.getRationById(loadMix.rationId) ?: return@launch
            
            val deliveries = loadMix.penIds.map { penId ->
                val pen = repository.getPenById(penId)!!
                val plan = repository.getFeedPlanForPen(penId, loadMix.assignedFeedDate)
                PenDelivery(pen, plan?.plannedAsFedLbs ?: 0.0)
            }
            
            _uiState.update { 
                it.copy(
                    loadMix = loadMix,
                    ration = ration,
                    penDeliveries = deliveries,
                    remainingLbs = loadMix.totalActualLbs
                )
            }
            updateReverseTargets()
        }
    }

    fun onActualLbsChange(penId: Long, actualLbs: String) {
        val lbs = actualLbs.toDoubleOrNull() ?: 0.0
        _uiState.update { state ->
            state.copy(
                penDeliveries = state.penDeliveries.map {
                    if (it.pen.id == penId) it.copy(actualLbs = lbs) else it
                }
            )
        }
        updateReverseTargets()
    }

    fun markAsFed(penId: Long) {
        _uiState.update { state ->
            state.copy(
                penDeliveries = state.penDeliveries.map {
                    if (it.pen.id == penId) it.copy(isFed = true) else it
                }
            )
        }
        
        val delivery = _uiState.value.penDeliveries.find { it.pen.id == penId }!!
        val loadMix = _uiState.value.loadMix!!
        
        viewModelScope.launch {
            repository.saveFeedingRecord(
                PenFeedingRecord(
                    id = 0,
                    feedDate = loadMix.assignedFeedDate,
                    penId = penId,
                    loadMixId = loadMixId,
                    lbsFed = delivery.actualLbs,
                    rationId = loadMix.rationId
                )
            )
        }
    }

    private fun updateReverseTargets() {
        _uiState.update { state ->
            val totalMixed = state.loadMix?.totalActualLbs ?: 0.0
            var fedSoFar = 0.0
            val updatedDeliveries = state.penDeliveries.map { pd ->
                val remainingIfFedExactly = (totalMixed - fedSoFar) - pd.targetLbs
                val updated = pd.copy(cumulativeRemainingLbs = remainingIfFedExactly)
                fedSoFar += pd.actualLbs
                updated
            }
            state.copy(
                penDeliveries = updatedDeliveries,
                remainingLbs = totalMixed - fedSoFar
            )
        }
    }

    fun doneFeeding() {
        val state = _uiState.value
        if (state.remainingLbs > 10.0) { // Some threshold for leftover
            _uiState.update { it.copy(showLeftoverDialog = true) }
        } else {
            saveAndFinish()
        }
    }

    fun saveAndFinish(leftoverDate: LocalDate? = null) {
        val state = _uiState.value
        val loadMix = state.loadMix ?: return
        
        viewModelScope.launch {
            val updatedLoadMix = loadMix.copy(
                status = LoadMixStatus.COMPLETED,
                remainingLbs = state.remainingLbs,
                assignedFeedDate = leftoverDate ?: loadMix.assignedFeedDate
            )
            repository.updateLoadMix(updatedLoadMix)
            
            _uiState.update { it.copy(isDone = true, showLeftoverDialog = false) }
        }
    }

    fun dismissLeftoverDialog() {
        _uiState.update { it.copy(showLeftoverDialog = false) }
    }
}
