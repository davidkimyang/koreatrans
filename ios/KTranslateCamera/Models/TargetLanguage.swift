import Foundation

enum TargetLanguage: String, CaseIterable, Identifiable {
    case english = "English"
    case japanese = "Japanese"
    case simplifiedChinese = "Chinese (Simplified)"

    var id: String { rawValue }

    var localeCode: String {
        switch self {
        case .english: return "en"
        case .japanese: return "ja"
        case .simplifiedChinese: return "zh-Hans"
        }
    }

    var shortLabel: String {
        switch self {
        case .english: return "EN"
        case .japanese: return "JP"
        case .simplifiedChinese: return "CN"
        }
    }
}
