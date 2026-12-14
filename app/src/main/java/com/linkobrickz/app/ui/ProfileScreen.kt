package com.linkobrickz.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.firebase.auth.FirebaseAuth
import com.linkobrickz.app.data.InventoryRepository
import com.linkobrickz.app.data.UserProfile
import com.linkobrickz.app.data.UserRepository
import com.linkobrickz.app.ui.theme.BrickBlue
import com.linkobrickz.app.ui.theme.BrickRed
import com.linkobrickz.app.ui.theme.CardBorder
import com.linkobrickz.app.ui.theme.InkDark
import com.linkobrickz.app.ui.theme.InkMuted
import com.linkobrickz.app.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ProfileScreen(email: String?, onSignOut: () -> Unit) {
    // Profil aus Firestore laden. Solange es lädt oder fehlt, zeigen wir die E-Mail als Fallback.
    val profile by produceState<UserProfile?>(initialValue = null) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        value = if (uid == null) null else runCatching { UserRepository().getProfile(uid) }.getOrNull()
    }

    val name = profile?.name?.takeIf { it.isNotBlank() } ?: email?.substringBefore("@") ?: "Unbekannt"
    val memberSince = profile?.createdAt?.toDate()?.let {
        SimpleDateFormat("dd.MM.yyyy", Locale.GERMANY).format(it)
    }

    val inventory by InventoryRepository.items.collectAsStateWithLifecycle()

    // Platzhalter, bis Inventar und Abgleich angebunden sind.
    val buildable = sampleBuilds.filter { it.isComplete }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(BrickRed),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    name.first().uppercase(),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Text(name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = InkDark)
            if (memberSince != null) {
                Text("Mitglied seit $memberSince", fontSize = 13.sp, color = InkMuted)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                label = "MEINE STEINE",
                value = "%,d".format(inventory.sumOf { it.quantity }),
                valueColor = BrickRed,
                note = "im Inventar",
                noteColor = InkMuted,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                label = "BAUWERKE",
                value = buildable.size.toString(),
                valueColor = BrickBlue,
                note = "vollständig baubar",
                noteColor = InkMuted,
                modifier = Modifier.weight(1f)
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Meine Bauwerke", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = InkDark)
            if (buildable.isEmpty()) {
                Text(
                    "Noch kein Bauprojekt ist vollständig baubar.",
                    fontSize = 13.sp,
                    color = InkMuted
                )
            } else {
                buildable.forEach { build ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(BorderStroke(1.dp, CardBorder), RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(build.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InkDark)
                            Text(
                                "${build.difficulty} • ${build.minutes} min",
                                fontSize = 12.sp,
                                color = InkMuted
                            )
                        }
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = "Vollständig baubar",
                            tint = SuccessGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
            Text("Abmelden", color = BrickRed)
        }
    }
}
