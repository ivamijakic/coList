package com.example.colist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ListsScreen(vm: ListsViewModel, onOpen: (ShoppingList) -> Unit) {
    val lists by vm.lists.collectAsState()
    var name by remember { mutableStateOf("") }

    Column(Modifier.padding(16.dp)) {
        Text("Moje liste", style = MaterialTheme.typography.headlineMedium)
        Row {
            OutlinedTextField(
                name, { name = it },
                label = { Text("Nova lista") },
                modifier = Modifier.weight(1f)
            )
            Button(onClick = { vm.createList(name); name = "" }) { Text("Dodaj") }
        }
        LazyColumn {
            items(lists, key = { it.id }) { list ->
                Text(
                    list.name,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpen(list) }
                        .padding(vertical = 16.dp)
                )
                HorizontalDivider()
            }
        }
    }
}