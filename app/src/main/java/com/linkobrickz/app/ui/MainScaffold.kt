package com.linkobrickz.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.linkobrickz.app.data.InventoryRepository
import com.linkobrickz.app.data.InventoryState
import com.linkobrickz.app.ui.theme.BrickRed
import com.linkobrickz.app.ui.theme.InkMuted

enum class MainTab(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Filled.Home),
    Scan("Scan", Icons.Filled.Add),
    Bricks("My Bricks", Icons.AutoMirrored.Filled.List),
    Builds("Builds", Icons.Filled.Star)
}

/** Seiten, die über den Profil-Kreis erreichbar sind. Sie haben einen Zurück-Pfeil statt der Tab-Leiste. */
enum class SubPage(val title: String) {
    Profile("Profil"),
    Settings("Einstellungen")
}

/** Hauptbereich nach dem Login: untere Tab-Leiste und der Inhalt des gewählten Tabs. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(uid: String, email: String?, onSignOut: () -> Unit) {
    val repository = remember { InventoryRepository() }
    val inventory by remember(uid) { repository.observe(uid) }
        .collectAsStateWithLifecycle(InventoryState.Loading)
    var tab by rememberSaveable { mutableStateOf(MainTab.Home) }
    var subPage by rememberSaveable { mutableStateOf<SubPage?>(null) }

    // „Upload Photo“ auf der Startseite: Scan-Tab öffnen und dort gleich die Fotoauswahl zeigen.
    var pickPhoto by remember { mutableStateOf(false) }

    // Die Einstellungen liegen hinter dem Profil, Zurück führt also dorthin.
    val goBack = { subPage = if (subPage == SubPage.Settings) SubPage.Profile else null }

    BackHandler(enabled = subPage != null) { goBack() }

    subPage?.let { page ->
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(page.title) },
                    navigationIcon = {
                        IconButton(onClick = { goBack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück")
                        }
                    },
                    actions = {
                        if (page == SubPage.Profile) {
                            IconButton(onClick = { subPage = SubPage.Settings }) {
                                Icon(Icons.Filled.Settings, contentDescription = "Einstellungen")
                            }
                        }
                    }
                )
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (page) {
                    SubPage.Profile -> ProfileScreen(
                        email = email,
                        inventory = inventory,
                        onSignOut = onSignOut
                    )
                    SubPage.Settings -> SettingsScreen()
                }
            }
        }
        return
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                MainTab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { pickPhoto = false; tab = item },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BrickRed,
                            selectedTextColor = BrickRed,
                            unselectedIconColor = InkMuted,
                            unselectedTextColor = InkMuted,
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                MainTab.Home -> HomeScreen(
                    email = email,
                    inventory = inventory,
                    onOpenProfile = { subPage = SubPage.Profile },
                    onOpenScanner = { tab = MainTab.Scan },
                    onUploadPhoto = { pickPhoto = true; tab = MainTab.Scan }
                )
                MainTab.Scan -> ScanScreen(
                    pickPhoto = pickPhoto,
                    onPickerOpened = { pickPhoto = false },
                    onAdd = { part, amount -> repository.add(uid, part, amount) }
                )
                MainTab.Bricks -> InventoryScreen(inventory, onDelete = { repository.remove(uid, it) })
                MainTab.Builds -> BuildsScreen(inventory)
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(title)
    }
}
