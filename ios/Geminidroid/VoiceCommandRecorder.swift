import AVFoundation
import Combine
import Speech

final class VoiceCommandRecorder: ObservableObject {
    @Published private(set) var isRecording = false
    @Published private(set) var isRecognizing = false
    @Published private(set) var transcript = ""
    @Published private(set) var errorMessage: String?

    private let engine = AVAudioEngine()
    private var recognitionRequest: SFSpeechAudioBufferRecognitionRequest?
    private var recognitionTask: SFSpeechRecognitionTask?
    private var inputTapInstalled = false

    func start() async throws {
        try await requestPermissions()
        guard let recognizer = SFSpeechRecognizer(locale: .current), recognizer.isAvailable else {
            throw VoiceCommandError.recognitionUnavailable
        }

        let request = SFSpeechAudioBufferRecognitionRequest()
        request.shouldReportPartialResults = false
        recognitionRequest = request

        let input = engine.inputNode
        let format = input.outputFormat(forBus: 0)
        input.installTap(onBus: 0, bufferSize: 1024, format: format) { buffer, _ in
            request.append(buffer)
        }
        inputTapInstalled = true

        do {
            let session = AVAudioSession.sharedInstance()
            try session.setCategory(.record, mode: .measurement, options: .duckOthers)
            try session.setActive(true, options: .notifyOthersOnDeactivation)
            engine.prepare()
            try engine.start()
        } catch {
            stop()
            throw error
        }
        transcript = ""
        errorMessage = nil
        isRecording = true
        isRecognizing = true

        recognitionTask = recognizer.recognitionTask(with: request) { [weak self] result, error in
            if let result, result.isFinal {
                DispatchQueue.main.async {
                    self?.transcript = result.bestTranscription.formattedString
                    self?.cleanUp(cancelRecognition: false)
                }
            } else if let error {
                DispatchQueue.main.async {
                    guard let self, self.isRecognizing else { return }
                    self.errorMessage = error.localizedDescription
                    self.cleanUp(cancelRecognition: false)
                }
            }
        }
    }

    func stop() {
        cleanUp(cancelRecognition: true)
    }

    func finish() {
        guard isRecording else { return }
        stopAudio()
        recognitionRequest?.endAudio()
        isRecording = false
    }

    private func cleanUp(cancelRecognition: Bool) {
        stopAudio()
        recognitionRequest?.endAudio()
        let task = recognitionTask
        recognitionTask = nil
        recognitionRequest = nil
        isRecording = false
        isRecognizing = false
        if cancelRecognition { task?.cancel() }
        try? AVAudioSession.sharedInstance().setActive(false, options: .notifyOthersOnDeactivation)
    }

    private func stopAudio() {
        if engine.isRunning { engine.stop() }
        if inputTapInstalled {
            engine.inputNode.removeTap(onBus: 0)
            inputTapInstalled = false
        }
    }

    private func requestPermissions() async throws {
        let speechStatus = SFSpeechRecognizer.authorizationStatus()
        let authorizedSpeech: SFSpeechRecognizerAuthorizationStatus
        if speechStatus == .notDetermined {
            authorizedSpeech = await withCheckedContinuation { continuation in
                SFSpeechRecognizer.requestAuthorization { continuation.resume(returning: $0) }
            }
        } else {
            authorizedSpeech = speechStatus
        }
        guard authorizedSpeech == .authorized else { throw VoiceCommandError.speechPermissionDenied }

        let audioSession = AVAudioSession.sharedInstance()
        let microphoneGranted: Bool
        switch audioSession.recordPermission {
        case .granted:
            microphoneGranted = true
        case .denied:
            microphoneGranted = false
        case .undetermined:
            microphoneGranted = await withCheckedContinuation { continuation in
                audioSession.requestRecordPermission { continuation.resume(returning: $0) }
            }
        @unknown default:
            microphoneGranted = false
        }
        guard microphoneGranted else { throw VoiceCommandError.microphonePermissionDenied }
    }
}

private enum VoiceCommandError: LocalizedError {
    case speechPermissionDenied
    case microphonePermissionDenied
    case recognitionUnavailable

    var errorDescription: String? {
        switch self {
        case .speechPermissionDenied:
            return "Bitte aktiviere die Spracherkennung in den iOS-Einstellungen."
        case .microphonePermissionDenied:
            return "Bitte erlaube den Mikrofonzugriff in den iOS-Einstellungen."
        case .recognitionUnavailable:
            return "Spracherkennung ist für die aktuelle Sprache oder derzeit nicht verfügbar."
        }
    }
}
