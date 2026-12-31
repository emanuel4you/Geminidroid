import Foundation

enum SharedStorage {
    static let suiteName = "group.com.ihad.geminidroid.shared"
    static let receiversKey = "savedReceivers"
}

struct Receiver: Codable, Identifiable, Hashable {
    var id: UUID = UUID()
    var name: String
    var host: String
    var port: Int = 80
    var isTarget = false

    var baseURL: URL? {
        var components = URLComponents()
        components.scheme = "http"
        components.host = host.trimmingCharacters(in: CharacterSet(charactersIn: "[]"))
        components.port = port
        return components.url
    }
}

struct ReceiverStatus {
    var volume = 0
    var muted = false
    var power = "unknown"
    var playerState = "idle"
}
