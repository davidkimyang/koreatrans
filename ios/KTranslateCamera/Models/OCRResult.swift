import Foundation

struct OCRResult: Equatable {
    let sourceText: String
    let capturedAt: Date

    var normalizedText: String {
        sourceText
            .replacingOccurrences(of: "\\s+", with: " ", options: .regularExpression)
            .trimmingCharacters(in: .whitespacesAndNewlines)
    }
}
