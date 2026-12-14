# Scan: mehrere Steine auf einem Foto

Status: umgesetzt

## Ziel

Ein Foto mit mehreren Steinen, und alle lassen sich in einem Schritt ins Inventar übernehmen.

## Nicht Teil davon

- Steine, die sich berühren oder übereinander liegen
- Unruhiger oder gemusterter Untergrund (dann wird wie bisher das ganze Foto geschickt)
- Farbe von Hand ändern

## Wege, die zur Wahl standen

1. **Heller, einfarbiger Untergrund, selbst ausschneiden (gewählt):** keine neue Bibliothek, gut testbar, beliebig viele Steine. Braucht eine saubere Unterlage.
2. **Google ML Kit:** vermutlich toleranter beim Hintergrund, aber wohl höchstens fünf Gegenstände (nicht geprüft).

## Ablauf

1. Foto wie bisher.
2. Die App sucht die Steine: Hintergrundfarbe aus dem Bildrand bestimmen, alles deutlich Abweichende zu zusammenhängenden Flächen gruppieren, sehr kleine Flächen verwerfen, je Fläche ein Rechteck mit etwas Rand. Höchstens 10, die größten zuerst.
3. **Kein oder ein Stein gefunden:** wie bisher mit dem ganzen Foto und dem Dialog mit drei Vorschlägen.
4. **Ab zwei Steinen:** jeden Ausschnitt nacheinander an Brickognize schicken, dann eine Liste:
   - je Stein: Bildausschnitt, bester Vorschlag, Farbe, Prozent, Menge, Häkchen (vorausgewählt)
   - Zeile antippen zeigt die drei Vorschläge zur Auswahl
   - „Alle hinzufügen“ und „Verwerfen“
5. Gleiche Teile in gleicher Farbe werden im Inventar zusammengezählt, wie bisher.

## Regeln

| Fall | Verhalten |
|---|---|
| Ein Ausschnitt ergibt keinen Treffer | Er fehlt in der Liste, darüber steht „1 Stein nicht erkannt“ |
| Kein Ausschnitt ergibt einen Treffer | „Es wurde kein Baustein erkannt. Versuch es noch einmal.“ |
| Netz- oder Dienstfehler | „Erkennung nicht erreichbar. Prüfe deine Internetverbindung.“ |
| Speichern bricht mittendrin ab | Bereits gespeicherte Zeilen verschwinden aus der Liste, ein neuer Versuch zählt nichts doppelt |

Der Hinweis im Kamerabild wird zu: „Lege die Steine mit Abstand auf einen hellen, einfarbigen Untergrund“.

## Prüfen

- Das Finden der Flächen ist eine reine Funktion mit Unit-Tests (nachgebaute Bilder: drei Steine, keiner, Staubkorn, Schattenverlauf).
- Im Emulator mit dem Testbild aus drei Steinen.
- Offen bleibt, wie gut es mit echten Fotos und Schatten klappt.
