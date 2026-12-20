# Contributing to NetPulse

Thank you for considering contributing to **NetPulse**! Whether you are fixing a bug, adding a new status bar renderer, improving accessibility, or refining documentation, your help is appreciated.

## Getting Started

1. Fork the repository and create a new branch from `main`:
   ```bash
   git checkout -b feat/your-feature-name
   ```
2. Open the project in Android Studio or build from the command line with JDK 17+:
   ```bash
   ./gradlew assembleDebug
   ./gradlew testDebugUnitTest
   ```
3. Keep your pull request focused on a single cohesive change.

## Code & Design Conventions

- **Language & Architecture**: Kotlin, Jetpack Compose, Material 3, MVVM + Clean Architecture, Hilt, Room, and DataStore.
- **Neumorphic Styling**: Use `MaterialTheme.colorScheme` and `LocalNeumorphicColors` tokens from `ui/theme/Color.kt` instead of hardcoding colors inside composables.
- **Motion & Accessibility**:
  - Keep animations between **150 ms and 400 ms**.
  - Respect the system Reduce Motion setting via `rememberReducedMotion()`.
  - Ensure all interactive targets are at least **`48.dp × 48.dp`**.
  - Provide meaningful `contentDescription` values for icons and images.
  - Add `Modifier.testTag("...")` in `snake_case` to primary interactive elements.
- **No Unnecessary Permissions**: NetPulse is strictly local-only. Do not add network, tracking, or broad storage permissions.
- **No Extra Dependencies Without Justification**: Prefer existing Jetpack and project dependencies whenever possible.

## Testing Checklist Before Opening a PR

- [ ] `./gradlew assembleDebug` succeeds without new warnings or errors
- [ ] Verified in both **Light (Ceramic)** and **Dark (Machined Slate)** themes
- [ ] Verified with **Reduce Motion** enabled (`Animator duration scale = 0x`)
- [ ] Verified **TalkBack** navigation, labels, and custom tab actions
- [ ] Checked layout spacing on both compact phones and larger screens

## Submitting a Pull Request

1. Push your branch to your fork.
2. Open a Pull Request filling out `.github/PULL_REQUEST_TEMPLATE.md`.
3. Attach screenshots or screen recordings for any UI or status bar changes.

By contributing, you agree that your contributions will be licensed under the [MIT License](LICENSE).
