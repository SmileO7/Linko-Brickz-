package com.linkobrickz.app.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkobrickz.app.data.InventoryItem
import com.linkobrickz.app.recognition.Candidate
import com.linkobrickz.app.ui.theme.BrickRed
import com.linkobrickz.app.ui.theme.InkDark
import com.linkobrickz.app.ui.theme.InkMuted
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Ein gefundener Stein: sein Ausschnitt und die Vorschläge dazu (nicht leer). */
class Stone(val crop: Bitmap, val candidates: List<Candidate>)

private data class StoneRow(
    val stone: Stone,
    val selected: Int = 0,
    val amount: Int = 1,
    val checked: Boolean = true,
    val expanded: Boolean = false
) {
    val candidate: Candidate get() = stone.candidates[selected]
}

/** Liste aller erkannten Steine, die sich zusammen ins Inventar übernehmen lassen. */
@Composable
fun StoneListDialog(
    stones: List<Stone>,
    missed: Int,
    onAdd: suspend (InventoryItem, Int) -> Unit,
    onDone: () -> Unit,
    onDiscard: () -> Unit
) {
    val rows = remember { mutableStateListOf(*stones.map { StoneRow(it) }.toTypedArray()) }
    var saving by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun save() {
        if (saving) return
        saving = true
        failed = false
        scope.launch {
            try {
                // Gespeicherte Zeilen verschwinden sofort, ein neuer Versuch zählt nichts doppelt.
                rows.filter { it.checked }.forEach { row ->
                    onAdd(row.candidate.part, row.amount)
                    rows.remove(row)
                }
                onDone()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                failed = true
            }
            saving = false
        }
    }

    AlertDialog(
        onDismissRequest = { if (!saving) onDiscard() },
        title = { Text(if (rows.size == 1) "1 Stein gefunden" else "${rows.size} Steine gefunden") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (missed > 0) {
                    Text(
                        if (missed == 1) "1 Stein nicht erkannt" else "$missed Steine nicht erkannt",
                        fontSize = 13.sp,
                        color = InkMuted
                    )
                }
                rows.forEachIndexed { index, row ->
                    StoneEntry(row, enabled = !saving) { rows[index] = it }
                }
                if (failed) {
                    Text("Speichern fehlgeschlagen. Prüfe deine Internetverbindung.", color = BrickRed, fontSize = 14.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = ::save, enabled = !saving && rows.any { it.checked }) {
                Text(if (saving) "Speichert …" else "Alle hinzufügen")
            }
        },
        dismissButton = { TextButton(onClick = onDiscard, enabled = !saving) { Text("Verwerfen") } }
    )
}

@Composable
private fun StoneEntry(row: StoneRow, enabled: Boolean, onChange: (StoneRow) -> Unit) {
    val part = row.candidate.part
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled) { onChange(row.copy(expanded = !row.expanded)) },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Checkbox(
                checked = row.checked,
                onCheckedChange = { onChange(row.copy(checked = it)) },
                enabled = enabled
            )
            Image(row.stone.crop.asImageBitmap(), contentDescription = null, modifier = Modifier.size(48.dp))
            Column(Modifier.weight(1f)) {
                Text(part.name, fontWeight = FontWeight.Bold, color = InkDark, fontSize = 14.sp)
                Text(
                    "${part.colorName} • ${part.partNumber} • ${(row.candidate.score * 100).roundToInt()} %",
                    fontSize = 12.sp,
                    color = InkMuted
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 48.dp)) {
            Text("Menge", fontSize = 13.sp, color = InkMuted)
            TextButton(onClick = { onChange(row.copy(amount = maxOf(1, row.amount - 1))) }, enabled = enabled) { Text("−") }
            Text(row.amount.toString(), fontWeight = FontWeight.Bold)
            TextButton(onClick = { onChange(row.copy(amount = row.amount + 1)) }, enabled = enabled) { Text("+") }
        }
        if (row.expanded) {
            row.stone.candidates.forEachIndexed { index, candidate ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = index == row.selected,
                            enabled = enabled,
                            role = Role.RadioButton,
                            onClick = { onChange(row.copy(selected = index, expanded = false)) }
                        )
                        .padding(start = 48.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RadioButton(selected = index == row.selected, onClick = null)
                    Text(candidate.part.name, modifier = Modifier.weight(1f), fontSize = 13.sp, color = InkDark)
                    Text("${(candidate.score * 100).roundToInt()} %", fontSize = 12.sp, color = InkMuted)
                }
            }
        }
    }
}
