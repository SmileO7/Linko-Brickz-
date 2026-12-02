# UI-Konzept Linko-Brickz

Stand: 01.12.2026 · Quelle: Figma-Export „Ohne Namen“ (7 Mobile-Frames) und `docs/App-Kern.pdf` (Planungsstand 28.10.2026)

> Dieses Dokument beschreibt, was das Figma-Layout zeigt, und gleicht es mit dem Projektkern ab. Farbwerte sind aus dem Export geschätzt und müssen gegen Figma geprüft werden.

## 1. Gesamteindruck

- Hell, aufgeräumt, kartenbasiert. Weißer bzw. sehr heller grauer Hintergrund, Karten mit großen Rundungen und feinem Rand.
- Ein kräftiger **Lego-Rot**-Akzent für Primäraktionen, aktive Navigation und Fortschritt. Dazu ein dunkler Block (fast schwarz) für die Hauptaktion „Scan“.
- Grün steht für „vorhanden / baubar“, Rot für „fehlt“, Gelb/Orange für Warnungen („Teile fehlen, nicht essenziell“).
- Teile werden als Kachel mit Vorschaubild, Name, Farbe, Teilenummer und Menge dargestellt.
- Im Figma heißt die App **„BrickLens“** (v1.2). Der Projektname im Repo ist **Linko-Brickz**. Der Name muss noch entschieden werden.

## 2. Navigation

Untere Leiste mit vier Tabs:

| Tab | Icon | Ziel |
|---|---|---|
| Home | Haus | Übersicht, Scan-Einstieg, letzte Scans |
| Scan | Kamera | Kamera-Scan |
| My Bricks | Box | Inventar („My Brick Library“) |
| Builds | Raster | Bauprojekte („Build Ideas“) |

Der aktive Tab ist rot, die anderen grau. Detailseiten (Scan-Ergebnis, Build Info) haben einen Zurück-Pfeil statt der Tab-Leiste.

Ablauf: Onboarding → Login → Home. Von dort Scan → Scan-Ergebnisse → Inventar, oder Builds → Build Info.

## 3. Screens

### 3.1 Onboarding
- Großes Bild (Teilehaufen mit Scan-Gitter), Überschrift „Identify loose parts in a single snap“, kurzer Erklärtext.
- Seitenindikator (3 Punkte), roter Button „Get Started →“.

### 3.2 Home
- Begrüßung („Welcome back, Master Builder“) mit Avatar.
- Zwei Kennzahlen-Karten: **Total Bricks** (z. B. 1.482, „+124 today“) und **Build Matches** (z. B. 18, „Ready to build now“).
- Dunkle Karte „Fast Camera Scan“ mit Buttons **Open Scanner** (rot) und **Upload Photo**.
- „Recent Scans“ als horizontale Kartenliste mit „View All“.
- Hinweiskarte „Master Tip“ (grün).

### 3.3 Kamera-Scan
- Vollbild-Kamera mit Badge „LIVE SCAN“, Schließen und Kamerawechsel oben.
- Erkannte Teile bekommen Rahmen mit Label (Teilenummer, Form, Farbe, Confidence).
- Unten: „Current scan count – N Pieces Detected“, Auslöser, Galerie-Button, Bestätigen-Häkchen.

### 3.4 Scan Results
- Info-Banner „Bitte prüfen und Mengen anpassen“. Das passt zur Vorgabe, erkannte Teile erst nach Bestätigung zu übernehmen.
- Je erkanntem Teil eine Karte: Vorschau, Name, Farbe • Teilenummer, **Match-Prozent**, Mengen-Stepper (− / +).
- Aktionen: **Add All N Items (M Bricks)** (rot) und **Discard & Retake**.

### 3.5 My Brick Library (Inventar)
- Titel, Gesamtzahl klassifizierter Teile, Status-Chip „Synced“.
- Suchfeld („Search by brick name, color, or code…“).
- Karte „Storage Unit Completion“ mit Fortschrittsbalken (z. B. 74 % Filled).
- Filter-Chips: All, Bricks, Plates, Slopes, Technic, Special (horizontal scrollbar).
- Zweispaltiges Raster aus Teile-Kacheln mit Farbpunkten, Name, Farbe • Nummer und Menge.

### 3.6 Build Ideas (Bauprojekte)
- Titel „Build Ideas“ mit Untertitel.
- Tabs: **Matching Collections (18)** und **Official Sets (4)**.
- Große Karten pro Bauprojekt: Bild, Titel, Schwierigkeit • Dauer, **Match-Badge** („93 % Match, 42/45 Pieces“) und eine Statuszeile („Ready to build now!“ in Grün oder „Missing N non-essential pieces“ in Gelb).

### 3.7 Build Info (Details)
- Herzchen (Favorit), großes Bild, Titel, geschätzte Bauzeit und Schwierigkeit.
- Zusammenfassungskarte (grün) mit Prozentkreis, z. B. „93 % – Almost ready to construct!“
- „Parts Needed (N Unique Types)“: Zeile pro Teil mit Bild, Name, „Nx Required“ und Status-Badge **Owned / Have N** (grün) bzw. **Missing / Have 0** (rot).
- Roter Button **Start Building Steps**.

## 4. Komponenten (für Compose)

