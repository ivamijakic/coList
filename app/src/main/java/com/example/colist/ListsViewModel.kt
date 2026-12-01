package com.example.colist

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ListsViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    val uid = FirebaseAuth.getInstance().currentUser?.uid

    private val _lists = MutableStateFlow<List<ShoppingList>>(emptyList())
    val lists = _lists.asStateFlow()

    private var listener: ListenerRegistration? = null

    init {
        if (uid != null) {
            listener = db.collection("lists")
                .whereArrayContains("memberIds", uid)
                .addSnapshotListener { snap, _ ->
                    _lists.value = snap?.documents?.mapNotNull { d ->
                        d.toObject(ShoppingList::class.java)?.copy(id = d.id)
                    } ?: emptyList()
                }
        }
    }

    fun createList(name: String, emoji: String, colorIndex: Int) {
        if (name.isBlank() || uid == null) return
        db.collection("lists").add(
            mapOf(
                "name" to name.trim(),
                "ownerId" to uid,
                "memberIds" to listOf(uid),
                "emoji" to emoji,
                "colorIndex" to colorIndex
            )
        )
    }
    fun deleteList(list: ShoppingList) {
        if (list.ownerId != uid) return
        val listRef = db.collection("lists").document(list.id)
        listRef.collection("items").get().addOnSuccessListener { snap ->
            val batch = db.batch()
            snap.documents.forEach { batch.delete(it.reference) }
            batch.delete(listRef)
            batch.commit()
        }
    }

    override fun onCleared() {
        listener?.remove()
    }
}