package com.ink.ui.screens.entry

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ink.shared.domain.model.JournalEntry
import com.ink.shared.domain.repository.JournalRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime

data class EntryUiState(
    val entry: JournalEntry? = null,
    val content: String = "",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val error: String? = null
)

sealed interface EntryUiEvent {
    data object NavigateBack : EntryUiEvent
    data class ShowError(val message: String) : EntryUiEvent
}

class EntryViewModel(
    private val repository: JournalRepository,
    savedStateHandle: SavedStateHandle = SavedStateHandle()
) : ViewModel() {

    private val entryId: String? = savedStateHandle.get<String>("entryId")

    private val _uiState = MutableStateFlow(EntryUiState())
    val uiState: StateFlow<EntryUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<EntryUiEvent>()
    val events: SharedFlow<EntryUiEvent> = _events.asSharedFlow()

    init {
        loadEntry()
    }

    private fun loadEntry() {
        viewModelScope.launch {
            try {
                val entry = if (entryId != null) {
                    repository.getEntryById(entryId)
                        ?: throw IllegalArgumentException("Entry not found: $entryId")
                } else {
                    repository.createEntry()
                }

                _uiState.update {
                    it.copy(
                        entry = entry,
                        content = entry.content,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to load entry: ${e.message}"
                    )
                }
            }
        }
    }

    fun onContentChange(newContent: String) {
        _uiState.update { it.copy(content = newContent) }
    }

    fun saveEntry() {
        val currentEntry = _uiState.value.entry ?: return
        val content = _uiState.value.content

        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isSaving = true) }
                repository.updateEntryContent(currentEntry.id, content)
                _uiState.update { it.copy(isSaving = false) }
                _events.emit(EntryUiEvent.NavigateBack)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = "Failed to save: ${e.message}"
                    )
                }
                _events.emit(EntryUiEvent.ShowError("Failed to save entry"))
            }
        }
    }

    fun updateTimestamp(newTimestamp: LocalDateTime) {
        val currentEntry = _uiState.value.entry ?: return

        viewModelScope.launch {
            try {
                repository.updateEntryTimestamp(currentEntry.id, newTimestamp)
                _uiState.update {
                    it.copy(
                        entry = currentEntry.copy(timestamp = newTimestamp)
                    )
                }
            } catch (e: Exception) {
                _events.emit(EntryUiEvent.ShowError("Failed to update timestamp"))
            }
        }
    }

    fun deleteEntry() {
        val currentEntry = _uiState.value.entry ?: return

        viewModelScope.launch {
            try {
                repository.deleteEntry(currentEntry.id)
                _events.emit(EntryUiEvent.NavigateBack)
            } catch (e: Exception) {
                _events.emit(EntryUiEvent.ShowError("Failed to delete entry"))
            }
        }
    }
}
