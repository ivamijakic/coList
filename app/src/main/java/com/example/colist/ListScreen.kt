package com.example.colist

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

@Composable
fun ListScreen(list: ShoppingList) {
    val vm: ListViewModel = viewModel(
        key = list.id,
        factory = viewModelFactory { initializer { ListViewModel(list.id) } }
    )
    val items by vm.items.collectAsState()
    var text by remember { mutableStateOf("") }

    Column(Modifier.padding(16.dp)) {
        Text(list.name, style = MaterialTheme.typography.headlineMedium)
        Row {
            OutlinedTextField(text, { text = it }, Modifier.weight(1f))
            Button(onClick = { vm.add(text); text = "" }) { Text("Dodaj") }
        }
        LazyColumn {
            items(items, key = { it.id }) { item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(item.done, { vm.toggle(item) })
                    Text(
                        item.name,
                        modifier = Modifier.weight(1f),
                        textDecoration = if (item.done) TextDecoration.LineThrough else null,
                        color = if (item.done) MaterialTheme.colorScheme.onSurfaceVariant else Color.Unspecified
                    )
                    IconButton({ vm.delete(item.id) }) {
                        Icon(Icons.Default.Delete, "Obriši")
                    }
                }
            }
        }
    }
}