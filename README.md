# Hibiscus-Steuer

Plugin für [Hibiscus](https://www.willuhn.de/products/hibiscus/) (Jameica). **Stand: Version 0.5, Kategorien und Posten.** Neu in 0.5: Kein eigener Menüeintrag mehr; „Steuer“ steht seit dem Cockpit 0.11 im Zweig „myFinance“ (Aktion `SteuerOpen` und Symbol `hibiscus-steuer.png` müssen bleiben, das Cockpit öffnet die Seite darüber; `HuelleTest` prüft es). Version 0.4: Neu in 0.4: **Neue Posten lassen sich direkt auf der Seite anlegen** (Felder „Neuer Posten: Rubrik“ und „Neuer Posten: Name“, Knopf „Posten anlegen“; der neue Posten ist danach gleich ausgewählt). Der Knopf „Posten verwalten …“ (Umbenennen und Löschen) fängt jetzt jeden Fehler beim Öffnen ab und nennt ihn in der Meldung, statt stumm nichts zu tun; er schreibt außerdem eine Zeile ins Jameica-Protokoll. Nicht in einem echten Jameica gesehen. Neu in 0.3: **Hilfezeilen** an allen Knöpfen und den Feldern Suche, Anzeigen und Posten (Maus kurz darüber halten, dann steht dort in ein bis zwei Sätzen, was es tut); ein Test sorgt dafür, dass kein neuer Knopf ohne Hilfezeile entsteht. Der Menüpunkt "Steuer" zeigt den Kategoriebaum aus Hibiscus. Pro Kategorie setzt man einen Haken "ESt-wirksam" und ordnet einen Posten zu; die Summen je Posten kommen als Nächstes (siehe [docs/KONZEPT.md](docs/KONZEPT.md)).

So arbeitet die Seite:

- Der Kategoriebaum bleibt in Hibiscus. Das Plugin liest ihn beim Öffnen und auf Knopfdruck ("Kategorien neu einlesen") und legt keine eigene Kopie zum Pflegen an. Neue Kategorien erscheinen als "offen (neu)", weggefallene bleiben mit Vermerk stehen, damit keine Entscheidung unbemerkt verschwindet.
- Der Haken steht vor der Kategorie. Unterkategorien erben Haken und Posten von oben, solange sie nichts Eigenes haben.
- Posten weist man mehreren markierten Kategorien auf einmal zu. Die Startliste der Posten ist nur ein Vorschlag; Posten und Rubriken lassen sich frei ändern, anlegen und löschen.
- Suche im Namen und Filter (ESt-wirksam, noch offen, ohne Posten, nicht mehr in Hibiscus).

Das Plugin liest nur, es ändert keine Buchungen. Es ersetzt weder eine Steuersoftware noch eine Steuerberatung.

## Installation

In Jameica unter "Datei > Einstellungen > Plugins > Repositories" diese Adresse eintragen (sie enthält auch Hibiscus-Auswertung und Hibiscus-Depot):

```
https://toast-kuchen.github.io/hibiscus-auswertung
```

Danach erscheint das Plugin unter "Verfügbare Plugins". Es gibt auch eine eigene Adresse nur für dieses Plugin: `https://toast-kuchen.github.io/hibiscus-steuer`. Voraussetzung: Jameica 2.12 oder neuer mit Hibiscus 2.12 oder neuer.

Updates: Jameica, Plugin-Fenster, Reiter "Updates". Das Plugin ist signiert; beim ersten Mal fragt Jameica nach dem Herausgeber-Zertifikat (Fingerabdruck vergleichen), siehe [docs/SIGNIEREN.md](docs/SIGNIEREN.md).

## Bauen und testen

Das Plugin wird bei jedem Push auf `main` von einer GitHub-Aktion gebaut und über GitHub Pages veröffentlicht (einmalig nötig: Einstellungen > Pages > Source "GitHub Actions"). Lokal:

```
git clone --depth 1 https://github.com/willuhn/jameica.git
git clone --depth 1 https://github.com/willuhn/hibiscus.git
JAMEICA_SRC=../jameica tools/run-tests.sh
JAMEICA_SRC=../jameica HIBISCUS_SRC=../hibiscus VERSION=0.1.0 tools/build-plugin.sh
```

Das Ergebnis liegt in `build/site`. Die Version ergibt sich aus `plugin/VERSION` plus der Laufnummer der Aktion.

## Regeln für dieses Repository

- Es ist öffentlich: nur Code und **erfundene** Beispieldaten, nie echte Konto-, Kategorie-, Betrags- oder Steuerdaten.
- Java-Quelltexte nur ASCII (Umlaute als `\uXXXX`); `tools/run-tests.sh` prüft das.
- Der private Signierschlüssel kommt nie ins Repository (`signing/*.key` steht in `.gitignore`).

Lizenz: GPL v2.
