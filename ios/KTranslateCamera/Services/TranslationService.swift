import Foundation

protocol TranslationServicing {
    func translate(_ text: String, to language: TargetLanguage) async throws -> TranslationResult
}

final class MockTranslationService: TranslationServicing {
    func translate(_ text: String, to language: TargetLanguage) async throws -> TranslationResult {
        try await Task.sleep(for: .milliseconds(150))
        let translated: String

        switch language {
        case .english:
            translated = "[EN] \(text)"
        case .japanese:
            translated = "[JP] \(text)"
        case .simplifiedChinese:
            translated = "[CN] \(text)"
        }

        return TranslationResult(
            sourceText: text,
            translatedText: translated,
            targetLanguage: language,
            translatedAt: Date(),
            isFromCache: false
        )
    }
}
