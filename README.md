# Hibiscus-Steuer

Plugin für [Hibiscus](https://www.willuhn.de/products/hibiscus/) (Jameica). **Stand: Hülle, noch ohne Funktion.** Es gibt den Menüpunkt "Steuer" mit einer Platzhalterseite; die eigentliche Auswertung kommt schrittweise (siehe [docs/KONZEPT.md](docs/KONZEPT.md)).

Geplant: Jede Hibiscus-Kategorie wird einmal einem Steuerposten zugeordnet. Das Plugin summiert die Buchungen eines Jahres je Posten und gibt Zeilen aus, die man in eine Steuersoftware übernehmen kann; die Einzelbuchungen dienen als Nachweis. Das Plugin liest nur, es ändert keine Buchungen. Es ersetzt weder eine Steuersoftware noch eine Steuerberatung.

## Installation

In Jameica unter "Datei > Einstellungen > Plugins > Repositories" diese Adresse eintragen (sie enthält auch Hibiscus-Auswertung und Hibiscus-Depot):

```
https://toast-kuchen.github.io/hibiscus-auswertung
```

Danach erscheint das Plugin unter "Verfügbare Plugins". Es gibt auch eine eigene Adresse nur für dieses Plugin: `https://toast-kuchen.github.io/hibiscus-steuer`. Voraussetzung: Jameica 2.12 oder neuer mit Hibiscus 2.12 oder neuer.

Updates: Jameica, Plugin-Fenster, Reiter "Updates". Solange die Plugins nicht signiert sind, fragt Jameica wegen des fehlenden Herausgeber-Zertifikats nach; siehe [docs/SIGNIEREN.md](docs/SIGNIEREN.md).

## Bauen und testen

Das Plugin wird bei jedem Push auf `main` von einer GitHub-Aktion gebaut und über GitHub Pages veröffentlicht (einmalig nötig: Einstellungen > Pages > Source "GitHub Actions"). Lokal:

```
git clone --depth 1 https://github.com/willuhn/jameica.git
git clone --depth 1 https://github.com/willuhn/hibiscus.git
tools/run-tests.sh
JAMEICA_SRC=../jameica HIBISCUS_SRC=../hibiscus VERSION=0.1.0 tools/build-plugin.sh
```

Das Ergebnis liegt in `build/site`. Die Version ergibt sich aus `plugin/VERSION` plus der Laufnummer der Aktion.

## Regeln für dieses Repository

- Es ist öffentlich: nur Code und **erfundene** Beispieldaten, nie echte Konto-, Kategorie-, Betrags- oder Steuerdaten.
- Java-Quelltexte nur ASCII (Umlaute als `\uXXXX`); `tools/run-tests.sh` prüft das.
- Der private Signierschlüssel kommt nie ins Repository (`signing/*.key` steht in `.gitignore`).

Lizenz: GPL v2.
