import SwiftUI

struct LanguagePickerBar: View {
    let selectedLanguage: TargetLanguage
    let onSelect: (TargetLanguage) -> Void

    var body: some View {
        HStack(spacing: 12) {
            ForEach(TargetLanguage.allCases) { language in
                Button {
                    onSelect(language)
                } label: {
                    VStack(spacing: 4) {
                        Text(language.shortLabel)
                            .font(.headline.weight(.bold))
                        Text(language.rawValue)
                            .font(.caption)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 12)
                }
                .buttonStyle(.borderedProminent)
                .tint(selectedLanguage == language ? .teal : .gray)
            }
        }
    }
}
