package com.example.colist

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Item(
    val id: String = "",
    val name: String = "",
    val done: Boolean = false,
    val addedBy: String = "",
    val createdAt: Long = 0
)

class ListViewModel(listId: String) : ViewModel() {
    private val col = FirebaseFirestore.getInstance()
        .collection("lists").document(listId).collection("items")
    private val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private val _items = MutableStateFlow<List<Item>>(emptyList())
    val items = _items.asStateFlow()

    private val listener: ListenerRegistration = col.orderBy("createdAt")
        .addSnapshotListener { snap, _ ->
            _items.value = snap?.documents?.mapNotNull { d ->
                d.toObject(Item::class.java)?.copy(id = d.id)
            } ?: emptyList()
        }

    fun add(name: String) {
        if (name.isBlank()) return
        col.add(
            mapOf(
                "name" to name.trim(),
                "done" to false,
                "addedBy" to uid,
                "createdAt" to System.currentTimeMillis()
            )
        )
    }

    fun toggle(item: Item) { col.document(item.id).update("done", !item.done) }

    fun delete(id: String) { col.document(id).delete() }

    private fun deleteWhere(predicate: (Item) -> Boolean) {
        val batch = col.firestore.batch()
        _items.value.filter(predicate).forEach { batch.delete(col.document(it.id)) }
        batch.commit()
    }

    fun deleteDone() = deleteWhere { it.done }

    fun deleteAll() = deleteWhere { true }

    override fun onCleared() {
        listener.remove()
    }
}