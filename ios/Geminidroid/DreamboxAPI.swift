import Foundation
import UniformTypeIdentifiers

enum DreamboxAPIError: LocalizedError {
    case invalidAddress
    case invalidResponse
    case server(String)

    var errorDescription: String? {
        switch self {
        case .invalidAddress: return "Ungültige Dreambox-Adresse."
        case .invalidResponse: return "Ungültige Antwort von der Dreambox."
        case .server(let message): return message
        }
    }
}

struct DreamboxAPI {
    private let session = URLSession.shared

    func sendKey(_ key: String, to receiver: Receiver, longPress: Bool = false) async throws {
        var payload: [String: Any] = ["type": "key", "text": key]
        if longPress { payload["long"] = true }
        try await post(payload, to: receiver)
    }

    func sendSharedText(_ text: String, to receiver: Receiver) async throws {
        try await post(["type": "url", "text": text.replacingOccurrences(of: "\n", with: "")], to: receiver)
    }

    func sendVoiceCommand(_ text: String, language: String, to receiver: Receiver) async throws {
        try await post(["type": "voice", "text": text, "lang": language], to: receiver)
    }

    func sendKeyboardText(_ text: String, keymap: String, to receiver: Receiver) async throws {
        for character in text {
            guard let key = KeyboardKeymap.event(for: character, keymap: keymap) else {
                throw DreamboxAPIError.server("Das Zeichen „\(character)“ wird von der ausgewählten Dreambox-Tastaturbelegung nicht unterstützt.")
            }
            try await post([
                "type": "key",
                "text": String(key.code),
                "shift": key.shift,
                "ctrl": false,
                "alt": false,
                "altgr": key.altgr
            ], to: receiver)
        }
    }

    func status(for receiver: Receiver) async throws -> ReceiverStatus {
        async let volumeResponse = get("getVolume", from: receiver)
        async let powerResponse = get("getPowerStatus", from: receiver)
        async let playerResponse = get("getPlayerStatus", from: receiver)
        let (volume, power, player) = try await (volumeResponse, powerResponse, playerResponse)
        let volumeData = volume["data"] as? [String: Any] ?? [:]
        let powerData = power["data"] as? [String: Any] ?? [:]
        let playerData = player["data"] as? [String: Any] ?? [:]
        return ReceiverStatus(
            volume: volumeData["volume"] as? Int ?? 0,
            muted: volumeData["muted"] as? Bool ?? false,
            power: powerData["powerstate"] as? String ?? "unknown",
            playerState: playerData["state"] as? String ?? "idle"
        )
    }

    func keymap(for receiver: Receiver) async throws -> String {
        let response = try await get("getKeymap", from: receiver)
        return (response["data"] as? [String: Any])?["keymap"] as? String ?? "eng.kmap"
    }

