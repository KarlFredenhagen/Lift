# Stütz

Minimaler Liegestütz-Zähler für Android.

![Vorschau](docs/preview.png)

- **+ / +5 / +10 / −** – Liegestütze von heute zählen
- Die große Zahl startet jeden Tag bei 0, jeder Tag wird gespeichert
- Die Island oben zeigt die Summe für den aktuellen **Monat | Jahr**

## Installieren

[`Stuetz.apk`](Stuetz.apk) aufs Handy laden und öffnen (Installation aus unbekannten Quellen erlauben). Android 8.0+.

## Selbst bauen

Kein Gradle nötig, nur die Android-Build-Tools:

```sh
sudo apt-get install aapt apksigner zipalign android-sdk-platform-23 dalvik-exchange
./build.sh   # erzeugt Stuetz.apk
```

Für ein Update `VERSION_CODE` erhöhen, z. B. `VERSION_CODE=2 VERSION_NAME=1.1 ./build.sh`.
Signiert wird mit `keystore/stuetz.jks` – denselben Schlüssel behalten, sonst lässt sich die App nicht über die alte Version installieren.
