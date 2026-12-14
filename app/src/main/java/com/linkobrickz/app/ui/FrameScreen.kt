package com.linkobrickz.app.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkobrickz.app.recognition.Box
import com.linkobrickz.app.ui.theme.BrickRed
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

private const val MIN_SIDE = 16 // kleiner ist kein Rahmen, sondern ein Antippen

/**
 * Rechnet den gezogenen Rahmen von der Anzeige auf die Bildpunkte des Fotos um. Das Foto ist
 * eingepasst und mittig dargestellt. `null`, wenn der Rahmen zu klein ist.
 */
fun cropBox(
    startX: Float, startY: Float, endX: Float, endY: Float,
    viewWidth: Int, viewHeight: Int, imageWidth: Int, imageHeight: Int
): Box? {
    val scale = min(viewWidth.toFloat() / imageWidth, viewHeight.toFloat() / imageHeight)
    if (scale <= 0f) return null
    val offsetX = (viewWidth - imageWidth * scale) / 2
    val offsetY = (viewHeight - imageHeight * scale) / 2
    fun x(view: Float) = ((view - offsetX) / scale).roundToInt().coerceIn(0, imageWidth)
    fun y(view: Float) = ((view - offsetY) / scale).roundToInt().coerceIn(0, imageHeight)
    val box = Box(
        x(min(startX, endX)), y(min(startY, endY)),
        x(maxOf(startX, endX)), y(maxOf(startY, endY))
    )
    return box.takeIf { it.right - it.left >= MIN_SIDE && it.bottom - it.top >= MIN_SIDE }
}

/** Das Foto, auf dem man übersehene Steine selbst einrahmt. */
@Composable
fun FrameScreen(photo: Bitmap, busy: Boolean, onRecognize: (Bitmap) -> Unit, onDone: () -> Unit) {
    val image = remember(photo) { photo.asImageBitmap() }
    var start by remember(photo) { mutableStateOf(Offset.Zero) }
    var end by remember(photo) { mutableStateOf(Offset.Zero) }
    var view by remember { mutableStateOf(IntSize.Zero) }
    val box = cropBox(
        start.x, start.y, end.x, end.y, view.width, view.height, photo.width, photo.height
    )

    Column(Modifier.fillMaxSize()) {
        Text(
            "Zieh einen Rahmen um einen fehlenden Stein",
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            color = Color.White,
            textAlign = TextAlign.Center,
            fontSize = 14.sp
        )
        Canvas(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clipToBounds()
                .onSizeChanged { view = it }
                .pointerInput(photo) {
                    detectDragGestures(onDragStart = { start = it; end = it }) { change, _ ->
                        end = change.position
                    }
                }
        ) {
            val scale = min(size.width / photo.width, size.height / photo.height)
            val width = photo.width * scale
            val height = photo.height * scale
            drawImage(
                image,
                dstOffset = IntOffset(((size.width - width) / 2).toInt(), ((size.height - height) / 2).toInt()),
                dstSize = IntSize(width.toInt(), height.toInt())
            )
            if (start != end) {
                drawRect(
                    BrickRed,
                    topLeft = Offset(min(start.x, end.x), min(start.y, end.y)),
                    size = Size(abs(end.x - start.x), abs(end.y - start.y)),
                    style = Stroke(3.dp.toPx())
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onDone, enabled = !busy) { Text("Fertig", color = Color.White) }
            Button(
                onClick = {
                    val frame = box ?: return@Button
                    start = Offset.Zero
                    end = Offset.Zero
                    onRecognize(
                        Bitmap.createBitmap(
                            photo, frame.left, frame.top,
                            frame.right - frame.left, frame.bottom - frame.top
                        )
                    )
                },
                enabled = box != null && !busy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrickRed,
                    contentColor = Color.White,
                    disabledContainerColor = Color.DarkGray,
                    disabledContentColor = Color.Gray
                )
            ) { Text("Erkennen") }
        }
    }
}
