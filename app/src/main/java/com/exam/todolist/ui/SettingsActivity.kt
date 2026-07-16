package com.exam.todolist.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.exam.todolist.databinding.ActivitySettingsBinding
import com.exam.todolist.util.Prefs

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        Prefs.applySavedTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.switchShowCompleted.isChecked = Prefs.showCompleted(this)
        binding.switchNewestFirst.isChecked = Prefs.newestFirst(this)
        binding.switchDarkTheme.isChecked = Prefs.darkTheme(this)

        binding.switchShowCompleted.setOnCheckedChangeListener { _, checked ->
            Prefs.setShowCompleted(this, checked)
        }
        binding.switchNewestFirst.setOnCheckedChangeListener { _, checked ->
            Prefs.setNewestFirst(this, checked)
        }
        binding.switchDarkTheme.setOnCheckedChangeListener { _, checked ->
            Prefs.setDarkTheme(this, checked)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        overridePendingTransition(0, 0)
        return true
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(0, 0)
    }
}