    func upload(
        _ fileURL: URL,
        to receiver: Receiver,
        fileIndex: Int = 1,
        fileCount: Int = 1,
        progress: @escaping (Double) -> Void
    ) async throws {
        guard let baseURL = receiver.baseURL else { throw DreamboxAPIError.invalidAddress }
        let accessGranted = fileURL.startAccessingSecurityScopedResource()
        defer {
            if accessGranted { fileURL.stopAccessingSecurityScopedResource() }
        }

        let fileHandle = try FileHandle(forReadingFrom: fileURL)
        defer { try? fileHandle.close() }
        let fileSize = try fileURL.resourceValues(forKeys: [.fileSizeKey]).fileSize ?? 0
        guard fileSize > 0 else { throw DreamboxAPIError.server("Die Datei ist leer oder kann nicht gelesen werden.") }

        let fileName = fileURL.lastPathComponent
        let mimeType = UTTypeHelper.mimeType(for: fileURL)
        let partName = fileCount > 1 ? "android_file_\(fileIndex)_\(fileCount)" : "android_file"
        let chunkSize = 10 * 1024 * 1024
        var start = 0
        let endpoint = baseURL.appendingPathComponent("jsonrpc")

        while start < fileSize {
            try Task.checkCancellation()
            let bytes = try fileHandle.read(upToCount: min(chunkSize, fileSize - start)) ?? Data()
            guard !bytes.isEmpty else { throw DreamboxAPIError.server("Die Datei konnte nicht vollständig gelesen werden.") }
            let end = start + bytes.count
            let boundary = UUID().uuidString
            var body = Data()
            body.append("--\(boundary)\r\n")
            let safeFileName = fileName
                .replacingOccurrences(of: "\"", with: "")
                .replacingOccurrences(of: "\r", with: "")
                .replacingOccurrences(of: "\n", with: "")
            body.append("Content-Disposition: form-data; name=\"\(partName)\"; filename=\"\(safeFileName)\"\r\n")
            body.append("Content-Type: \(mimeType)\r\n\r\n")
            body.append(bytes)
            body.append("\r\n--\(boundary)--\r\n")

            var request = URLRequest(url: endpoint)
            request.httpMethod = "POST"
            request.setValue("multipart/form-data; boundary=\(boundary)", forHTTPHeaderField: "Content-Type")
            request.setValue("bytes \(start)-\(end)/\(fileSize)", forHTTPHeaderField: "Content-Range")
            request.httpBody = body
            let (_, response) = try await session.data(for: request)
            guard let http = response as? HTTPURLResponse else { throw DreamboxAPIError.invalidResponse }
            guard http.statusCode == 200 || http.statusCode == 206 else {
                throw DreamboxAPIError.server("Upload fehlgeschlagen (HTTP \(http.statusCode)).")
            }
            start = end
            progress(Double(start) / Double(fileSize))
            if http.statusCode == 200 { return }
        }
    }

    private func post(_ payload: [String: Any], to receiver: Receiver) async throws {
        guard let url = receiver.baseURL?.appendingPathComponent("jsonrpc") else {
            throw DreamboxAPIError.invalidAddress
        }
        var request = URLRequest(url: url)
        request.httpMethod = "POST"
        request.setValue("application/json; charset=utf-8", forHTTPHeaderField: "Content-Type")
        request.httpBody = try JSONSerialization.data(withJSONObject: payload)
        let (data, response) = try await session.data(for: request)
        try validate(response, data: data)
        if let json = try? JSONSerialization.jsonObject(with: data) as? [String: Any] {
            if json["error"] as? Bool == true {
                let message = json["message"] as? String ?? "Die Dreambox hat den Befehl abgelehnt."
                throw DreamboxAPIError.server(message)
            }
            if let message = json["message"] as? String, message != "OK", message != "VOICE-OK" {
                throw DreamboxAPIError.server(message)
            }
        }
    }

    private func get(_ path: String, from receiver: Receiver) async throws -> [String: Any] {
        guard let url = receiver.baseURL?.appendingPathComponent(path) else {
            throw DreamboxAPIError.invalidAddress
        }
        let (data, response) = try await session.data(from: url)
        try validate(response, data: data)
        guard let json = try JSONSerialization.jsonObject(with: data) as? [String: Any] else {
            throw DreamboxAPIError.invalidResponse
        }
        if let message = json["message"] as? String, message != "OK" {
            throw DreamboxAPIError.server(message)
        }
        guard json["data"] is [String: Any] else { throw DreamboxAPIError.invalidResponse }
        return json
    }

    private func validate(_ response: URLResponse, data: Data) throws {
        guard let http = response as? HTTPURLResponse else { throw DreamboxAPIError.invalidResponse }
        guard (200..<300).contains(http.statusCode) else {
            let message = (try? JSONSerialization.jsonObject(with: data) as? [String: Any])?["message"] as? String
            throw DreamboxAPIError.server(message ?? "Dreambox-Fehler (HTTP \(http.statusCode)).")
        }
    }
}

private enum UTTypeHelper {
    static func mimeType(for url: URL) -> String {
        UTType(filenameExtension: url.pathExtension)?.preferredMIMEType ?? "application/octet-stream"
    }
}

private extension Data {
    mutating func append(_ string: String) {
        append(Data(string.utf8))
    }
}
