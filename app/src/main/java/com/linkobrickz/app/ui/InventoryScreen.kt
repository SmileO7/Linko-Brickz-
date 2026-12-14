package com.linkobrickz.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkobrickz.app.data.BrickCategory
import com.linkobrickz.app.data.InventoryItem
import com.linkobrickz.app.data.InventoryState
import com.linkobrickz.app.data.totalText
import com.linkobrickz.app.ui.theme.BrickBlue
import com.linkobrickz.app.ui.theme.BrickRed
import com.linkobrickz.app.ui.theme.CardBorder
import com.linkobrickz.app.ui.theme.InkDark
import com.linkobrickz.app.ui.theme.InkMuted
import com.linkobrickz.app.ui.theme.SuccessGreen
import com.linkobrickz.app.ui.theme.SuccessSurface
import com.linkobrickz.app.ui.theme.ThumbBackground

@Composable
fun InventoryScreen(state: InventoryState, onDelete: (InventoryItem) -> Unit) {
    var toDelete by remember { mutableStateOf<InventoryItem?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var selected by rememberSaveable { mutableStateOf<BrickCategory?>(null) } // null = All
    val inventory = (state as? InventoryState.Ready)?.items.orEmpty()

    val visible = inventory.filter { item ->
        (selected == null || item.category == selected) &&
            (query.isBlank() ||
                item.name.contains(query, ignoreCase = true) ||
                item.colorName.contains(query, ignoreCase = true) ||
                item.partNumber.contains(query, ignoreCase = true))
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = 20.dp, vertical = 16.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) { Header(totalParts = state.totalText()) }
        item(span = { GridItemSpan(maxLineSpan) }) { SearchField(query) { query = it } }
        item(span = { GridItemSpan(maxLineSpan) }) { CompletionCard(progress = 0.74f) }
        item(span = { GridItemSpan(maxLineSpan) }) {
            CategoryChips(selected) { selected = it }
        }
        val message = when {
            state is InventoryState.Loading ->
                "Inventar wird geladen. Ohne Internet ist es gerade nicht erreichbar."
            state is InventoryState.Error -> "Inventar konnte nicht geladen werden."
            inventory.isEmpty() -> "Noch keine Teile im Inventar."
            visible.isEmpty() -> "Keine Teile gefunden."
            else -> null
        }
        if (message != null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    message,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    color = InkMuted,
                    fontSize = 14.sp
                )
            }
        } else {
            items(visible) { item -> BrickCard(item, onDeleteClick = { toDelete = item }) }
        }
    }

    toDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("${item.name} (${item.colorName}) löschen?") },
            text = {
                Text(
                    if (item.quantity == 1) "1 Stück wird aus deinem Inventar entfernt."
                    else "Alle ${item.quantity} Stück werden aus deinem Inventar entfernt."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(item)
                    toDelete = null
                }) { Text("Löschen", color = BrickRed) }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("Abbrechen", color = InkDark) }
            }
        )
    }
}

@Composable
private fun Header(totalParts: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("My Brick Library", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = InkDark)
            Text("$totalParts Parts Classified", fontSize = 13.sp, color = InkMuted)
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(SuccessSurface)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(SuccessGreen))
            Text("Synced", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = SuccessGreen)
        }
    }
}

@Composable
private fun SearchField(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text("Search by brick name, color, or code...", fontSize = 14.sp, color = InkMuted) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = InkMuted) },
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = CardBorder,
            focusedBorderColor = BrickRed
        )
    )
}

@Composable
private fun CompletionCard(progress: Float) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, CardBorder), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Storage Unit Completion",
                modifier = Modifier.weight(1f),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = InkDark
            )
            Text("${(progress * 100).toInt()}% Filled", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrickRed)
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = BrickRed,
            trackColor = ThumbBackground
        )
        Text(
            "You are estimated to have classified 3/4 of your offline loose pile!",
            fontSize = 11.sp,
            color = InkMuted
        )
    }
}

@Composable
private fun CategoryChips(selected: BrickCategory?, onSelect: (BrickCategory?) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Chip("All", selected == null) { onSelect(null) } }
        items(BrickCategory.entries) { category ->
            Chip(category.label, selected == category) { onSelect(category) }
        }
    }
}

@Composable
private fun Chip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Text(
        text = label,
        modifier = Modifier
            .clip(shape)
            .then(
                if (isSelected) Modifier.background(BrickRed)
                else Modifier.border(BorderStroke(1.dp, CardBorder), shape)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (isSelected) Color.White else InkDark
    )
}

@Composable
private fun BrickCard(item: InventoryItem, onDeleteClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, CardBorder), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                repeat(2) { Box(Modifier.size(6.dp).clip(CircleShape).background(brickDisplayColor(item.colorName))) }
            }
            IconButton(onClick = onDeleteClick, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "${item.name} löschen",
                    modifier = Modifier.size(18.dp),
                    tint = InkMuted
                )
            }
        }
        Text(item.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InkDark)
        Text("${item.colorName} • Part ${item.partNumber}", fontSize = 11.sp, color = InkMuted)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Qty:", modifier = Modifier.weight(1f), fontSize = 11.sp, color = InkMuted)
            Text(
                item.quantity.toString(),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = BrickBlue
            )
        }
    }
}
