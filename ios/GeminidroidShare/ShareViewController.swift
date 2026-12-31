import UIKit
import UniformTypeIdentifiers

final class ShareViewController: UIViewController, UITableViewDataSource, UITableViewDelegate {
    private let tableView = UITableView(frame: .zero, style: .insetGrouped)
    private let statusLabel = UILabel()
    private var receivers: [Receiver] = []
    private var sharedTexts: [String] = []
    private var sharedFiles: [URL] = []
    private var isLoading = true
    private var isSending = false

    override func viewDidLoad() {
        super.viewDidLoad()
        title = "An Dreambox senden"
        view.backgroundColor = .systemBackground
        configureViews()
        loadReceivers()
        Task { await loadSharedItems() }
    }

    override func viewDidDisappear(_ animated: Bool) {
        super.viewDidDisappear(animated)
        if isMovingFromParent || isBeingDismissed {
            sharedFiles.forEach { try? FileManager.default.removeItem(at: $0) }
        }
    }

    private func configureViews() {
        statusLabel.text = "Geteilte Inhalte werden geladen …"
        statusLabel.textAlignment = .center
        statusLabel.numberOfLines = 0
        statusLabel.font = .preferredFont(forTextStyle: .subheadline)
        statusLabel.textColor = .secondaryLabel
        statusLabel.translatesAutoresizingMaskIntoConstraints = false
        tableView.translatesAutoresizingMaskIntoConstraints = false
        tableView.dataSource = self
        tableView.delegate = self
        tableView.register(UITableViewCell.self, forCellReuseIdentifier: "receiver")

        view.addSubview(statusLabel)
        view.addSubview(tableView)
        NSLayoutConstraint.activate([
            statusLabel.topAnchor.constraint(equalTo: view.safeAreaLayoutGuide.topAnchor, constant: 12),
            statusLabel.leadingAnchor.constraint(equalTo: view.layoutMarginsGuide.leadingAnchor),
            statusLabel.trailingAnchor.constraint(equalTo: view.layoutMarginsGuide.trailingAnchor),
            tableView.topAnchor.constraint(equalTo: statusLabel.bottomAnchor, constant: 8),
            tableView.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            tableView.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            tableView.bottomAnchor.constraint(equalTo: view.bottomAnchor)
        ])
    }

    private func loadReceivers() {
        let defaults = UserDefaults(suiteName: SharedStorage.suiteName) ?? .standard
        guard let data = defaults.data(forKey: SharedStorage.receiversKey),
              let saved = try? JSONDecoder().decode([Receiver].self, from: data) else {
            statusLabel.text = "Öffne Geminidroid und füge zuerst einen Receiver hinzu."
            return
        }
        receivers = saved.sorted { $0.isTarget && !$1.isTarget }
        tableView.reloadData()
    }

    private func loadSharedItems() async {
        let providers = (extensionContext?.inputItems as? [NSExtensionItem] ?? [])
            .flatMap { $0.attachments ?? [] }
        do {
            for provider in providers {
                if provider.hasItemConformingToTypeIdentifier(UTType.url.identifier),
                   let item = try await loadItem(provider, type: UTType.url.identifier),
                   let url = item as? URL {
                    if url.isFileURL {
                        sharedFiles.append(try copyIntoExtensionContainer(url))
                    } else {
                        sharedTexts.append(url.absoluteString)
                    }
                    continue
                }

                if provider.hasItemConformingToTypeIdentifier(UTType.plainText.identifier),
                   let item = try await loadItem(provider, type: UTType.plainText.identifier),
                   let text = item as? String {
                    sharedTexts.append(text)
                    continue
                }

                guard let fileType = provider.registeredTypeIdentifiers.first(where: { identifier in
                    guard let type = UTType(identifier) else { return false }
                    return type.conforms(to: .data) && type != .url && type != .plainText
                }) else { continue }
                if let fileURL = try await loadFile(provider, type: fileType) {
                    sharedFiles.append(fileURL)
                }
            }
            isLoading = false
            updateStatus()
            tableView.reloadData()
        } catch {
            isLoading = false
            statusLabel.text = "Geteilter Inhalt konnte nicht gelesen werden: \(error.localizedDescription)"
            tableView.reloadData()
        }
    }

