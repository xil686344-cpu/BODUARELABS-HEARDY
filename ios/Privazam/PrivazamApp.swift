import SwiftUI

/// Shell minima: registra 10 s e cerca nella libreria locale. Niente rete.
@main
struct PrivazamApp: App {
    var body: some Scene {
        WindowGroup { ContentView() }
    }
}

struct ContentView: View {
    @State private var text = "Libreria solo su questo iPhone. Niente rete."
    @State private var busy = false

    var body: some View {
        VStack(spacing: 20) {
            Text("PRIVAZAM").font(.largeTitle.bold())
            Text(text).multilineTextAlignment(.center).padding()
            Button(busy ? "Ascolto…" : "Ascolta 10 s e riconosci") {
                listen()
            }
            .buttonStyle(.borderedProminent)
            .disabled(busy)
        }
        .padding()
    }

    private func listen() {
        busy = true
        text = "Ascolto…"
        DispatchQueue.global(qos: .userInitiated).async {
            defer { DispatchQueue.main.async { busy = false } }
            do {
                let x = try Recorder().record(seconds: 10)
                let pairs = Fingerprinter.fingerprint(x)
                let store = SongStore()
                if let hit = store.identify(pairs: pairs) {
                    let pct = Int(hit.confidence * 100)
                    DispatchQueue.main.async {
                        text = "Riconosciuto: \(hit.title) — \(hit.artist)\nscore \(hit.score), \(pct)%"
                    }
                } else {
                    DispatchQueue.main.async { text = "Nessuna corrispondenza." }
                }
            } catch {
                DispatchQueue.main.async { text = "Errore: \(error.localizedDescription)" }
            }
        }
    }
}
