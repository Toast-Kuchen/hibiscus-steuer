# Signierte Updates (für alle drei Plugins)

Ziel: Jameica soll Updates nur annehmen, die mit **deinem** privaten Schlüssel signiert sind. Wer nur das Repository, die GitHub-Seite oder die Datei austauscht, kann keine gültige Signatur erzeugen; Jameica lehnt die Datei ab. Eine Prüfsumme (MD5, SHA) neben der Datei hätte das nicht geleistet, denn wer die Datei tauscht, tauscht die Prüfsumme mit.

Ein Schlüsselpaar genügt für **hibiscus-auswertung**, **hibiscus-depot** und **hibiscus-steuer**.

## Wie es funktioniert

- Der Build (`tools/build-plugin.sh`) signiert die ZIP-Datei (SHA1withRSA, so erwartet es Jameica) und legt die Signatur als `<Plugin>.zip.sha1` daneben. Das öffentliche Zertifikat steht unter `certificate.pem` auf der Seite des Repositorys, das Repository verweist in `repository.xml` darauf.
- Jameica fragt beim ersten Mal, ob es dem Zertifikat vertraut (Fingerabdruck vergleichen). Danach prüft es jedes Update gegen dieses Zertifikat und bricht bei ungültiger Signatur ab. Automatische Updates ohne Signatur lehnt es ganz ab.
- Der private Schlüssel liegt nur als GitHub-Secret `PLUGIN_SIGNING_KEY` in den drei Repositories (und als Sicherung bei dir). Er steht in keiner Datei und nie im Chat.
- Geprüft: Signatur und Prüfklasse von Jameica (`de.willuhn.security.Signature`) mit einem Wegwerf-Schlüssel getestet; eine veränderte, eine verlängerte Datei und ein fremdes Zertifikat werden abgelehnt.

## Einrichtung (einmalig)

1. **Schlüssel erzeugen** (am eigenen Rechner, unter Windows in "Git Bash"; `openssl` ist dabei):

   ```
   mkdir -p ~/plugin-signatur/tools && cd ~/plugin-signatur
   curl -sSL -o tools/create-signing-key.sh https://raw.githubusercontent.com/Toast-Kuchen/hibiscus-steuer/main/tools/create-signing-key.sh
   bash tools/create-signing-key.sh
   ```

   Ergebnis: `signing/private.key` (geheim) und `signing/certificate.pem` (öffentlich). Den Fingerabdruck notieren.
2. **Privaten Schlüssel als Secret hinterlegen**, in **allen drei** Repositories: Einstellungen → Secrets and variables → Actions → New repository secret. Name `PLUGIN_SIGNING_KEY`, Wert: der ganze Inhalt von `signing/private.key` (mit den Zeilen BEGIN und END). Danach `private.key` im Passwortmanager sichern.
3. **Zertifikat einchecken**: `signing/certificate.pem` (öffentlich) kommt in alle drei Repositories nach `signing/certificate.pem`. Beim nächsten Push signiert die GitHub-Aktion.
4. **Depot und Steuer im Cockpit-Repository verknüpfen**: In `hibiscus-auswertung/tools/weitere-plugins.txt` hinter jeder der beiden Zeilen die Zertifikat-URL ergänzen (`https://toast-kuchen.github.io/hibiscus-depot/certificate.pem` und `https://toast-kuchen.github.io/hibiscus-steuer/certificate.pem`), erst wenn das jeweilige Plugin bereits signiert veröffentlicht ist. Eine Zertifikat-URL, die es nicht gibt (404), macht die Gruppe in Jameica unbrauchbar.
5. **In Jameica** beim nächsten Update das Zertifikat bestätigen (Fingerabdruck vergleichen).

## Sicherung des GitHub-Kontos

Die Signatur schützt vor Änderungen an Dateien und Pages, nicht davor, dass jemand dein GitHub-Konto übernimmt (die Aktion könnte dann signieren). Deshalb: Passkey oder 2FA, Schutz für `main` (kein Force-Push, kein Löschen) und Aktionen nur aus dem eigenen Repository.

## Schlüssel verloren oder offengelegt

Neues Schlüsselpaar erzeugen, Secret und `signing/certificate.pem` in allen drei Repositories ersetzen, in Jameica dem neuen Zertifikat einmal vertrauen. Das Zertifikat gilt 10 Jahre.
