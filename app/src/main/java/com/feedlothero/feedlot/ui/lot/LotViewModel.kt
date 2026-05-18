package com.feedlothero.feedlot.ui.lot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feedlothero.feedlot.data.Customer
import com.feedlothero.feedlot.data.Lot
import com.feedlothero.feedlot.domain.CustomerLotRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import javax.inject.Inject
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

data class LotUiState(
    val lots: List<LotWithCustomer> = emptyList(),
    val isLoading: Boolean = false
)

data class LotWithCustomer(
    val lot: Lot,
    val customer: Customer?
)

@OptIn(ExperimentalTime::class)
data class LotDetailUiState(
    val customerId: Long? = null,
    val lotNumber: String = "",
    val arrivalDate: LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date,
    val headCount: String = "",
    val estimatedStartWeight: String = "",
    val notes: String = "",
    val customers: List<Customer> = emptyList(),
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false
)

@HiltViewModel
class LotViewModel @Inject constructor(
    private val repository: CustomerLotRepository
) : ViewModel() {

    val uiState: StateFlow<LotUiState> = combine(
        repository.getAllLots(),
        repository.getAllCustomers()
    ) { lots, customers ->
        val lotWithCustomers = lots.map { lot ->
            LotWithCustomer(lot, customers.find { it.id == lot.id }) // Fixed: id comparison
        }
        LotUiState(lotWithCustomers)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LotUiState(isLoading = true))

    private val _detailUiState = MutableStateFlow(LotDetailUiState())
    val detailUiState: StateFlow<LotDetailUiState> = _detailUiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllCustomers().collect { customers ->
                _detailUiState.update { it.copy(customers = customers) }
            }
        }
    }

    fun loadLot(id: Long) {
        if (id == -1L) {
            _detailUiState.update { 
                it.copy(
                    lotNumber = "", 
                    headCount = "", 
                    estimatedStartWeight = "", 
                    notes = "",
                    saveSuccess = false
                ) 
            }
            return
        }
        viewModelScope.launch {
            repository.getLotById(id)?.let { lot ->
                _detailUiState.update { 
                    it.copy(
                        customerId = lot.customerId,
                        lotNumber = lot.lotNumber,
                        arrivalDate = lot.arrivalDate,
                        headCount = lot.headCount.toString(),
                        estimatedStartWeight = lot.estimatedStartWeightLbs.toString(),
                        notes = lot.notes,
                        saveSuccess = false
                    )
                }
            }
        }
    }

    fun onCustomerChange(id: Long) = _detailUiState.update { it.copy(customerId = id) }
    fun onLotNumberChange(value: String) = _detailUiState.update { it.copy(lotNumber = value) }
    fun onArrivalDateChange(value: LocalDate) = _detailUiState.update { it.copy(arrivalDate = value) }
    fun onHeadCountChange(value: String) = _detailUiState.update { it.copy(headCount = value) }
    fun onWeightChange(value: String) = _detailUiState.update { it.copy(estimatedStartWeight = value) }
    fun onNotesChange(value: String) = _detailUiState.update { it.copy(notes = value) }

    fun saveLot(id: Long) {
        val state = _detailUiState.value
        val customerId = state.customerId ?: return
        viewModelScope.launch {
            _detailUiState.update { it.copy(isSaving = true) }
            val lot = Lot(
                id = if (id == -1L) 0 else id,
                customerId = customerId,
                lotNumber = state.lotNumber,
                arrivalDate = state.arrivalDate,
                headCount = state.headCount.toIntOrNull() ?: 0,
                estimatedStartWeightLbs = state.estimatedStartWeight.toDoubleOrNull() ?: 0.0,
                notes = state.notes
            )
            repository.saveLot(lot)
            _detailUiState.update { it.copy(isSaving = false, saveSuccess = true) }
        }
    }
}
