# Inventar speichern Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Jedes Konto hat sein eigenes Inventar in Firestore, das einen Neustart übersteht.

**Architecture:** Das `object InventoryRepository` im Arbeitsspeicher wird durch eine Klasse ersetzt, die Firestore beobachtet und per Transaktion schreibt. `MainScaffold` beobachtet das Inventar des angemeldeten Kontos einmal und reicht den Zustand an die Bildschirme weiter. Kein ViewModel: Beim Abmelden verschwindet `MainScaffold`, und damit der Zustand.

**Tech Stack:** Kotlin, Jetpack Compose, Firebase Firestore, JUnit 4. Keine neuen Abhängigkeiten.

**Spec:** `docs/superpowers/specs/2026-12-14-inventar-speichern-design.md`

## Global Constraints

- Ablage: `users/{uid}/inventory/{partNumber|colorName}` mit genau den Feldern `name`, `colorName`, `partNumber`, `quantity`, `category`.
- „Zum Inventar hinzugefügt“ erscheint erst, wenn Firebase bestätigt hat.
- Ein neues Konto startet leer, die sechs Beispielteile entfallen.
- Nicht anfassen: „+ 124 today“, „Synced“, „74% Filled“, „18“ Treffer, Erkennung, Anmeldung.
- Texte in der App exakt wie in den Aufgaben angegeben.
- Nur committen, wenn der Mensch das verlangt. Keine Zweige wechseln, nichts stashen.
- Alle Befehle in PowerShell, vorher: `$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"`

## Review Focus

1. Kaputter Eintrag in Firestore (Feld fehlt, unbekannte Kategorie, Anzahl unter 1): wird übersprungen, kein Absturz. Test in Task 1.
2. Leerer Zwischenspeicher ohne Netz: Ladehinweis statt „Noch keine Teile“. Test in Task 1.
3. Doppeltes Tippen auf „Zum Inventar hinzufügen“: nur einmal gespeichert. Handprüfung in Task 3.
4. Kontowechsel: keine Teile des vorherigen Kontos. Handprüfung in Task 3.
5. Regeln noch nicht veröffentlicht: Fehlermeldungen beim Laden und Speichern, kein Absturz. Handprüfung in Task 3.

---

### Task 1: Umwandlung und Regeln der Datenschicht (ohne Firebase)

**Files:**
- Create: `app/src/main/java/com/linkobrickz/app/data/InventoryData.kt`
- Test: `app/src/test/java/com/linkobrickz/app/InventoryDataTest.kt`

**Interfaces:**
- Consumes: `InventoryItem`, `BrickCategory` aus `data/Inventory.kt` (unverändert).
- Produces:
  - `sealed interface InventoryState { data object Loading; data object Error; data class Ready(val items: List<InventoryItem>) }`
  - `fun InventoryState.totalText(): String` (Summe mit `"%,d".format(..)`, sonst `"–"`)
  - `fun InventoryItem.toFirestore(quantity: Int): Map<String, Any>`
  - `fun inventoryItemFrom(data: Map<String, Any?>?): InventoryItem?`
  - `fun inventoryStateFrom(items: List<InventoryItem>, fromCache: Boolean): InventoryState`
  - `fun mergedQuantity(existing: Long?, amount: Int): Int`

- [ ] **Step 1: Tests schreiben**

```kotlin
private val brick = InventoryItem("Brick 2x4", "Red", "3001", 1, BrickCategory.Bricks)

@Test fun roundTrip() =
    assertEquals(brick.copy(quantity = 5), inventoryItemFrom(brick.toFirestore(5)))

@Test fun numbersFromFirestoreAreLong() =
    assertEquals(5, inventoryItemFrom(brick.toFirestore(1) + ("quantity" to 5L))?.quantity)

@Test fun brokenDocumentsAreSkipped() {
    assertNull(inventoryItemFrom(null))
    assertNull(inventoryItemFrom(brick.toFirestore(1) - "name"))
    assertNull(inventoryItemFrom(brick.toFirestore(1) + ("category" to "Tiles")))
    assertNull(inventoryItemFrom(brick.toFirestore(1) + ("quantity" to 0L)))
}

@Test fun emptyCacheIsStillLoading() {
    assertEquals(InventoryState.Loading, inventoryStateFrom(emptyList(), fromCache = true))
    assertEquals(InventoryState.Ready(emptyList()), inventoryStateFrom(emptyList(), fromCache = false))
    assertEquals(InventoryState.Ready(listOf(brick)), inventoryStateFrom(listOf(brick), fromCache = true))
}

@Test fun quantitiesAdd() {
    assertEquals(3, mergedQuantity(null, 3))
    assertEquals(8, mergedQuantity(5L, 3))
    assertThrows(IllegalArgumentException::class.java) { mergedQuantity(5L, 0) }
}

@Test fun totalOnlyWhenReady() {
    assertEquals("–", InventoryState.Loading.totalText())
    assertEquals("3", InventoryState.Ready(listOf(brick.copy(quantity = 3))).totalText())
}
```

- [ ] **Step 2: Tests laufen lassen**

Run: `.\gradlew.bat :app:testDebugUnitTest`
Expected: FAIL (`Unresolved reference 'inventoryItemFrom'`)

- [ ] **Step 3: `InventoryData.kt` schreiben** (Signaturen wie oben; `category` wird als `BrickCategory.name` gespeichert).

