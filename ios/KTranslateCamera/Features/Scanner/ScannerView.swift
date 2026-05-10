import SwiftUI

struct ScannerView: View {
    @StateObject private var viewModel: ScannerViewModel

    init(viewModel: ScannerViewModel) {
        _viewModel = StateObject(wrappedValue: viewModel)
    }

    var body: some View {
        ZStack {
            LinearGradient(
                colors: [Color.black, Color(red: 0.18, green: 0.21, blue: 0.16)],
                startPoint: .top,
                endPoint: .bottom
            )
            .ignoresSafeArea()

            VStack(spacing: 16) {
                HStack {
                    Text("K-Translate Camera")
                        .font(.title2.weight(.semibold))
                        .foregroundStyle(.white)
                    Spacer()
                    Button(viewModel.isPaused ? "Resume" : "Pause") {
                        viewModel.togglePause()
                    }
                    .buttonStyle(.borderedProminent)
                    .tint(viewModel.isPaused ? .green : .orange)
                }

                ZStack(alignment: .bottomLeading) {
                    RoundedRectangle(cornerRadius: 28)
                        .fill(Color.white.opacity(0.08))
                        .overlay(
                            RoundedRectangle(cornerRadius: 28)
                                .stroke(Color.white.opacity(0.15), lineWidth: 1)
                        )

                    VStack(alignment: .leading, spacing: 8) {
                        Text("Camera Preview")
                            .font(.headline)
                            .foregroundStyle(.white)
                        Text(viewModel.scannerState.statusText)
                            .font(.subheadline)
                            .foregroundStyle(Color.white.opacity(0.75))
                    }
                    .padding(20)
                }
                .frame(maxWidth: .infinity)
                .frame(height: 420)

                LanguagePickerBar(
                    selectedLanguage: viewModel.selectedLanguage,
                    onSelect: viewModel.selectLanguage
                )

                TranslationResultCard(
                    sourceText: viewModel.detectedSourceText,
                    translatedText: viewModel.translatedText,
                    statusText: viewModel.scannerState.statusText,
                    lastUpdatedAt: viewModel.lastUpdatedAt
                )

                if viewModel.permissionDenied {
                    PermissionOverlayView()
                }
            }
            .padding(20)
        }
        .onAppear { viewModel.onAppear() }
        .onDisappear { viewModel.onDisappear() }
    }
}
