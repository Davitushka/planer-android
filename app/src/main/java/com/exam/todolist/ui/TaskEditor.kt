package com.exam.todolist.ui

import android.app.DatePickerDialog
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.exam.todolist.R
import com.exam.todolist.data.Category
import com.exam.todolist.data.Task
import com.exam.todolist.data.TaskRepository
import com.exam.todolist.util.TaskFormat
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

object TaskEditor {

    fun show(activity: AppCompatActivity, repo: TaskRepository, existing: Task?) {
        val view = LayoutInflater.from(activity).inflate(R.layout.dialog_task, null)
        val titleInput = view.findViewById<EditText>(R.id.inputTitle)
        val descriptionInput = view.findViewById<EditText>(R.id.inputDescription)
        val categorySpinner = view.findViewById<Spinner>(R.id.spinnerCategory)
        val dueDateButton = view.findViewById<MaterialButton>(R.id.buttonDueDate)
        val clearDueDateButton = view.findViewById<MaterialButton>(R.id.buttonClearDueDate)

        categorySpinner.adapter = ArrayAdapter(
            activity,
            android.R.layout.simple_spinner_dropdown_item,
            Category.ALL.map { activity.getString(TaskFormat.categoryLabelRes(it)) }
        )

        var selectedDueDate: Long? = existing?.dueDate
        fun refreshDueDate() {
            dueDateButton.text =
                TaskFormat.formatDueDate(selectedDueDate) ?: activity.getString(R.string.pick_due_date)
        }
        refreshDueDate()

        if (existing != null) {
            titleInput.setText(existing.title)
            descriptionInput.setText(existing.description)
            categorySpinner.setSelection(Category.ALL.indexOf(existing.category).coerceAtLeast(0))
        }

        dueDateButton.setOnClickListener {
            val cal = TaskFormat.calendarFrom(selectedDueDate)
            DatePickerDialog(
                activity,
                { _, y, m, d ->
                    selectedDueDate = TaskFormat.startOfDay(y, m, d)
                    refreshDueDate()
                },
                cal.get(java.util.Calendar.YEAR),
                cal.get(java.util.Calendar.MONTH),
                cal.get(java.util.Calendar.DAY_OF_MONTH)
            ).show()
        }
        clearDueDateButton.setOnClickListener {
            selectedDueDate = null
            refreshDueDate()
        }

        val dialog = MaterialAlertDialogBuilder(activity)
            .setTitle(if (existing == null) R.string.add_task else R.string.edit_task)
            .setView(view)
            .setPositiveButton(R.string.save, null)
            .setNegativeButton(R.string.cancel, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val title = titleInput.text.toString().trim()
                if (title.isEmpty()) {
                    titleInput.error = activity.getString(R.string.title_required)
                    return@setOnClickListener
                }
                val description = descriptionInput.text.toString().trim()
                val category = Category.ALL[categorySpinner.selectedItemPosition]
                activity.lifecycleScope.launch {
                    if (existing == null) {
                        repo.insert(
                            Task(
                                title = title,
                                description = description,
                                category = category,
                                dueDate = selectedDueDate
                            )
                        )
                    } else {
                        repo.update(
                            existing.copy(
                                title = title,
                                description = description,
                                category = category,
                                dueDate = selectedDueDate
                            )
                        )
                    }
                }
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    fun confirmDelete(activity: AppCompatActivity, repo: TaskRepository, task: Task) {
        MaterialAlertDialogBuilder(activity)
            .setTitle(R.string.delete_task)
            .setMessage(activity.getString(R.string.delete_task_message, task.title))
            .setPositiveButton(R.string.delete) { _, _ ->
                activity.lifecycleScope.launch { repo.delete(task) }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
