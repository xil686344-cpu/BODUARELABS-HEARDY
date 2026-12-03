import SwiftUI

/// Schermata nera, cerchio che vibra in ascolto, implosione nel titolo + link piattaforme.
@main
struct HeardyApp: App {
    var body: some Scene {
        WindowGroup { ContentView() }
    }
}

private enum Phase { case idle, listening, imploding, done }

private struct CircleArt: View {
    var phase: Phase
    var t: Double
    var implodeK: Double

    var body: some View {
        Canvas { ctx, size in
            let cx = size.width / 2, cy = size.height / 2
            let base = min(size.width, size.height) / 2 - 14
            switch phase {
            case .idle:
                ctx.fill(Path(ellipseIn: CGRect(x: cx - base, y: cy - base, width: base * 2, height: base * 2)), with: .color(Color(white: 0.06)))
                ctx.stroke(Path(ellipseIn: CGRect(x: cx - base, y: cy - base, width: base * 2, height: base * 2)), with: .color(.white), lineWidth: 3)
            case .listening:
                let vib = 6 * sin(2 * .pi * 3 * t) + 3 * sin(2 * .pi * 9 * t + 1)
                let dx = 3 * sin(2 * .pi * 11 * t), dy = 3 * cos(2 * .pi * 13 * t)
                let r = base + vib
                for k in 0..<2 {
                    let ph = (t * 0.9 + Double(k) * 0.5).truncatingRemainder(dividingBy: 1)
                    let er = r + 12 + ph * 65
                    ctx.stroke(Path(ellipseIn: CGRect(x: cx + dx * 0.4 - er, y: cy + dy * 0.4 - er, width: er * 2, height: er * 2)), with: .color(.white.opacity((1 - ph) * 0.3)), lineWidth: 1.5)
                }
                ctx.fill(Path(ellipseIn: CGRect(x: cx + dx - r, y: cy + dy - r, width: r * 2, height: r * 2)), with: .color(Color(white: 0.06)))
                ctx.stroke(Path(ellipseIn: CGRect(x: cx + dx - r, y: cy + dy - r, width: r * 2, height: r * 2)), with: .color(.white), lineWidth: 3)
                let p = (t.truncatingRemainder(dividingBy: 10)) / 10
                var arc = Path()
                arc.addArc(center: CGPoint(x: cx + dx, y: cy + dy), radius: r + 8, startAngle: .degrees(-90), endAngle: .degrees(-90 + p * 360), clockwise: false)
                ctx.stroke(arc, with: .color(Color(red: 0x5E / 255, green: 0xEA / 255, blue: 0xD4 / 255)), lineWidth: 3)
            case .imploding:
                let r = base * (1 - implodeK * 0.88) + 2
                for j in 0..<3 {
                    let er = (base + 30 + Double(j) * 22) * (1 - implodeK * 0.92)
                    if er > 2 {
                        ctx.stroke(Path(ellipseIn: CGRect(x: cx - er, y: cy - er, width: er * 2, height: er * 2)), with: .color(.white.opacity(0.25 + implodeK * 0.6)), lineWidth: 2)
                    }
                }
                ctx.stroke(Path(ellipseIn: CGRect(x: cx - r, y: cy - r, width: r * 2, height: r * 2)), with: .color(.white), lineWidth: 2.5)
            case .done:
                ctx.stroke(Path(ellipseIn: CGRect(x: cx - 60, y: cy - 60, width: 120, height: 120)), with: .color(Color(red: 0x5E / 255, green: 0xEA / 255, blue: 0xD4 / 255).opacity(0.4)), lineWidth: 2.5)
                ctx.fill(Path(ellipseIn: CGRect(x: cx - 9, y: cy - 9, width: 18, height: 18)), with: .color(.white))
            }
        }
    }
}

struct ContentView: View {
    @State private var phase: Phase = .idle
    @State private var t = 0.0
    @State private var implodeK = 0.0
    @State private var status = "Libreria solo su questo iPhone. Niente rete."
    @State private var hit: (title: String, artist: String, score: Int, conf: Double)? = nil
    @State private var timer: Timer? = nil

