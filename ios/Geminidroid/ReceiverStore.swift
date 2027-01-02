import Foundation
import Combine

final class ReceiverStore: NSObject, ObservableObject {
    @Published private(set) var saved: [Receiver] = []
    @Published private(set) var discovered: [Receiver] = []
    @Published var isScanning = false
    @Published var errorMessage: String?

    private let storageKey = SharedStorage.receiversKey
    private let sharedDefaults = UserDefaults(suiteName: SharedStorage.suiteName) ?? .standard
    private let browser = NetServiceBrowser()
    private var services: [NetService] = []
    private var scanTimeout: DispatchWorkItem?

    override init() {
        super.init()
        browser.delegate = self
        if let data = sharedDefaults.data(forKey: storageKey),
           let receivers = try? JSONDecoder().decode([Receiver].self, from: data) {
            saved = receivers
        } else if let data = UserDefaults.standard.data(forKey: storageKey),
                  let receivers = try? JSONDecoder().decode([Receiver].self, from: data) {
            saved = receivers
            sharedDefaults.set(data, forKey: storageKey)
        }
    }

    func scan() {
        stopScan()
        discovered = []
        services = []
        isScanning = true
        browser.searchForServices(ofType: "_geminireceive._tcp.", inDomain: "local.")
        let timeout = DispatchWorkItem { [weak self] in self?.stopScan() }
        scanTimeout = timeout
        DispatchQueue.main.asyncAfter(deadline: .now() + 8, execute: timeout)
    }

    func stopScan() {
        scanTimeout?.cancel()
        scanTimeout = nil
        if isScanning {
            browser.stop()
            isScanning = false
        }
    }

    func save(_ receiver: Receiver) {
        if let index = saved.firstIndex(where: { $0.id == receiver.id }) {
            saved[index] = receiver
        } else {
            saved.append(receiver)
        }
        if receiver.isTarget {
            for index in saved.indices where saved[index].id != receiver.id {
                saved[index].isTarget = false
            }
        }
        persist()
    }

    func setTarget(_ receiver: Receiver) {
        for index in saved.indices {
            saved[index].isTarget = saved[index].id == receiver.id
        }
        persist()
    }

    func delete(_ receiver: Receiver) {
        saved.removeAll { $0.id == receiver.id }
        persist()
    }

    private func persist() {
        do {
            sharedDefaults.set(try JSONEncoder().encode(saved), forKey: storageKey)
        } catch {
            errorMessage = "Receiver konnten nicht gespeichert werden: \(error.localizedDescription)"
        }
    }

    private func resolve(_ service: NetService) {
        service.delegate = self
        service.resolve(withTimeout: 5)
    }
}

extension ReceiverStore: NetServiceBrowserDelegate {
    func netServiceBrowser(_ browser: NetServiceBrowser, didFind service: NetService, moreComing: Bool) {
        services.append(service)
        resolve(service)
    }

    func netServiceBrowser(_ browser: NetServiceBrowser, didNotSearch errorDict: [String: NSNumber]) {
        DispatchQueue.main.async {
            self.errorMessage = "Dreambox-Suche fehlgeschlagen: \(errorDict)"
            self.isScanning = false
        }
    }
}

extension ReceiverStore: NetServiceDelegate {
    func netServiceDidResolveAddress(_ sender: NetService) {
        let host = sender.hostName?.trimmingCharacters(in: CharacterSet(charactersIn: ".")) ?? ""
        guard !host.isEmpty else { return }
        let receiver = Receiver(name: sender.name, host: host, port: sender.port)
        DispatchQueue.main.async {
            guard !self.discovered.contains(where: { $0.host == receiver.host && $0.port == receiver.port }) else {
                return
            }
            self.discovered.append(receiver)
            self.discovered.sort { $0.name.localizedCaseInsensitiveCompare($1.name) == .orderedAscending }
        }
    }
}
