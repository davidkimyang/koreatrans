import SwiftUI

struct PermissionOverlayView: View {
    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("Camera access required")
                .font(.headline)
                .foregroundStyle(.white)
            Text("Enable camera permission in Settings to scan Korean signs and menus.")
                .font(.subheadline)
                .foregroundStyle(Color.white.opacity(0.75))
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color.red.opacity(0.25))
        .clipShape(RoundedRectangle(cornerRadius: 18))
    }
}
