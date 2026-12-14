package com.linkobrickz.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import com.linkobrickz.app.data.InventoryState
import com.linkobrickz.app.data.Piece
import com.linkobrickz.app.data.Shape
import com.linkobrickz.app.data.buildPlan
import com.linkobrickz.app.ui.theme.BrickRed
import com.linkobrickz.app.ui.theme.CardBorder
import com.linkobrickz.app.ui.theme.InkDark
import com.linkobrickz.app.ui.theme.InkMuted
import com.linkobrickz.app.ui.theme.SuccessGreen
import com.linkobrickz.app.ui.theme.SuccessSurface
import com.linkobrickz.app.ui.theme.ThumbBackground
import com.linkobrickz.app.ui.theme.WarningAmber
import com.linkobrickz.app.ui.theme.WarningSurface

// Platzhalterdaten, bis Bauprojekte und Abgleich angebunden sind.
internal data class BuildIdea(
    val title: String,
    val difficulty: String,
    val minutes: Int,
    val owned: Int,
    val required: Int
) {
    val missing: Int get() = (required - owned).coerceAtLeast(0)
    val percent: Int get() = if (required == 0) 0 else owned * 100 / required
    val isComplete: Boolean get() = missing == 0
}

internal val sampleBuilds = listOf(
    BuildIdea("Micro Medieval Castle", "Beginner", 15, owned = 42, required = 45),
    BuildIdea("Futuristic Space Fighter", "Intermediate", 30, owned = 68, required = 68),
    BuildIdea("Classic Red Go-Kart", "Beginner", 10, owned = 28, required = 35)
)

private enum class BuildTab(val label: String) {
    Matching("Matching Collections (18)"),
    Official("Official Sets (4)"),
    Own("Aus deinen Steinen")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuildsScreen(inventory: InventoryState) {
    var tab by rememberSaveable { mutableStateOf(BuildTab.Matching) }
    var open by rememberSaveable { mutableStateOf<Shape?>(null) }
    val items = (inventory as? InventoryState.Ready)?.items.orEmpty()
    val plans = remember(items) { Shape.entries.associateWith { buildPlan(it, items) } }

    BackHandler(enabled = open != null) { open = null }

    open?.let { shape ->
        val plan = plans[shape]
        if (plan != null) {
            BuildPlanView(shape.label, plan, onBack = { open = null })
            return
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text("Build Ideas", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = InkDark)
                Text(
                    "Discover creative creations with your sorted pieces",
                    fontSize = 13.sp,
                    color = InkMuted
                )
            }
        }
        item {
            // Bricht um, wenn die Reiter nicht in eine Zeile passen.
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BuildTab.entries.forEach { entry ->
                    TabChip(entry.label, tab == entry) { tab = entry }
                }
            }
        }
        when (tab) {
            BuildTab.Matching -> items(sampleBuilds) { BuildCard(it) }
            BuildTab.Own -> items(Shape.entries) { shape ->
                ShapeCard(shape, plans[shape], onClick = { open = shape })
            }
            BuildTab.Official -> item {
                Text(
                    "Noch keine offiziellen Sets vorhanden.",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    color = InkMuted,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun ShapeCard(shape: Shape, plan: List<List<Piece>>?, onClick: () -> Unit) {
    val card = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(card)
            .border(BorderStroke(1.dp, CardBorder), card)
            .clickable(enabled = plan != null, onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(shape.label, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkDark)
        Text(
            if (plan == null) "Dafür brauchst du mehr Steine."
            else "${plan.size} Schichten • ${plan.sumOf { it.size }} Teile",
            fontSize = 13.sp,
            color = InkMuted
        )
    }
}

@Composable
private fun TabChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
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
            .padding(horizontal = 14.dp, vertical = 8.dp),
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (isSelected) Color.White else InkDark
    )
}

@Composable
private fun BuildCard(build: BuildIdea) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(BorderStroke(1.dp, CardBorder), shape)
            // TODO: Detailseite (Build Info) öffnen
            .clickable { }
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            repeat(3) { Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFFD1D5DB))) }
        }
        // Platzhalter für das Bild des fertigen Modells
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(ThumbBackground),
            contentAlignment = Alignment.Center
        ) {
            Text("Bild folgt", fontSize = 12.sp, color = InkMuted)
        }
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(build.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkDark)
                    Text("${build.difficulty} • ${build.minutes} min", fontSize = 12.sp, color = InkMuted)
                }
                MatchBadge(build)
            }
            StatusRow(build)
        }
    }
}

@Composable
private fun MatchBadge(build: BuildIdea) {
    // Ab 90 % grün, darunter gelb (Annahme aus dem Figma: 93 % und 100 % grün, 80 % gelb).
    val good = build.percent >= 90
    val surface = if (good) SuccessSurface else WarningSurface
    val ink = if (good) SuccessGreen else WarningAmber
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(surface)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("${build.percent}% Match", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ink)
        Text("${build.owned}/${build.required} Pieces", fontSize = 10.sp, color = ink)
    }
}

@Composable
private fun StatusRow(build: BuildIdea) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (build.isComplete) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
            Text(
                "Ready to build now!",
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 6.dp),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = SuccessGreen
            )
        } else {
            Icon(Icons.Filled.Info, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(16.dp))
            Text(
                "Missing ${build.missing} non-essential pieces",
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 6.dp),
                fontSize = 12.sp,
                color = InkMuted
            )
        }
        Icon(
            Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = InkDark,
            modifier = Modifier.size(16.dp)
        )
    }
}
