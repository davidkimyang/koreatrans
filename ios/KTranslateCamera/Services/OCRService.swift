import Foundation

protocol OCRServicing {
    func recognizeText() async throws -> OCRResult?
}

final class MockOCRService: OCRServicing {
    private let samples = [
        "±èÄ¡Âî°³",
        "ºÒ°í±â Á¤½Ä",
        "³Ã¸é",
        "ºñºö¹ä 9000¿ø"
    ]

    private var index = 0

    func recognizeText() async throws -> OCRResult? {
        try await Task.sleep(for: .milliseconds(200))
        defer { index = (index + 1) % samples.count }
        return OCRResult(sourceText: samples[index], capturedAt: Date())
    }
}
