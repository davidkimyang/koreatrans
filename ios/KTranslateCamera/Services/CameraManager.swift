import Foundation

protocol CameraManaging: AnyObject {
    func requestPermission() async -> Bool
    func startSession() async
    func stopSession()
}

final class CameraManager: CameraManaging {
    func requestPermission() async -> Bool {
        true
    }

    func startSession() async {
    }

    func stopSession() {
    }
}
