package com.ink.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ink.shared.domain.model.JournalEntry
import com.ink.shared.domain.repository.JournalRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val entries: List<JournalEntry> = emptyList(),
    val isLoading: Boolean = true
)

class HomeViewModel(
    private val repository: JournalRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = repository.observeAllEntries()
        .map { entries ->
            HomeUiState(
                entries = entries,
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HomeUiState()
        )

    fun deleteEntry(entryId: String) {
        viewModelScope.launch {
            repository.deleteEntry(entryId)
        }
    }
}
