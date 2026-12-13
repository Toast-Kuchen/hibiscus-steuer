# Konzept Hibiscus-Steuer

Stand: Version 0.2 (Kategorien und Posten, noch ohne Summen). Dieses Dokument hält fest, was gewollt ist und was noch offen ist. Es enthält keine echten Daten.

## Ziel

Aus den Umsätzen, die Hibiscus ohnehin hat, Jahressummen je Steuerposten bilden, in einer Form, die sich in eine Steuersoftware übernehmen lässt. Das Plugin ist ein Rechenhelfer, keine Steuerberatung: Welcher Posten steuerlich wohin gehört, entscheidet der Nutzer.

## Entschieden

- **Eigenes Plugin, eigener Menüpunkt "Steuer"**, eigenes Repository; erscheint in derselben Jameica-Repository-Adresse wie Hibiscus-Auswertung und Hibiscus-Depot.
- **Nur lesen.** Keine Buchung wird angelegt oder geändert.
- **Zuordnung über die Kategorie.** Jede Hibiscus-Kategorie bekommt einen Haken "ESt-wirksam" (ja, bewusst nein oder noch offen) und einen Steuerposten; Unterkategorien erben beides vom Elternknoten, solange sie nichts Eigenes haben.
- **Kein zweiter Kategoriebaum.** Der Baum bleibt in Hibiscus. Das Plugin liest ihn beim Öffnen und auf Knopfdruck und speichert nur die Entscheidung je Kategorie (über die Kennung in Hibiscus, damit Umbenennen und Verschieben nichts verlieren). Neue Kategorien sind "offen (neu)", weggefallene werden nur markiert, nie gelöscht.
- **Posten sind frei definierbar**, mit einer Rubrik zum Gruppieren. Das Plugin enthält keine Formularzeilen oder Steuerregeln fest im Code, weil sich Formulare jedes Jahr ändern.
- **Ausgabe als Übersicht zum Kopieren:** Tabelle mit Posten und Summe, per Knopf kopierbar (Tabulator-getrennt, einfügbar in Tabellenkalkulation, Textverarbeitung und Steuersoftware). Kein Import in die Steuersoftware, weil jede Zahl geprüft werden muss. Ein Doppelklick auf eine Summe soll die zugrunde liegenden Einzelbuchungen zeigen.
- **Speicher:** eigene Tabellen (Präfix `hibsteuer_`) in der Hibiscus-Datenbank, keine eigene Datei, portables SQL wie im Depot-Plugin.
- **Keine Kosten, keine KI-Anbindung**, nur gewöhnlicher Code.

## Geplante Bereiche (Reihenfolge)

0. **Kategorien und Posten** (Version 0.2): Baum aus Hibiscus, Haken, Posten, Suche und Filter.
1. **Absetzbares aus Buchungen** (zum Beispiel Spenden, Versicherungen, Werbungskosten, Handwerkerleistungen): Jahressumme je Posten.
2. **Vermietung:** Einnahmen und Ausgaben je Objekt.
3. **Handel über Interactive Brokers** (Trades, Optionen, Dividenden, Quellensteuer): eigenes Kapitel, braucht zusätzliche Flex-Abschnitte. Die Daten sollen das Depot-Plugin holen (dort liegt der Zugang), das Steuer-Plugin liest sie nur, so wie das Cockpit die Depotstände liest. Die steuerliche Behandlung muss vorher mit aktuellen Regeln geprüft werden.

## Offen

- Genaue Spalten der Übersicht (Posten, Rubrik, Summe, Anzahl Buchungen) und Jahreswahl.
- Wie Objekte bei der Vermietung abgebildet werden: ein Konto je Objekt, Kategorien je Objekt oder gemischt (entscheidet, ob die Kategorie als Schlüssel reicht oder "Konto plus Kategorie" nötig ist).
- Mehrere Hibiscus-Umgebungen mit getrennten Datenbanken: Auswertung je Umgebung oder Summen über alle.
- Posten ohne Buchung (zum Beispiel Abschreibungen, Abrechnungen): feste Jahreswerte von Hand je Steuerjahr.
- Jahreswechsel: Buchungsdatum oder Wertstellung als Stichtag (Schalter); die steuerliche Regel dazu klärt der Nutzer.

## Technik (Vorgaben aus den Schwester-Plugins)

- Plugin-Anbindung ohne Eingriff in Hibiscus; Zugriff auf die Datenbank über `Settings.getDBService()`.
- Rechenschicht ohne Oberfläche, damit sie mit H2 und erfundenen Daten testbar ist (`tools/run-tests.sh`).
- Java-Quellen nur ASCII; Tests nur mit erfundenen Daten.
