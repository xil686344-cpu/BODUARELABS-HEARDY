import Foundation

/// Libreria locale (JSON su disco, niente rete) + istogramma offset.
/// Schema logico identico a Python/Kotlin: brani + (hash, brano, t).
/// Percorso di crescita: passare a SwiftData senza cambiare i test vettore.
public final class SongStore {
    public struct Hit {
        public let songId: Int
        public let title: String
        public let artist: String
        public let score: Int
        public let confidence: Double
    }

    private let file: URL
    private var songs: [(id: Int, title: String, artist: String, durationS: Double)] = []
    private var index: [String: [(songId: Int, t: Int)]] = [:]
    private var nextId = 1

    public init(file: URL? = nil) {
        let dir = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
        self.file = file ?? dir.appendingPathComponent("privazam-library.json")
        load()
    }

    public func addSong(title: String, artist: String, durationS: Double,
                        pairs: [(String, Int)]) -> Int {
        let id = nextId; nextId += 1
        songs.append((id, title, artist, durationS))
        for (h, t) in pairs { index[h, default: []].append((id, t)) }
        save()
        return id
    }

    /// Stessa regola: vince un offset con >= 8 voti.
    public func identify(pairs: [(String, Int)], minPairs: Int = 8) -> Hit? {
        guard !pairs.isEmpty else { return nil }
        var votes: [Int: [Int: Int]] = [:]  // songId -> offset -> voti
        for (h, tq) in pairs {
            for (sid, tdb) in index[h] ?? [] {
                votes[sid, default: [:]][tdb - tq, default: 0] += 1
            }
        }
        var best: (Int, Int)?  // (songId, score)
        for (sid, hist) in votes {
            if let top = hist.values.max(), top >= minPairs,
               best == nil || top > best!.1 {
                best = (sid, top)
            }
        }
        guard let (sid, score) = best,
              let song = songs.first(where: { $0.id == sid }) else { return nil }
        return Hit(songId: sid, title: song.title, artist: song.artist,
                   score: score, confidence: Double(score) / Double(pairs.count))
    }

    // MARK: - Persistenza JSON (solo disco locale)
    private struct Dump: Codable {
        var songs: [Item]
        struct Item: Codable {
            var id: Int; var title: String; var artist: String
            var durationS: Double; var pairs: [P]
            struct P: Codable { var h: String; var t: Int }
        }
    }

    private func save() {
        let dump = Dump(songs: songs.map { s in
            Dump.Item(id: s.id, title: s.title, artist: s.artist, durationS: s.durationS,
                       pairs: index.flatMap { (h, rows) in
                           rows.filter { $0.songId == s.id }.map { Dump.Item.P(h: h, t: $0.t) }
                       })
        })
        try? JSONEncoder().encode(dump).write(to: file)
    }

    private func load() {
        guard let data = try? Data(contentsOf: file),
              let dump = try? JSONDecoder().decode(Dump.self, from: data) else { return }
        for s in dump.songs {
            songs.append((s.id, s.title, s.artist, s.durationS))
            nextId = max(nextId, s.id + 1)
            for p in s.pairs { index[p.h, default: []].append((s.id, p.t)) }
        }
    }
}
