import SwiftUI
import UniformTypeIdentifiers

struct RemoteView: View {
    @EnvironmentObject private var store: ReceiverStore
    @Environment(\.dismiss) private var dismiss
    let receiver: Receiver

    @StateObject private var voiceRecorder = VoiceCommandRecorder()
    @State private var status = ReceiverStatus()
    @State private var requestError: String?
    @State private var keyboardText = ""
    @State private var showingFilePicker = false
    @State private var uploadProgress: Double?
    @State private var statusTask: Task<Void, Never>?
    @State private var keymap = "eng.kmap"

    private let api = DreamboxAPI()

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 22) {
                    statusCard
                    dpad
                    HStack(spacing: 12) {
                        keyButton("EXIT", key: "174")
                        keyButton(status.muted ? "UNMUTE" : "MUTE", key: "113")
                        keyButton(status.playerState == "play" ? "PAUSE" : "PLAY", key: "164")
                    }
                    HStack(spacing: 12) {
                        colorButton("RED", key: "398", color: .red)
                        colorButton("GREEN", key: "399", color: .green)
                        colorButton("YELLOW", key: "400", color: .yellow)
                        colorButton("BLUE", key: "401", color: .blue)
                    }
                    HStack(spacing: 12) {
                        keyButton("MENU", key: "139")
                        keyButton("AUDIO", key: "392")
                        keyButton("BOUQUET", key: "104")
                        keyButton("PVR", key: "366")
                    }
                    HStack(spacing: 12) {
                        Button {
                            showingFilePicker = true
                        } label: {
                            Label("Datei senden", systemImage: "square.and.arrow.up")
                                .frame(maxWidth: .infinity)
                        }
                        .buttonStyle(.bordered)
                        Button {
                            send("116")
                        } label: {
                            Label("Standby", systemImage: "power")
                                .frame(maxWidth: .infinity)
                        }
                        .buttonStyle(.bordered)
                    }
                    if let uploadProgress {
                        ProgressView(value: uploadProgress) {
                            Text("Datei wird gesendet")
                        }
                    }
                    keyboard
                    Button {
                        toggleVoiceInput()
                    } label: {
                        Label(
                            voiceRecorder.isRecording ? "Befehl beenden" :
                                (voiceRecorder.isRecognizing ? "Befehl wird erkannt …" : "Sprachbefehl"),
                            systemImage: voiceRecorder.isRecording ? "mic.fill" : "mic"
                        )
                        .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.bordered)
                    .disabled(voiceRecorder.isRecognizing && !voiceRecorder.isRecording)
                    if voiceRecorder.isRecording {
                        Text("Höre zu …")
                            .font(.caption)
                            .foregroundStyle(.secondary)
                    }
                }
                .padding()
            }
            .navigationTitle(receiver.name)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("Fertig") { dismiss() }
                }
            }
            .task {
                guard await refreshStatus() else { return }
                do {
                    keymap = try await api.keymap(for: receiver)
                } catch {
                    requestError = error.localizedDescription
                }
                statusTask = Task {
                    while !Task.isCancelled {
                        try? await Task.sleep(for: .seconds(2))
                        if Task.isCancelled { break }
                        if !(await refreshStatus()) { break }
                    }
                }
            }
            .onDisappear {
                statusTask?.cancel()
                voiceRecorder.stop()
            }
            .onChange(of: voiceRecorder.transcript) { transcript in
                guard !transcript.isEmpty else { return }
                Task {
                    do {
                        let language = Locale.current.localizedString(forIdentifier: Locale.current.identifier) ?? "English"
                        try await api.sendVoiceCommand(transcript, language: language, to: receiver)
                    } catch {
                        requestError = error.localizedDescription
                    }
                }
                .onChange(of: voiceRecorder.errorMessage) { message in
                    if let message { requestError = message }
                }
            }
            .fileImporter(
                isPresented: $showingFilePicker,
                allowedContentTypes: [.item],
                allowsMultipleSelection: true,
                onCompletion: handleFileImport
            )
            .alert("Dreambox-Fehler", isPresented: Binding(
                get: { requestError != nil },
                set: { if !$0 { requestError = nil } }
            )) {
                Button("OK", role: .cancel) { requestError = nil }
            } message: {
                Text(requestError ?? "")
            }
        }
    }

    private var statusCard: some View {
        HStack {
            VStack(alignment: .leading, spacing: 5) {
                Text(receiver.host).font(.headline)
                Text("Power: \(status.power)  ·  Player: \(status.playerState)")
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
            Spacer()
            HStack(spacing: 14) {
                Button { send("114") } label: { Image(systemName: "minus.circle.fill") }
                Text("\(status.volume)")
                    .monospacedDigit()
                    .frame(minWidth: 28)
                Button { send("115") } label: { Image(systemName: "plus.circle.fill") }
            }
            .font(.title3)
            .buttonStyle(.plain)
        }
        .padding()
        .background(.thinMaterial, in: RoundedRectangle(cornerRadius: 16))
    }

    private var dpad: some View {
        VStack(spacing: 8) {
            dpadButton("↑", key: "103")
            HStack(spacing: 8) {
                dpadButton("←", key: "105")
                dpadButton("OK", key: "352")
                dpadButton("→", key: "106")
            }
            dpadButton("↓", key: "108")
        }
        .font(.title2.weight(.semibold))
    }

    private var keyboard: some View {
        HStack {
            TextField("Text an Dreambox", text: $keyboardText)
                .textFieldStyle(.roundedBorder)
                .submitLabel(.send)
                .onSubmit(sendText)
            Button(action: sendText) {
                Image(systemName: "paperplane.fill")
            }
            .disabled(keyboardText.isEmpty)
            Button {
                send("14")
            } label: {
                Image(systemName: "delete.left")
            }
        }
        .buttonStyle(.bordered)
    }

    private func dpadButton(_ title: String, key: String) -> some View {
        Button { send(key) } label: {
            Text(title)
                .frame(width: title == "OK" ? 90 : 72, height: 58)
                .background(.quaternary, in: RoundedRectangle(cornerRadius: 14))
        }
        .buttonStyle(.plain)
    }

    private func keyButton(_ title: String, key: String) -> some View {
        Button(title) { send(key) }
            .font(.caption.weight(.bold))
            .frame(maxWidth: .infinity, minHeight: 48)
            .buttonStyle(.bordered)
    }

    private func colorButton(_ title: String, key: String, color: Color) -> some View {
        Button(title) { send(key) }
            .font(.caption.weight(.bold))
            .frame(maxWidth: .infinity, minHeight: 44)
            .background(color, in: RoundedRectangle(cornerRadius: 10))
            .foregroundStyle(color == .yellow ? .black : .white)
            .buttonStyle(.plain)
    }

    private func send(_ key: String) {
        Task {
            do {
                try await api.sendKey(key, to: receiver)
            } catch {
                requestError = error.localizedDescription
            }
        }
    }

    private func toggleVoiceInput() {
        if voiceRecorder.isRecording {
            voiceRecorder.finish()
        } else {
            Task {
                do {
                    try await voiceRecorder.start()
                } catch {
                    requestError = error.localizedDescription
                }
            }
        }
    }

    private func sendText() {
        let text = keyboardText
        guard !text.isEmpty else { return }
        keyboardText = ""
        Task {
            do {
                try await api.sendKeyboardText(text, keymap: keymap, to: receiver)
            } catch {
                requestError = error.localizedDescription
            }
        }
    }

    private func refreshStatus() async -> Bool {
        do {
            status = try await api.status(for: receiver)
            return true
        } catch {
            requestError = error.localizedDescription
            return false
        }
    }

    private func handleFileImport(_ result: Result<[URL], Error>) {
        switch result {
        case .failure(let error):
            requestError = error.localizedDescription
        case .success(let urls):
            Task {
                for (index, url) in urls.enumerated() {
                    do {
                        try await api.upload(
                            url,
                            to: receiver,
                            fileIndex: index + 1,
                            fileCount: urls.count
                        ) { progress in
                            uploadProgress = progress
                        }
                    } catch {
                        requestError = error.localizedDescription
                        uploadProgress = nil
                        return
                    }
                }
                uploadProgress = nil
            }
        }
    }
}
