package com.feedlothero.feedlot.ui.vet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feedlothero.feedlot.data.VetSupply
import com.feedlothero.feedlot.data.Lot
import com.feedlothero.feedlot.data.Treatment
import com.feedlothero.feedlot.domain.CustomerLotRepository
import com.feedlothero.feedlot.domain.VetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import javax.inject.Inject
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

data class VetSupplyUiState(
    val supplies: List<VetSupply> = emptyList(),
    val isLoading: Boolean = false
)

@OptIn(ExperimentalTime::class)
data class TreatmentUiState(
    val treatments: List<TreatmentWithDetails> = emptyList(),
    val availableSupplies: List<VetSupply> = emptyList(),
    val availableLots: List<Lot> = emptyList(),
    val selectedDate: LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date,
    val selectedLotId: Long? = null,
    val selectedSupplyId: Long? = null,
    val dosePerHead: String = "",
    val totalUnits: String = "",
    val notes: String = "",
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false
)

data class TreatmentWithDetails(
    val treatment: Treatment,
    val lot: Lot?,
    val supply: VetSupply?
)

@HiltViewModel
class VetViewModel @Inject constructor(
    private val vetRepository: VetRepository,
    private val lotRepository: CustomerLotRepository
) : ViewModel() {

    val supplyUiState: StateFlow<VetSupplyUiState> = vetRepository.getActiveVetSupplies()
        .map { VetSupplyUiState(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VetSupplyUiState(isLoading = true))

    private val _treatmentUiState = MutableStateFlow(TreatmentUiState())
    val treatmentUiState: StateFlow<TreatmentUiState> = combine(
        _treatmentUiState,
        vetRepository.getAllTreatments(),
        vetRepository.getActiveVetSupplies(),
        lotRepository.getAllLots()
    ) { state, treatments, supplies, lots ->
        val treatmentWithDetails = treatments.map { t ->
            TreatmentWithDetails(t, lots.find { it.id == t.lotId }, supplies.find { it.id == t.supplyId })
        }
        state.copy(
            treatments = treatmentWithDetails,
            availableSupplies = supplies,
            availableLots = lots
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TreatmentUiState())

    fun onDateChange(date: LocalDate) = _treatmentUiState.update { it.copy(selectedDate = date) }
    fun onLotChange(id: Long) = _treatmentUiState.update { it.copy(selectedLotId = id) }
    fun onSupplyChange(id: Long) = _treatmentUiState.update { it.copy(selectedSupplyId = id) }
    fun onDoseChange(value: String) = _treatmentUiState.update { it.copy(dosePerHead = value) }
    fun onTotalUnitsChange(value: String) = _treatmentUiState.update { it.copy(totalUnits = value) }
    fun onNotesChange(value: String) = _treatmentUiState.update { it.copy(notes = value) }

    fun logTreatment() {
        val state = _treatmentUiState.value
        val lotId = state.selectedLotId ?: return
        val supplyId = state.selectedSupplyId ?: return
        
        viewModelScope.launch {
            _treatmentUiState.update { it.copy(isSaving = true) }
            val treatment = Treatment(
                date = state.selectedDate,
                lotId = lotId,
                supplyId = supplyId,
                dosePerHead = state.dosePerHead.toDoubleOrNull() ?: 0.0,
                totalUnits = state.totalUnits.toDoubleOrNull() ?: 0.0,
                notes = state.notes
            )
            vetRepository.logTreatment(treatment)
            _treatmentUiState.update { 
                it.copy(
                    isSaving = false, 
                    saveSuccess = true,
                    dosePerHead = "",
                    totalUnits = "",
                    notes = ""
                ) 
            }
        }
    }

    fun saveVetSupply(name: String, unit: String, cost: Double, inventory: Double) {
        viewModelScope.launch {
            val supply = VetSupply(name = name, unit = unit, costPerUnit = cost, currentInventory = inventory)
            vetRepository.saveVetSupply(supply)
        }
    }
    
    fun resetSaveSuccess() = _treatmentUiState.update { it.copy(saveSuccess = false) }
}
