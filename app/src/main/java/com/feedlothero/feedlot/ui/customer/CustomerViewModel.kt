package com.feedlothero.feedlot.ui.customer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feedlothero.feedlot.data.Customer
import com.feedlothero.feedlot.domain.CustomerLotRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CustomerUiState(
    val customers: List<Customer> = emptyList(),
    val isLoading: Boolean = false
)

data class CustomerDetailUiState(
    val name: String = "",
    val contactInfo: String = "",
    val yardageRate: String = "",
    val notes: String = "",
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false
)

@HiltViewModel
class CustomerViewModel @Inject constructor(
    private val repository: CustomerLotRepository
) : ViewModel() {

    val uiState: StateFlow<CustomerUiState> = repository.getAllCustomers()
        .map { CustomerUiState(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CustomerUiState(isLoading = true))

    private val _detailUiState = MutableStateFlow(CustomerDetailUiState())
    val detailUiState: StateFlow<CustomerDetailUiState> = _detailUiState.asStateFlow()

    fun loadCustomer(id: Long) {
        if (id == -1L) {
            _detailUiState.value = CustomerDetailUiState()
            return
        }
        viewModelScope.launch {
            repository.getCustomerById(id)?.let { customer ->
                _detailUiState.update { 
                    it.copy(
                        name = customer.name,
                        contactInfo = customer.contactInfo,
                        yardageRate = customer.yardageRate.toString(),
                        notes = customer.notes
                    )
                }
            }
        }
    }

    fun onNameChange(value: String) = _detailUiState.update { it.copy(name = value) }
    fun onContactInfoChange(value: String) = _detailUiState.update { it.copy(contactInfo = value) }
    fun onYardageRateChange(value: String) = _detailUiState.update { it.copy(yardageRate = value) }
    fun onNotesChange(value: String) = _detailUiState.update { it.copy(notes = value) }

    fun saveCustomer(id: Long) {
        val state = _detailUiState.value
        viewModelScope.launch {
            _detailUiState.update { it.copy(isSaving = true) }
            val customer = Customer(
                id = if (id == -1L) 0 else id,
                name = state.name,
                contactInfo = state.contactInfo,
                yardageRate = state.yardageRate.toDoubleOrNull() ?: 0.0,
                notes = state.notes
            )
            repository.saveCustomer(customer)
            _detailUiState.update { it.copy(isSaving = false, saveSuccess = true) }
        }
    }
}
