import Foundation

protocol TranslationCaching {
    func value(forKey key: String) -> TranslationResult?
    func insert(_ value: TranslationResult, forKey key: String)
}

final class TranslationCache: TranslationCaching {
    private var storage: [String: TranslationResult] = [:]

    func value(forKey key: String) -> TranslationResult? {
        storage[key]
    }

    func insert(_ value: TranslationResult, forKey key: String) {
        storage[key] = value
    }
}
