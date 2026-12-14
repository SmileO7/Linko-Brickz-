package com.linkobrickz.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.linkobrickz.app.data.InventoryItem
import com.linkobrickz.app.recognition.BrickognizeRecognizer
import com.linkobrickz.app.recognition.Candidate
import com.linkobrickz.app.recognition.PartRecognizer
import com.linkobrickz.app.recognition.stoneCrops
import com.linkobrickz.app.ui.theme.BrickRed
import com.linkobrickz.app.ui.theme.InkDark
import com.linkobrickz.app.ui.theme.InkMuted
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Scrim = Color.Black.copy(alpha = 0.55f)

/** Zustand nach dem Auslösen: nichts, wird ausgewertet, Ergebnis oder Fehler. */
private sealed interface ScanState {
    data object Idle : ScanState
    data object Working : ScanState
    data class Found(val candidates: List<Candidate>) : ScanState
    data class Many(val stones: List<Stone>, val missed: Int) : ScanState
    data class Failed(val message: String) : ScanState
}

private val nothing = ScanState.Failed("Es wurde kein Baustein erkannt. Versuch es noch einmal.")

/** Ein Ausschnitt oder ganzes Foto mit genau einem Stein. */
private suspend fun PartRecognizer.recognizeOne(photo: Bitmap): ScanState {
    val candidates = recognize(photo)
    return if (candidates.isEmpty()) nothing else ScanState.Found(candidates)
}

/** Ein Stein: Vorschlaege zum ganzen Foto. Ab zwei Steinen: jeder Ausschnitt einzeln. */
private suspend fun PartRecognizer.recognizeAll(photo: Bitmap): ScanState {
    val crops = withContext(Dispatchers.Default) { photo.stoneCrops() }
    if (crops.size < 2) return recognizeOne(photo)
    val stones = crops.map { Stone(it, recognize(it)) }.filter { it.candidates.isNotEmpty() }
    return if (stones.isEmpty()) nothing else ScanState.Many(stones, crops.size - stones.size)
}

@Composable
fun ScanScreen(
    pickPhoto: Boolean,
    onPickerOpened: () -> Unit,
    onAdd: suspend (InventoryItem, Int) -> Unit
) {
    val context = LocalContext.current

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    if (!hasPermission) {
        PermissionRequest { permissionLauncher.launch(Manifest.permission.CAMERA) }
    } else {
        CameraContent(pickPhoto, onPickerOpened, onAdd)
    }
}

@Composable
private fun PermissionRequest(onRequest: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Kamera-Zugriff nötig", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = InkDark)
        Text(
            "Zur Erkennung wird das Foto an den Dienst Brickognize gesendet. Die App speichert es nicht.",
            modifier = Modifier.padding(vertical = 12.dp),
            fontSize = 14.sp,
            color = InkMuted
        )
        Button(
            onClick = onRequest,
            colors = ButtonDefaults.buttonColors(containerColor = BrickRed, contentColor = Color.White)
        ) { Text("Kamera erlauben") }
    }
}

