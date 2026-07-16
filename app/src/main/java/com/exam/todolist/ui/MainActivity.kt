package com.exam.todolist.ui

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.exam.todolist.R
import com.exam.todolist.data.Note
import com.exam.todolist.data.NoteRepository
import com.exam.todolist.data.Task
import com.exam.todolist.data.TaskRepository
import com.exam.todolist.databinding.ActivityMainBinding
import com.exam.todolist.util.Prefs
import com.exam.todolist.util.TaskFormat
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private enum class Tab { TASKS, NOTES }

    private lateinit var binding: ActivityMainBinding
    private lateinit var taskRepository: TaskRepository
    private lateinit var noteRepository: NoteRepository
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var noteAdapter: NoteAdapter

    private var emptyTasks: View? = null
    private var emptyNotes: View? = null

    private var currentTab = Tab.TASKS
    private var syncingUi = false
    private var searchQuery = ""
    private var searchJob: Job? = null
    private var searchView: SearchView? = null
    private var searchMenuItem: MenuItem? = null

    private var allTasks: List<Task> = emptyList()
    private var allNotes: List<Note> = emptyList()
    private var tasksLiveData: LiveData<List<Task>>? = null
    private var notesLiveData: LiveData<List<Note>>? = null
    private var lastShowCompleted: Boolean? = null
    private var lastNewestFirst: Boolean? = null

    private val tasksObserver = Observer<List<Task>> { allTasks = it; publishTasks() }
    private val notesObserver = Observer<List<Note>> { allNotes = it; publishNotes() }

    override fun onCreate(savedInstanceState: Bundle?) {
        Prefs.applySavedTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        taskRepository = TaskRepository(this)
        noteRepository = NoteRepository(this)
        taskAdapter = TaskAdapter(
            onToggleDone = { task ->
                lifecycleScope.launch { taskRepository.update(task.copy(isDone = !task.isDone)) }
            },
            onEdit = { TaskEditor.show(this, taskRepository, it) },
            onDelete = { TaskEditor.confirmDelete(this, taskRepository, it) }
        )
        noteAdapter = NoteAdapter(
            onEdit = { NoteEditor.show(this, noteRepository, it) },
            onDelete = { NoteEditor.confirmDelete(this, noteRepository, it) }
        )

        binding.pager.adapter = MainPagerAdapter(
            onTasksPageReady = { recycler, empty ->
                recycler.setupFastList(taskAdapter)
                emptyTasks = empty
                publishTasks()
            },
            onNotesPageReady = { recycler, empty ->
                recycler.setupFastList(noteAdapter)
                emptyNotes = empty
                publishNotes()
            }
        )
        binding.pager.offscreenPageLimit = 1

        binding.fabAdd.setOnClickListener {
            if (currentTab == Tab.TASKS) TaskEditor.show(this, taskRepository, null)
            else NoteEditor.show(this, noteRepository, null)
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            if (syncingUi) return@setOnItemSelectedListener true
            val page = when (item.itemId) {
                R.id.nav_tasks -> 0
                R.id.nav_notes -> 1
                else -> return@setOnItemSelectedListener false
            }
            if (binding.pager.currentItem != page) {
                binding.pager.setCurrentItem(page, true)
            }
            applyTab(if (page == 0) Tab.TASKS else Tab.NOTES)
            true
        }

        binding.pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                if (syncingUi) return
                val tab = if (position == 0) Tab.TASKS else Tab.NOTES
                val itemId = if (position == 0) R.id.nav_tasks else R.id.nav_notes
                if (binding.bottomNav.selectedItemId != itemId) {
                    syncingUi = true
                    binding.bottomNav.selectedItemId = itemId
                    syncingUi = false
                }
                applyTab(tab)
            }
        })

        binding.bottomNav.selectedItemId = R.id.nav_tasks
        applyTab(Tab.TASKS)
        observeTasksIfNeeded(force = true)
        observeNotes()
    }

    override fun onResume() {
        super.onResume()
        observeTasksIfNeeded(force = false)
    }

    private fun applyTab(tab: Tab) {
        if (currentTab != tab) {
            searchQuery = ""
            searchMenuItem?.collapseActionView()
            searchView?.setQuery("", false)
        }
        currentTab = tab
        val tasks = tab == Tab.TASKS
        binding.toolbar.subtitle = getString(if (tasks) R.string.nav_tasks else R.string.nav_notes)
        binding.fabAdd.contentDescription =
            getString(if (tasks) R.string.add_task else R.string.add_note)
        searchView?.queryHint =
            getString(if (tasks) R.string.search_tasks_hint else R.string.search_notes_hint)
        if (tasks) publishTasks() else publishNotes()
    }

    private fun observeTasksIfNeeded(force: Boolean) {
        val showCompleted = Prefs.showCompleted(this)
        val newestFirst = Prefs.newestFirst(this)
        if (!force && showCompleted == lastShowCompleted && newestFirst == lastNewestFirst) return
        lastShowCompleted = showCompleted
        lastNewestFirst = newestFirst
        tasksLiveData?.removeObserver(tasksObserver)
        tasksLiveData = taskRepository.observeTasks(showCompleted, newestFirst).also {
            it.observe(this, tasksObserver)
        }
    }

    private fun observeNotes() {
        notesLiveData?.removeObserver(notesObserver)
        notesLiveData = noteRepository.observeNotes("").also { it.observe(this, notesObserver) }
    }

    private fun scheduleFilter() {
        searchJob?.cancel()
        searchJob = lifecycleScope.launch {
            delay(120)
            if (currentTab == Tab.TASKS) publishTasks() else publishNotes()
        }
    }

    private fun publishTasks() {
        val filtered = ListFilters.tasks(allTasks, searchQuery) {
            getString(TaskFormat.categoryLabelRes(it))
        }
        taskAdapter.submitList(filtered)
        emptyTasks?.visibility =
            if (currentTab == Tab.TASKS && filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun publishNotes() {
        val filtered = ListFilters.notes(allNotes, searchQuery)
        noteAdapter.submitList(filtered)
        emptyNotes?.visibility =
            if (currentTab == Tab.NOTES && filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        val searchItem = menu.findItem(R.id.action_search)
        searchMenuItem = searchItem
        val view = searchItem.actionView as SearchView
        searchView = view
        view.queryHint = getString(
            if (currentTab == Tab.TASKS) R.string.search_tasks_hint else R.string.search_notes_hint
        )
        view.maxWidth = Int.MAX_VALUE
        view.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                searchQuery = query.orEmpty()
                scheduleFilter()
                view.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                searchQuery = newText.orEmpty()
                scheduleFilter()
                return true
            }
        })
        searchItem.setOnActionExpandListener(object : MenuItem.OnActionExpandListener {
            override fun onMenuItemActionExpand(item: MenuItem): Boolean = true
            override fun onMenuItemActionCollapse(item: MenuItem): Boolean {
                searchQuery = ""
                scheduleFilter()
                return true
            }
        })
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                @Suppress("DEPRECATION")
                overridePendingTransition(0, 0)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
