package com.example.colist

data class ShoppingList(
    val id: String = "",
    val name: String = "",
    val ownerId: String = "",
    val memberIds: List<String> = emptyList(),
    val emoji: String = "🛒",
    val colorIndex: Int = 0
)