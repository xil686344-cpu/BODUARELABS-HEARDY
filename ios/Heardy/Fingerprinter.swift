import Foundation

/// Impronte Heardy-style, stessi parametri di Python/Kotlin (docs/ALGORITHM.md).
/// Hann + FFT radix-2 pura, niente dipendenze: gira su qualsiasi iPhone.
public enum Fingerprinter {
    public static let sr = 8000
    public static let win = 1024
    public static let hop = 512
    /// (inizio, fine) inclusivi — vedi docs/ALGORITHM.md per i conti.
    public static let bands = [(6, 20), (21, 51), (52, 102), (103, 204), (205, 358), (359, 511)]
    public static let anchorBand = 2
    public static let targetBand = 4
    public static let dtMin = 2
    public static let dtMax = 8
    public static let peakMinRatio = 0.10

    public static func hann() -> [Double] {
        (0..<win).map { n in 0.5 - 0.5 * cos(2.0 * .pi * Double(n) / Double(win - 1)) }
    }

    /// FFT radix-2 in-place.
    public static func fft(_ re: inout [Double], _ im: inout [Double]) {
        var j = 0
        for i in 1..<re.count {
            var bit = re.count >> 1
            while j & bit != 0 { j ^= bit; bit >>= 1 }
            j ^= bit
            if i < j {
                re.swapAt(i, j); im.swapAt(i, j)
            }
        }
        var len = 2
        while len <= re.count {
            let ang = -2.0 * .pi / Double(len)
            let (wr, wi) = (cos(ang), sin(ang))
            var i = 0
            while i < re.count {
                var (cwr, cwi) = (1.0, 0.0)
                for k in 0..<(len / 2) {
                    let (ur, ui) = (re[i + k], im[i + k])
                    let (vr, vi) = (re[i + k + len / 2] * cwr - im[i + k + len / 2] * cwi,
                                     re[i + k + len / 2] * cwi + im[i + k + len / 2] * cwr)
                    re[i + k] = ur + vr; im[i + k] = ui + vi
                    re[i + k + len / 2] = ur - vr; im[i + k + len / 2] = ui - vi
                    (cwr, cwi) = (cwr * wr - cwi * wi, cwr * wi + cwi * wr)
                }
                i += len
            }
            len <<= 1
        }
    }

    public static func bandPeaks(_ mag: [Double]) -> [Int] {
        var gmax = 0.0
        for b in 6...511 { gmax = max(gmax, mag[b]) }
        guard gmax > 0 else { return Array(repeating: -1, count: bands.count) }
        return bands.map { (lo, hi) in
            var best = lo
            for b in (lo + 1)...hi { if mag[b] > mag[best] { best = b } }
            return mag[best] >= peakMinRatio * gmax ? best : -1
        }
    }

    /// [(hash, tempoFrame)]. Deterministico come Python e Kotlin.
    public static func fingerprint(_ samples: [Float]) -> [(String, Int)] {
        guard samples.count >= win else { return [] }
        let hann = hann()
        let n = 1 + (samples.count - win) / hop
        var table = [[Int]]()
        table.reserveCapacity(n)
        for f in 0..<n {
            var re = [Double](repeating: 0, count: win)
            var im = [Double](repeating: 0, count: win)
            for k in 0..<win { re[k] = Double(samples[f * hop + k]) * hann[k] }
            fft(&re, &im)
            let mag = (0...512).map { k in (re[k] * re[k] + im[k] * im[k]).squareRoot() }
            table.append(bandPeaks(mag))
        }
        var out = [(String, Int)]()
        for i in 0..<n {
            let anchor = table[i][anchorBand]
            guard anchor >= 0 else { continue }
            for dt in dtMin...dtMax {
                let j = i + dt
                if j >= n { break }
                let target = table[j][targetBand]
                guard target >= 0 else { continue }
                out.append((String(format: "%03d:%03d:%02d", anchor, target, dt), i))
            }
        }
        return out
    }
}
