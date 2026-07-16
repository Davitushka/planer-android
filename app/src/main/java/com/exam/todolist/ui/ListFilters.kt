package com.exam.todolist.ui

import com.exam.todolist.data.Note
import com.exam.todolist.data.Task

object ListFilters {

    fun tasks(
        source: List<Task>,
        query: String,
        categoryLabel: (String) -> String
    ): List<Task> {
        val q = query.trim()
        if (q.isEmpty()) return source
        return source.filter { task ->
            task.title.contains(q, ignoreCase = true) ||
                task.description.contains(q, ignoreCase = true) ||
                categoryLabel(task.category).contains(q, ignoreCase = true)
        }
    }

    fun notes(source: List<Note>, query: String): List<Note> {
        val q = query.trim()
        if (q.isEmpty()) return source
        return source.filter { note ->
            note.title.contains(q, ignoreCase = true) ||
                note.body.contains(q, ignoreCase = true)
        }
    }
}
