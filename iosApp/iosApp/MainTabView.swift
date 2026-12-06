//
//  MainTabView.swift
//  iosApp
//
//  Created by qt on 2026/11/28.
//
import SwiftUI

struct MainTabView : View {
    
    @State private var selectTabIdx = 0
    
    var body : some View {
        TabView(selection: $selectTabIdx) {
            HomeView()
                .tabItem {
                    Label("Home", systemImage: "house")
                }
                .tag(0)
            
            SearchView()
                .tabItem {
                    Label("Search", systemImage: "magnifyingglass")
                }
                .tag(1)
        }
    }
}

struct HomeView : View {
    var body : some View {
        VStack {
            Text("Home view 1")
                .font(.body)
                .foregroundStyle(.red)
        }
    }
}

struct AnimatedGradientTextView: View {
    let text: String
    @State private var isAnimating = false
    
    var body: some View {
        Text(text)
            .font(.system(size: 30, weight: .heavy))
            .foregroundStyle(
                LinearGradient(
                    colors: isAnimating ? [.red, .yellow, .green] : [.green, .blue, .purple],
                    startPoint: isAnimating ? .leading : .trailing,
                    endPoint: isAnimating ? .trailing : .leading
                )
            )
            .onAppear {
                // 触发无限循环动画
                withAnimation(.easeInOut(duration: 2).repeatForever(autoreverses: true)) {
                    isAnimating = true
                }
            }
    }
}

struct SearchView : View {
    var body : some View {
        Text("Search view")
    }
}

struct ProfileView : View {
    var body : some View {
        Text("profile view")
    }
}

