package com.exam.todolist.data

import android.content.Context
import androidx.lifecycle.LiveData

class NoteRepository(context: Context) {

    private val dao = AppDatabase.getInstance(context).noteDao()

    fun observeNotes(query: String): LiveData<List<Note>> {
        val trimmed = query.trim()
        return if (trimmed.isEmpty()) dao.getAll() else dao.search(trimmed)
    }

    suspend fun insert(note: Note) = dao.insert(note)

    suspend fun update(note: Note) = dao.update(note)

    suspend fun delete(note: Note) = dao.delete(note)
}
