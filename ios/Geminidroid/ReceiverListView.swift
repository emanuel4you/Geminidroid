import SwiftUI

private enum ReceiverSheet: Identifiable {
    case add
    case edit(Receiver)
    case remote(Receiver)
    case share(Receiver)

    var id: String {
        switch self {
        case .add: return "add"
        case .edit(let receiver): return "edit-\(receiver.id)"
        case .remote(let receiver): return "remote-\(receiver.id)"
        case .share(let receiver): return "share-\(receiver.id)"
        }
    }
}

struct ReceiverListView: View {
    @EnvironmentObject private var store: ReceiverStore
    @State private var activeSheet: ReceiverSheet?

    var body: some View {
        NavigationStack {
            List {
                if store.saved.isEmpty && store.discovered.isEmpty {
                    VStack(spacing: 12) {
                        Image(systemName: "antenna.radiowaves.left.and.right")
                            .font(.largeTitle)
                            .foregroundStyle(.secondary)
                        Text("Keine Dreambox gefunden").font(.headline)
                        Text("Suche im lokalen Netzwerk oder füge einen Receiver manuell hinzu.")
                            .multilineTextAlignment(.center)
                            .foregroundStyle(.secondary)
                    }
                    .frame(maxWidth: .infinity)
                    .listRowBackground(Color.clear)
                    .padding(.vertical, 28)
                }

                if !store.saved.isEmpty {
                    Section("Meine Receiver") {
                        ForEach(store.saved) { receiver in
                            receiverRow(receiver, saved: true)
                                .swipeActions {
                                    Button(role: .destructive) {
                                        store.delete(receiver)
                                    } label: {
                                        Label("Löschen", systemImage: "trash")
                                    }
                                    Button {
                                        activeSheet = .edit(receiver)
                                    } label: {
                                        Label("Bearbeiten", systemImage: "pencil")
                                    }.tint(.blue)
                                }
                        }
                    }
                }

                if !store.discovered.isEmpty {
                    Section("Im Netzwerk gefunden") {
                        ForEach(store.discovered) { receiver in
                            receiverRow(receiver, saved: false)
                        }
                    }
                }
            }
            .navigationTitle("Geminidroid")
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button {
                        store.scan()
                    } label: {
                        if store.isScanning {
                            ProgressView()
                        } else {
                            Label("Suchen", systemImage: "arrow.clockwise")
                        }
                    }
                    .disabled(store.isScanning)
                }
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button {
                        activeSheet = .add
                    } label: {
                        Label("Receiver hinzufügen", systemImage: "plus")
                    }
                }
            }
            .task {
                if store.saved.isEmpty { store.scan() }
            }
            .sheet(item: $activeSheet) { sheet in
                switch sheet {
                case .add:
                    ReceiverEditorView(receiver: nil)
                case .edit(let receiver):
                    ReceiverEditorView(receiver: receiver)
                case .remote(let receiver):
                    RemoteView(receiver: receiver)
                case .share(let receiver):
                    ShareTextView(receiver: receiver)
                }
            }
            .alert("Fehler", isPresented: Binding(
                get: { store.errorMessage != nil },
                set: { if !$0 { store.errorMessage = nil } }
            )) {
                Button("OK", role: .cancel) { store.errorMessage = nil }
            } message: {
                Text(store.errorMessage ?? "")
            }
        }
    }

    @ViewBuilder
    private func receiverRow(_ receiver: Receiver, saved: Bool) -> some View {
        HStack(spacing: 12) {
            Image(systemName: receiver.isTarget ? "dot.radiowaves.left.and.right" : "tv")
                .foregroundStyle(receiver.isTarget ? .orange : .secondary)
                .frame(width: 28)
            VStack(alignment: .leading, spacing: 3) {
                Text(receiver.name).font(.headline)
                Text("\(receiver.host):\(receiver.port)")
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
            Spacer()
            Button {
                activeSheet = .remote(receiver)
            } label: {
                Image(systemName: "chevron.right")
                    .font(.body.weight(.semibold))
                    .foregroundStyle(.secondary)
                    .padding(8)
                    .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Fernbedienung für \(receiver.name)")
            .contextMenu {
                if saved {
                    Button {
                        store.setTarget(receiver)
                    } label: {
                        Label("Als Ziel festlegen", systemImage: "target")
                    }
                    Button {
                        activeSheet = .edit(receiver)
                    } label: {
                        Label("Bearbeiten", systemImage: "pencil")
                    }
                    Button {
                        activeSheet = .share(receiver)
                    } label: {
                        Label("Text senden", systemImage: "paperplane")
                    }
                } else {
                    Button {
                        store.save(receiver)
                    } label: {
                        Label("Receiver speichern", systemImage: "plus")
                    }
                    Button {
                        activeSheet = .remote(receiver)
                    } label: {
                        Label("Fernbedienung öffnen", systemImage: "remote")
                    }
                }
            }
        }
        .contentShape(Rectangle())
        .onTapGesture {
            if saved {
                activeSheet = .remote(receiver)
            } else {
                store.save(receiver)
            }
        }
    }
}

private struct ShareTextView: View {
    @EnvironmentObject private var store: ReceiverStore
    @Environment(\.dismiss) private var dismiss
    let receiver: Receiver
    @State private var text = ""

    var body: some View {
        NavigationStack {
            Form {
                TextEditor(text: $text)
                    .frame(minHeight: 140)
            }
            .navigationTitle("An \(receiver.name) senden")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Abbrechen") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Senden") {
                        Task {
                            do {
                                try await DreamboxAPI().sendSharedText(text, to: receiver)
                                dismiss()
                            } catch {
                                store.errorMessage = error.localizedDescription
                            }
                        }
                    }
                    .disabled(text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty)
                }
            }
        }
    }
}

struct ReceiverEditorView: View {
    @EnvironmentObject private var store: ReceiverStore
    @Environment(\.dismiss) private var dismiss
    private let receiver: Receiver?
    @State private var name: String
    @State private var host: String
    @State private var port: String
    @State private var isTarget: Bool

    init(receiver: Receiver?) {
        self.receiver = receiver
        _name = State(initialValue: receiver?.name ?? "")
        _host = State(initialValue: receiver?.host ?? "")
        _port = State(initialValue: String(receiver?.port ?? 80))
        _isTarget = State(initialValue: receiver?.isTarget ?? false)
    }

    var body: some View {
        NavigationStack {
            Form {
                Section("Receiver") {
                    TextField("Name", text: $name)
                    TextField("IP-Adresse oder Hostname", text: $host)
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()
                    TextField("Port", text: $port)
                        .keyboardType(.numberPad)
                    Toggle("Standard-Receiver", isOn: $isTarget)
                }
            }
            .navigationTitle(receiver == nil ? "Receiver hinzufügen" : "Receiver bearbeiten")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Abbrechen") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Speichern", action: save)
                        .disabled(name.trimmingCharacters(in: .whitespaces).isEmpty ||
                                  host.trimmingCharacters(in: .whitespaces).isEmpty ||
                                  Int(port).map { (1...65535).contains($0) } != true)
                }
            }
        }
    }

    private func save() {
        let result = Receiver(
            id: receiver?.id ?? UUID(),
            name: name.trimmingCharacters(in: .whitespaces),
            host: host.trimmingCharacters(in: .whitespaces),
            port: Int(port) ?? 80,
            isTarget: isTarget
        )
        store.save(result)
        dismiss()
    }
}
