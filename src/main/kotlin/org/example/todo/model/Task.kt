package org.example.todo.model

import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
@SerialName("task")
data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val priority: Priority = Priority.MEDIUM,
    @Serializable(with = LocalDateSerializer::class)
    val due: LocalDate? = null,
    val completed: Boolean = false,
    @Serializable(with = InstantSerializer::class)
    val createdAt: Instant = Instant.now(),
    @Serializable(with = InstantSerializer::class)
    val completedAt: Instant? = null
) {
    @Transient
    val isOverdue: Boolean = due?.isBefore(LocalDate.now()) == true && !completed

    override fun toString(): String = "Task(${prettyId()}, title=\"$title\", priority=$priority, due=${due ?: "-"}, completed=$completed)"

    fun prettyId(): String = id.take(8)
}

object JsonFormat {
    val strict: Json = Json { encodeDefaults = true; ignoreUnknownKeys = true; prettyPrint = true }
    val relaxed: Json = Json { encodeDefaults = true; ignoreUnknownKeys = true; prettyPrint = false }
}