    private func loadItem(_ provider: NSItemProvider, type: String) async throws -> NSSecureCoding? {
        try await withCheckedThrowingContinuation { continuation in
            provider.loadItem(forTypeIdentifier: type, options: nil) { item, error in
                if let error {
                    continuation.resume(throwing: error)
                } else {
                    continuation.resume(returning: item as? NSSecureCoding)
                }
            }
        }
    }

    private func loadFile(_ provider: NSItemProvider, type: String) async throws -> URL? {
        try await withCheckedThrowingContinuation { continuation in
            provider.loadFileRepresentation(forTypeIdentifier: type) { url, error in
                if let error {
                    continuation.resume(throwing: error)
                    return
                }
                guard let url else {
                    continuation.resume(returning: nil)
                    return
                }
                let destination = FileManager.default.temporaryDirectory
                    .appendingPathComponent(UUID().uuidString)
                    .appendingPathExtension(url.pathExtension)
                do {
                    try FileManager.default.copyItem(at: url, to: destination)
                    continuation.resume(returning: destination)
                } catch {
                    continuation.resume(throwing: error)
                }
            }
        }
    }

    private func copyIntoExtensionContainer(_ source: URL) throws -> URL {
        let accessGranted = source.startAccessingSecurityScopedResource()
        defer {
            if accessGranted { source.stopAccessingSecurityScopedResource() }
        }
        let destination = FileManager.default.temporaryDirectory
            .appendingPathComponent(UUID().uuidString)
            .appendingPathExtension(source.pathExtension)
        try FileManager.default.copyItem(at: source, to: destination)
        return destination
    }

    private func updateStatus() {
        guard !isLoading else { return }
        if receivers.isEmpty {
            statusLabel.text = "Öffne Geminidroid und füge zuerst einen Receiver hinzu."
        } else if sharedTexts.isEmpty && sharedFiles.isEmpty {
            statusLabel.text = "Es wurden keine unterstützten Links, Texte oder Dateien geteilt."
        } else {
            let total = sharedTexts.count + sharedFiles.count
            statusLabel.text = "\(total) Inhalt(e) an einen Receiver senden:"
        }
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        receivers.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withIdentifier: "receiver", for: indexPath)
        let receiver = receivers[indexPath.row]
        var content = cell.defaultContentConfiguration()
        content.text = receiver.name
        content.secondaryText = "\(receiver.host):\(receiver.port)" + (receiver.isTarget ? " · Standard" : "")
        content.image = UIImage(systemName: receiver.isTarget ? "dot.radiowaves.left.and.right" : "tv")
        cell.contentConfiguration = content
        cell.accessoryType = .disclosureIndicator
        cell.selectionStyle = .default
        cell.isUserInteractionEnabled = !isLoading && !isSending
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        tableView.deselectRow(at: indexPath, animated: true)
        guard !isLoading, !isSending else { return }
        send(to: receivers[indexPath.row])
    }

    private func send(to receiver: Receiver) {
        isSending = true
        statusLabel.text = "Sende an \(receiver.name) …"
        tableView.reloadData()
        Task {
            do {
                let api = DreamboxAPI()
                for text in sharedTexts {
                    try await api.sendSharedText(text, to: receiver)
                }
                for (index, file) in sharedFiles.enumerated() {
                    try await api.upload(
                        file,
                        to: receiver,
                        fileIndex: index + 1,
                        fileCount: sharedFiles.count
                    ) { [weak self] progress in
                        DispatchQueue.main.async {
                            self?.statusLabel.text = "Sende Datei \(index + 1) von \(self?.sharedFiles.count ?? 0) (\(Int(progress * 100)) %) …"
                        }
                    }
                }
                complete()
            } catch {
                isSending = false
                statusLabel.text = "Senden fehlgeschlagen: \(error.localizedDescription)"
                tableView.reloadData()
            }
        }
    }

    private func complete() {
        sharedFiles.forEach { try? FileManager.default.removeItem(at: $0) }
        extensionContext?.completeRequest(returningItems: nil)
    }
}
