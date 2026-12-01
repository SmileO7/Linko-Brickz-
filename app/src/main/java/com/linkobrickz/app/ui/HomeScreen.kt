package com.linkobrickz.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    email: String?,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onSignOut: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        ProfileCircle(
            email = email,
            onOpenProfile = onOpenProfile,
            onOpenSettings = onOpenSettings,
            onSignOut = onSignOut,
            modifier = Modifier.align(Alignment.TopEnd)
        )
    }
}

/** Runder Profil-Button oben rechts. Tippen öffnet ein Menü mit Profil, Einstellungen und „Abmelden“. */
@Composable
private fun ProfileCircle(
    email: String?,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuOpen by remember { mutableStateOf(false) }

    Box(modifier) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable { menuOpen = true },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = email?.firstOrNull()?.uppercase() ?: "?",
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
                text = { Text(email ?: "unbekannt") },
                onClick = {},
                enabled = false
            )
            DropdownMenuItem(
                text = { Text("Profil") },
                onClick = {
                    menuOpen = false
                    onOpenProfile()
                }
            )
            DropdownMenuItem(
                text = { Text("Einstellungen") },
                onClick = {
                    menuOpen = false
                    onOpenSettings()
                }
            )
            DropdownMenuItem(
                text = { Text("Abmelden") },
                onClick = {
                    menuOpen = false
                    onSignOut()
                }
            )
        }
    }
}
