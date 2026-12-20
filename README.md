<div align="center">

<img src="docs/screenshots/hero_banner.jpg" alt="NetPulse Banner" width="100%" />

# NetPulse

**A lightweight, ad-free, neumorphic Android network speed monitor with customizable status bar indicators, interactive charts, Eco screen-off mode, and local-only usage analytics.**

<p>
  <a href="https://github.com/PraiseTechzw/netindicator/releases/latest">
    <img src="https://img.shields.io/badge/Download_APK-Latest_Release-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Download Latest APK" />
  </a>
  <a href="https://github.com/PraiseTechzw/netindicator/releases">
    <img src="https://img.shields.io/github/v/release/PraiseTechzw/netindicator?style=for-the-badge&label=Release&color=00BFA5" alt="Latest Release" />
  </a>
  <a href="https://github.com/PraiseTechzw/netindicator/releases">
    <img src="https://img.shields.io/github/downloads/PraiseTechzw/netindicator/total?style=for-the-badge&label=Downloads&color=4285F4" alt="Total Downloads" />
  </a>
</p>

<p>
  <a href="https://github.com/PraiseTechzw/netindicator/actions/workflows/android-ci.yml">
    <img src="https://github.com/PraiseTechzw/netindicator/actions/workflows/android-ci.yml/badge.svg" alt="Android CI" />
  </a>
  <a href="https://github.com/PraiseTechzw/netindicator/actions/workflows/android-release.yml">
    <img src="https://github.com/PraiseTechzw/netindicator/actions/workflows/android-release.yml/badge.svg" alt="Android Release" />
  </a>
  <img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Min_SDK-24_(Android_7.0)-3DDC84?logo=android&logoColor=white" alt="Min SDK 24" />
  <img src="https://img.shields.io/badge/License-MIT-blue" alt="MIT License" />
</p>

