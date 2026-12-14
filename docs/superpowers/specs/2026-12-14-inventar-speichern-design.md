# Konzept: Inventar speichern

Stand: 14.12.2026 · Grundlage: `docs/App-Kern.docx` (Stand 28.10.2026)

## Worum geht es?

Das Inventar liegt bisher nur im Arbeitsspeicher (`data/Inventory.kt`). Es geht beim
Schließen der App verloren und bleibt nach dem Abmelden für das nächste Konto sichtbar.
Künftig hat jedes Konto sein eigenes, dauerhaft gespeichertes Inventar.

## Ziele

- Das Inventar ist nach einem Neustart und auf einem anderen Gerät noch da.
- Niemand sieht oder ändert das Inventar eines anderen Kontos.
- „Hinzugefügt“ wird erst gemeldet, wenn Firebase die Speicherung bestätigt hat.

## Nicht Teil davon

- Teile von Hand hinzufügen, Menge ändern, Teile entfernen (eigener Schritt danach).
- Teilekatalog, Abgleich mit Bauprojekten, echte Stein-Erkennung.
- Offline speichern und später abgleichen.
- Die erfundenen Werte „+ 124 today“, „Synced“ und „74 % Filled“.

## Wege

| Weg | Dafür | Dagegen |
|---|---|---|
| **Firebase (Firestore), gewählt** | Anmeldung und Profile laufen schon darüber, wenig Aufwand | Weicht von App-Kern Abschnitt 6 ab |
| Eigenes Backend (Node.js, PostgreSQL) | Entspricht App-Kern | Server, Datenbank, Schnittstelle und Betrieb neu |
| Nur auf dem Handy | Am kleinsten | Laut App-Kern hält der Server die Daten |

## Entschieden

- Speicherort ist Firestore.
- Dieser Schritt umfasst nur das Speichern.

## Was wird gespeichert?

### Neu: ein Eintrag je Teil und Farbe

| Feld | Bedeutung | Beispiel |
|---|---|---|
| `name` | Bezeichnung | `Brick 2x4` |
| `colorName` | Farbe | `Red` |
| `partNumber` | Teilenummer | `3001` |
| `quantity` | Anzahl, ganze Zahl ab 1 | `240` |
| `category` | `Bricks`, `Plates`, `Slopes`, `Technic` oder `Special` | `Bricks` |

### Schon vorhanden, bleibt unverändert

| Was | Wo | Geschützt durch |
|---|---|---|
| Name (dient als Benutzername), E-Mail, `uid`, `createdAt` | Firestore, `users/{uid}` | Nur das eigene Konto darf lesen |
| E-Mail und Passwort für die Anmeldung | Firebase Authentication | Passwort nur als Hash (abgewandeltes scrypt) |

Das Passwort kommt bewusst nicht in Firestore. Die App muss es nie zurücklesen,
und eine zweite Kopie wäre nur ein zusätzliches Risiko.

### Wird nicht gespeichert

- Fotos vom Scannen: Sie werden nur ausgewertet.
- Summen wie die Gesamtzahl der Steine: Die App rechnet sie aus den Einträgen.
- Verlauf („wann wurde was hinzugefügt“), Bauprojekte und Einstellungen.

## Verhalten

- Ein neues Konto startet mit leerem Inventar. Die sechs Beispielteile entfallen.
- Leeres Inventar: „Noch keine Teile im Inventar.“ (Die Meldung „Keine Teile gefunden.“
  bleibt für Suche und Filter.)
- Während des Ladens ist ein Ladezustand sichtbar, bei einem Ladefehler eine Meldung.
- Scanner, „Zum Inventar hinzufügen“: Der Knopf ist während des Speicherns gesperrt.
  Bei Erfolg schließt sich der Dialog mit der bisherigen Bestätigung. Bei einem Fehler
  (auch ohne Netz) bleibt der Dialog mit dem Teil offen, zeigt eine Fehlermeldung,
  und es wird nichts gespeichert.
- Gleiche Teileform in gleicher Farbe erhöht die Anzahl. Andere Farbe ist ein eigener Eintrag.
- Nach dem Abmelden ist nichts vom vorherigen Konto sichtbar.

## Technische Eckpunkte

- Ablage: `users/{uid}/inventory/{partNumber|colorName}` mit Name, Farbe, Teilenummer,
  Menge und Kategorie.
- Hinzufügen als Firestore-Transaktion (lesen und schreiben in einem Schritt). Sie schlägt
  ohne Netz fehl. Ein normales Schreiben würde dagegen auf die Verbindung warten
  und den Eintrag lokal schon anzeigen.
- `firestore.rules`: Die Regel für `users/{uid}` gilt nicht für Unterordner. Es braucht eine
  eigene Regel, nach der jeder nur sein eigenes Inventar lesen und schreiben darf.

## Schritt für den Menschen

Die geänderten Regeln müssen bei Firebase veröffentlicht werden (Firebase-Konsole oder
`firebase deploy --only firestore:rules`). Ohne das schlägt jedes Speichern fehl.

## Fertig ist es, wenn

- Die App baut und die Tests laufen.
- Ein gescanntes Teil nach dem Neustart der App noch im Inventar steht.
- Ein zweites Konto dieses Teil nicht sieht.
- Ohne Netz eine Fehlermeldung kommt und nichts gespeichert wird.

Anmelden mit echten Konten übernimmt ein Mensch.

## Meine Festlegungen (bitte prüfen)

- Ohne Netz zeigt die App den zuletzt bekannten Stand. Gibt es keinen, erscheint ein
  Hinweis statt „leer“.
- Die Regeln prüfen nur, wem die Daten gehören, nicht den Inhalt der Einträge.
