package com.linkobrickz.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkobrickz.app.data.Piece
import com.linkobrickz.app.ui.theme.BrickRed
import com.linkobrickz.app.ui.theme.InkDark
import com.linkobrickz.app.ui.theme.InkMuted
import kotlin.math.min

/** Ein Bauplan, eine Schicht pro Seite, von oben gesehen. */
@Composable
fun BuildPlanView(title: String, layers: List<List<Piece>>, onBack: () -> Unit) {
    var step by remember(layers) { mutableIntStateOf(0) }
    val layer = layers[step]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Alle Formen", color = BrickRed) }
        Text(
            "$title · Schicht ${step + 1} von ${layers.size}",
            fontSize = 20.sp, fontWeight = FontWeight.Bold, color = InkDark
        )
        Text("Von oben gesehen, die Schicht darunter ist blass.", fontSize = 13.sp, color = InkMuted)

        // Alle Schichten im selben Maßstab, damit die Steine beim Blättern liegen bleiben.
        val columns = layers.flatten().maxOf { it.x + it.width }
        val lines = layers.flatten().maxOf { it.y + it.depth }
        Canvas(Modifier.fillMaxWidth().height(200.dp)) {
            val stud = min(min(size.width / columns, size.height / lines), 48.dp.toPx())
            val origin = Offset((size.width - columns * stud) / 2, (size.height - lines * stud) / 2)
            if (step > 0) layers[step - 1].forEach { draw(it, stud, origin, 0.25f) }
            layer.forEach { draw(it, stud, origin, 1f) }
        }

        Text("Für diese Schicht:", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = InkDark)
        layer.groupBy { it.label to it.colorName }.forEach { (part, pieces) ->
            val (label, colorName) = part
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(Modifier.size(14.dp).clip(CircleShape).background(brickDisplayColor(colorName)))
                Text("${pieces.size}× $label ($colorName)", fontSize = 14.sp, color = InkDark)
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = { step-- }, enabled = step > 0) { Text("Zurück") }
            TextButton(onClick = { step++ }, enabled = step < layers.lastIndex) { Text("Weiter") }
        }
    }
}

private fun DrawScope.draw(piece: Piece, stud: Float, origin: Offset, alpha: Float) {
    val topLeft = origin + Offset(piece.x * stud, piece.y * stud)
    val area = Size(piece.width * stud, piece.depth * stud)
    drawRect(brickDisplayColor(piece.colorName), topLeft, area, alpha = alpha)
    drawRect(InkDark, topLeft, area, alpha = alpha, style = Stroke(2.dp.toPx()))
    for (x in 0 until piece.width) for (y in 0 until piece.depth) {
        drawCircle(
            InkDark, radius = stud * 0.3f, alpha = alpha * 0.5f,
            center = topLeft + Offset((x + 0.5f) * stud, (y + 0.5f) * stud),
            style = Stroke(1.dp.toPx())
        )
    }
}