[Download APK](#-download--install-apk) • [Features](#-features) • [Status Bar Styles](#-status-bar-indicator-styles) • [Visual Showcase](#-visual-showcase) • [Auto Releases](#-automated-github-releases) • [Architecture](#-architecture) • [Build](#-build-from-source) • [Developer](#-developer)

</div>

---

## 📥 Download & Install APK

1. Open the [**Latest Release page**](https://github.com/PraiseTechzw/netindicator/releases/latest).
2. Under **Assets**, download **`NetPulse-v*.apk`** (plus optional `.sha256` checksum file).
3. Tap the downloaded APK on your Android phone (**Android 7.0 / API 24 or newer**).
4. If Android asks, allow installs from your browser or file manager.
5. Open **NetPulse**, allow notification permission once, and your live speed appears immediately.

> **100% Free & Ad-Free** — No ads, no pop-up spam, no account required, and no cloud telemetry.

---

## 🎨 Visual Showcase

> *Note: The images below are UI concept/showcase renders illustrating NetPulse's matte ceramic light theme, dual-shadow neumorphic depth, and dark machined-slate appearance.*

| Dashboard (Light) | Data Usage (Light) | Status Bar & Settings (Dark) |
| :---: | :---: | :---: |
| <img src="docs/screenshots/dashboard.jpg" alt="NetPulse Dashboard UI Showcase" width="260" /> | <img src="docs/screenshots/data_usage.jpg" alt="NetPulse Data Usage UI Showcase" width="260" /> | <img src="docs/screenshots/dark_settings.jpg" alt="NetPulse Dark Settings and Status Bar Showcase" width="260" /> |

---

## ✨ Features

### ⚡ Low-CPU, Battery-Friendly Speed Engine
- **Zero Per-Second Buffer Churn**: Reuses a single `96×96` `Bitmap`, `Canvas`, `Paint` set, and `Typeface` instead of reallocating every tick.
- **Smart Binder Diff-Checking**: Skips `NotificationManager.notify()` whenever the speed, icon, or readout hasn't changed—eliminating `system_server` CPU spikes and overheating.
- **Automatic Screen-Off Pause**: Stops polling and redraws while your phone is locked (default ON), resuming immediately with clean baselines on unlock.
- **Selectable Refresh Rates**: Choose between **`1s Fast`**, **`2s Eco`**, and **`3s Ultra`** directly in Settings.
- **Accurate Offline & Hotspot Tracking**: Never logs phantom data when offline, tracks mobile vs. Wi-Fi deltas accurately across tethering/hotspots, resets cleanly at midnight, and survives Recents swipe-away via `START_STICKY`.

### 🎯 Customizable Status Bar & Compact Mode
- **Compact Mode (Default ON)**: Keeps the notification shade to a single slim, quiet line (`↓ 1.2 MB/s  ↑ 240 KB/s  •  142 MB`) with no auto-expanded dropdown clutter.
- **True Hide When Offline**: Uses a silent `IMPORTANCE_MIN` channel when disconnected (no stuck white box or empty circle) and immediately restores on reconnect.
- **Live Designer Preview**: Interactive dark status bar simulator right inside **Settings** with 5 indicator styles and 4 readout modes (`Down + Up`, `Total`, `Down`, `Up`).
- **Android OS Transparency**: Built-in Help & FAQ clearly explains Android's left-side icon rule and foreground notification requirement.

### 📊 Interactive Neumorphic Charts
- **Dashboard**: Sculpted live speed gauge, animated metric tiles, mini Wi-Fi/Mobile split bar, and a 28-sample rolling throughput waveform sparkline.
- **Data Usage**: Animated **Wi-Fi vs. Mobile Donut ring**, interactive **7-day stacked traffic bar chart**, and day-detail **Bottom Sheet with Grabber** when tapping any history row.
- **Statistics**: Range selector (`7d / 14d / 30d`), interactive **Download vs. Upload dual bar chart**, and smooth cubic-Bézier **Ping Latency trend line**.

### 🧭 Polished Navigation & Standard Native Controls
- **Floating Neumorphic Pill Bar**: 4 root tabs that shrink on scroll, tap-to-top, remember scroll/filter state, animate paired icons, show diagnostic issue badges, and fire light haptics.
- **Standard Material 3 Controls**: Confirmation **Action Sheets** (with Grabber) before clearing data, snapping **Picker Wheel** sheets + accessible M3 **Sliders**, live **Search bar** & three-dot **Overflow menu** on Event Log, expandable **Accordions** on Diagnostics & Help, contextual **Tooltips**, and persistent actionable **Banners**.
- **Focus Mode Pages**: **System Diagnostics**, **Event Log**, **Help & FAQ**, and **About & Developer** hide the bottom tab bar for distraction-free reading.
- **Dual-Mode Neumorphism & Branding**: Matte ceramic light (`#E6ECF2`) and machined slate dark (`#1E242D`), bundled **Plus Jakarta Sans** + **JetBrains Mono** fonts, custom adaptive/monochrome launcher icon, and theme-aware AndroidX SplashScreen.

---

## 📶 Status Bar Indicator Styles

| Style ID | Label | Visual Style |
| :--- | :--- | :--- |
| `PILL_BADGE` | **Pill** | Rounded high-contrast capsule with crisp cut-out numeral *(default)* |
| `STACKED` | **Stacked** | Classic two-line numeric value over compact unit (`KB`, `MB`) |
| `PULSE_BARS` | **Bars** | Numeric speed paired with 4 live signal-style activity bars |
| `DUAL_SPLIT` | **Split** | Side-by-side stacked download (`↓`) and upload (`↑`) micro rows |
| `MINIMAL_ARC` | **Arc** | Sleek radial NetPulse gauge symbol |

---

## 🤖 Automated GitHub Releases

Every time changes are synced/pushed to `main` (or a `v*` tag is pushed), GitHub Actions automatically:

1. Runs unit tests (`./gradlew testDebugUnitTest`).
2. Builds the installable APK (`./gradlew assembleDebug`).
3. Generates a **SHA-256 checksum** file.
4. Creates and pushes a **Git tag** (e.g. `v1.1.<run_number>`, or your exact `v*` tag).
5. Generates **Release Notes** from commit history + install instructions.
6. Publishes a **GitHub Release** marked **Latest** with the APK attached for direct download.

Workflows live in:
- [`.github/workflows/android-ci.yml`](.github/workflows/android-ci.yml) — Pull request build & test verification.
- [`.github/workflows/android-release.yml`](.github/workflows/android-release.yml) — Automatic tagging, release notes, and downloadable APK publishing.

---

## 🏗️ Architecture

```text
app/src/main/java/com/praisetechzw/netindicator/
├── data/
│   ├── local/            # Room database, DAOs, entities (DailyUsage, NetworkEvent)
│   ├── mapper/           # Entity ↔ Domain mappers
│   ├── preferences/      # DataStore preferences (theme, status bar, eco, compact mode)
│   └── repository/       # NetworkRepositoryImpl
├── di/                   # Hilt modules (Database, Engine, Repository)
├── domain/               # Models, repository contract, use cases
├── engine/
│   ├── service/          # NetPulseService, NetPulseNotificationManager, BootReceiver, ServiceController
│   ├── NetworkMonitor.kt
│   ├── NetworkStateDetector.kt
│   ├── SpeedFormatter.kt
│   └── TrafficStatsNetworkMonitor.kt
├── navigation/           # Screen, BottomNavItem, NavGraph, FloatingPillTabBar, Scroll/Badge helpers
└── ui/
    ├── about/            # About & Developer screen (Praise Masunga)
    ├── components/       # NeumorphicModifiers, Controls, Charts, Animations, StandardAppParts
    ├── dashboard/        # Live gauge, waveform, banners, daily split
    ├── diagnostics/      # Focus Mode expandable permission/battery accordions
    ├── help/             # Focus Mode FAQ accordions
    ├── history/          # Focus Mode searchable/filterable Event Log + overflow menu
    ├── settings/         # Status Bar Designer, Eco controls, Picker Wheels, Action Sheet
    ├── stats/            # 7/14/30d dual speed bar chart & ping latency trend
    ├── theme/            # Light/Dark Neumorphic color schemes & bundled fonts
    └── usage/            # Donut ring, 7d stacked bar chart, day-detail bottom sheet
```

---

## 🛠️ Build From Source

```bash
git clone https://github.com/PraiseTechzw/netindicator.git
cd netindicator

# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug
```

- Requires **JDK 17+**, **Android SDK 35** (`minSdk = 24`, `targetSdk = 35`).
- No API keys, Firebase config, or secrets required.

---

## 🔐 Permissions

| Permission | Type | Purpose |
| :--- | :--- | :--- |
| `INTERNET` | Normal | Run user-initiated connectivity/ping diagnostics |
| `ACCESS_NETWORK_STATE` | Normal | Detect active Wi-Fi, Mobile Data, VPN, or Disconnected state |
| `ACCESS_WIFI_STATE` | Normal | Read current Wi-Fi link metadata for dashboard and diagnostics |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_DATA_SYNC` | Normal | Keep the live speed monitor running reliably |
| `RECEIVE_BOOT_COMPLETED` | Normal | Optionally restart monitoring after device reboot or app update |
| `POST_NOTIFICATIONS` | Runtime (API 33+) | Display the status bar speed icon and notification |

> **Privacy Guarantee**: NetPulse does **not** request location, storage, or contact permissions, contains zero ads or tracking SDKs, and never sends usage history to any external server.

---

## 👨‍💻 Developer

- **Name:** Praise Masunga (`PraiseTechzw`)
- **WhatsApp:** [`+263 78 622 3289`](https://wa.me/263786223289)
- **GitHub:** [github.com/PraiseTechzw/netindicator](https://github.com/PraiseTechzw/netindicator)

---

## 🤝 Contributing & License

- Read [CONTRIBUTING.md](CONTRIBUTING.md), [CHANGELOG.md](CHANGELOG.md), and [SECURITY.md](SECURITY.md).
- Report issues via [Bug Report](.github/ISSUE_TEMPLATE/bug_report.md) or [Feature Request](.github/ISSUE_TEMPLATE/feature_request.md).
- Licensed under the **MIT License** — see [LICENSE](LICENSE).
