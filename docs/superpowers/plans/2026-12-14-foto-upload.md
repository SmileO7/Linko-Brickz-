# Vorhandenes Foto auswerten – Plan

**Goal:** Ein Foto aus der Galerie durchläuft dieselbe Erkennung wie ein Kamerafoto.

**Spec:** docs/superpowers/specs/2026-12-14-foto-upload-design.md

**Architecture:** System-Fotoauswahl (`ActivityResultContracts.PickVisualMedia`), Laden in `ui/PhotoLoader.kt`, danach der bestehende `recognizeAll`-Weg in `ui/ScanScreen.kt`.

## Global Constraints
- minSdk 26, keine neue Abhängigkeit, keine neue Berechtigung, Foto wird nicht gespeichert.
- Texte: „Foto wählen“, „Das Foto konnte nicht geöffnet werden.“
- Commit erst, wenn der Nutzer darum bittet.

## Review Focus
- Hochkant-Foto mit EXIF-Drehung muss aufrecht ankommen.
- Sehr große Fotos (50 MP und mehr) dürfen die App nicht abstürzen lassen.
- Defekte oder nicht lesbare Datei: Meldung statt Absturz.
- Auswahl abgebrochen: nichts passiert.
- Kein Internet: bisherige Meldung „Erkennung nicht erreichbar.“

### Task 1: Foto laden
**Files:** Create `app/src/main/java/com/linkobrickz/app/ui/PhotoLoader.kt`; Test `app/src/test/java/com/linkobrickz/app/PhotoLoaderTest.kt`

**Produces:** `fun sampleSize(width: Int, height: Int): Int`, `fun loadPhoto(resolver: ContentResolver, uri: Uri): Bitmap?`

- [ ] Test `sampleSizeKeepsLongSideUnder4096`: (4000,3000)=1, (4096,100)=1, (8160,6120)=2, (16320,12240)=4
- [ ] Test rot sehen, dann beide Funktionen schreiben (`null` bei jedem Lesefehler, EXIF 3/6/8 = 180/90/270 Grad)
- [ ] `gradlew :app:testDebugUnitTest` grün

### Task 2: Knopf im Scan-Bildschirm
**Files:** Modify `app/src/main/java/com/linkobrickz/app/ui/ScanScreen.kt`

- [ ] Gemeinsame Auswertung für Kamera und Galerie, Knopf „Foto wählen“ links neben dem Auslöser, während der Auswertung gesperrt
- [ ] `gradlew :app:assembleDebug :app:testDebugUnitTest` grün
- [ ] Im Emulator ein Foto wählen und das Ergebnis ansehen
