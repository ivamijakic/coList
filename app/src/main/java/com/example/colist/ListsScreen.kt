package com.example.colist

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ListsScreen(
    vm: ListsViewModel,
    profileName: String,
    onSaveName: (String) -> Unit,
    onOpen: (ShoppingList) -> Unit,
    onLogout: () -> Unit
) {
    val lists by vm.lists.collectAsState()
    var showNew by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newEmoji by remember { mutableStateOf(ListEmojis[0]) }
    var newColor by remember { mutableStateOf(0) }
    var toDelete by remember { mutableStateOf<ShoppingList?>(null) }
    var showProfile by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Moje liste", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { editName = profileName; showProfile = true }) {
                        Icon(Icons.Default.Person, "Moj profil")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, "Odjava")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNew = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, "Nova lista")
            }
        }
    ) { padding ->
        if (lists.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(
                    icon = Icons.Default.Checklist,
                    title = "Još nemaš lista",
                    subtitle = "Dodaj prvu gumbom + dolje desno"
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(lists, key = { it.id }) { list ->
                    Card(onClick = { onOpen(list) }, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.size(44.dp)
                                    .background(list.color().copy(alpha = 0.18f), CircleShape)
                                    .border(2.dp, list.color(), CircleShape),
                                contentAlignment = Alignment.Center
                            ) { Text(list.emoji, fontSize = 22.sp) }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                list.name,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            if (list.ownerId == vm.uid) {
                                IconButton(onClick = { toDelete = list }) {
                                    Icon(Icons.Default.Delete, "Obriši listu")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNew) {
        AlertDialog(
            onDismissRequest = { showNew = false },
            title = { Text("Nova lista") },
            text = {
                Column {
                    OutlinedTextField(
                        newName, { newName = it },
                        label = { Text("Naziv liste") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(16.dp))
                    Text("Ikona", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ListEmojis.forEach { e ->
                            val selected = e == newEmoji
                            Box(
                                Modifier.size(44.dp)
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant,
                                        CircleShape
                                    )
                                    .then(
                                        if (selected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                        else Modifier
                                    )
                                    .clip(CircleShape)
                                    .clickable { newEmoji = e },
                                contentAlignment = Alignment.Center
                            ) { Text(e, fontSize = 22.sp) }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Boja", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ListColors.forEachIndexed { i, c ->
                            Box(
                                Modifier.size(36.dp)
                                    .background(c, CircleShape)
                                    .then(
                                        if (i == newColor) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                        else Modifier
                                    )
                                    .clip(CircleShape)
                                    .clickable { newColor = i }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.createList(newName, newEmoji, newColor)
                    newName = ""
                    newEmoji = ListEmojis[0]
                    newColor = 0
                    showNew = false
                }) { Text("Stvori") }
            },
            dismissButton = { TextButton(onClick = { showNew = false }) { Text("Odustani") } }
        )
        }
        if (showProfile) {
            AlertDialog(
                onDismissRequest = { showProfile = false },
                title = { Text("Moj profil") },
                text = {
                    OutlinedTextField(
                        editName, { editName = it },
                        label = { Text("Ime") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                    )
                },
                confirmButton = {
                    TextButton(onClick = { onSaveName(editName); showProfile = false }) { Text("Spremi") }
                },
                dismissButton = { TextButton(onClick = { showProfile = false }) { Text("Odustani") } }
            )

        }

    toDelete?.let { list ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Obrisati listu?") },
            text = { Text("Lista \"${list.name}\" i sve njezine stavke bit će obrisane i za ostale članove.") },
            confirmButton = {
                TextButton(onClick = { vm.deleteList(list); toDelete = null }) { Text("Obriši") }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Odustani") } }
        )
    }
}