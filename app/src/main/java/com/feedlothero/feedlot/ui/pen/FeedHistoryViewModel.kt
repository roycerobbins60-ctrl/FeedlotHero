package com.feedlothero.feedlot.ui.pen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feedlothero.feedlot.data.Pen
import com.feedlothero.feedlot.data.PenFeedingRecord
import com.feedlothero.feedlot.data.Ration
import com.feedlothero.feedlot.domain.FeedCallRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FeedHistoryUiState(
    val pen: Pen? = null,
    val history: List<PenFeedingRecord> = emptyList(),
    val rations: List<Ration> = emptyList()
)

@HiltViewModel
class FeedHistoryViewModel @Inject constructor(
    private val repository: FeedCallRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val penId: Long = checkNotNull(savedStateHandle["penId"])

    val uiState: StateFlow<FeedHistoryUiState> = combine(
        flow { emit(repository.getPenById(penId)) },
        repository.getFeedingHistoryForPen(penId),
        repository.getAllRations()
    ) { pen, history, rations ->
        FeedHistoryUiState(pen, history, rations)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FeedHistoryUiState())
}
