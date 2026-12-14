# Plan 001: Anmeldebildschirm im Design „Stein auf Stein“

> **Hinweise für den Ausführenden**: Schritte der Reihe nach, nach jedem Schritt
> die Prüfung ausführen. Tritt eine STOP-Bedingung ein: anhalten und melden,
> nicht improvisieren. Danach die Statuszeile in `plans/README.md` anpassen.
> Antworten auf Deutsch, Du-Form, Fachbegriffe kurz erklären.
>
> **Drift-Check zuerst**: `git diff --stat 1f8edc9..HEAD -- app/src/main/java/com/linkobrickz/app/ui/auth app/src/main/java/com/linkobrickz/app/ui/theme`
> Bei Änderungen dort erst mit „Ist-Zustand“ vergleichen.

## Status

- **Priorität**: P2 · **Aufwand**: M · **Risiko**: LOW · **Abhängig von**: nichts
- **Kategorie**: direction (Gestaltung)
- **Geplant auf**: Commit `1f8edc9`, 14.12.2026
- **Design vom Nutzer freigegeben**: ja, 14.12.2026 (Mockup, unten beschrieben)

## Warum

Der Anmeldebildschirm ist weiß mit zwei umrandeten Feldern und hat keine
Wiedererkennung. Er soll das freigegebene Baustein-Design bekommen. Außerdem
kann die Tastatur heute den Knopf verdecken (kein `imePadding`, kein Scrollen).

## Ist-Zustand

- `app/src/main/java/com/linkobrickz/app/ui/auth/LoginScreen.kt`:
  `LoginScreen(vm: AuthViewModel, onGoToRegister: () -> Unit)`; eine zentrierte
  `Column` mit Titel, zwei `OutlinedTextField`, `Button`, `TextButton`.
  Zustand: `email`/`password` per `rememberSaveable`, `ui.loading`, `ui.error`;
  `vm.clearError()` bei jeder Eingabe; Knopf aktiv bei
  `!ui.loading && email.isNotBlank() && password.isNotBlank()`;
  während des Ladens `CircularProgressIndicator` im Knopf und Link deaktiviert.
  **Dieses Verhalten bleibt unverändert.**
- `ui/theme/Color.kt`: `BrickRed` #E3000B, `BrickBlue` #0057B8, `InkDark`
  #1F2328, `InkMuted` #6B7280, `ThumbBackground` #F1F2F4.
- `MainActivity.kt` ruft `enableEdgeToEdge()` auf (App zeichnet hinter die
  Statusleiste). Manifest hat `windowSoftInputMode="adjustResize"`.
- `minSdk = 26`. Kein `res/font/`-Ordner vorhanden.
- Vorbild für Stil/Imports: `ui/auth/RegisterScreen.kt` (nutzt `imePadding`
  und `verticalScroll`).

## Das Design

Farben: die vorhandenen, plus Noppe `#EA121C`, Noppenschatten `#C4000A`,
dunkles Rot `#A80008`, Gelb `#F5C518`, Grau-Knopf `#D5D8DE` (Kante `#B4B9C2`,
Text `#5F6571`), Fehlerfläche `#FDE8E8`.

Von oben nach unten:

1. **Kopf**, 300 dp hoch, randlos bis hinter die Statusleiste: Fläche
   `BrickRed`, darauf ein Raster runder Noppen (Abstand 40 dp, Radius 13 dp,
   Schatten 3 dp nach unten). Raster so weit zeichnen, wie der Bildschirm breit ist.
2. Drei Steine von oben gesehen, auf dem Raster (Spalte/Zeile ab 0, Breite×Höhe):
   Gelb (1,1) 2×2, Blau (3,2) 4×1, Weiß (6,1) 2×1. Ecken 4 dp, Schatten 4 dp,
   Noppen mit 1,5-dp-Rand in dunklerem Ton.
3. **Name** „LinkoBrickz“: Rubik 800, 46 sp, weiß, harter Schatten 3 dp nach
   unten in `#A80008`, linksbündig 24 dp, Oberkante bei ca. 184 dp.
4. **Noppenkante**: am unteren Rand des Kopfs 5 weiße Noppen (44×14 dp, obere
   Ecken 6 dp), gleichmäßig verteilt, ragen ins Rot.
5. **Formular**, weiß, Innenabstand 24 dp (oben 32 dp):
   - Felder 60 dp hoch, Ecken 8 dp, Abstand 14 dp, Beschriftung *im* Feld
     (Material `TextField`, nicht `OutlinedTextField`, Unterstrich transparent).
     Ruhe: Fläche `#F1F2F4`. Fokus: Fläche weiß, Rand 2 dp `InkDark`.
     Fehler (`ui.error != null`): Rand 2 dp `BrickRed`, Fläche `#FDE8E8`, beide Felder.
   - Fehlertext darunter in `#A80008`, 14 sp.
6. **Stein-Knopf**: 6 Noppen (28×9 dp, obere Ecken 4 dp) auf einem 56 dp hohen
   Knopf (Ecken 6 dp) mit 6 dp dunkler Unterkante. Aktiv rot/weiß, inaktiv
   grau. Text „Anmelden“ Rubik 600, 18 sp. Laden: Kreis wie bisher.
7. Link „Konto erstellen“ zentriert in `BrickBlue`.

## Befehle (PowerShell, im Projektordner)

| Zweck | Befehl | Erwartet |
|---|---|---|
| Java setzen | `$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"` | keine Ausgabe |
| Bauen + Tests | `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest` | `BUILD SUCCESSFUL` (auf `1f8edc9` geprüft: grün) |
| Emulator | `& "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -avd Medium_Phone_API_37` | Gerät startet |
| Installieren | `.\gradlew.bat :app:installDebug` | `BUILD SUCCESSFUL` |

