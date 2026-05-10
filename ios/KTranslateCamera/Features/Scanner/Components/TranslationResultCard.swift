import SwiftUI

struct TranslationResultCard: View {
    let sourceText: String
    let translatedText: String
    let statusText: String
    let lastUpdatedAt: Date?

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Translation")
                .font(.headline)
                .foregroundStyle(.white)

            Group {
                LabelledTextBlock(title: "Korean", text: sourceText.isEmpty ? "Waiting for Korean text..." : sourceText)
                LabelledTextBlock(title: "Result", text: translatedText.isEmpty ? "Translation will appear here." : translatedText)
            }

            HStack {
                Text(statusText)
                Spacer()
                if let lastUpdatedAt {
                    Text(lastUpdatedAt.formatted(date: .omitted, time: .standard))
                }
            }
            .font(.caption)
            .foregroundStyle(Color.white.opacity(0.7))
        }
        .padding(18)
        .background(Color.white.opacity(0.1))
        .clipShape(RoundedRectangle(cornerRadius: 24))
    }
}

private struct LabelledTextBlock: View {
    let title: String
    let text: String

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(title)
                .font(.caption.weight(.semibold))
                .foregroundStyle(Color.white.opacity(0.65))
            Text(text)
                .font(.body)
                .foregroundStyle(.white)
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(12)
                .background(Color.black.opacity(0.18))
                .clipShape(RoundedRectangle(cornerRadius: 16))
        }
    }
}
