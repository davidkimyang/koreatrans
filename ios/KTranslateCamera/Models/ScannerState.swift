import Foundation

enum ScannerState: Equatable {
    case idle
    case requestingPermission
    case ready
    case scanning
    case paused
    case noTextDetected
    case translating
    case failed(message: String)

    var statusText: String {
        switch self {
        case .idle: return "Starting camera"
        case .requestingPermission: return "Requesting camera access"
        case .ready: return "Ready"
        case .scanning: return "Scanning Korean text"
        case .paused: return "Paused"
        case .noTextDetected: return "No Korean text detected"
        case .translating: return "Translating"
        case .failed(let message): return message
        }
    }
}
