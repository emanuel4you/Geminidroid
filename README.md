# Geminidroid

**Geminidroid** is an Android application designed to seamlessly interface with **Dreambox** set-top boxes running Enigma2 / Gemini Project. It provides automatic network discovery, file sharing, remote control functionality, and device management.

---

## ✨ Key Features

* 📡 **Automatic Device Discovery (NSD/Zeroconf):** Automatically scans your local Wi-Fi network for available Dreambox set-top boxes using Network Service Discovery (`_gemini._tcp.`).
* 📤 **File & Content Sharing:** Share single or multiple files (images, videos, audio tracks, PDFs) and URLs directly from any Android app's share menu to your Dreambox.
* 🕹️ **Virtual Remote Control:** Full-featured soft D-Pad remote control supporting:
  * Directional navigation (Up, Down, Left, Right, OK / Select)
  * Dedicated function buttons (Power, Mute, Play/Pause, Exit)
  * Enigma2 Color Buttons (Red, Green, Yellow, Blue)
  * Volume control slider and real-time playback state updates
  * Custom button keymaps fetched dynamically from the receiver (`getKeymap`)
* 🎤 **Voice Commands & Soft Keyboard:** Send text or voice commands directly to your Dreambox via Android Speech Recognition and an integrated soft keyboard.
* ⚙️ **Custom Receiver Management:** Manually add, edit, or delete Dreambox receivers by IP, DNS, or hostname, and set a primary target receiver.

---

## 🛠️ Tech Stack & Architecture

* **Language:** Kotlin
* **Architecture:** MVVM (ViewModel, LiveData, Repository)
* **Local Persistence:** Room Database
* **Networking:** Retrofit 2, OkHttp 3, Gson
* **Discovery:** Android Network Service Discovery (NSD)
* **UI Components:** ViewBinding, Material Components, RecyclerView, SwipeRefreshLayout

---

## 📋 Requirements

* **Android Device:** Android 4.4 (KitKat / API 19) or higher
* **Receiver:** Dreambox / Enigma2 set-top box connected to the same local network

---

## 🚀 Building & Installation

1. **Clone the Repository:**
   ```bash
   git clone https://github.com/emanuel4you/Geminidroid.git
   cd Geminidroid
   ```

2. **Build with Gradle:**
   Using Java 11 JDK:
   ```bash
   JAVA_HOME=/path/to/jdk-11 ./gradlew assembleDebug
   ```

3. **Install on Device:**
   ```bash
   adb install app/build/outputs/apk/debug/geminidroid_2.0.0-debug.apk
   ```

---

## 📄 License

Distributed under the MIT License. See `LICENSE` for more information.
