# Scan-Erkennung mit Brickognize Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Der Scan erkennt den fotografierten Stein über Brickognize und bietet die besten drei Vorschläge an.

**Architecture:** `BrickognizeRecognizer` ersetzt den Platzhalter hinter `PartRecognizer`. Das Auswerten der Antwort ist eine reine Funktion mit Unit-Tests, das Netz dahinter bleibt dünn.

**Tech Stack:** Kotlin, Jetpack Compose, CameraX, `HttpURLConnection`, `org.json`.

**Spec:** `docs/superpowers/specs/2026-12-14-scan-erkennung-design.md`

## Global Constraints

- Endpunkt: `POST https://api.brickognize.com/predict/parts/?predict_color=true&min_similarity_items=0.2`, multipart-Feld `query_image`, kein Schlüssel.
- Foto: richtig herum gedreht, längste Seite höchstens 1024 Pixel, JPEG. Nicht speichern.
- Zeitüberschreitung 15 s.
- Höchstens drei Vorschläge, der beste vorausgewählt.
- Keine neue App-Bibliothek; `org.json` nur als Test-Abhängigkeit.
- Texte wörtlich: „Es wurde kein Baustein erkannt. Versuch es noch einmal.“ / „Erkennung nicht erreichbar. Prüfe deine Internetverbindung.“ / „Zur Erkennung wird das Foto an den Dienst Brickognize gesendet. Die App speichert es nicht.“ / Farbe fehlt: „Unbekannt“.

## Review Focus

1. Teilenummer oder Farbname mit „/“: wäre eine ungültige Firestore-Dokument-ID. Erwartet: „/“ wird zu „-“ (Test in Task 2).
2. Dienst antwortet mit Fehlerseite oder unbrauchbarem Text: Fehlermeldung statt Absturz (Test in Task 2, Behandlung in Task 3).
3. Ein Vorschlag ohne `id` oder `name`: wird übersprungen, die anderen bleiben (Test in Task 2).
4. Tab-Wechsel während der Erkennung: kein Absturz, keine späte Meldung (Task 4, Handtest).
5. Hochkant-Foto kommt gedreht an: `rotationDegrees` anwenden (Task 4).

---

### Task 1: Format der Farbe prüfen

**Voraussetzung:** Nutzungsbedingungen sind gelesen und erlauben die Nutzung.

- [ ] **Step 1:** Im Scratchpad ein kleines Testbild erzeugen (roter Stein von oben, kein Foto von Personen oder Räumen).
- [ ] **Step 2:** `curl -s -F "query_image=@test.jpg;type=image/jpeg" "https://api.brickognize.com/predict/parts/?predict_color=true&min_similarity_items=0"`
- [ ] **Step 3:** Antwort mit der Annahme vergleichen: `{"items":[{"id","name","category","score","type"}],"colors":[{"id","name","score"}]}`. Weicht `colors` ab, die Testdaten in Task 2 anpassen und dem User sagen. Die echte (gekürzte) Antwort wird das Testbeispiel.

### Task 2: Antwort auswerten

**Files:**
- Create: `app/src/main/java/com/linkobrickz/app/recognition/BrickognizeResponse.kt`
- Create: `app/src/test/java/com/linkobrickz/app/BrickognizeResponseTest.kt`
- Modify: `gradle/libs.versions.toml`, `app/build.gradle.kts` (`testImplementation` `org.json:json:20240303`)

**Interfaces:**
- Consumes: `InventoryItem`, `BrickCategory`
- Produces: `data class Candidate(val part: InventoryItem, val score: Double)`; `fun parseCandidates(json: String): List<Candidate>` (absteigend nach `score`, höchstens 3, `quantity = 1`, wirft bei unbrauchbarem Text); `fun categoryFor(name: String?): BrickCategory`

- [ ] **Step 1: Test schreiben**

