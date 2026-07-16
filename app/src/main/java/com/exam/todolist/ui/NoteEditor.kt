package com.exam.todolist.ui

import android.view.LayoutInflater
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.exam.todolist.R
import com.exam.todolist.data.Note
import com.exam.todolist.data.NoteRepository
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

object NoteEditor {

    fun show(activity: AppCompatActivity, repo: NoteRepository, existing: Note?) {
        val view = LayoutInflater.from(activity).inflate(R.layout.dialog_note, null)
        val titleInput = view.findViewById<EditText>(R.id.inputTitle)
        val bodyInput = view.findViewById<EditText>(R.id.inputBody)

        if (existing != null) {
            titleInput.setText(existing.title)
            bodyInput.setText(existing.body)
        }

        val dialog = MaterialAlertDialogBuilder(activity)
            .setTitle(if (existing == null) R.string.add_note else R.string.edit_note)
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
                val body = bodyInput.text.toString().trim()
                val now = System.currentTimeMillis()
                activity.lifecycleScope.launch {
                    if (existing == null) {
                        repo.insert(Note(title = title, body = body))
                    } else {
                        repo.update(existing.copy(title = title, body = body, updatedAt = now))
                    }
                }
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    fun confirmDelete(activity: AppCompatActivity, repo: NoteRepository, note: Note) {
        MaterialAlertDialogBuilder(activity)
            .setTitle(R.string.delete_note)
            .setMessage(activity.getString(R.string.delete_note_message, note.title))
            .setPositiveButton(R.string.delete) { _, _ ->
                activity.lifecycleScope.launch { repo.delete(note) }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
