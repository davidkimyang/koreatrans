import Foundation

@MainActor
final class ScannerViewModel: ObservableObject {
    @Published var selectedLanguage: TargetLanguage = .english
    @Published var scannerState: ScannerState = .idle
    @Published var detectedSourceText = ""
    @Published var translatedText = ""
    @Published var isPaused = false
    @Published var permissionDenied = false
    @Published var lastUpdatedAt: Date?

    private let cameraManager: CameraManaging
    private let ocrService: OCRServicing
    private let translationService: TranslationServicing
    private let cache: TranslationCaching

    private var lastNormalizedText = ""
    private var scanTask: Task<Void, Never>?

    init(
        cameraManager: CameraManaging = CameraManager(),
        ocrService: OCRServicing = MockOCRService(),
        translationService: TranslationServicing = MockTranslationService(),
        cache: TranslationCaching = TranslationCache()
    ) {
        self.cameraManager = cameraManager
        self.ocrService = ocrService
        self.translationService = translationService
        self.cache = cache
    }

    func onAppear() {
        guard scanTask == nil else { return }

        scanTask = Task {
            await configureCamera()
            await scanLoop()
        }
    }

    func onDisappear() {
        scanTask?.cancel()
        scanTask = nil
        cameraManager.stopSession()
    }

    func togglePause() {
        isPaused.toggle()
        scannerState = isPaused ? .paused : .scanning
    }

    func selectLanguage(_ language: TargetLanguage) {
        selectedLanguage = language
        if !detectedSourceText.isEmpty {
            Task { await translateCurrentText(force: true) }
        }
    }

    private func configureCamera() async {
        scannerState = .requestingPermission
        let granted = await cameraManager.requestPermission()

        guard granted else {
            permissionDenied = true
            scannerState = .failed(message: "Camera permission denied")
            return
        }

        await cameraManager.startSession()
        scannerState = .ready
    }

    private func scanLoop() async {
        guard !permissionDenied else { return }
        scannerState = .scanning

        while !Task.isCancelled {
            if isPaused {
                try? await Task.sleep(for: .milliseconds(300))
                continue
            }

            do {
                if let result = try await ocrService.recognizeText() {
                    await handleOCRResult(result)
                } else {
                    scannerState = .noTextDetected
                }
            } catch {
                scannerState = .failed(message: "OCR failed")
            }

            try? await Task.sleep(for: .milliseconds(700))
        }
    }

    private func handleOCRResult(_ result: OCRResult) async {
        let normalized = result.normalizedText
        guard containsKorean(normalized) else {
            scannerState = .noTextDetected
            return
        }

        guard normalized != lastNormalizedText else {
            scannerState = .scanning
            return
        }

        lastNormalizedText = normalized
        detectedSourceText = result.sourceText
        await translateCurrentText(force: false)
    }

    private func translateCurrentText(force: Bool) async {
        let source = detectedSourceText.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !source.isEmpty else { return }

        let cacheKey = "\(selectedLanguage.localeCode)::\(source)"
        if !force, let cached = cache.value(forKey: cacheKey) {
            translatedText = cached.translatedText
            lastUpdatedAt = cached.translatedAt
            scannerState = .scanning
            return
        }

        scannerState = .translating

        do {
            let result = try await translationService.translate(source, to: selectedLanguage)
            cache.insert(result, forKey: cacheKey)
            translatedText = result.translatedText
            lastUpdatedAt = result.translatedAt
            scannerState = .scanning
        } catch {
            translatedText = source
            scannerState = .failed(message: "Translation failed")
        }
    }

    private func containsKorean(_ text: String) -> Bool {
        text.range(of: "[°¡-ÆR]", options: .regularExpression) != nil
    }
}