| Komponente | Zweck | Vorkommen |
|---|---|---|
| `PrimaryButton` (rot, mit Icon) | Hauptaktionen | Onboarding, Scan Results, Build Info |
| `SecondaryButton` (grau/outlined) | Nebenaktionen | Discard, Upload Photo |
| `StatCard` | Kennzahl mit Label, Wert, Zusatz | Home |
| `BrickCard` | Teil-Kachel (Raster) | Inventar |
| `ScanResultCard` | Teil mit Match-% und Stepper | Scan Results |
| `QuantityStepper` | − / Wert / + | Scan Results |
| `MatchBadge` | Prozent plus x/y Teile, grün/gelb | Builds |
| `PartRequirementRow` | Benötigt vs. vorhanden, Owned/Missing | Build Info |
| `FilterChip` / `ChipRow` | Kategorie- und Tab-Filter | Inventar, Builds |
| `ProgressBarCard` | Fortschrittsanzeige | Inventar |
| `InfoBanner` / `TipCard` | Hinweise | Scan Results, Home |
| `BottomNavBar` | 4 Tabs | alle Hauptscreens |

## 5. Farben und Schrift (geschätzt, bitte prüfen)

| Rolle | Wert (ca.) |
|---|---|
| Primär (Rot) | `#E3000B` |
| Dunkel (Scan-Karte, Text) | `#1F2328` |
| Hintergrund | `#F5F6F8` |
| Karte | `#FFFFFF` |
| Erfolg (Grün, Fläche / Text) | `#E6F4EA` / `#1E8E3E` |
| Warnung (Gelb/Orange) | `#FFF4D6` / `#B26A00` |
| Fehler (Rot, Fläche) | `#FDE8E8` |

Schrift: serifenlose Grotesk (wirkt wie Inter). Titel fett, Meta-Zeilen klein und grau.

Im Code: `Color.kt` und `Theme.kt` enthalten noch das Standard-Violett, und `HomescreenPrimary` ist syntaktisch fehlerhaft. Beides wird mit diesen Werten ersetzt.

## 6. Abgleich mit dem Projektkern (`App-Kern.pdf`)

| Thema | Figma | Projektdefinition | Klärungsbedarf |
|---|---|---|---|
| Scanner | Zentral (Home, Tab, 2 Screens) | Nicht Teil des Kerns, nur Prototyp; manuelle Eingabe Pflicht | Scan in v1 einbauen oder ausblenden? |
| „Teil hinzufügen“ manuell | **Fehlt im Figma** | Eigene Pflichtansicht (Katalog, Form, Farbe, Menge) | Screen muss ergänzt werden |
| Startseite | Vorhanden (Home) | „Zusätzliche Startseite … gehört nicht zum ersten Kern“ | Home behalten oder streichen? |
| Bauprojekte-Filter | „Matching Collections“ / „Official Sets“ | „Alle“ / „Vollständig baubare“ | Tabs umbenennen oder anpassen |
| Match-Berechnung | z. B. 93 %, 100 %, 80 % | Abdeckungsgrad = angerechnete / benötigte Teile | Passt. Bei „100 % = baubar“ prüfen |
| Bauschritte | Nur Button „Start Building Steps“, Screen fehlt | Geordnete Schritte mit Text und Bildern | Screen ergänzen |
| Menge 0 | Nicht gezeigt | Entfernt den Eintrag | Verhalten im Stepper festlegen |
| Leer-/Lade-/Fehlerzustände | Nicht gezeigt | Pflicht | Für alle Listen ergänzen |
| Favoriten (Herz), Avatar, „Master Tip“, „+124 today“ | Vorhanden | Nicht vorgesehen | Streichen oder behalten |
| Login/Registrierung | Fehlt im Figma | Existiert im Code (Firebase) | Screens im Figma-Stil gestalten |

## 7. Vorgeschlagene Reihenfolge der Umsetzung

1. Theme: Farben, Typografie, Formen, Bottom-Navigation.
2. Inventar („My Bricks“) mit Suche, Filtern und Raster, zunächst mit Fake-Daten.
3. Teil hinzufügen (manuell) inklusive Menge ändern und Entfernen.
4. Bauprojekte-Übersicht und Build Info mit Abgleichslogik (Abdeckung, Fehlmengen).
5. Bauschritte-Ansicht.
6. Login und Registrierung im neuen Stil.
7. Optional: Home, Scan, Scan Results, wenn der Scanner in den Umfang kommt.

## 8. Offene Entscheidungen

1. Appname: BrickLens oder Linko-Brickz?
2. Scanner in der ersten Version oder nur als Mockup?
3. Home-Screen behalten (laut Kern nicht vorgesehen)?
4. Fehlende Screens: Teil hinzufügen, Bauschritte, Login, Leer- und Fehlerzustände. Wer entwirft sie im Figma?
5. Daten-Backend: Firebase (im Code) oder Node/PostgreSQL (im Dokument)? Das UI baut erstmal auf Fake-Daten.

## 9. Profil und Einstellungen (Entwurf, 02.12.2026)

Erreichbar über den Kreis oben rechts auf Home. Im Figma gibt es dafür keinen Screen.

**Profil (nur Anzeige):** Avatar-Kreis mit Anfangsbuchstabe, Benutzername, „Mitglied seit“, zwei Kennzahlen (Meine Steine, Bauwerke) und die Liste „Meine Bauwerke“.
Daten: Name und Datum aus Firestore (`users/{uid}`), Kennzahlen aus Inventar und Abgleich (bisher Platzhalter).

**Annahmen, noch zu bestätigen:**
- „Bauwerke“ = Bauprojekte, die mit dem Inventar vollständig baubar sind. Der Projektkern sieht keine „verbaut/fertig“-Markierung vor.
- Avatar = Buchstabenkreis, kein Foto (würde Firebase Storage erfordern).

**Einstellungen (geplant):** Benutzername ändern, Passwort zurücksetzen, Konto löschen (später), Abmelden.
