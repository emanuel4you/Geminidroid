# 🛰️ Geminidroid

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg)](https://kotlinlang.org/)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-19%20%28KitKat%29-blue.svg)](https://developer.android.com)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**Geminidroid** ist eine Android-Anwendung zur nahtlosen Steuerung und Interaktion mit **Dreambox** Set-Top-Boxen (Enigma2 / Gemini Project). Die App ermöglicht die automatische Geräte-Erkennung im Netzwerk, direkte Dateifreigabe über das Android-Teilen-Menü und eine virtuelle Fernbedienung.

---

## ✨ Hauptfunktionen

| Funktion | Beschreibung |
| :--- | :--- |
| 📡 **Automatische Erkennung** | Findet Dreambox-Receiver im lokalen WLAN-Netzwerk automatisch via **NSD** (Network Service Discovery / `_gemini._tcp.`). |
| 📤 **Datei- & Link-Freigabe** | Dateien (Bilder, Videos, Musik, PDFs) oder Web-Links direkt über das Android-Teilen-Menü an die Dreambox senden. |
| 🕹️ **Virtuelle Fernbedienung** | Vollständiges Soft-DPAD mit Navigation, Lautstärkeregler, Farbtasten (Rot, Grün, Gelb, Blau) und Wiedergabesteuerung. |
| 🎤 **Sprachsteuerung & Tastatur** | Texte oder Sprachbefehle per Android-Spracherkennung direkt an den Receiver übertragen. |
| ⚙️ **Receiver-Verwaltung** | Manuelles Hinzufügen, Bearbeiten und Verwalten mehrerer Dreamboxen (IP, Hostname, DNS, Port, Ziel-Receiver). |

---

## 🏗️ Architektur & Technologie-Stack

Geminidroid ist nach modernen Android-Architekturstandards aufgebaut:

* **Sprache:** Kotlin 1.5+
* **Architektur:** MVVM (*Model-View-ViewModel*) mit Repository-Muster
* **Datenbank:** Room Database (Lokale Speicherung von Receiver-Profilen)
* **Netzwerk:** Retrofit 2, OkHttp 3 (Chunked File Uploads & REST-Kommunikation)
* **Netzwerk-Erkennung:** Android Network Service Discovery (NSD / mDNS)
* **UI & Components:** ViewBinding, Material Components, RecyclerView, SwipeRefreshLayout

---

## 📱 Screenshots & Bedienung

* **Hauptansicht:** Automatisch gefundene & gespeicherte Dreambox-Receiver mit Swipe-to-Refresh.
* **Fernbedienung (`RemoteActivity`):** D-Pad Steuerung, Farbknöpfe, Lautstärkeregler & Sprachassistent.
* **Datei-Upload:** Fortschrittsanzeige in der Statusleiste mit Benachrichtigungen bei Fertigstellung.

---

## 🚀 Bauen & Installieren

### Voraussetzungen
* Android Studio / JDK 11
* Android-Gerät oder Emulator (ab Android 4.4 / API 19)

### Bauen über die Kommandozeile
```bash
# Repository klonen
git clone https://github.com/emanuel4you/Geminidroid.git
cd Geminidroid

# Debug APK erstellen
JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64 ./gradlew assembleDebug
```

### Installation auf dem Gerät
```bash
adb install app/build/outputs/apk/debug/geminidroid_2.0.0-debug.apk
```

---

## 📝 Lizenz

Dieses Projekt steht unter der [MIT Lizenz](LICENSE).
