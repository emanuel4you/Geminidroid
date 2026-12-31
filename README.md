# 🛰️ Geminidroid

[![Android](https://img.shields.io/badge/Platform-Android%20%7C%20Android%20TV-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg)](https://kotlinlang.org/)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-19%20%28KitKat%29-blue.svg)](https://developer.android.com)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**Geminidroid** ist eine Android-Anwendung zur nahtlosen Steuerung und Interaktion mit **Dreambox** Set-Top-Boxen (Enigma2 / Gemini Project). Die App ermöglicht die automatische Geräte-Erkennung im Netzwerk, direkte Dateifreigabe über das Android-Teilen-Menü und eine virtuelle Fernbedienung. Sie unterstützt Smartphones, Tablets und Android TV.

[Deutsch](#-hauptfunktionen-deutsch) | [English](#-english-overview) | [Download APK](#-download-apk-smartphones-tablets--android-tv) | [iOS / Apple Info](#-plattform-kompatibilit%C3%A4t--ios--apple-iphone)

---

## 📱 Plattform-Kompatibilität & iOS / Apple iPhone

| Plattform | Unterstützt? | Hinweistext |
| :--- | :---: | :--- |
| 🤖 **Android (Smartphones & Tablets)** | ✅ **Ja** | Vollständig unterstützt (ab Android 4.4 / KitKat bis Android 15+). |
| 📺 **Android TV / Google TV** | ✅ **Ja** | Vollständig unterstützt (Steuerung ohne Touchscreen). |
| 🍎 **Apple iOS (iPhone / iPad)** | ❌ **Nein** | Geminidroid ist eine reine Android-App. Android APKs können nicht auf iOS ausgeführt werden. |

### ℹ️ Hinweis zu Apple iOS (Deutsch)
Geminidroid ist eine native Android-Anwendung (geschrieben in Kotlin für die Android-Plattform). **Android APK-Dateien (`.apk`) sind technisch nicht mit Apple iPhones (`.ipa`) kompatibel.**

### ℹ️ Note regarding Apple iOS (English)
Geminidroid is a native Android application built in Kotlin. **Android APK files (`.apk`) cannot be installed or executed on Apple iOS / iPhones (`.ipa`).**

---

## 📦 Download APK (Smartphones, Tablets & Android TV)

Pre-built APKs are automatically compiled via GitHub Actions for both old and new Android devices, as well as Android TV / Google TV.

### 📥 APK Herunterladen (Deutsch)
1. Gehe im GitHub-Repository oben auf den Reiter **[Actions](../../actions)**.
2. Wähle den obersten (neuesten) erfolgreich ausgeführten Workflow-Lauf aus.
3. Scrolle ganz nach unten zum Bereich **Artifacts** und klicke auf **`Geminidroid-APKs`**, um die gepackte APK herunterzuladen.
4. Entpacke die ZIP-Datei und installiere die `.apk` auf deinem Smartphone, Tablet oder deiner Android TV Box.

---

### 📥 How to Download Pre-built APK (English)
1. Open the **[Actions](../../actions)** tab at the top of this GitHub repository.
2. Click on the latest successful workflow run.
3. Scroll down to the **Artifacts** section at the bottom and click on **`Geminidroid-APKs`** to download the ZIP package.
4. Extract the ZIP archive and install the `.apk` on your smartphone, tablet, or Android TV box.

---

## 🌍 English Overview

**Geminidroid** is an Android application designed to control and interface with **Dreambox** set-top boxes (Enigma2 / Gemini Project). Works on smartphones, tablets, and Android TV.

### ✨ Features (English)
* 📡 **Automatic Device Discovery:** Scans the local Wi-Fi network for Dreambox receivers via **NSD** (`_gemini._tcp.`).
* 📤 **File & Content Sharing:** Send media files (photos, videos, audio, PDFs) or web URLs directly from Android's native share menu to your Dreambox.
* 🕹️ **Virtual Remote Control:** Full Soft D-Pad interface with direction controls, volume slider, color buttons (Red, Green, Yellow, Blue), and playback control.
* 🎤 **Voice Commands & Keyboard Input:** Send text and voice commands using Android Speech Recognition.
* ⚙️ **Receiver Management:** Add, edit, and manage multiple receivers (IP, Hostname, DNS, Port, Target box) backed by Room DB.
* 📺 **Android TV Support:** Fully compatible with Android TV / Google TV devices without requiring touchscreen capabilities.

---

## ✨ Hauptfunktionen (Deutsch)

| Funktion | Beschreibung |
| :--- | :--- |
| 📡 **Automatische Erkennung** | Findet Dreambox-Receiver im lokalen WLAN-Netzwerk automatisch via **NSD** (Network Service Discovery / `_gemini._tcp.`). |
| 📤 **Datei- & Link-Freigabe** | Dateien (Bilder, Videos, Musik, PDFs) oder Web-Links direkt über das Android-Teilen-Menü an die Dreambox senden. |
| 🕹️ **Virtuelle Fernbedienung** | Vollständiges Soft-DPAD mit Navigation, Lautstärkeregler, Farbtasten (Rot, Grün, Gelb, Blau) und Wiedergabesteuerung. |
| 🎤 **Sprachsteuerung & Tastatur** | Texte oder Sprachbefehle per Android-Spracherkennung direkt an den Receiver übertragen. |
| ⚙️ **Receiver-Verwaltung** | Manuelles Hinzufügen, Bearbeiten und Verwalten mehrerer Dreamboxen (IP, Hostname, DNS, Port, Ziel-Receiver). |
| 📺 **Android TV Unterstützung** | Auf Android TV & Google TV Boxen nutzbar (Touchscreen nicht erforderlich). |

---

## 🏗️ Architektur & Technologie-Stack / Tech Stack

* **Sprache / Language:** Kotlin 1.5+
* **Architektur / Architecture:** MVVM (*Model-View-ViewModel*) mit Repository-Muster
* **Datenbank / Database:** Room Database (Lokale Speicherung von Receiver-Profilen)
* **Netzwerk / Networking:** Retrofit 2, OkHttp 3 (Chunked File Uploads & REST-Kommunikation)
* **Netzwerk-Erkennung / Discovery:** Android Network Service Discovery (NSD / mDNS)
* **UI & Components:** ViewBinding, Material Components, RecyclerView, SwipeRefreshLayout

---

## 📱 Screenshots & Bedienung / Usage

* **Hauptansicht / Main Screen:** Automatisch gefundene & gespeicherte Dreambox-Receiver mit Swipe-to-Refresh.
* **Fernbedienung / Remote (`RemoteActivity`):** D-Pad Steuerung, Farbknöpfe, Lautstärkeregler & Sprachassistent.
* **Datei-Upload / Upload:** Fortschrittsanzeige in der Statusleiste mit Benachrichtigungen bei Fertigstellung.

---

## 🚀 Bauen & Installieren / Build & Install

### Voraussetzungen / Prerequisites
* Android Studio / JDK 11
* Android-Gerät oder Emulator (ab Android 4.4 / API 19+)

### Bauen über die Kommandozeile / Building from CLI
```bash
# Repository klonen / Clone repository
git clone https://github.com/emanuel4you/Geminidroid.git
cd Geminidroid

# Debug APK erstellen / Build Debug APK
JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64 ./gradlew assembleDebug
```

### Installation auf dem Gerät / Install on Device
```bash
adb install app/build/outputs/apk/debug/geminidroid_2.0.0-debug.apk
```

---

## 📝 Lizenz / License

Dieses Projekt steht unter der [MIT Lizenz](LICENSE) / Distributed under the MIT License.
