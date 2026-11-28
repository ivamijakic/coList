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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ListScreen(vm: ListViewModel = viewModel()) {
    val items by vm.items.collectAsState()
    var text by remember { mutableStateOf("") }

    Column(Modifier.padding(16.dp)) {
        Row {
            OutlinedTextField(text, { text = it }, Modifier.weight(1f))
            Button(onClick = { vm.add(text); text = "" }) { Text("Dodaj") }
        }
        LazyColumn {
            items(items, key = { it.id }) { item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(item.done, { vm.toggle(item.id) })
                    Text(item.name, Modifier.weight(1f))
                    IconButton({ vm.delete(item.id) }) {
                        Icon(Icons.Default.Delete, "Obriši")
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ListScreenPreview() {
    ListScreen()
}