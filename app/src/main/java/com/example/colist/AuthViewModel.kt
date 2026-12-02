package com.example.colist

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _user = MutableStateFlow(auth.currentUser)
    val user = _user.asStateFlow()

    private val _displayName = MutableStateFlow(auth.currentUser?.displayName ?: "")
    val displayName = _displayName.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _info = MutableStateFlow<String?>(null)
    val info = _info.asStateFlow()

    init {
        saveProfile(auth.currentUser)
    }

    private fun saveProfile(user: FirebaseUser?, name: String? = null) {
        if (user == null) return
        val data = mutableMapOf<String, Any>("email" to (user.email ?: "").lowercase())
        (name ?: user.displayName)?.takeIf { it.isNotBlank() }?.let { data["name"] = it }
        db.collection("users").document(user.uid).set(data, SetOptions.merge())
    }

    fun clearMessages() {
        _error.value = null
        _info.value = null
    }

    fun register(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _error.value = "Upiši ime, email i lozinku"
            return
        }
        _info.value = null
        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener { result ->
                val n = name.trim()
                val request = UserProfileChangeRequest.Builder().setDisplayName(n).build()
                result.user?.updateProfile(request)?.addOnCompleteListener {
                    saveProfile(auth.currentUser, n)
                    _displayName.value = n
                    _user.value = auth.currentUser
                    _error.value = null
                }
            }
            .addOnFailureListener { _error.value = it.localizedMessage }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _error.value = "Upiši email i lozinku"
            return
        }
        _info.value = null
        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener {
                saveProfile(auth.currentUser)
                _displayName.value = auth.currentUser?.displayName ?: ""
                _user.value = auth.currentUser
                _error.value = null
            }
            .addOnFailureListener { _error.value = it.localizedMessage }
    }

    fun resetPassword(email: String) {
        if (email.isBlank()) {
            _info.value = null
            _error.value = "Upiši svoj email u polje iznad, pa pritisni ponovno"
            return
        }
        auth.sendPasswordResetEmail(email.trim())
            .addOnSuccessListener {
                _error.value = null
                _info.value = "Ako račun s tim emailom postoji, poslali smo poruku za promjenu lozinke. Provjeri i mapu Spam."
            }
            .addOnFailureListener {
                _info.value = null
                _error.value = it.localizedMessage
            }
    }

    fun updateName(name: String) {
        val u = auth.currentUser ?: return
        val n = name.trim()
        if (n.isBlank()) return
        val request = UserProfileChangeRequest.Builder().setDisplayName(n).build()
        u.updateProfile(request).addOnSuccessListener {
            db.collection("users").document(u.uid).set(mapOf("name" to n), SetOptions.merge())
            _displayName.value = n
        }
    }

    fun logout() {
        auth.signOut()
        _displayName.value = ""
        _user.value = null
    }
}