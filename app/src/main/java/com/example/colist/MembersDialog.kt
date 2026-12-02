package com.example.colist

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.google.firebase.auth.FirebaseAuth

@Composable
fun MembersDialog(listId: String, onDismiss: () -> Unit, onLeft: () -> Unit) {
    val me = FirebaseAuth.getInstance().currentUser?.uid
    val vm: MembersViewModel = viewModel(
        key = "members_${listId}_$me",
        factory = viewModelFactory { initializer { MembersViewModel(listId) } }
    )
    val members by vm.members.collectAsState()
    val ownerId by vm.ownerId.collectAsState()
    val message by vm.message.collectAsState()
    var email by remember { mutableStateOf("") }
    val iAmOwner = vm.myUid == ownerId

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Članovi liste") },
        text = {
            Column {
                members.forEach { m ->
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
                            Text(
                                m.name.ifBlank { m.email.ifBlank { "Nepoznat korisnik" } },
                                fontWeight = FontWeight.SemiBold
                            )
                            val tag = when (m.uid) {
                                ownerId -> "Vlasnik"
                                vm.myUid -> "Ti"
                                else -> null
                            }
                            val sub = listOfNotNull(
                                m.email.takeIf { m.name.isNotBlank() && it.isNotBlank() },
                                tag
                            ).joinToString(" · ")
                            if (sub.isNotEmpty()) {
                                Text(
                                    sub,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (iAmOwner && m.uid != ownerId) {
                            IconButton(onClick = { vm.removeMember(m.uid) }) {
                                Icon(Icons.Default.Close, "Ukloni člana")
                            }
                        }
                    }
                }
                if (iAmOwner) {
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        email,
                        { email = it; vm.clearMessage() },
                        label = { Text("Email nove osobe") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { vm.addMember(email) { ok -> if (ok) email = "" } },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Dodaj člana") }
                }
                message?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Zatvori") } },
        dismissButton = if (!iAmOwner) {
            {
                TextButton(onClick = {
                    vm.myUid?.let { vm.removeMember(it) }
                    onLeft()
                }) { Text("Napusti listu") }
            }
        } else null
    )
}