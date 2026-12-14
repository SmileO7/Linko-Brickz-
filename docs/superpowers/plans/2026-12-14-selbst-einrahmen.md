# Stein selbst einrahmen – Plan

**Spec:** docs/superpowers/specs/2026-12-14-selbst-einrahmen-design.md
**Constraints:** keine neue Abhängigkeit, Foto nicht speichern, Commit erst auf Wunsch.
**Review Focus:** Ziehen in jede Richtung; Ziehen über den Bildrand; aus Versehen nur getippt; Foto nicht lesbar (kein Rahmen-Bildschirm); kein Internet (Meldung, Foto bleibt).

### Task 1: `ui/FrameScreen.kt` (neu), Test `FrameScreenTest.kt`
**Produces:** `fun cropBox(startX, startY, endX, endY: Float, viewWidth, viewHeight, imageWidth, imageHeight: Int): Box?` und `@Composable FrameScreen(photo: Bitmap, busy: Boolean, onRecognize: (Bitmap) -> Unit, onDone: () -> Unit)`
- [ ] Test rot, dann `cropBox` (Bild eingepasst und mittig, auf das Bild begrenzt, unter 16 Bildpunkten `null`)
- [ ] `FrameScreen`: Texte „Zieh einen Rahmen um einen fehlenden Stein“, „Erkennen“, „Fertig“

### Task 2: `ui/ScanScreen.kt`
- [ ] Foto merken, `FrameScreen` statt Kamera zeigen, Ausschnitt ohne erneutes Zerschneiden erkennen
- [ ] Build und Tests grün, im Emulator prüfen
