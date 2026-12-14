# Scan: echte Stein-Erkennung mit Brickognize

Status: Entwurf, wartet auf Freigabe

## Ziel

Der Scan erkennt den fotografierten Stein wirklich, statt reihum drei Beispielteile zu liefern.
Du wählst aus den besten drei Vorschlägen und fügst den richtigen ins Inventar ein.

## Nicht Teil davon

- Mehrere Steine auf einem Foto
- Farbe oder Teilenummer von Hand ändern, manuelle Eingabe
- „Upload Photo“ auf der Startseite
- Eigenes Erkennungsmodell

## Wege, die zur Wahl standen

1. **Brickognize (gewählt):** auf Klemmbausteine spezialisiert, liefert Teilenummer, Name, Kategorie, Sicherheit und optional Farbe. Nachteil: fremder Dienst, die Adressen sind als veraltet markiert.
2. **Gemini über Firebase:** passt zu Firebase, Teilenummern wären aber unzuverlässig.
3. **Eigenes Modell auf dem Handy:** offline, braucht aber Trainingsbilder und viel Zeit.

## Ablauf

1. Foto wie bisher. Es wird richtig herum gedreht, auf höchstens 1024 Pixel verkleinert und als JPEG verschickt.
2. `POST https://api.brickognize.com/predict/parts/?predict_color=true&min_similarity_items=0.2`, Formularfeld `query_image`. Laut Schnittstellen-Beschreibung ohne Schlüssel.
3. Dialog „Baustein erkannt“: bis zu drei Vorschläge mit Name, Teilenummer und Sicherheit in Prozent. Der beste ist vorausgewählt. Darunter die erkannte Farbe (gilt für alle drei), Menge, „Zum Inventar hinzufügen“ und „Verwerfen“.
4. Speichern wie bisher.

## Regeln

| Fall | Verhalten |
|---|---|
| Kategorie beginnt mit „Brick“, „Plate“, „Slope“ oder „Technic“ | passende Kategorie in der App |
| Jede andere oder fehlende Kategorie | „Special“ |
| Farbe nicht erkannt | „Unbekannt“, grauer Punkt |
| Farbe ohne Anzeigefarbe in der App | Name wird übernommen, grauer Punkt |
| Kein Treffer | „Es wurde kein Baustein erkannt. Versuch es noch einmal.“ |
| Kein Internet, Zeitüberschreitung (15 s), Fehler des Dienstes | „Erkennung nicht erreichbar. Prüfe deine Internetverbindung.“ |

## Datenschutz

Das Foto verlässt das Handy. Die App speichert es nicht. Was Brickognize damit macht, ist nicht geklärt.
Der Text bei der Kamera-Erlaubnis wird zu: „Zur Erkennung wird das Foto an den Dienst Brickognize gesendet. Die App speichert es nicht.“

## Umsetzung

- Neue Klasse `BrickognizeRecognizer` hinter der Schnittstelle `PartRecognizer`. Die liefert dann eine Liste statt eines Teils. `FakePartRecognizer` fällt weg.
- Keine neue Bibliothek in der App: `HttpURLConnection` und `org.json` sind in Android enthalten. Nur die Unit-Tests brauchen `org.json` als Test-Abhängigkeit.
- `INTERNET`-Berechtigung ausdrücklich ins Manifest.
- Antwort auswerten und Kategorien zuordnen als reine Funktionen, mit Unit-Tests.

## Vor dem Bauen klären

1. **Nutzungsbedingungen** (<https://brickognize.com/terms-of-service/>): Darf eine App den Dienst nutzen, was passiert mit Fotos? Muss im Browser gelesen werden.
2. **Format der Farbe:** Die Schnittstellen-Beschreibung legt es nicht fest. Erster Umsetzungsschritt ist ein Testaufruf mit einem Beispielfoto.
