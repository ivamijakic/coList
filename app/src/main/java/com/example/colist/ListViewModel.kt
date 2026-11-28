package com.example.colist

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class Item(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val done: Boolean = false
)

class ListViewModel : ViewModel() {
    private val _items = MutableStateFlow<List<Item>>(emptyList())
    val items = _items.asStateFlow()

    fun add(name: String) {
        if (name.isBlank()) return
        _items.update { it + Item(name = name.trim()) }
    }
    fun toggle(id: String) = _items.update { list ->
        list.map { if (it.id == id) it.copy(done = !it.done) else it }
    }
    fun delete(id: String) = _items.update { list -> list.filter { it.id != id } }
}