# Kali Linux Toolkit — Unofficial Android App

Kali Linux-inspired Android cybersecurity learning toolkit. This is **not an official Kali Linux or Offensive Security product**.

## Current starter features
- DNS lookup
- HTTPS/TLS connection check and selected security-header visibility check
- Limited TCP reachability check for RFC1918 private IPv4 addresses only
- On-device password strength estimate (password is not transmitted)
- Bengali safety notes

## Build
1. Open this repository in Android Studio.
2. Use JDK 17 and Android SDK Platform 35.
3. Sync Gradle, then run the app on an Android device or emulator.
4. Build APK: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

A GitHub Actions workflow builds a debug APK on pushes and stores it as a workflow artifact.

## Important
This is an early starter project, not a full Kali Linux distribution and not a production penetration-testing suite. It does not include exploit automation, credential theft, password cracking, stealth, or unauthorized Wi-Fi access. Only test systems and networks you own or have explicit permission to assess.
