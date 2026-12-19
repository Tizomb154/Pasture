[pasture_readme.md](https://github.com/user-attachments/files/36592830/pasture_readme.md)
<div align="center">

  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="brand/hero-banner-dark.png">
    <img alt="Pasture — Friendly cattle management for modern ranchers" src="brand/hero-banner.jpeg" width="100%">
  </picture>

  <br />

  <h1>Pasture</h1>
  <p><strong>Friendly cattle management for modern ranchers</strong></p>
  <p>Track your herd, schedule tasks, manage feed recipes, and stay on top of every animal — all from your phone.</p>

  <!-- CTA Buttons -->
  <p>
    <a href="https://github.com/Tizomb154/pasture/releases/latest">
      <img src="https://img.shields.io/badge/Download-APK-%23C96A4A?style=for-the-badge&logo=android&logoColor=white" alt="Download APK">
    </a>
    <a href="#-features">
      <img src="https://img.shields.io/badge/Explore-Features-%236BA3D6?style=for-the-badge" alt="Explore Features">
    </a>
    <a href="brand/BRAND_GUIDE.md">
      <img src="https://img.shields.io/badge/Brand-Guide-%23D4A843?style=for-the-badge" alt="Brand Guide">
    </a>
  </p>

  <!-- Tech Stack Badges -->
  <p>
    <img src="https://img.shields.io/badge/Android-8%2B-%23C96A4A?style=flat-square&logo=android&logoColor=white" alt="Android 8+">
    <img src="https://img.shields.io/badge/Kotlin-2.0-%237F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.0">
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-%234285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
    <img src="https://img.shields.io/badge/DI-Koin-%23D4A843?style=flat-square" alt="Koin">
    <img src="https://img.shields.io/badge/License-MIT-%232D2D2D?style=flat-square" alt="MIT License">
  </p>

</div>

---

## ✨ Features

| Module | Description |
| :--- | :--- |
| **☀️ Today** | Your daily dashboard — tasks due, alerts, and animals needing attention |
| **🐄 Herd** | Browse, search, and manage every animal with photos, ear tags & full history |
| **📅 Calendar** | Breeding dates, vet visits, and treatments — never miss an appointment |
| **🌾 Feed** | Create recipes, track inventory, and calculate rations per pen |

---

## 📱 Screenshots

<div align="center">
  <table>
    <tr>
      <td align="center"><b>Today</b><br><img src="docs/screenshots/today.png" width="190" alt="Today Screen"></td>
      <td align="center"><b>Herd</b><br><img src="docs/screenshots/herd.png" width="190" alt="Herd Screen"></td>
      <td align="center"><b>Calendar</b><br><img src="docs/screenshots/calendar.png" width="190" alt="Calendar Screen"></td>
      <td align="center"><b>Feed</b><br><img src="docs/screenshots/feed.png" width="190" alt="Feed Screen"></td>
    </tr>
  </table>
</div>

---

## 🎨 Design System

Pasture uses a custom **friendly & approachable** design system with full **Light** and **Dark Mode** support:

| Role | Color | Hex | Usage |
| :--- | :---: | :---: | :--- |
| **Primary** | ![Terracotta](https://img.shields.io/badge/-%20-C96A4A?style=flat-square) | `#C96A4A` | Buttons, FAB, primary actions |
| **Accent** | ![Mustard](https://img.shields.io/badge/-%20-D4A843?style=flat-square) | `#D4A843` | Ear tags, highlights, warnings |
| **Secondary** | ![Sky](https://img.shields.io/badge/-%20-6BA3D6?style=flat-square) | `#6BA3D6` | Calendar, info actions |
| **Background** | ![Cream](https://img.shields.io/badge/-%20-FDF6E3?style=flat-square) | `#FDF6E3` | Light background (Dark: `#1E1C18`) |

> 📖 See [`brand/BRAND_GUIDE.md`](brand/BRAND_GUIDE.md) for typography (**Quicksand** + **DM Sans**), icon specs, and Android Compose integration details.

---

## 🛠 Tech Stack & Architecture

Built following **MVVM + Clean Architecture** and Material 3 design principles:

- **Language:** Kotlin 2.0 + Coroutines & Flow
- **UI:** Jetpack Compose + Material 3
- **DI:** Koin
- **Persistence:** Room + DataStore
- **Navigation:** Compose Navigation
- **Testing:** JUnit, Turbine, Compose Testing

<details>
<summary><b>📂 View project structure</b></summary>

```text
pasture/
├── app/
│   └── src/main/java/com/farm/cattlemanager/
│       ├── core/
│       │   ├── data/           # Repository, Room DB, DataStore
│       │   ├── domain/         # Use cases, entities
│       │   └── ui/             # Theme, PastureColors, shared components
│       ├── feature/
│       │   ├── today/          # TodayScreen, TodayViewModel
│       │   ├── herd/           # HerdScreen, AnimalDetail, HerdViewModel
│       │   ├── calendar/       # CalendarScreen, CalendarViewModel
│       │   └── feed/           # FeedScreen, FeedViewModel
│       ├── navigation/         # AppDestination, NavGraph
│       └── di/                 # Koin modules
├── brand/                      # SVGs, social preview, BRAND_GUIDE.md
└── docs/                       # Screenshots & documentation
```
</details>

---

## 🚀 Quick Start

### Prerequisites
- Android Studio Koala (2024.1.2) or later
- JDK 17+
- Android SDK 34+

### Build & Run
```bash
# Clone the repository
git clone https://github.com/Tizomb154/pasture.git
cd pasture

# Open in Android Studio and hit Run, or build from CLI:
./gradlew assembleDebug

# Install on a connected device/emulator
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/amazing-feature`
3. Commit your changes: `git commit -m 'Add amazing feature'`
4. Push to the branch: `git push origin feature/amazing-feature`
5. Open a Pull Request

---

## 📄 License

Distributed under the **MIT License**. See `LICENSE` for more information.

<div align="center">
  <br />
  <img src="brand/Icon-posture-small.svg" width="48" alt="Pasture icon">
  <p>Made with 🤠 for ranchers everywhere</p>
  <p>
    <a href="https://github.com/Tizomb154/pasture/issues">Report Bug</a> ·
    <a href="https://github.com/Tizomb154/pasture/issues">Request Feature</a> ·
    <a href="https://github.com/Tizomb154/pasture/discussions">Discussions</a>
  </p>
</div>
