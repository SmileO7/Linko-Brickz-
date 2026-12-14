# Einfacher Bauplan-Generator – Entwurf (freigegeben am 14.12.2026)

## Ziel
Aus den Teilen im Inventar Baupläne erzeugen, ohne KI und ohne Internet.

## Ablauf
- Tab „Builds“, dritter Reiter „Aus deinen Steinen“.
- Formen: Turm, Mauer, Pyramide, jeweils so groß, wie die Teile reichen.
- Plan: eine Schicht pro Seite von oben, die Schicht darunter blass, mit Teileliste; „Zurück“ / „Weiter“.

## Regeln
- Nur einfache Teile „Brick A x B“ und „Plate A x B“; eine Schicht ist ganz aus Bricks oder ganz aus Plates.
- Jeder Stein liegt auf mindestens einem Stein der Schicht darunter.
- Farbe egal, wird aber angezeigt.
- Zu wenig Teile: Hinweis statt Plan.

## Ansätze
1. **Feste Bauregel je Form (gewählt):** vorhersehbar, klein.
2. Beliebige Formen berechnen: viel mehr Arbeit, oft seltsame Ergebnisse.