@Composable
private fun CameraContent(
    pickPhoto: Boolean,
    onPickerOpened: () -> Unit,
    onAdd: suspend (InventoryItem, Int) -> Unit,
    recognizer: PartRecognizer = remember { BrickognizeRecognizer() }
) {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val scope = rememberCoroutineScope()

    val controller = remember {
        LifecycleCameraController(context).also { it.bindToLifecycle(activity) }
    }
    var state by remember { mutableStateOf<ScanState>(ScanState.Idle) }

    // Das letzte Foto, auf dem man übersehene Steine einrahmen kann.
    var framing by remember { mutableStateOf<Bitmap?>(null) }

    BackHandler(enabled = framing != null && state !is ScanState.Working) { framing = null }

    fun recognizing(recognition: suspend () -> ScanState) {
        state = ScanState.Working
        scope.launch {
            state = try {
                recognition()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ScanState.Failed("Erkennung nicht erreichbar. Prüfe deine Internetverbindung.")
            }
        }
    }

    /** Gemeinsamer Weg für Kamera- und Galeriefoto. */
    fun evaluate(load: suspend () -> Bitmap?) = recognizing {
        val photo = load()
        if (photo == null) {
            ScanState.Failed("Das Foto konnte nicht geöffnet werden.")
        } else {
            framing = photo
            recognizer.recognizeAll(photo)
        }
    }

    // Die Fotoauswahl von Android braucht keine Berechtigung, die App sieht nur das gewählte Foto.
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            evaluate { withContext(Dispatchers.IO) { loadPhoto(context.contentResolver, uri) } }
        }
    }

    fun choosePhoto() {
        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    LaunchedEffect(pickPhoto) {
        if (pickPhoto) {
            onPickerOpened()
            choosePhoto()
        }
    }

    fun capture() {
        if (state is ScanState.Working) return
        state = ScanState.Working
        controller.takePicture(
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    // Das Foto bleibt im Arbeitsspeicher und wird nirgends gespeichert.
                    val bitmap = try {
                        image.toBitmap().rotated(image.imageInfo.rotationDegrees)
                    } finally {
                        image.close()
                    }
                    evaluate { bitmap }
                }

                override fun onError(exception: ImageCaptureException) {
                    state = ScanState.Failed("Das Foto konnte nicht aufgenommen werden.")
                }
            }
        )
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        val photo = framing
        if (photo == null) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx -> PreviewView(ctx).apply { this.controller = controller } }
            )
            Text(
                "Lege die Steine mit Abstand auf einen hellen, einfarbigen Untergrund",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 24.dp, start = 24.dp, end = 24.dp)
                    .background(Scrim, RoundedCornerShape(12.dp)) // auch auf hellem Untergrund lesbar
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                color = Color.White,
                textAlign = TextAlign.Center,
                fontSize = 14.sp
            )
            Button(
                onClick = ::choosePhoto,
                enabled = state !is ScanState.Working,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, bottom = 48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Scrim, contentColor = Color.White)
            ) { Text("Foto wählen") }
            ShutterButton(
                enabled = state !is ScanState.Working,
                onClick = ::capture,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
                    .background(Scrim, CircleShape)
                    .padding(4.dp)
            )
        } else {
            FrameScreen(
                photo = photo,
                busy = state is ScanState.Working,
                onRecognize = { crop -> recognizing { recognizer.recognizeOne(crop) } },
                onDone = { framing = null }
            )
        }
        if (state is ScanState.Working) {
            CircularProgressIndicator(Modifier.align(Alignment.Center), color = Color.White)
        }
    }

    when (val current = state) {
        is ScanState.Found -> FoundDialog(
            candidates = current.candidates,
            onAdd = { part, amount ->
                onAdd(part, amount)
                Toast.makeText(context, "Zum Inventar hinzugefügt", Toast.LENGTH_SHORT).show()
                state = ScanState.Idle
            },
            onDiscard = { state = ScanState.Idle }
        )
        is ScanState.Many -> StoneListDialog(
            stones = current.stones,
            missed = current.missed,
            onAdd = onAdd,
            onDone = {
                Toast.makeText(context, "Zum Inventar hinzugefügt", Toast.LENGTH_SHORT).show()
                state = ScanState.Idle
            },
            onDiscard = { state = ScanState.Idle }
        )
        is ScanState.Failed -> AlertDialog(
            onDismissRequest = { state = ScanState.Idle },
            title = { Text("Nicht erkannt") },
            text = { Text(current.message) },
            confirmButton = { TextButton(onClick = { state = ScanState.Idle }) { Text("OK") } }
        )
        else -> Unit
    }
}

@Composable
private fun ShutterButton(enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(72.dp)
            .border(BorderStroke(4.dp, Color.White), CircleShape)
            .padding(6.dp)
            .clip(CircleShape)
            .background(if (enabled) Color.White else Color.Gray)
            .clickable(enabled = enabled, onClick = onClick)
    )
}

@Composable
private fun FoundDialog(
    candidates: List<Candidate>,
    onAdd: suspend (InventoryItem, Int) -> Unit,
    onDiscard: () -> Unit
) {
    var selected by remember { mutableIntStateOf(0) } // der beste Vorschlag
    var amount by remember { mutableIntStateOf(1) }
    var saving by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun save() {
        if (saving) return
        saving = true
        failed = false
        scope.launch {
            try {
                onAdd(candidates[selected].part, amount)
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
        title = { Text("Baustein erkannt") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()), // lange Namen, kleine Handys
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                candidates.forEachIndexed { index, candidate ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = index == selected,
                                enabled = !saving,
                                role = Role.RadioButton,
                                onClick = { selected = index }
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RadioButton(selected = index == selected, onClick = null)
                        Column(Modifier.weight(1f)) {
                            Text(candidate.part.name, fontWeight = FontWeight.Bold, color = InkDark)
                            Text("Part ${candidate.part.partNumber}", fontSize = 13.sp, color = InkMuted)
                        }
                        Text("${(candidate.score * 100).roundToInt()} %", fontSize = 13.sp, color = InkMuted)
                    }
                }
                val colorName = candidates.first().part.colorName // gilt für alle Vorschläge
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(brickDisplayColor(colorName))
                    )
                    Text("Farbe: $colorName", fontSize = 13.sp, color = InkMuted)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Menge")
                    TextButton(onClick = { if (amount > 1) amount-- }) { Text("−") }
                    Text(amount.toString(), fontWeight = FontWeight.Bold)
                    TextButton(onClick = { amount++ }) { Text("+") }
                }
                if (failed) {
                    Text("Speichern fehlgeschlagen. Prüfe deine Internetverbindung.", color = BrickRed, fontSize = 14.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = ::save, enabled = !saving) {
                Text(if (saving) "Speichert …" else "Zum Inventar hinzufügen")
            }
        },
        dismissButton = { TextButton(onClick = onDiscard, enabled = !saving) { Text("Verwerfen") } }
    )
}

/** Dreht das Foto so, wie es der Nutzer in der Vorschau gesehen hat. */
internal fun Bitmap.rotated(degrees: Int): Bitmap =
    if (degrees == 0) this
    else Bitmap.createBitmap(this, 0, 0, width, height, Matrix().apply { postRotate(degrees.toFloat()) }, true)
