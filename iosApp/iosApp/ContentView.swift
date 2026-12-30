import SwiftUI

struct ContentView: View {
    var body: some View {
        ZStack {
            Color(.pared).ignoresSafeArea()
            Text("PupFocus")
                .font(.custom("YoungSerif-Regular", size: 47, relativeTo: .largeTitle))
                .foregroundStyle(Color(.texto))
        }
    }
}

#Preview {
    ContentView()
}
