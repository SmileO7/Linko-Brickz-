package com.linkobrickz.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.linkobrickz.app.data.InventoryRepository
import com.linkobrickz.app.ui.theme.BrickBlue
import com.linkobrickz.app.ui.theme.BrickRed
import com.linkobrickz.app.ui.theme.CardBorder
import com.linkobrickz.app.ui.theme.InkDark
import com.linkobrickz.app.ui.theme.InkMuted
import com.linkobrickz.app.ui.theme.SuccessGreen
import com.linkobrickz.app.ui.theme.SuccessSurface
import com.linkobrickz.app.ui.theme.ThumbBackground

// Platzhalterdaten, bis Inventar und Scans angebunden sind.
private data class RecentScan(val name: String, val time: String, val color: Color)

private val recentScans = listOf(
    RecentScan("2x4 Red Brick", "2m ago", Color(0xFFD01012)),
    RecentScan("Plate 2x2 Yellow", "1h ago", Color(0xFFF5C518)),
    RecentScan("Technic Beam Grey", "Yesterday", Color(0xFF6D6E71))
)

@Composable
fun HomeScreen(
    email: String?,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onSignOut: () -> Unit,
    onOpenScanner: () -> Unit
) {
    val inventory by InventoryRepository.items.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Header(email, onOpenProfile, onOpenSettings, onSignOut)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                label = "TOTAL BRICKS",
                value = "%,d".format(inventory.sumOf { it.quantity }),
                valueColor = BrickRed,
                note = "+ 124 today",
                noteColor = SuccessGreen,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                label = "BUILD MATCHES",
                value = "18",
                valueColor = BrickBlue,
                note = "Ready to build now",
                noteColor = InkMuted,
                modifier = Modifier.weight(1f)
            )
        }
        ScanCard(onOpenScanner)
        RecentScansSection()
        TipCard()
    }
}

@Composable
private fun Header(
    email: String?,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onSignOut: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Welcome back,", fontSize = 13.sp, color = InkMuted)
            Text("Master Builder", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = InkDark)
        }
        ProfileCircle(email, onOpenProfile, onOpenSettings, onSignOut)
    }
}

@Composable
internal fun StatCard(
    label: String,
    value: String,
    valueColor: Color,
    note: String,
    noteColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .border(BorderStroke(1.dp, CardBorder), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label, fontSize = 11.sp, color = InkMuted, fontWeight = FontWeight.Medium)
        Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = valueColor)
        Text(note, fontSize = 12.sp, color = noteColor)
    }
}

@Composable
private fun ScanCard(onOpenScanner: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(InkDark)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Fast Camera Scan", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(
            "Identify individual or grouped bricks instantly with AI lens.",
            fontSize = 13.sp,
            color = Color(0xFFB8BDC4)
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onOpenScanner,
                colors = ButtonDefaults.buttonColors(containerColor = BrickRed, contentColor = Color.White),
                shape = RoundedCornerShape(10.dp)
            ) { Text("Open Scanner", fontWeight = FontWeight.SemiBold) }
            // TODO: Foto-Upload anbinden.
            OutlinedButton(
                onClick = {},
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFF4B5563)),
                shape = RoundedCornerShape(10.dp)
            ) { Text("Upload Photo", fontWeight = FontWeight.SemiBold) }
        }
    }
}

@Composable
private fun RecentScansSection() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Recent Scans",
                modifier = Modifier.weight(1f),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = InkDark
            )
            Text(
                "View All",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = BrickRed,
                modifier = Modifier.clickable { /* TODO: Liste aller Scans */ }
            )
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(recentScans) { scan -> RecentScanCard(scan) }
        }
    }
}

@Composable
private fun RecentScanCard(scan: RecentScan) {
    Column(
        modifier = Modifier
            .width(120.dp)
            .border(BorderStroke(1.dp, CardBorder), RoundedCornerShape(16.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Platzhalter für das Vorschaubild
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ThumbBackground),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier
                    .size(width = 48.dp, height = 28.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(scan.color)
            )
        }
        Text(
            scan.name,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = InkDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(scan.time, fontSize = 11.sp, color = InkMuted)
    }
}

@Composable
private fun TipCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SuccessSurface)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(Icons.Filled.Info, contentDescription = null, tint = SuccessGreen)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Master Tip", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
            Text(
                "Sort your collection by Category first rather than color for 3x faster model matching!",
                fontSize = 12.sp,
                color = InkDark
            )
        }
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
