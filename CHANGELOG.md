# Changelog

All notable changes to **NetPulse** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.1.0] - 2026-12-20

### Added
- **Customizable Status Bar Speed Indicators**: 5 selectable live status bar icon styles (`Pill Badge`, `Stacked`, `Pulse Bars`, `Dual Split`, `Minimal Arc`) rendered dynamically in `NetPulseNotificationManager`.
- **Interactive Status Bar Designer**: Live simulated dark status bar preview card inside Settings with style selectors, readout mode chips (`Upload & Download`, `Download Only`, `Upload Only`, `Combined Total`), and an offline auto-hide toggle.
- **Rich Notification Controls**: Added `Today <bytes>` cumulative usage subtext and a quick **Stop** notification action (`ACTION_STOP`).
- **Live Throughput Animations**: Added staggered reveal animations, animated telemetry digits, and a live 28-sample rolling throughput waveform sparkline on the Dashboard (all Reduce Motion–aware).
- **10-Pattern Navigation System**: Floating neumorphic pill bottom bar that shrinks on scroll, tap-to-top, per-tab scroll and filter memory, Focus Mode screens (`Diagnostics` and `History`), paired animated icons, live diagnostic issue badges, long-press shortcuts with TalkBack custom actions, collapsing `LargeTopAppBar` titles, predictive back support, and subtle haptics.
- **Dual-Mode Neumorphic Redesign**: Full matte ceramic light theme (`#E6ECF2`) and machined slate dark theme (`#1E242D`) with hardware-safe dual shadows, custom neumorphic controls, and bundled **Plus Jakarta Sans** + **JetBrains Mono** fonts.
- **Custom App Icon & Splash Screen**: Adaptive neumorphic launcher icon with monochrome themed variant, multi-density PNG/round PNG icons, refined status notification icon, and theme-aware AndroidX SplashScreen.
- **GitHub Documentation & Community Templates**: Added comprehensive `README.md` with showcase visuals, `CONTRIBUTING.md`, `SECURITY.md`, `LICENSE`, issue templates, and PR template.

### Fixed
- Eliminated duplicate Flow collector leaks in `NetPulseService` by properly scoping and canceling watcher jobs.
- Added sleep/wake delta spike guard (`> 10 GB`) inside `TrafficStatsNetworkMonitor`.
- Added idempotent registration/unregistration guard in `NetworkStateDetector` to prevent duplicate `NetworkCallback` exceptions.
- Fixed `NetworkState` mapping for VPN transitions and persisted real network transitions and periodic active traffic snapshots into Room for `History` and `Stats`.
- Resolved `StatsScreen` uptime progress calculation type mismatch and `navigation-compose` transition compatibility on API 24–35.

### Changed
- Renamed launcher label from `My Application` to `NetPulse`.
- Removed Windows-specific `org.gradle.java.home` path from `gradle.properties` for portable builds.

## [1.0.0] - Initial Import

### Added
- Baseline `PraiseTechzw/netindicator` Android project with Kotlin, Jetpack Compose, Hilt, Room, DataStore, `TrafficStats` engine, foreground service, Dashboard, Usage, Stats, Diagnostics, History, and Settings screens.
