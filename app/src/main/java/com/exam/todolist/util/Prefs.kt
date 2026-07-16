package com.exam.todolist.util

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate

object Prefs {
    private const val NAME = "todo_prefs"
    private const val KEY_SHOW_COMPLETED = "show_completed"
    private const val KEY_NEWEST_FIRST = "newest_first"
    private const val KEY_DARK_THEME = "dark_theme"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun showCompleted(context: Context): Boolean =
        prefs(context).getBoolean(KEY_SHOW_COMPLETED, true)

    fun setShowCompleted(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_SHOW_COMPLETED, value).apply()
    }

    fun newestFirst(context: Context): Boolean =
        prefs(context).getBoolean(KEY_NEWEST_FIRST, true)

    fun setNewestFirst(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_NEWEST_FIRST, value).apply()
    }

    fun darkTheme(context: Context): Boolean =
        prefs(context).getBoolean(KEY_DARK_THEME, false)

    fun setDarkTheme(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_DARK_THEME, value).apply()
        applyTheme(value)
    }

    fun applySavedTheme(context: Context) {
        applyTheme(darkTheme(context))
    }

    private fun applyTheme(dark: Boolean) {
        AppCompatDelegate.setDefaultNightMode(
            if (dark) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}
