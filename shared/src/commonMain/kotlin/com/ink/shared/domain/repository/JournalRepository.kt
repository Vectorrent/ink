package com.ink.shared.domain.repository

import com.ink.shared.domain.model.JournalEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime

interface JournalRepository {
    /**
     * Observes all journal entries, sorted by timestamp (newest first)
     */
    fun observeAllEntries(): Flow<List<JournalEntry>>

    /**
     * Gets a single entry by ID
     */
    suspend fun getEntryById(id: String): JournalEntry?

    /**
     * Creates a new journal entry with the current timestamp
     * Returns the created entry with generated ID
     */
    suspend fun createEntry(): JournalEntry

    /**
     * Updates the content of an entry
     */
    suspend fun updateEntryContent(id: String, content: String)

    /**
     * Updates the timestamp of an entry (triggers reordering)
     */
    suspend fun updateEntryTimestamp(id: String, timestamp: LocalDateTime)

    /**
     * Deletes an entry
     */
    suspend fun deleteEntry(id: String)
}