```kotlin
class BrickognizeResponseTest {
    private fun item(id: String, score: Double, category: String = "Brick") =
        """{"id":"$id","name":"N$id","category":"$category","score":$score,"type":"part"}"""
    private fun response(vararg items: String, colors: String = """[{"id":"5","name":"Red","score":0.9}]""") =
        """{"items":[${items.joinToString(",")}],"colors":$colors}"""

    @Test fun bestThreeSortedWithColor() {
        val result = parseCandidates(response(item("a", 0.5), item("b", 0.9), item("c", 0.7), item("d", 0.6)))
        assertEquals(listOf("b", "c", "d"), result.map { it.part.partNumber })
        assertEquals("Red", result[0].part.colorName)
        assertEquals(1, result[0].part.quantity)
    }

    @Test fun categories() {
        assertEquals(BrickCategory.Bricks, categoryFor("Brick, Modified"))
        assertEquals(BrickCategory.Plates, categoryFor("Plate"))
        assertEquals(BrickCategory.Slopes, categoryFor("Slope, Curved"))
        assertEquals(BrickCategory.Technic, categoryFor("Technic, Pin"))
        assertEquals(BrickCategory.Special, categoryFor("Tile"))
        assertEquals(BrickCategory.Special, categoryFor(null))
    }

    @Test fun missingColorIsUnknown() =
        assertEquals("Unbekannt", parseCandidates(response(item("a", 0.5), colors = "[]"))[0].part.colorName)

    @Test fun slashIsNotAllowedInIds() =
        assertEquals("a-b", parseCandidates(response(item("a/b", 0.5)))[0].part.partNumber)

    @Test fun incompleteItemsAreSkipped() =
        assertEquals(1, parseCandidates(response("""{"score":0.9}""", item("a", 0.5))).size)

    @Test fun noItems() = assertEquals(emptyList<Candidate>(), parseCandidates(response()))

    @Test fun garbageThrows() {
        assertThrows(Exception::class.java) { parseCandidates("<html>502</html>") }
    }
}
```

- [ ] **Step 2:** `./gradlew.bat testDebugUnitTest` → FAIL, `parseCandidates` fehlt.
- [ ] **Step 3:** Die beiden Funktionen mit `org.json.JSONObject` schreiben. Kategorie per `startsWith`; „/“ in Teilenummer und Farbname durch „-“ ersetzen.
- [ ] **Step 4:** Tests → PASS.
- [ ] **Step 5:** Commit „Antwort von Brickognize auswerten“.

### Task 3: Anfrage an Brickognize

**Files:**
- Create: `app/src/main/java/com/linkobrickz/app/recognition/BrickognizeRecognizer.kt`
- Modify: `recognition/PartRecognizer.kt` (`FakePartRecognizer` und `typealias RecognizedPart` entfernen), `app/src/main/AndroidManifest.xml` (`INTERNET`)

**Interfaces:**
- Consumes: `parseCandidates`, `Candidate`
- Produces: `interface PartRecognizer { suspend fun recognize(image: Bitmap): List<Candidate> }` (leer = nichts erkannt, Netz- und Dienstfehler als Exception); `class BrickognizeRecognizer : PartRecognizer`

- [ ] **Step 1:** Klasse schreiben: auf `Dispatchers.IO`, Bild verkleinern, JPEG (Qualität 85), multipart per `HttpURLConnection`, `connectTimeout`/`readTimeout` 15000, Status ≠ 200 → `IOException`, Verbindung schließen.
- [ ] **Step 2:** Commit zusammen mit Task 4 (allein baut die App nicht).

### Task 4: Dialog mit drei Vorschlägen

**Files:**
- Modify: `app/src/main/java/com/linkobrickz/app/ui/ScanScreen.kt`

**Interfaces:**
- Consumes: `PartRecognizer.recognize`, `Candidate`; `onAdd: suspend (InventoryItem, Int) -> Unit` bleibt.

- [ ] **Step 1:** `ScanState.Found(val candidates: List<Candidate>)`; leere Liste → „nicht erkannt“-Text, Exception → „nicht erreichbar“-Text, `CancellationException` weiterwerfen.
- [ ] **Step 2:** Foto mit `image.imageInfo.rotationDegrees` drehen.
- [ ] **Step 3:** `FoundDialog`: je Vorschlag eine Zeile mit `RadioButton`, Name, Teilenummer, Prozent; darunter Farbpunkt und Farbname, Menge und Knöpfe wie bisher.
- [ ] **Step 4:** Erlaubnis-Text auf den neuen Wortlaut ändern.
- [ ] **Step 5:** `./gradlew.bat testDebugUnitTest assembleDebug` → BUILD SUCCESSFUL.
- [ ] **Step 6:** Emulator: Foto → Ergebnis oder „nicht erkannt“; Flugmodus → „nicht erreichbar“; während der Erkennung Tab wechseln → kein Absturz. Testeinträge wieder löschen.
- [ ] **Step 7:** Commit „Scan erkennt Steine mit Brickognize“.
- [ ] **Step 8:** Der User testet mit echten Steinen am Handy (der Emulator hat keine echte Kamera).
