# Pasture

<p align="center">
  <img src="brand/Icon-posture.svg" alt="Pasture" width="140" height="100">
</p>

<h1 align="center">Pasture</h1>

<p align="center"><strong>Friendly cattle management for modern ranchers</strong></p>

<p align="center">
  Track your herd, schedule tasks, manage feed recipes, and stay on top of every animal — all from your phone.
</p>

<p align="center">
  <a href="#-download"><img src="https://img.shields.io/badge/Download-APK-%23C96A4A?style=for-the-badge&logo=android&logoColor=white" alt="Download APK"></a>
  <a href="#-features"><img src="https://img.shields.io/badge/View-Features-%236BA3D6?style=for-the-badge" alt="View Features"></a>
  <a href="#-docs"><img src="https://img.shields.io/badge/Read-Docs-%23D4A843?style=for-the-badge" alt="Read Docs"></a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-8%2B-%23C96A4A?style=flat-square&logo=android" alt="Android 8+">
  <img src="https://img.shields.io/badge/Kotlin-2.0-%237F52FF?style=flat-square&logo=kotlin" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-1.7-%234285F4?style=flat-square&logo=jetpackcompose" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Material%203-Design-%236750A4?style=flat-square&logo=materialdesign" alt="Material 3">
  <img src="https://img.shields.io/badge/License-MIT-%232D2D2D?style=flat-square" alt="MIT License">
</p>

---

## ✨ Features

| Feature | Description |
|---------|-------------|
| **🐄 Herd** | Browse, search, and manage every animal with photos, ear tags & history |
| **📅 Calendar** | Breeding dates, vet visits, treatments — never miss an appointment |
| **🌾 Feed** | Create recipes, track inventory, calculate rations per pen |
| **☀️ Today** | Your daily dashboard — tasks due, animals needing attention |

---

## 📱 Screenshots

<p align="center">
  <img src="docs/screenshots/today.png" alt="Today Screen" width="200">
  <img src="docs/screenshots/herd.png" alt="Herd Screen" width="200">
  <img src="docs/screenshots/calendar.png" alt="Calendar Screen" width="200">
  <img src="docs/screenshots/feed.png" alt="Feed Screen" width="200">
</p>

---

## 🚀 Quick Start

### Prerequisites
- Android Studio Koala (2024.1.2) or later
- JDK 17+
- Android SDK 34+

### Build & Run
```bash
# Clone
git clone https://github.com/yourname/pasture.git
cd pasture

# Open in Android Studio, then Run ▶️
# Or build from CLI:
./gradlew assembleDebug
```

### Install APK
```bash
# Debug build
adb install app/build/outputs/apk/debug/app-debug.apk

# Or download from Releases
```

---

## 🏗 Architecture

```
app/
├── core/
│   ├── data/           # Repository, Room DB, DataStore
│   ├── domain/         # Use cases, entities
│   └── ui/             # Theme, tokens, shared components
├── feature/
│   ├── today/          # TodayScreen, TodayViewModel
│   ├── herd/           # HerdScreen, AnimalDetail, HerdViewModel
│   ├── calendar/       # CalendarScreen, CalendarViewModel
│   └── feed/           # FeedScreen, FeedViewModel
├── navigation/         # AppDestination, NavGraph
└── di/                 # Hilt modules
```

**Tech Stack:**
- **Language**: Kotlin 2.0
- **UI**: Jetpack Compose + Material 3
- **Architecture**: MVVM + Clean Architecture
- **DI**: Hilt
- **DB**: Room + DataStore
- **Navigation**: Compose Navigation
- **Async**: Coroutines + Flow
- **Testing**: JUnit, Turbine, Compose Testing

---

## 🎨 Brand & Design

Pasture uses a custom **friendly & approachable** design system:

- **Colors**: Terracotta (primary), Mustard (accent), Sky (secondary), Cream (background)
- **Typography**: Quicksand (display) + DM Sans (UI)
- **Icon**: Friendly cow with ear tag — the signature mark

See [BRAND_GUIDE.md](brand/BRAND_GUIDE.md) for full specifications, color tokens, and integration guide.

### Compose Theme Integration
```kotlin
// In your Theme.kt
@Composable
fun PastureTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val scheme = if (darkTheme) PastureColors.DarkColorScheme else PastureColors.LightColorScheme
    MaterialTheme(colorScheme = scheme, content = content)
}
```

---

## 📦 Project Structure

```
pasture/
├── app/                    # Main app module
├── brand/                  # Brand assets (icons, colors, guide)
├── docs/                   # Documentation & screenshots
├── gradle/                 # Version catalogs, conventions
├── build.gradle.kts        # Root build config
├── settings.gradle.kts     # Module inclusion
└── gradle.properties       # Gradle settings
```

---

## 🤝 Contributing

1. Fork the repo
2. Create a feature branch: `git checkout -b feature/amazing-feature`
3. Commit changes: `git commit -m 'Add amazing feature'`
4. Push to branch: `git push origin feature/amazing-feature`
5. Open a Pull Request

Please read [CONTRIBUTING.md](CONTRIBUTING.md) for details on our code of conduct and pull request process.

---

## 📄 License

Distributed under the MIT License. See `LICENSE` for more information.

---

## 🙏 Acknowledgments

- **Material 3** — Beautiful, accessible components
- **Jetpack Compose** — Modern declarative UI
- **Room** — Robust local persistence
- **Hilt** — Painless dependency injection
- **Quicksand & DM Sans** — Lovely open-source fonts

---

<p align="center">
  Made with 🤠 for ranchers everywhere
</p>

<p align="center">
  <a href="https://github.com/yourname/pasture/issues">Report Bug</a> ·
  <a href="https://github.com/yourname/pasture/issues">Request Feature</a> ·
  <a href="https://github.com/yourname/pasture/discussions">Discussions</a>
</p>