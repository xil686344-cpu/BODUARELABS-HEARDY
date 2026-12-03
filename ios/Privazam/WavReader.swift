import Foundation

/// WAV 16-bit + ricampionatore lineare identico a Python/Kotlin.
public enum WavReader {
    public struct Pcm { public let samples: [Float]; public let sampleRate: Int }

    public static func read(url: URL) throws -> Pcm {
        let data = try Data(contentsOf: url)
        guard data.count > 44, data[0] == UInt8(ascii: "R") else {
            throw NSError(domain: "Privazam", code: 1,
                          userInfo: [NSLocalizedDescriptionKey: "Non è un WAV"])
        }
        func u16(_ o: Int) -> Int {
            Int(data[o]) | (Int(data[o + 1]) << 8)
        }
        func u32(_ o: Int) -> Int {
            Int(data[o]) | (Int(data[o + 1]) << 8) | (Int(data[o + 2]) << 16) | (Int(data[o + 3]) << 24)
        }
        let channels = u16(22)
        let sr = u32(24)
        let bits = u16(34)
        guard bits == 16 else {
            throw NSError(domain: "Privazam", code: 2,
                          userInfo: [NSLocalizedDescriptionKey: "Solo 16 bit"])
        }
        var pos = 12
        while !(data[pos] == UInt8(ascii: "d") && data[pos + 1] == UInt8(ascii: "a")), pos + 8 < data.count {
            pos += 8 + u32(pos + 4)
        }
        let frames = u32(pos + 4) / 2 / channels
        let start = pos + 8
        var out = [Float]()
        out.reserveCapacity(frames)
        for f in 0..<frames {
            var acc = 0
            for c in 0..<channels {
                let o = start + (f * channels + c) * 2
                let v = Int(Int16(bitPattern: UInt16(data[o]) | (UInt16(data[o + 1]) << 8)))
                acc += v
            }
            out.append(Float(acc) / Float(channels) / 32768.0)
        }
        return Pcm(samples: out, sampleRate: sr)
    }

    public static func to8000(_ samples: [Float], sr: Int) -> [Float] {
        if sr == 8000 { return samples }
        let nOut = Int(Double(samples.count) / Double(sr) * 8000.0)
        guard nOut > 0 else { return [] }
        return (0..<nOut).map { o in
            let pos = Double(o) * Double(sr) / 8000.0
            let i0 = min(max(Int(pos), 0), samples.count - 2)
            let frac = Float(pos - Double(i0))
            return samples[i0] * (1 - frac) + samples[i0 + 1] * frac
        }
    }
}
