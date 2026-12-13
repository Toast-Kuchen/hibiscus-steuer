# Konzept Hibiscus-Steuer

Stand: Hülle (Version 0.1). Dieses Dokument hält fest, was gewollt ist und was noch offen ist. Es enthält keine echten Daten.

## Ziel

Aus den Umsätzen, die Hibiscus ohnehin hat, Jahressummen je Steuerposten bilden, in einer Form, die sich in eine Steuersoftware übernehmen lässt. Das Plugin ist ein Rechenhelfer, keine Steuerberatung: Welcher Posten steuerlich wohin gehört, entscheidet der Nutzer.

## Entschieden

- **Eigenes Plugin, eigener Menüpunkt "Steuer"**, eigenes Repository; erscheint in derselben Jameica-Repository-Adresse wie Hibiscus-Auswertung und Hibiscus-Depot.
- **Nur lesen.** Keine Buchung wird angelegt oder geändert.
- **Zuordnung über die Kategorie.** Jede Hibiscus-Kategorie bekommt einmal einen Steuerposten; Unterkategorien erben vom Elternknoten, solange sie keine eigene Zuordnung haben.
- **Posten sind frei definierbar**, mit einer Rubrik zum Gruppieren. Das Plugin enthält keine Formularzeilen oder Steuerregeln fest im Code, weil sich Formulare jedes Jahr ändern.
- **Ausgabe als Zeilen zum Übernehmen** (Bezeichnung mit Summe, kopierbar). Ein Doppelklick auf eine Zeile soll die zugrunde liegenden Einzelbuchungen zeigen, damit sich jede Summe prüfen lässt.
- **Speicher:** eigene Tabellen (Präfix `hibsteuer_`) in der Hibiscus-Datenbank, keine eigene Datei, portables SQL wie im Depot-Plugin.
- **Keine Kosten, keine KI-Anbindung**, nur gewöhnlicher Code.

## Geplante Bereiche (Reihenfolge)

1. **Absetzbares aus Buchungen** (zum Beispiel Spenden, Versicherungen, Werbungskosten, Handwerkerleistungen): Jahressumme je Posten.
2. **Vermietung:** Einnahmen und Ausgaben je Objekt.
3. **Handel über Interactive Brokers** (Trades, Optionen, Dividenden, Quellensteuer): eigenes Kapitel, braucht zusätzliche Flex-Abschnitte. Die Daten sollen das Depot-Plugin holen (dort liegt der Zugang), das Steuer-Plugin liest sie nur, so wie das Cockpit die Depotstände liest. Die steuerliche Behandlung muss vorher mit aktuellen Regeln geprüft werden.

## Offen

- Genaues Format der Ausgabezeilen (Bezeichnung, Betrag, Reihenfolge).
- Wie Objekte bei der Vermietung abgebildet werden: ein Konto je Objekt, Kategorien je Objekt oder gemischt (entscheidet, ob die Kategorie als Schlüssel reicht oder "Konto plus Kategorie" nötig ist).
- Mehrere Hibiscus-Umgebungen mit getrennten Datenbanken: Auswertung je Umgebung oder Summen über alle.
- Posten ohne Buchung (zum Beispiel Abschreibungen, Abrechnungen): feste Jahreswerte von Hand je Steuerjahr.
- Jahreswechsel: Buchungsdatum oder Wertstellung als Stichtag (Schalter); die steuerliche Regel dazu klärt der Nutzer.

## Technik (Vorgaben aus den Schwester-Plugins)

- Plugin-Anbindung ohne Eingriff in Hibiscus; Zugriff auf die Datenbank über `Settings.getDBService()`.
- Rechenschicht ohne Oberfläche, damit sie mit H2 und erfundenen Daten testbar ist (`tools/run-tests.sh`).
- Java-Quellen nur ASCII; Tests nur mit erfundenen Daten.
