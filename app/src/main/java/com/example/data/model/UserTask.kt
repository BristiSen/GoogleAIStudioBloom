package com.example.data.model

import java.util.UUID

/**
 * Educational Note on Data Models:
 * In Kotlin, data classes automatically generate toString(), equals(), hashCode(),
 * and copy() methods. They represent simple data objects passed across layers.
 */
data class UserTask(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val description: String = "",
    val category: String = "Study", // Study, Habit, Personal, Health
    val isCompleted: Boolean = false,
    val xpValue: Int = 20,
    val dueDate: String = "Today",
    val priority: String = "Medium", // High, Medium, Low
    val createdTimestamp: Long = System.currentTimeMillis()
)