    var body: some View {
        ZStack {
            Color(red: 6 / 255, green: 6 / 255, blue: 8 / 255).ignoresSafeArea()
            VStack(spacing: 14) {
                HStack {
                    Text("HEARDY").foregroundColor(.gray).font(.caption.bold())
                    Spacer()
                    Text("● 100% offline").foregroundColor(Color(red: 0x5E / 255, green: 0xEA / 255, blue: 0xD4 / 255)).font(.caption)
                }.padding(.horizontal)
                CircleArt(phase: phase, t: t, implodeK: implodeK)
                    .frame(width: 260, height: 260)
                Text(status).foregroundColor(.white).multilineTextAlignment(.center).padding(.horizontal)
                if let hit {
                    Text("✓ RICONOSCIUTA").foregroundColor(Color(red: 0x5E / 255, green: 0xEA / 255, blue: 0xD4 / 255)).font(.caption.bold())
                        .padding(.horizontal, 24).padding(.vertical, 8)
                        .background(Color(red: 0x5E / 255, green: 0xEA / 255, blue: 0xD4 / 255).opacity(0.12))
                        .clipShape(Capsule())
                    Text(hit.title).foregroundColor(.white).font(.largeTitle.bold())
                    Text(hit.artist).foregroundColor(.gray).font(.title3)
                    Text("score \(hit.score), \(Int(hit.conf * 100))%").foregroundColor(.yellow).font(.caption)
                    platformLinks(title: hit.title, artist: hit.artist)
                } else {
                    Button(phase == .listening ? "Ascolto…" : "Ascolta 10 s e riconosci") { listen() }
                        .buttonStyle(.borderedProminent)
                        .disabled(phase == .listening)
                }
                Spacer()
                Text("fingerprints stay on this device • no cloud").foregroundColor(.gray).font(.caption2)
            }.padding(.vertical)
        }
    }

    @ViewBuilder
    private func platformLinks(title: String, artist: String) -> some View {
        let q = "\(title) \(artist)".addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? ""
        let items = [
            ("↗ YouTube", "https://www.youtube.com/results?search_query=\(q)"),
            ("↗ Spotify", "https://open.spotify.com/search/\(q)"),
            ("↗ Apple Music", "https://music.apple.com/search?term=\(q)"),
            ("↗ SoundCloud", "https://soundcloud.com/search?q=\(q)"),
        ]
        VStack(spacing: 8) {
            HStack(spacing: 8) {
                ForEach(0..<2) { i in
                    Link(items[i].0, destination: URL(string: items[i].1)!)
                        .font(.subheadline.bold())
                        .padding(.horizontal, 18).padding(.vertical, 10)
                        .background(Color.white.opacity(0.08))
                        .clipShape(Capsule())
                }
            }
            HStack(spacing: 8) {
                ForEach(2..<4) { i in
                    Link(items[i].0, destination: URL(string: items[i].1)!)
                        .font(.subheadline.bold())
                        .padding(.horizontal, 18).padding(.vertical, 10)
                        .background(Color.white.opacity(0.08))
                        .clipShape(Capsule())
                }
            }
        }
    }

    private func listen() {
        phase = .listening; hit = nil
        status = "Ascolto…"
        timer?.invalidate()
        let start = Date()
        timer = Timer.scheduledTimer(withTimeInterval: 1.0 / 30, repeats: true) { _ in
            t = Date().timeIntervalSince(start)
        }
        DispatchQueue.global(qos: .userInitiated).async {
            defer { DispatchQueue.main.async { timer?.invalidate() } }
            do {
                let x = try Recorder().record(seconds: 10)
                let pairs = Fingerprinter.fingerprint(x)
                let store = SongStore()
                let found = store.identify(pairs: pairs)
                DispatchQueue.main.async {
                    phase = .imploding
                    withAnimation(.easeIn(duration: 0.6)) { implodeK = 1 }
                    DispatchQueue.main.asyncAfter(deadline: .now() + 0.65) {
                        phase = .done
                        if let found {
                            hit = (found.title, found.artist, found.score, found.confidence)
                            status = ""
                        } else {
                            status = "Nessuna corrispondenza."
                        }
                    }
                }
            } catch {
                DispatchQueue.main.async {
                    phase = .idle
                    status = "Errore: \(error.localizedDescription)"
                }
            }
        }
    }
}
