package com.exam.todolist.ui

import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.exam.todolist.R
import com.exam.todolist.data.Task
import com.exam.todolist.databinding.ItemTaskBinding
import com.exam.todolist.util.TaskFormat
import java.util.Calendar

class TaskAdapter(
    private val onToggleDone: (Task) -> Unit,
    private val onEdit: (Task) -> Unit,
    private val onDelete: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(DiffCallback) {

    object DiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean =
            oldItem == newItem
    }

    private val todayStart: Long by lazy {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    inner class TaskViewHolder(
        private val binding: ItemTaskBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val chipBg = GradientDrawable().apply {
            cornerRadius = 20f
        }

        fun bind(task: Task) {
            val context = binding.root.context
            binding.checkDone.setOnCheckedChangeListener(null)
            binding.checkDone.isChecked = task.isDone
            binding.textTitle.text = task.title
            binding.textDescription.text = task.description
            binding.textDescription.visibility =
                if (task.description.isBlank()) android.view.View.GONE
                else android.view.View.VISIBLE

            val categoryColor = ContextCompat.getColor(context, TaskFormat.categoryColorRes(task.category))
            binding.categoryStripe.setBackgroundColor(categoryColor)
            binding.textCategory.text = context.getString(TaskFormat.categoryLabelRes(task.category))
            chipBg.setColor(categoryColor)
            binding.textCategory.background = chipBg

            val dueText = TaskFormat.formatDueDate(task.dueDate)
            if (dueText == null) {
                binding.textDueDate.visibility = android.view.View.GONE
            } else {
                binding.textDueDate.visibility = android.view.View.VISIBLE
                binding.textDueDate.text = context.getString(R.string.due_date_label, dueText)
                val overdue = !task.isDone && (task.dueDate ?: Long.MAX_VALUE) < todayStart
                binding.textDueDate.setTextColor(
                    ContextCompat.getColor(
                        context,
                        if (overdue) R.color.due_overdue else R.color.text_secondary
                    )
                )
            }

            val flags = if (task.isDone) {
                binding.textTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                binding.textTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }
            binding.textTitle.paintFlags = flags

            binding.checkDone.setOnCheckedChangeListener { _, _ -> onToggleDone(task) }
            binding.root.setOnClickListener { onEdit(task) }
            binding.buttonDelete.setOnClickListener { onDelete(task) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
