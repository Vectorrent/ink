package com.ink.shared.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.benasher44.uuid.uuid4
import com.ink.shared.database.InkDatabase
import com.ink.shared.domain.model.JournalEntry
import com.ink.shared.domain.model.toDomainModel
import com.ink.shared.domain.repository.JournalRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

class JournalRepositoryImpl(
    private val database: InkDatabase
) : JournalRepository {

    private val queries = database.inkDatabaseQueries

    override fun observeAllEntries(): Flow<List<JournalEntry>> {
        return queries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { dbEntries -> dbEntries.map { it.toDomainModel() } }
    }

    override suspend fun getEntryById(id: String): JournalEntry? {
        return withContext(Dispatchers.Default) {
            queries.selectById(id).executeAsOneOrNull()?.toDomainModel()
        }
    }

    override suspend fun createEntry(): JournalEntry {
        return withContext(Dispatchers.Default) {
            val now = Clock.System.now()
            val localDateTime = now.toLocalDateTime(TimeZone.currentSystemDefault())
            val id = uuid4().toString()
            val timestampMillis = now.toEpochMilliseconds()

            queries.insert(
                id = id,
                timestamp = timestampMillis,
                content = "", // Empty content initially
                created_at = timestampMillis,
                updated_at = timestampMillis
            )

            JournalEntry(
                id = id,
                timestamp = localDateTime,
                content = "",
                createdAt = localDateTime,
                updatedAt = localDateTime
            )
        }
    }

    override suspend fun updateEntryContent(id: String, content: String) {
        withContext(Dispatchers.Default) {
            val now = Clock.System.now().toEpochMilliseconds()
            queries.updateContent(
                content = content,
                updated_at = now,
                id = id
            )
        }
    }

    override suspend fun updateEntryTimestamp(
        id: String,
        timestamp: LocalDateTime
    ) {
        withContext(Dispatchers.Default) {
            val now = Clock.System.now().toEpochMilliseconds()
            val timestampMillis = timestamp.toInstant(TimeZone.currentSystemDefault())
                .toEpochMilliseconds()

            queries.updateTimestamp(
                timestamp = timestampMillis,
                updated_at = now,
                id = id
            )
        }
    }

    override suspend fun deleteEntry(id: String) {
        withContext(Dispatchers.Default) {
            queries.deleteById(id)
        }
    }
}
