package com.exam.todolist.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.exam.todolist.R

class MainPagerAdapter(
    private val onTasksPageReady: (RecyclerView, View) -> Unit,
    private val onNotesPageReady: (RecyclerView, View) -> Unit
) : RecyclerView.Adapter<MainPagerAdapter.PageVH>() {

    private var tasksBound = false
    private var notesBound = false

    override fun getItemCount(): Int = 2

    override fun getItemViewType(position: Int): Int = position

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.page_tab_list, parent, false)
        val recycler = view.findViewById<RecyclerView>(R.id.recycler)
        val empty = view.findViewById<View>(R.id.emptyRoot)
        val icon = view.findViewById<ImageView>(R.id.emptyIcon)
        val title = view.findViewById<TextView>(R.id.emptyTitle)
        val body = view.findViewById<TextView>(R.id.emptyBody)

        if (viewType == 0) {
            icon.setImageResource(R.drawable.ic_empty_tasks)
            title.setText(R.string.empty_list_title)
            body.setText(R.string.empty_list)
        } else {
            icon.setImageResource(R.drawable.ic_empty_notes)
            title.setText(R.string.empty_notes_title)
            body.setText(R.string.empty_notes)
        }
        return PageVH(view, recycler, empty)
    }

    override fun onBindViewHolder(holder: PageVH, position: Int) {
        if (position == 0 && !tasksBound) {
            onTasksPageReady(holder.recycler, holder.empty)
            tasksBound = true
        } else if (position == 1 && !notesBound) {
            onNotesPageReady(holder.recycler, holder.empty)
            notesBound = true
        }
    }

    class PageVH(
        root: View,
        val recycler: RecyclerView,
        val empty: View
    ) : RecyclerView.ViewHolder(root)
}
