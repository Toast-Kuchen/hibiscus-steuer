#!/usr/bin/env bash
# Fuehrt die Tests aus, die ohne laufendes Jameica auskommen (Geruest-Pruefung, erfundene Daten).
# Braucht nur ein JDK. JAMEICA_SRC und HIBISCUS_SRC werden hier (noch) nicht gebraucht; sobald das Plugin
# Datenbank- oder HBCI-Klassen testet, kommen sie wie im Schwester-Plugin hibiscus-depot dazu.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="$ROOT/build/test-classes"
rm -rf "$OUT"; mkdir -p "$OUT"

javac -nowarn -encoding ISO-8859-1 --release 11 -d "$OUT" \
  "$ROOT/test/hibiscus/steuer/HuelleTest.java"

java -cp "$OUT" hibiscus.steuer.HuelleTest "$ROOT"
