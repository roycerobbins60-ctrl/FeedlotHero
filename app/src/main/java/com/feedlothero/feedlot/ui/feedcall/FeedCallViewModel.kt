package com.feedlothero.feedlot.ui.feedcall

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feedlothero.feedlot.data.DailyFeedPlan
import com.feedlothero.feedlot.data.LoadMix
import com.feedlothero.feedlot.data.LoadMixStatus
import com.feedlothero.feedlot.data.Pen
import com.feedlothero.feedlot.data.Ration
import com.feedlothero.feedlot.domain.FeedCallRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import javax.inject.Inject
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
data class FeedCallUiState(
    val selectedDate: LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date,
    val penFeedCalls: List<PenFeedCall> = emptyList(),
    val selectedPenIds: Set<Long> = emptySet(),
    val loadSizeToMix: Double = 0.0,
    val existingLoadMixes: List<LoadMix> = emptyList(),
    val rations: List<Ration> = emptyList(),
    val navigateToLoadId: Long? = null,
    val navigateToFeedingId: Long? = null
)

data class PenFeedCall(
    val pen: Pen,
    val ration: Ration?,
    val plannedLbs: Double
)

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
@HiltViewModel
class FeedCallViewModel @Inject constructor(
    private val repository: FeedCallRepository
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date)
    private val _selectedPenIds = MutableStateFlow(setOf<Long>())
    private val _manualLoadSize = MutableStateFlow<Double?>(null)

    private val _navigateToLoadId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<FeedCallUiState> = _selectedDate.flatMapLatest { date ->
        combine(
            repository.getAllPens(),
            repository.getAllRations(),
            repository.getFeedPlansForDate(date),
            repository.getLoadMixesForDate(date),
            _selectedPenIds,
            _manualLoadSize,
            _navigateToLoadId,
            _navigateToFeedingId
        ) { flows ->
            val pens = flows[0] as List<Pen>
            val rations = flows[1] as List<Ration>
            val plans = flows[2] as List<DailyFeedPlan>
            val mixes = flows[3] as List<LoadMix>
            val selectedIds = flows[4] as Set<Long>
            val manualLoadSize = flows[5] as Double?
            val navigateToLoadId = flows[6] as Long?
            val navigateToFeedingId = flows[7] as Long?

            val penFeedCalls = pens.map { pen ->
                val plan = plans.find { it.penId == pen.id }
                val ration = rations.find { it.id == (plan?.rationId ?: pen.currentRationId) }
                PenFeedCall(pen, ration, plan?.plannedAsFedLbs ?: 0.0)
            }
            
            val calculatedLoadSize = penFeedCalls
                .filter { it.pen.id in selectedIds }
                .sumOf { it.plannedLbs }

            FeedCallUiState(
                selectedDate = date,
                penFeedCalls = penFeedCalls,
                selectedPenIds = selectedIds,
                loadSizeToMix = manualLoadSize ?: calculatedLoadSize,
                existingLoadMixes = mixes,
                rations = rations,
                navigateToLoadId = navigateToLoadId,
                navigateToFeedingId = navigateToFeedingId
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FeedCallUiState())

    val allPreMixedLoads = repository.getAllPreMixedLoads()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _navigateToFeedingId = MutableStateFlow<Long?>(null)

    fun onDateChange(date: LocalDate) {
        _selectedDate.value = date
        _selectedPenIds.value = emptySet()
        _manualLoadSize.value = null
        _navigateToLoadId.value = null
        _navigateToFeedingId.value = null
    }

    fun onResumeMixing(loadId: Long) {
        _navigateToLoadId.value = loadId
    }

    fun onStartFeeding(loadId: Long) {
        _navigateToFeedingId.value = loadId
    }

    fun discardLoad(loadId: Long) {
        viewModelScope.launch {
            repository.deleteLoadMix(loadId)
        }
    }

    fun togglePenSelection(penId: Long) {
        _selectedPenIds.update { 
            if (it.contains(penId)) it - penId else it + penId
        }
    }

    fun usePreMixedLoad(loadId: Long) {
        // Logic to "use" a pre-mixed load. 
        // For now, let's just mark it for today if it wasn't already.
        // And maybe trigger a navigation to the Feeding screen for it?
        viewModelScope.launch {
            val load = repository.getLoadMixById(loadId) ?: return@launch
            val updatedLoad = load.copy(
                assignedFeedDate = _selectedDate.value,
                status = LoadMixStatus.MIXED // Ready to feed
            )
            repository.updateLoadMix(updatedLoad)
            _navigateToFeedingId.value = loadId
        }
    }

    fun onLoadSizeChange(size: String) {
        _manualLoadSize.value = size.toDoubleOrNull()
    }

    fun startMixing() {
        val state = uiState.value
        val selectedCalls = state.penFeedCalls.filter { it.pen.id in state.selectedPenIds }
        val rationId = selectedCalls.firstOrNull()?.ration?.id ?: return
        
        viewModelScope.launch {
            val newLoad = LoadMix(
                mixDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date,
                assignedFeedDate = state.selectedDate,
                rationId = rationId,
                penIds = state.selectedPenIds.toList(),
                totalTargetLbs = state.loadSizeToMix,
                totalActualLbs = 0.0,
                status = LoadMixStatus.MIXING
            )
            val id = repository.createLoadMix(newLoad)
            _selectedPenIds.value = emptySet()
            _manualLoadSize.value = null
            _navigateToLoadId.value = id
        }
    }

    fun onNavigated() {
        _navigateToLoadId.value = null
    }
}
