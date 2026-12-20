# Security Policy

## Privacy First

**NetPulse** is designed to be local-first:
- Uses `INTERNET` strictly for user-configured ping host diagnostics (no analytics SDKs or cloud backend).
- Does **not** transmit telemetry, network history, or usage statistics off your device.
- Stores all historical metrics and preferences locally via **Room** and **Jetpack DataStore**.

## Supported Versions

| Version | Supported |
| :--- | :---: |
| `1.1.x` | ✅ |
| `1.0.x` | ⚠️ Security fixes only |

## Reporting a Vulnerability

If you discover a security or privacy issue in NetPulse:

1. **Do not** open a public issue containing exploit details or sensitive device information.
2. Report the issue privately via GitHub Security Advisories on the repository (`Security` tab → `Report a vulnerability`) or by contacting the maintainer directly through the repository profile.
3. Please include:
   - Affected version and Android API level
   - Steps to reproduce
   - Expected vs. actual behavior
   - Any relevant logs (with personal identifiers removed)

We aim to acknowledge reports promptly and release fixes as quickly as possible.