`adb` (Werkzeug zur Gerätesteuerung) liegt unter
`$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe`.
Der Emulator braucht `hw.gpu.mode=swiftshader` (schon eingestellt).

## Umfang

**Nur diese Dateien:**
- `ui/auth/LoginScreen.kt`
- `ui/auth/LoginDecor.kt` (neu: Kopf, Noppenkante, Stein-Knopf, Schriftfamilie)
- `ui/theme/Color.kt` (neue Farbwerte ergänzen, bestehende nicht ändern)
- `app/src/main/res/font/rubik.ttf` (neu)
- `app/src/main/assets/licenses/Rubik-OFL.txt` (neu)

**Nicht anfassen:** `RegisterScreen.kt`, `AuthViewModel.kt`, `Theme.kt`,
`Type.kt`, `MainActivity.kt`, `testlogin`, Gradle-Dateien. Keine neuen
Bibliotheken, keine neuen Funktionen (z. B. „Passwort anzeigen“).

## Git

Branch `anmeldefenster-design`. Commit nur, wenn der Nutzer es verlangt;
nicht pushen, keinen PR (Pull Request) öffnen.

## Schritte

### 1. Schrift holen (nur mit Ja des Nutzers zum Download)

Aus dem offiziellen Repository `google/fonts`, Lizenz OFL (frei nutzbar):

```powershell
New-Item -ItemType Directory -Force app\src\main\res\font, app\src\main\assets\licenses
curl.exe -fsSL -o app\src\main\res\font\rubik.ttf "https://raw.githubusercontent.com/google/fonts/main/ofl/rubik/Rubik%5Bwght%5D.ttf"
curl.exe -fsSL -o app\src\main\assets\licenses\Rubik-OFL.txt "https://raw.githubusercontent.com/google/fonts/main/ofl/rubik/OFL.txt"
```

Schriftfamilie in `LoginDecor.kt`: je ein `Font(R.font.rubik, weight,
variationSettings = FontVariation.Settings(FontVariation.weight(n)))` für 600
und 800.

**Prüfen**: `git hash-object app/src/main/res/font/rubik.ttf` →
`a59aeb632df494345a542697c357f608875481b0` (359804 Bytes).

### 2. Farben und Bausteine

Farben in `Color.kt` ergänzen. In `LoginDecor.kt` anlegen:
`BaseplateHeader` (Punkte 1–3, Raster und Steine per `Canvas`, Name als `Text`),
`StudEdge` (Punkt 4) und `BrickButton(text, enabled, loading, onClick)`
(Punkt 6; auf Material `Button` aufbauen, damit Bedienungshilfen ihn als Knopf
erkennen).

**Prüfen**: Befehl „Bauen + Tests“ → `BUILD SUCCESSFUL`.

### 3. Bildschirm zusammensetzen

`LoginScreen` neu aufbauen: `Column` mit `fillMaxSize`, weißem Hintergrund,
`imePadding`, `verticalScroll`; kein `systemBarsPadding` oben (Kopf ist
randlos), unten `navigationBarsPadding`. Signatur und Verhalten wie im
Ist-Zustand.

Weiße Symbole in der Statusleiste nur auf diesem Bildschirm, danach den alten
Wert zurücksetzen:

```kotlin
val view = LocalView.current
DisposableEffect(view) {
    val window = (view.context as Activity).window
    val bars = WindowCompat.getInsetsController(window, view)
    val before = bars.isAppearanceLightStatusBars
    bars.isAppearanceLightStatusBars = false
    onDispose { bars.isAppearanceLightStatusBars = before }
}
```

**Prüfen**: Befehl „Bauen + Tests“ → `BUILD SUCCESSFUL`.

### 4. Auf dem Emulator ansehen

Installieren, App starten, Screenshots machen
(`adb exec-out screencap -p` in eine Datei außerhalb des Projekts):

1. leer → Knopf grau, Statusleiste weiß auf rot;
2. Tastatur offen → Knopf durch Scrollen erreichbar;
3. erfundene Werte in beide Felder tippen → Knopf rot. **Nicht** auf
   „Anmelden“ drücken (geht an das echte Firebase);
4. „Konto erstellen“ antippen → Statusleiste dort wieder dunkel und lesbar.

Screenshots dem Nutzer zeigen. Die Fehleranzeige (falsches Passwort) prüft der
Nutzer selbst.

## Tests

Keine neuen: reine Darstellung, `AuthViewModel` bleibt gleich. Die vorhandenen
Tests müssen grün bleiben; die Sichtprüfung ist Schritt 4.

## Fertig, wenn

- [ ] „Bauen + Tests“ meldet `BUILD SUCCESSFUL`
- [ ] Screenshots zu 1–4 passen zum Design
- [ ] `git status --short` zeigt nur Dateien aus „Umfang“ und `plans/`

## STOP

- Download nicht erlaubt oder Prüfsumme weicht ab.
- Emulator zeigt die App bereits angemeldet: nicht selbst abmelden, nachfragen.
- Eine Prüfung schlägt nach zwei Reparaturversuchen fehl.
- Es müsste eine Datei außerhalb des Umfangs geändert werden.

## Pflege

- `RegisterScreen` sieht danach noch alt aus. Bekommt er denselben Stil,
  wandern die Bausteine aus `LoginDecor.kt` mit.
- Es gibt nur ein helles Design; bei einem Dark Theme die festen Farben prüfen.
