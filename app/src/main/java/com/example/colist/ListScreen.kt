package com.example.colist

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(list: ShoppingList, onBack: () -> Unit) {
    val vm: ListViewModel = viewModel(
        key = list.id,
        factory = viewModelFactory { initializer { ListViewModel(list.id) } }
    )
    val items by vm.items.collectAsState()
    var text by remember { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf<Boolean?>(null) } // true = sve, false = označene
    var showMembers by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${list.emoji}  ${list.name}", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Natrag")
                    }
                },
                actions = {
                    IconButton(onClick = { showMembers = true }) {
                        Icon(Icons.Default.Group, "Članovi")
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Default.MoreVert, "Više opcija")
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Obriši označene") },
                                onClick = { menuOpen = false; confirm = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Obriši sve") },
                                onClick = { menuOpen = false; confirm = true }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            Row(
                Modifier.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    text, { text = it },
                    label = { Text("Dodaj stavku") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { vm.add(text); text = "" }),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { vm.add(text); text = "" },
                    modifier = Modifier.padding(start = 8.dp)
                ) { Text("Dodaj") }
            }
            if (items.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(
                        icon = Icons.Default.Checklist,
                        title = "Lista je prazna",
                        subtitle = "Upiši prvu stavku iznad i pritisni Dodaj"
                    )
                }
            } else {
                LazyColumn {
                    items(items, key = { it.id }) { item ->
                        Row(
                            Modifier.fillMaxWidth().animateItem(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(item.done, { vm.toggle(item) })
                            Text(
                                item.name,
                                modifier = Modifier.weight(1f),
                                textDecoration = if (item.done) TextDecoration.LineThrough else null,
                                color = if (item.done) MaterialTheme.colorScheme.onSurfaceVariant else Color.Unspecified
                            )
                            IconButton(onClick = { vm.delete(item.id) }) {
                                Icon(Icons.Default.Delete, "Obriši")
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }

    confirm?.let { all ->
        AlertDialog(
            onDismissRequest = { confirm = null },
            title = { Text(if (all) "Obrisati sve stavke?" else "Obrisati označene stavke?") },
            text = {
                Text(
                    if (all) "Sve stavke s ove liste bit će obrisane i za ostale članove."
                    else "Sve označene (prekrižene) stavke bit će obrisane."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (all) vm.deleteAll() else vm.deleteDone()
                    confirm = null
                }) { Text("Obriši") }
            },
            dismissButton = { TextButton(onClick = { confirm = null }) { Text("Odustani") } }
        )
    }
    if (showMembers) {
        MembersDialog(
            listId = list.id,
            onDismiss = { showMembers = false },
            onLeft = { showMembers = false; onBack() }
        )
    }
}