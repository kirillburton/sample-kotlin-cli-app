package org.example.todo.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class Priority {
    @SerialName("low") LOW,
    @SerialName("medium") MEDIUM,
    @SerialName("high") HIGH;

    companion object {
        fun fromString(text: String?): Priority? = when (text?.lowercase()) {
            "l", "low" -> LOW
            "m", "med", "medium" -> MEDIUM
            "h", "hi", "high" -> HIGH
            else -> null
        }
    }
}
