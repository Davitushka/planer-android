package com.exam.todolist.ui

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SimpleItemAnimator

fun RecyclerView.setupFastList(listAdapter: RecyclerView.Adapter<*>) {
    layoutManager = LinearLayoutManager(context)
    adapter = listAdapter
    setHasFixedSize(true)
    setItemViewCacheSize(12)
    (itemAnimator as? SimpleItemAnimator)?.supportsChangeAnimations = false
    itemAnimator = null
}
