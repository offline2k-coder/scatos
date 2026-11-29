# 🐾 ScatOS — Offline-Feldschlüssel für Tierspuren

Ein komplett **offline** lauffähiges Nachschlagewerk für **Trittsiegel, Losung,
Vogel-Flugbilder und weitere Feldzeichen** — für **Europa, Alpen, Skandinavien
und Nordamerika**. Schematische Zeichnungen im Terminal-Look, zweisprachige
Suche, GPS-Regionserkennung. Läuft als schlanke Android-App (WebView) — **kein
Netz, keine Datensammlung**.

<p align="center"><img src="docs/screenshot.png" width="300" alt="Scat Screenshot"></p>

## Features
- **4 Zeichen-Typen:** Trittsiegel · Losung · Flugbild · Zeichen (Nagen, Fraß, Gewölle, Baue, Suhlen, Lager, Erdhügel …)
- **4 Regionen** mit region-spezifischen Arten: 🦊 Europa · 🐐 Alpen · 🦌 Skandinavien · 🐻 Nordamerika
- **Schematische SVG-Piktogramme** statt Fotos — im Feld klarer, winzig, bei jedem Zoom scharf, Theme-fähig
- **Suche** zweisprachig (DE/EN) & umlauttolerant (`bär` = `baer` = `bear`)
- **Größen-Filter** + Faustregeln mit dem Smartphone als Maßstab
- **GPS-Regionserkennung** (opt-in, offline — die Position verlässt das Gerät nie)
- **Dark / White** — Standard ist OLED-sparsames Schwarz; White auf Knopfdruck für pralle Sonne
- **Voll offline:** keine `INTERNET`-Berechtigung, keine Telemetrie, kein Hintergrunddienst

## Bauen
```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
Benötigt Android SDK (compileSdk 35) + JDK 17 — oder das Projekt einfach in **Android Studio** öffnen und ausführen.

## Inhalt anpassen
Die gesamte App ist eine **einzelne, self-contained** Datei:
`app/src/main/assets/index.html` (HTML + CSS + JS + SVG-Piktogramme, keine externen Abhängigkeiten). Ändern → neu bauen.

## Datenschutz
Kein Netzwerkzugriff (keine `INTERNET`-Permission, keine Analytics). Der optionale
Standort (`ACCESS_FINE_LOCATION`) wird **nur beim Antippen von „📍"** zur Regionswahl
abgefragt; die Koordinaten werden lokal verarbeitet und **nicht gespeichert oder gesendet**.

## Hinweis
Schematische Bestimmungshilfe — **keine sichere Artbestimmung**. Im Feld immer mehrere
Merkmale kombinieren (Größe mit Maßstab, Inhalt, Fundort). Kot nie mit bloßen Händen
anfassen (Fuchsbandwurm).

## Lizenz
[MIT](LICENSE)