- [ ] **Step 4: Tests laufen lassen**

Run: `.\gradlew.bat :app:testDebugUnitTest`
Expected: `BUILD SUCCESSFUL`

---

### Task 2: Firestore anbinden und Bildschirme umstellen

**Files:**
- Modify: `data/Inventory.kt`, `ui/LinkoBrickzApp.kt`, `ui/MainScaffold.kt`, `ui/HomeScreen.kt`, `ui/InventoryScreen.kt`, `ui/ProfileScreen.kt`, `ui/ScanScreen.kt` (alle unter `app/src/main/java/com/linkobrickz/app/`)

**Interfaces:**
- Consumes: alles aus Task 1.
- Produces:
  - `class InventoryRepository(db: FirebaseFirestore = FirebaseFirestore.getInstance())`
  - `fun observe(uid: String): Flow<InventoryState>`
  - `suspend fun add(uid: String, part: InventoryItem, amount: Int)` (wirft bei Fehlschlag)
  - `MainScaffold(uid: String, email: String?, onSignOut: () -> Unit)`
  - `HomeScreen(email, inventory: InventoryState, onOpenProfile, onOpenScanner)`
  - `InventoryScreen(state: InventoryState)`
  - `ProfileScreen(email, inventory: InventoryState, onSignOut)`
  - `ScanScreen(onAdd: suspend (InventoryItem, Int) -> Unit)`

- [ ] **Step 1: Repository ersetzen** in `data/Inventory.kt`: `object` samt Beispielteilen und TODO-Kommentar entfernen. `observe` ist ein `callbackFlow` mit `addSnapshotListener(MetadataChanges.INCLUDE)` (Listener in `awaitClose` entfernen; Fehler ergibt `InventoryState.Error`; sonst `inventoryStateFrom(docs.mapNotNull { inventoryItemFrom(it.data) }, metadata.isFromCache)`). `add` nutzt `db.runTransaction` (Dokument `part.key` lesen, mit `mergedQuantity` zurückschreiben) und `.await()`. Keine normale `set`-Schreibung: Sie wartet ohne Netz endlos.

- [ ] **Step 2: Zustand oben beobachten.** `LinkoBrickzApp` gibt `uid` mit. `MainScaffold` legt vor dem `subPage`-Zweig an:
`val repository = remember { InventoryRepository() }` und
`val inventory by remember(uid) { repository.observe(uid) }.collectAsStateWithLifecycle(InventoryState.Loading)`.
`ScanScreen` bekommt `onAdd = { part, amount -> repository.add(uid, part, amount) }`.

- [ ] **Step 3: Anzeige.** Home, Profil und Bibliothek zeigen die Summe über `totalText()`. `InventoryScreen` zeigt anstelle des Rasters der Teile:
  - `Loading`: „Inventar wird geladen. Ohne Internet ist es gerade nicht erreichbar.“
  - `Error`: „Inventar konnte nicht geladen werden.“
  - `Ready` ohne Teile: „Noch keine Teile im Inventar.“
  - `Ready` mit Teilen, aber Suche oder Filter ohne Treffer: „Keine Teile gefunden.“

- [ ] **Step 4: Speichern im Dialog** (`ScanScreen.kt`). Während `add` läuft: beide Knöpfe und `onDismissRequest` gesperrt, Bestätigen-Knopf zeigt „Speichert …“. Erfolg: Dialog schließt, Toast „Zum Inventar hinzugefügt“. Fehler: Dialog bleibt offen und zeigt „Speichern fehlgeschlagen. Prüfe deine Internetverbindung.“ `CancellationException` weiterwerfen (Muster: `ui/auth/AuthViewModel.kt`).

- [ ] **Step 5: Prüfen**

Run: `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug`
Expected: `BUILD SUCCESSFUL`

---

### Task 3: Sicherheitsregeln und Abnahme

**Files:**
- Modify: `firestore.rules`

- [ ] **Step 1: Regel ergänzen**, vor der Auffangregel `match /{document=**}`:

```
match /users/{uid}/inventory/{item} {
  allow read, write: if request.auth != null && request.auth.uid == uid;
}
```

- [ ] **Step 2: Vor dem Veröffentlichen prüfen** (Review Focus 5). App installieren mit `.\gradlew.bat :app:installDebug`. Angemeldet erscheint in „My Bricks“ die Ladefehlermeldung, und Speichern aus dem Scanner zeigt die Fehlermeldung.

- [ ] **Step 3: Mensch veröffentlicht die Regeln** (Firebase-Konsole → Firestore → Regeln, oder `firebase deploy --only firestore:rules`). Nicht selbst veröffentlichen.

- [ ] **Step 4: Abnahme.** Anmelden mit echten Konten macht der Mensch.
  - Neues Konto: „Noch keine Teile im Inventar.“, Summe 0.
  - Teil scannen, zweimal schnell auf Hinzufügen tippen: Anzahl 1.
  - App beenden und neu öffnen: Teil ist noch da.
  - Dasselbe Teil erneut hinzufügen: Anzahl 2, ein Eintrag.
  - Flugmodus, Teil hinzufügen: Fehlermeldung, Dialog bleibt, nach Ende des Flugmodus keine zusätzliche Anzahl.
  - Zweites Konto: keine Teile des ersten.
