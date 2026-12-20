# Changelog

All notable changes to **NetPulse** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.1.0] - 2026-12-20

### Added
- **Automated GitHub CI & Release Workflows**: Added `.github/workflows/android-ci.yml` (PR builds & unit tests) and `.github/workflows/android-release.yml` (automatic Git tagging, commit-based release notes, SHA-256 checksums, and downloadable APK publishing on every sync/push or `v*` tag).
- **Interactive Neumorphic Charts**:
  - Animated **Wi-Fi vs. Mobile Donut ring** and **7-day stacked traffic bar chart** on **Data Usage**.
  - Interactive **Download vs. Upload dual bar chart** and smooth cubic-Bézier **Ping Latency trend line** on **Statistics**.
  - Mini Wi-Fi/Mobile split bar inside **Dashboard → Today's Usage**.
- **New Focus Mode Pages**:
  - **About & Developer (`AboutScreen`)** crediting **Praise Masunga** (`PraiseTechzw`) with direct WhatsApp chat (`+263 78 622 3289`), copy number, GitHub link, and local-first privacy card.
  - **Help & FAQ (`HelpScreen`)** with expandable accordions explaining Android status-bar placement, Compact Mode, battery saving, offline hiding, and privacy.
- **Compact Mode & Eco Battery Controls**:
  - **Compact Mode** (enabled by default) renders a single slim quiet line in the notification shade.
  - **Pause When Screen Off** (enabled by default) halts polling and redraws while locked.
  - Selectable **Speed Refresh Rate** (`1s Fast` / `2s Eco` / `3s Ultra`).
- **Standard Native Material 3 App Parts**:
  - Confirmation **Action Sheets** with Grabber before clearing all data or event logs.
  - Snapping **Picker Wheel** bottom sheets paired with accessible M3 **Sliders** for Polling Interval and Data Retention.
  - Live **Search bar**, filter chips, and three-dot **Overflow menu** on **Event Log**.
  - Persistent actionable **Banners** on **Dashboard** (replacing repeated runtime permission modals).
  - Day-detail **Bottom Sheet** with Grabber on **Data Usage**.
  - Expandable troubleshooting **Accordions** on **System Diagnostics** and contextual **Tooltips**.
- **Customizable Status Bar Speed Indicators**: 5 selectable styles (`Pill`, `Stacked`, `Bars`, `Split`, `Arc`) with live preview designer in **Settings**.
- **Custom App Icon, Splash Screen & Neumorphic Redesign**: Adaptive + monochrome launcher icon, light/dark SplashScreen, matte ceramic light & machined slate dark themes, and bundled `Plus Jakarta Sans` + `JetBrains Mono` fonts.

### Fixed
- Eliminated `system_server` CPU spikes and RAM churn by reusing a single `96×96` bitmap/paint buffer and diff-checking notification updates before calling `notify()`.
- Fixed stuck/zero speed readings by resetting `TrafficStats` baselines only on real network transitions instead of every callback emission.
- Prevented secondary network flaps from hiding active Wi-Fi/Cellular indicators by always evaluating `activeNetwork`.
- Fixed offline indicator hiding with a silent `IMPORTANCE_MIN` channel (eliminating empty white boxes/circles) and instant recovery on reconnect.
- Stopped phantom offline usage accumulation, fixed midnight rollover for `Today's Usage`, added spike/sleep-gap guards, and tracked mobile/hotspot deltas separately.
- Fixed coroutine scope leaks in `BootReceiver`, guarded Android 12+ background foreground-service launches in `ServiceController`, added clean teardown in `NetPulseService.onDestroy()`, and preserved background monitoring on Recents swipe-away.
- Corrected icons across **Dashboard** (`VPN`), **Diagnostics** (`Memory` + dynamic sensor icon), **Event Log** (per-network leading icons), **Settings**, and tab long-press shortcuts.

### Changed
- Renamed launcher label from `My Application` to `NetPulse`.
- Removed Windows-specific `org.gradle.java.home` path from `gradle.properties` for portable CI/local builds.

## [1.0.0] - Initial Import

### Added
- Baseline `PraiseTechzw/netindicator` Android project with Kotlin, Jetpack Compose, Hilt, Room, DataStore, `TrafficStats` engine, foreground service, and core screens.
