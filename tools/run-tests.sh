#!/usr/bin/env bash
# Fuehrt die Tests aus, die ohne laufendes Jameica auskommen (Geruest-Pruefung, Speicher und Kategorie-Logik mit
# erfundenen Daten). Braucht ein JDK und JAMEICA_SRC (nur wegen der H2-Datenbank fuer den Speichertest).
#
# Benoetigt:
#   JAMEICA_SRC   Ordner mit dem Quellcode von https://github.com/willuhn/jameica
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
: "${JAMEICA_SRC:?JAMEICA_SRC fehlt}"

H2="$(find "$JAMEICA_SRC/lib" -name 'h2-*.jar' | head -n 1)"
[ -n "$H2" ] || { echo "h2-*.jar nicht gefunden"; exit 1; }

OUT="$ROOT/build/test-classes"
rm -rf "$OUT"; mkdir -p "$OUT"

M="$ROOT/plugin/src/hibiscus/steuer"
javac -nowarn -encoding ISO-8859-1 --release 11 -cp "$H2" -d "$OUT" \
  "$M/model/Kat.java" \
  "$M/model/Posten.java" \
  "$M/model/PostenStart.java" \
  "$M/model/KategorieKnoten.java" \
  "$M/model/Ansicht.java" \
  "$M/store/SqlZugriff.java" \
  "$M/store/KategorieQuelle.java" \
  "$M/store/EinleseErgebnis.java" \
  "$M/store/SteuerSpeicher.java" \
  "$ROOT/test/hibiscus/steuer/HuelleTest.java" \
  "$ROOT/test/hibiscus/steuer/store/SteuerSpeicherTest.java" \
  "$M/gui/HilfeText.java" \
  "$ROOT/test/hibiscus/steuer/gui/HilfeTest.java" \
  "$ROOT/test/hibiscus/steuer/gui/HilfeTextTest.java"

java -cp "$OUT:$H2" hibiscus.steuer.HuelleTest "$ROOT"
java -cp "$OUT:$H2" hibiscus.steuer.store.SteuerSpeicherTest
java -cp "$OUT" hibiscus.steuer.gui.HilfeTextTest
java -cp "$OUT:$H2" hibiscus.steuer.gui.HilfeTest "$ROOT/plugin/src/hibiscus/steuer/gui"
