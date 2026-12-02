package com.example.colist

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _user = MutableStateFlow(auth.currentUser)
    val user = _user.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    init {
        saveProfile(auth.currentUser)
    }

    private fun saveProfile(user: FirebaseUser?) {
        if (user == null) return
        db.collection("users").document(user.uid)
            .set(mapOf("email" to (user.email ?: "").lowercase()), SetOptions.merge())
    }

    fun register(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _error.value = "Upiši email i lozinku"
            return
        }
        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener {
                saveProfile(auth.currentUser)
                _user.value = auth.currentUser
                _error.value = null
            }
            .addOnFailureListener { _error.value = it.localizedMessage }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _error.value = "Upiši email i lozinku"
            return
        }
        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener {
                saveProfile(auth.currentUser)
                _user.value = auth.currentUser
                _error.value = null
            }
            .addOnFailureListener { _error.value = it.localizedMessage }
    }

    fun logout() {
        auth.signOut()
        _user.value = null
    }
}