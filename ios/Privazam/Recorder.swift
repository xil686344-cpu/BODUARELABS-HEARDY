import AVFoundation

/// Registra dal microfono e ricampiona a 8000 Hz. Niente rete.
public final class Recorder {
    private var engine: AVAudioEngine?

    public init() {}

    /// Registra `seconds` secondi, ritorna mono a 8000 Hz.
    public func record(seconds: Double) throws -> [Float] {
        let engine = AVAudioEngine()
        self.engine = engine
        let input = engine.inputNode
        let native = input.outputFormat(forBus: 0)
        var captured = [Float]()
        let lock = NSLock()
        input.installTap(onBus: 0, bufferSize: 4096, format: native) { buf, _ in
            guard let ch = buf.floatChannelData else { return }
            let frames = Int(buf.frameLength)
            let chans = Int(buf.format.channelCount)
            lock.lock()
            for f in 0..<frames {
                var acc: Float = 0
                for c in 0..<chans { acc += ch[c][f] }
                captured.append(acc / Float(chans))
            }
            lock.unlock()
        }
        try engine.start()
        Thread.sleep(forTimeInterval: seconds)
        engine.stop()
        input.removeTap(onBus: 0)
        self.engine = nil
        let nativeSr = Int(native.sampleRate)
        return WavReader.to8000(captured, sr: nativeSr)
    }
}
