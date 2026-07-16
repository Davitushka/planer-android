package com.exam.todolist.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String = Category.PERSONAL,
    /** Epoch millis at start of day, or null if no deadline. */
    val dueDate: Long? = null,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

object Category {
    const val WORK = "work"
    const val PERSONAL = "personal"
    const val STUDY = "study"
    const val OTHER = "other"

    val ALL = listOf(WORK, PERSONAL, STUDY, OTHER)
}
