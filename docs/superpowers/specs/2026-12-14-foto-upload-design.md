# Vorhandenes Foto auswerten – Entwurf (freigegeben am 14.12.2026)

## Ziel
Fotos, die schon auf dem Handy liegen, sollen wie frisch aufgenommene ausgewertet werden.

## Ablauf
- „Upload Photo“ auf der Startseite wechselt zum Scan-Bildschirm und öffnet die Auswahl direkt (beim Bauen ergänzt).
- Im Scan-Bildschirm öffnet „Foto wählen“ (links neben dem Auslöser) das Foto-Auswahlfenster von Android; genau ein Foto.
- Das Foto läuft durch denselben Weg wie das Kamerafoto: Steine ausschneiden, Brickognize, dieselben Dialoge.
- Keine neue Berechtigung, die App speichert das Foto nicht.
- Lässt sich das Foto nicht lesen, erscheint eine Meldung.

## Nicht dabei
Mehrere Fotos auf einmal, eigene Galerie. Der Knopf erscheint wie der Auslöser erst mit erlaubter Kamera.

## Ansätze
1. **System-Fotoauswahl (gewählt):** wenig Code, kein Zugriff auf alle Fotos.
2. Eigene Galerie: mehr Code und Speicher-Berechtigung.

## Grenze
Mehrere Steine werden nur auf hellem, einfarbigem Untergrund getrennt, sonst zählt das ganze Foto als ein Stein.
