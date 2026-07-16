package com.exam.todolist.util

import com.exam.todolist.R
import com.exam.todolist.data.Category
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object TaskFormat {

    private val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

    fun categoryLabelRes(category: String): Int = when (category) {
        Category.WORK -> R.string.category_work
        Category.STUDY -> R.string.category_study
        Category.OTHER -> R.string.category_other
        else -> R.string.category_personal
    }

    fun categoryColorRes(category: String): Int = when (category) {
        Category.WORK -> R.color.category_work
        Category.STUDY -> R.color.category_study
        Category.OTHER -> R.color.category_other
        else -> R.color.category_personal
    }

    fun formatDueDate(millis: Long?): String? =
        millis?.let { dateFormat.format(Date(it)) }

    fun startOfDay(year: Int, month: Int, day: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun calendarFrom(millis: Long?): Calendar {
        return Calendar.getInstance().apply {
            if (millis != null) timeInMillis = millis
        }
    }
}
