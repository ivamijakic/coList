package com.example.colist

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserProfile(val uid: String = "", val email: String = "", val name: String = "")

class MembersViewModel(listId: String) : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val listRef = db.collection("lists").document(listId)
    val myUid = FirebaseAuth.getInstance().currentUser?.uid

    private val _members = MutableStateFlow<List<UserProfile>>(emptyList())
    val members = _members.asStateFlow()

    private val _ownerId = MutableStateFlow("")
    val ownerId = _ownerId.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    private val listener: ListenerRegistration = listRef.addSnapshotListener { snap, _ ->
        val list = snap?.toObject(ShoppingList::class.java) ?: return@addSnapshotListener
        _ownerId.value = list.ownerId
        loadProfiles(list.memberIds)
    }

    private fun loadProfiles(ids: List<String>) {
        if (ids.isEmpty()) {
            _members.value = emptyList()
            return
        }
        db.collection("users")
            .whereIn(FieldPath.documentId(), ids.take(30))
            .get()
            .addOnSuccessListener { snap ->
                _members.value = ids.map { id ->
                    val d = snap.documents.firstOrNull { it.id == id }
                    UserProfile(id, d?.getString("email") ?: "", d?.getString("name") ?: "")
                }
            }
    }

    fun addMember(email: String, onDone: (Boolean) -> Unit) {
        val e = email.trim().lowercase()
        if (e.isBlank()) return
        db.collection("users").whereEqualTo("email", e).get()
            .addOnSuccessListener { snap ->
                val doc = snap.documents.firstOrNull()
                when {
                    doc == null -> {
                        _message.value = "Korisnik s tim emailom nije pronađen. Prvo se mora registrirati u aplikaciji."
                        onDone(false)
                    }
                    _members.value.any { it.uid == doc.id } -> {
                        _message.value = "Ta osoba je već članica liste."
                        onDone(false)
                    }
                    else -> listRef.update("memberIds", FieldValue.arrayUnion(doc.id))
                        .addOnSuccessListener {
                            _message.value = "Član dodan."
                            onDone(true)
                        }
                        .addOnFailureListener {
                            _message.value = "Dodavanje nije uspjelo."
                            onDone(false)
                        }
                }
            }
            .addOnFailureListener {
                _message.value = "Greška: ${it.localizedMessage}"
                onDone(false)
            }
    }

    fun removeMember(uid: String) {
        listRef.update("memberIds", FieldValue.arrayRemove(uid))
    }

    fun clearMessage() { _message.value = null }

    override fun onCleared() {
        listener.remove()
    }
}