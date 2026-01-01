package com.ink.shared.domain.model

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class JournalEntry(
    val id: String,
    val timestamp: LocalDateTime,
    val content: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
) {
    /**
     * Returns a preview of the content (first 3 lines or 100 characters)
     */
    fun getPreview(): String {
        val lines = content.lines().take(3)
        val preview = lines.joinToString("\n")
        return if (preview.length > 100) {
            preview.take(100) + "..."
        } else {
            preview
        }
    }

    /**
     * Checks if entry is empty (no content)
     */
    fun isEmpty(): Boolean = content.isBlank()
}

// Extension functions for conversion between domain model and database model
fun JournalEntry.toDbModel(): com.ink.shared.database.Journal_entry {
    return com.ink.shared.database.Journal_entry(
        id = id,
        timestamp = timestamp.toEpochMillis(),
        content = content,
        created_at = createdAt.toEpochMillis(),
        updated_at = updatedAt.toEpochMillis()
    )
}

fun com.ink.shared.database.Journal_entry.toDomainModel(): JournalEntry {
    return JournalEntry(
        id = id,
        timestamp = timestamp.toLocalDateTime(),
        content = content,
        createdAt = created_at.toLocalDateTime(),
        updatedAt = updated_at.toLocalDateTime()
    )
}

// Helper extension functions
private fun LocalDateTime.toEpochMillis(): Long {
    return this.toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds()
}

private fun Long.toLocalDateTime(): LocalDateTime {
    return Instant.fromEpochMilliseconds(this)
        .toLocalDateTime(TimeZone.currentSystemDefault())
}
