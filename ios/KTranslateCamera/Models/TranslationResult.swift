import Foundation

struct TranslationResult: Equatable {
    let sourceText: String
    let translatedText: String
    let targetLanguage: TargetLanguage
    let translatedAt: Date
    let isFromCache: Bool
}
