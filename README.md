<div align="center">

<img src="docs/screenshots/hero_banner.jpg" alt="NetPulse Banner" width="100%" />

# NetPulse

**A tactile, neumorphic Android network speed monitor with customizable status bar indicators, real-time throughput waveforms, and local-only usage analytics.**

![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-BOM_2024.09-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Material 3](https://img.shields.io/badge/Material_3-Neumorphic-00BFA5?style=for-the-badge)
![Min SDK](https://img.shields.io/badge/Min_SDK-24_(Android_7.0)-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)

[Features](#-features) • [Status Bar Styles](#-status-bar-indicator-styles) • [Visual Showcase](#-visual-showcase) • [Architecture](#-architecture) • [Build](#-getting-started) • [Permissions](#-permissions) • [Contributing](CONTRIBUTING.md)

</div>

---

## ✨ Overview

**NetPulse** (`com.praisetechzw.netindicator`) keeps your live download and upload speed visible at a glance right in the Android status bar, paired with a calm, ceramic-styled **Neumorphic** dashboard in both light and dark modes. Everything runs locally on your device using Android's `TrafficStats`, Room, and Jetpack DataStore—no accounts, no cloud sync, and no external telemetry.

---

## 🎨 Visual Showcase

> *Note: The images below are generated UI concept/showcase renders illustrating NetPulse's matte ceramic light theme, dual-shadow neumorphic depth, and dark machined-slate appearance.*

| Dashboard (Light) | Data Usage (Light) | Status Bar & Settings (Dark) |
| :---: | :---: | :---: |
| <img src="docs/screenshots/dashboard.jpg" alt="NetPulse Dashboard UI Showcase" width="260" /> | <img src="docs/screenshots/data_usage.jpg" alt="NetPulse Data Usage UI Showcase" width="260" /> | <img src="docs/screenshots/dark_settings.jpg" alt="NetPulse Dark Settings and Status Bar Showcase" width="260" /> |

---

## 🚀 Features

### 📊 Live Network Telemetry
- **Real-time Speed Engine**: Samples device traffic via `TrafficStats` with guards against sleep/wake delta spikes (`> 10 GB` delta filtering).
- **Rolling Throughput Waveform**: Smooth, live-updating sparkline tracking the latest 28 real throughput samples plus session peak speed.
- **Persistent Foreground Service**: Automatically tracks network transitions (`Wi-Fi`, `Mobile Data`, `VPN`, `Disconnected`), persists snapshots every 30 seconds of active traffic, and provides a one-tap **Stop** action directly from the notification shade.
- **Boot Auto-Start**: Optional `BroadcastReceiver` to resume monitoring after device reboot.

### 🎯 Customizable Status Bar & Notification
- **Live Designer Preview**: Interactive dark status bar simulator right inside **Settings** so you can preview every style before switching.
- **Flexible Readout Modes**: Choose between Upload & Download, Download Only, Upload Only, or Combined Total speed.
- **Offline Auto-Hide**: Option to hide the persistent status bar speed badge when disconnected to keep your status bar quiet.
- **Rich Notification Details**: Shows live speeds, optional detailed breakdown, and today's cumulative usage subtext (`Today <bytes>`).

### 🧭 Thoughtful Navigation (10 Native Patterns)
- **Floating Neumorphic Pill Bar**: Shrinks cleanly on scroll down (`70.dp → 54.dp`) and expands back the moment you scroll up.
- **Tap to Top**: Tapping the active tab smoothly scrolls back to the top of its screen.
- **Per-Tab State Memory**: Every tab remembers its scroll position, range filters (`7 / 14 / 30` days), and view state.
- **Focus Mode Routes**: **Diagnostics** and **Event History** hide the bottom tab bar and display a raised neumorphic Back medallion so you can focus without distractions.
- **Animated Paired Icons**: Crisp `Outlined → Filled` icon transitions with gentle spring feedback.
- **Meaningful Badges**: Displays a live badge count for active diagnostic issues (notification permission / battery optimization) and clears once reviewed.
- **Long-Press Shortcuts**: Press and hold tabs for quick contextual actions (also exposed as TalkBack custom actions).
- **Collapsing Large Titles**: Material 3 `LargeTopAppBar` with `exitUntilCollapsedScrollBehavior` across root tabs.
- **Predictive Back Support**: Enabled via `android:enableOnBackInvokedCallback="true"` with smooth pop transitions.
- **Reduce Motion & Haptics**: Live `ContentObserver` monitoring `ANIMATOR_DURATION_SCALE` honors system Reduce Motion settings across all 180–300 ms animations, paired with subtle tab-change haptics.

### 💎 Dual-Mode Neumorphism & Branding
- **Matte Ceramic Light (`#E6ECF2`) & Machined Slate Dark (`#1E242D`)**: Dual-shadow raised cards, carved inset wells, tactile sliders, segmented chips, and hardware-safe `BlurMaskFilter` depth on API 24+.
- **Bundled Typography**: Ships locally with **Plus Jakarta Sans** for clean UI hierarchy and **JetBrains Mono** for rock-steady tabular telemetry digits.
- **Adaptive Launcher Icon & Splash Screen**: Custom neumorphic adaptive icon with monochrome themed icon support, multi-density PNGs, and a theme-aware AndroidX SplashScreen.

### 🗄️ Local History & Analytics
- **Daily Usage Breakdown**: Track Wi-Fi vs. mobile usage over time with Room persistence.
- **Statistics & Uptime**: Inspect 7-, 14-, and 30-day averages, peaks, and uptime percentages.
- **Event History Log**: Inspect recorded network state transitions and active traffic snapshots.
- **Diagnostics Center**: Guided checks for notifications permission and battery optimization exemptions.

---

## 📶 Status Bar Indicator Styles

Switch instantly between five bespoke status bar icon renderers from **Settings → Status Bar Designer**:

| Style ID | Label | Visual Style |
| :--- | :--- | :--- |
| `PILL_BADGE` | **Pill Badge** | Rounded high-contrast badge with crisp cut-out speed numeral *(default)* |
| `STACKED` | **Stacked** | Classic two-line numeric value over compact unit (`KB/s`, `MB/s`) |
| `PULSE_BARS` | **Pulse Bars** | Signal-style vertical activity bars that rise with live throughput |
| `DUAL_SPLIT` | **Dual Split** | Side-by-side download/upload directional indicator with split balance |
| `MINIMAL_ARC` | **Minimal Arc** | Sleek radial gauge arc reflecting relative transfer intensity |

---

## 🏗️ Architecture

NetPulse follows **MVVM + Clean Architecture** with unidirectional data flow using Kotlin Coroutines and `StateFlow`:

```text
app/src/main/java/com/praisetechzw/netindicator/
├── data/
│   ├── local/            # Room database, DAOs, entities (DailyUsage, NetworkEvent)
│   ├── mapper/           # Entity ↔ Domain mappers
│   ├── preferences/      # DataStore preferences (theme, status bar style, modes)
│   └── repository/       # NetworkRepositoryImpl
├── di/                   # Hilt modules (Database, Engine, Repository)
├── domain/
│   ├── model/            # NetworkModels & NetworkState enum
│   ├── repository/       # NetworkRepository interface
│   └── usecase/          # GetNetworkStatsUseCase, PruneOldDataUseCase
├── engine/
│   ├── service/          # NetPulseService, NetPulseNotificationManager, BootReceiver
│   ├── NetworkMonitor.kt
│   ├── NetworkStateDetector.kt
│   ├── SpeedFormatter.kt
│   └── TrafficStatsNetworkMonitor.kt
├── navigation/
│   ├── components/       # FloatingPillTabBar, TabScrollState, NavigationMotion, Badges
│   ├── BottomNavItem.kt
│   ├── NetIndicatorNavGraph.kt
│   └── Screen.kt
└── ui/
    ├── components/       # NeumorphicModifiers, Controls, TelemetryVisuals, Animations, PreviewCard
    ├── dashboard/        # Live gauge, waveform sparkline, speed cards
    ├── diagnostics/      # Focus Mode health checks
    ├── history/          # Focus Mode network event log
    ├── settings/         # Status Bar Designer, theme & service preferences
    ├── stats/            # 7/14/30-day analytics & uptime
    ├── theme/            # Color, Type, Theme (LocalNeumorphicColors)
    └── usage/            # Daily Wi-Fi / Mobile usage breakdowns
```

### Tech Stack
- **Language**: Kotlin 2.0.21
- **UI**: Jetpack Compose (BOM `2024.09.03`), Material 3, AndroidX SplashScreen
- **Navigation**: Navigation Compose `2.8.1` with Predictive Back
- **DI**: Dagger Hilt `2.51.1`
- **Persistence**: Room `2.6.1` (KSP) & Jetpack DataStore Preferences
- **Concurrency**: Kotlin Coroutines & Flow (`collectAsStateWithLifecycle`)

---

## 🛠️ Getting Started

### Prerequisites
- Android Studio Ladybug (or newer) / JDK 17+
- Android SDK Platform **35** (`minSdk = 24`, `targetSdk = 35`)

### Clone & Build

```bash
git clone https://github.com/PraiseTechzw/netindicator.git
cd netindicator

# Build debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew testDebugUnitTest
```

### Notes
- No API keys, Firebase configuration, or `local.properties` secrets are required.
- All telemetry is measured directly on the device using Android system APIs.

---

## 🔐 Permissions

NetPulse adheres to least-privilege principles and only requests permissions needed for real-time monitoring:

| Permission | Type | Purpose |
| :--- | :--- | :--- |
| `INTERNET` | Normal | Run user-initiated connectivity/ping diagnostics against the configured host |
| `ACCESS_NETWORK_STATE` | Normal | Detect active Wi-Fi, Mobile Data, VPN, or Disconnected state |
| `ACCESS_WIFI_STATE` | Normal | Read current Wi-Fi link metadata for dashboard and diagnostics |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_DATA_SYNC` | Normal | Keep the live speed monitor running reliably in the status bar |
| `RECEIVE_BOOT_COMPLETED` | Normal | Optionally restart the speed monitor after device reboot or app update |
| `POST_NOTIFICATIONS` | Runtime (API 33+) | Display the persistent status bar speed icon and notification |

> **Privacy Guarantee**: NetPulse does **not** request location, storage, or contact permissions, and never sends your traffic logs or usage history to any external server.

---

## 🗺️ Roadmap

- [ ] Per-app live bandwidth breakdown (with optional Usage Access permission)
- [ ] Configurable monthly data cap alerts and billing-cycle reset dates
- [ ] Home screen Glance widget with live throughput mini-sparkline
- [ ] Export daily usage & event logs to CSV/JSON

---

## 🤝 Contributing

Contributions, bug reports, and UI polish ideas are welcome! Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request.

- Report bugs using our [Bug Report template](.github/ISSUE_TEMPLATE/bug_report.md)
- Suggest improvements using our [Feature Request template](.github/ISSUE_TEMPLATE/feature_request.md)
- Review our [Security Policy](SECURITY.md) and [Changelog](CHANGELOG.md)

---

## 📄 License

Distributed under the **MIT License**. See [LICENSE](LICENSE) for details.

<div align="center">
Made with care by <strong>PraiseTechzw</strong>
</div>
