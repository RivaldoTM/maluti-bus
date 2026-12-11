import SwiftUI

struct ContentView: View {
    @State private var selectedTab = 0
    @State private var balance = 248.50

    var body: some View {
        TabView(selection: $selectedTab) {
            PassView(balance: $balance)
                .tabItem {
                    Label("Pass", systemImage: "creditcard")
                }
                .tag(0)

            RoutesView()
                .tabItem {
                    Label("Buses", systemImage: "bus")
                }
                .tag(1)

            AccountView()
                .tabItem {
                    Label("Account", systemImage: "person")
                }
                .tag(2)
        }
        .tint(Color(red: 0.36, green: 0.18, blue: 0.55))
    }
}

private struct PassView: View {
    @Binding var balance: Double

    var body: some View {
        NavigationView {
            ScrollView {
                VStack(spacing: 20) {
                    MalutiCard(balance: balance)

                    VStack(alignment: .leading, spacing: 12) {
                        Text("Next trip")
                            .font(.headline)

                        HStack {
                            VStack(alignment: .leading, spacing: 4) {
                                Text("Maseru - Leribe")
                                    .font(.headline)
                                Text("Departing in 18 min")
                                    .foregroundColor(.secondary)
                            }
                            Spacer()
                            Text("07:42")
                                .font(.title3.bold())
                        }
                        .padding()
                        .background(Color(.secondarySystemBackground))
                        .cornerRadius(16)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
                .padding()
            }
            .navigationTitle("Maluti Pass")
        }
    }
}

private struct MalutiCard: View {
    let balance: Double

    var body: some View {
        VStack(alignment: .leading, spacing: 18) {
            HStack {
                Text("MALUTI BUS")
                    .font(.headline)
                    .foregroundColor(.white)
                Spacer()
                Image(systemName: "bus")
                    .foregroundColor(.white)
            }

            Spacer()

            Text("Available balance")
                .foregroundColor(.white.opacity(0.75))
            Text(String(format: "L %.2f", balance))
                .font(.largeTitle.bold())
                .foregroundColor(.white)
        }
        .padding(24)
        .frame(height: 210)
        .frame(maxWidth: .infinity)
        .background(
            LinearGradient(
                colors: [
                    Color(red: 0.36, green: 0.18, blue: 0.55),
                    Color(red: 0.16, green: 0.36, blue: 0.42)
                ],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
        )
        .cornerRadius(24)
    }
}

private struct RoutesView: View {
    private struct RouteItem: Identifiable {
        let id = UUID()
        let from: String
        let to: String
        let time: String
        let fare: String
    }

    private let routes = [
        RouteItem(from: "Maseru", to: "Leribe", time: "07:42", fare: "L45"),
        RouteItem(from: "Maseru", to: "Mohale's Hoek", time: "08:15", fare: "L80"),
        RouteItem(from: "Maseru", to: "Maputsoe", time: "09:05", fare: "L50")
    ]

    var body: some View {
        NavigationView {
            List {
                ForEach(routes) { route in
                    HStack {
                        VStack(alignment: .leading, spacing: 4) {
                            Text("\(route.from) to \(route.to)")
                                .font(.headline)
                            Text("Next departure \(route.time)")
                                .foregroundColor(.secondary)
                        }
                        Spacer()
                        Text(route.fare)
                            .font(.headline)
                            .foregroundColor(Color(red: 0.36, green: 0.18, blue: 0.55))
                    }
                    .padding(.vertical, 6)
                }
            }
            .navigationTitle("Bus routes")
        }
    }
}

private struct AccountView: View {
    var body: some View {
        NavigationView {
            List {
                Label("Rider profile", systemImage: "person.crop.circle")
                Label("Trip history", systemImage: "clock")
                Label("Payment methods", systemImage: "creditcard")
                Label("Notifications", systemImage: "bell")
            }
            .navigationTitle("Account")
        }
    }
}
