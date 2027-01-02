# 🛰️ Geminidroid

[![Android](https://img.shields.io/badge/Platform-Android%20%7C%20Android%20TV-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg)](https://kotlinlang.org/)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-19%20%28KitKat%29-blue.svg)](https://developer.android.com)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**Geminidroid** ist eine Android-Anwendung zur Steuerung von **Dreambox** Set-Top-Boxen (Enigma2 / Gemini Project). Sie unterstützt Smartphones, Tablets und Android TV.

[Deutsch](#-hauptfunktionen-deutsch) | [English](#-english-overview) | [Download APK](#-download-apk-smartphones-tablets--android-tv) | [iOS / Apple Info](#-plattform-kompatibilit%C3%A4t--ios--apple-iphone)

---

## 📱 Plattform-Kompatibilität & iOS / Apple iPhone

| Plattform | Unterstützt? | Hinweistext |
| :--- | :---: | :--- |
| 🤖 **Android (Smartphones & Tablets)** | ✅ **Ja** | Vollständig unterstützt (ab Android 4.4 / KitKat bis Android 15+). |
| 📺 **Android TV / Google TV** | ✅ **Ja** | Vollständig unterstützt (Steuerung ohne Touchscreen). |
| 🍎 **Apple iOS (iPhone / iPad)** | ❌ **Nicht verfügbar** | Es gibt derzeit keine installierbare oder veröffentlichte iOS-Version. |

### Hinweis zu Apple iOS

Geminidroid kann derzeit nicht auf iPhone oder iPad installiert werden. Es gibt keinen iOS-Build über TestFlight oder den App Store. Der Android-Download (APK) funktioniert nicht auf iOS.

---

## 📦 Download APK (Smartphones, Tablets & Android TV)

**[⬇️ APK herunterladen – neueste Version (GitHub Releases)](../../releases/latest)**

Die APK wird von GitHub Actions gebaut und beim Veröffentlichen eines Releases automatisch angehängt. Wenn noch kein Release verfügbar ist, kannst du die aktuelle Test-APK über den [Android-Build in GitHub Actions](../../actions/workflows/android.yml?query=branch%3Amain) herunterladen: den letzten erfolgreichen Lauf öffnen und unter **Artifacts** `Geminidroid-Android-APK` laden.

### 📥 APK Herunterladen (Deutsch)
1. Öffne **[neueste Version herunterladen](../../releases/latest)** und lade `Geminidroid.apk` herunter. Falls noch kein Release vorhanden ist, nutze den oben verlinkten erfolgreichen Android-Build und lade `Geminidroid-Android-APK` unter **Artifacts** herunter.
2. Öffne die APK auf deinem Android-Gerät. Falls Android nachfragt, erlaube deinem Browser oder Dateimanager einmalig die Installation unbekannter Apps.
3. Bestätige **Installieren**.

---

### 📥 How to Download Pre-built APK (English)
1. Open **[the latest release](../../releases/latest)** and download `Geminidroid.apk`. If no release is available yet, use the successful Android build linked above and download `Geminidroid-Android-APK` under **Artifacts**.
2. Open the APK on your Android device. If prompted, allow your browser or file manager to install unknown apps.
3. Confirm **Install**.

Until release signing is configured, the download is signed with GitHub's temporary debug key. Android may require uninstalling an older test build before installing a newer one. To enable signed updates, maintainers must add `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD` as repository Actions secrets. Keep a secure backup of the keystore; never commit it.

---

## 🌍 English Overview

**Geminidroid** is an Android application to control **Dreambox** set-top boxes (Enigma2 / Gemini Project). It supports phones, tablets, and Android TV.

### ✨ Features (English)
* 📡 **Automatic Device Discovery:** Scans the local Wi-Fi network for Dreambox receivers via **NSD** (`_geminireceive._tcp.`).
* 📤 **File & Content Sharing:** Send media files (photos, videos, audio, PDFs) or web URLs directly from Android's native share menu to your Dreambox.
* 🕹️ **Virtual Remote Control:** Full Soft D-Pad interface with direction controls, volume slider, color buttons (Red, Green, Yellow, Blue), and playback control.
* 🎤 **Voice Commands & Keyboard Input:** Send text and voice commands using Android Speech Recognition.
* ⚙️ **Receiver Management:** Add, edit, and manage multiple receivers (IP, Hostname, DNS, Port, Target box) backed by Room DB.
* 📺 **Android TV Support:** Fully compatible with Android TV / Google TV devices without requiring touchscreen capabilities.

---

## ✨ Hauptfunktionen (Deutsch)

| Funktion | Beschreibung |
| :--- | :--- |
| 📡 **Automatische Erkennung** | Findet Dreambox-Receiver im lokalen WLAN-Netzwerk automatisch via **NSD** (Network Service Discovery / `_geminireceive._tcp.`). |
| 📤 **Datei- & Link-Freigabe** | Dateien (Bilder, Videos, Musik, PDFs) oder Web-Links direkt über das Android-Teilen-Menü an die Dreambox senden. |
| 🕹️ **Virtuelle Fernbedienung** | Vollständiges Soft-DPAD mit Navigation, Lautstärkeregler, Farbtasten (Rot, Grün, Gelb, Blau) und Wiedergabesteuerung. |
| 🎤 **Sprachsteuerung & Tastatur** | Texte oder Sprachbefehle per Android-Spracherkennung direkt an den Receiver übertragen. |
| ⚙️ **Receiver-Verwaltung** | Manuelles Hinzufügen, Bearbeiten und Verwalten mehrerer Dreamboxen (IP, Hostname, DNS, Port, Ziel-Receiver). |
| 📺 **Android TV Unterstützung** | Auf Android TV & Google TV Boxen nutzbar (Touchscreen nicht erforderlich). |
| 🍎 **iOS** | Derzeit nicht verfügbar; es gibt keine installierbare iPhone- oder iPad-Version. |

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

### Signierte Release-Updates / Signed release updates

Ohne Signierungs-Secrets erstellt GitHub Actions eine installierbare Test-APK mit einem temporären Debug-Schlüssel. Android kann vor einem späteren Update die Deinstallation des älteren Test-Builds verlangen.

Für signierte Updates einen Release-Schlüssel mit `keytool` erzeugen, sicher sichern und **nicht** ins Repository hochladen:

```bash
keytool -genkeypair -v -keystore geminidroid-release.jks \
  -alias geminidroid -keyalg RSA -keysize 2048 -validity 10000
base64 -w 0 geminidroid-release.jks
```

Den Base64-Text sowie Keystore-Passwort, Alias und Schlüssel-Passwort als Repository-Secrets `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` und `ANDROID_KEY_PASSWORD` unter **Settings → Secrets and variables → Actions** hinterlegen. Die APK in Releases wird dann mit diesem Schlüssel signiert.

### Installation auf dem Gerät / Install on Device
```bash
adb install app/build/outputs/apk/debug/geminidroid_2.0.0-debug.apk
```

---

## 📝 Lizenz / License

Dieses Projekt steht unter der [MIT Lizenz](LICENSE) / Distributed under the MIT License.
