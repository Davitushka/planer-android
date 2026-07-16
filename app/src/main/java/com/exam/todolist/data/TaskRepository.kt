package com.exam.todolist.data

import android.content.Context
import androidx.lifecycle.LiveData

class TaskRepository(context: Context) {

    private val dao = AppDatabase.getInstance(context).taskDao()

    fun observeTasks(showCompleted: Boolean, newestFirst: Boolean): LiveData<List<Task>> {
        return when {
            showCompleted && newestFirst -> dao.getAllNewestFirst()
            showCompleted && !newestFirst -> dao.getAllOldestFirst()
            !showCompleted && newestFirst -> dao.getActiveNewestFirst()
            else -> dao.getActiveOldestFirst()
        }
    }

    suspend fun insert(task: Task) = dao.insert(task)

    suspend fun update(task: Task) = dao.update(task)

    suspend fun delete(task: Task) = dao.delete(task)
}
