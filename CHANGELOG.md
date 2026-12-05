# Changelog

## 0.4.0 — Material You UI overhaul

- Rebuilt the application interface with Jetpack Compose and Material 3 components.
- Added Android 12+ wallpaper-based dynamic color with a Material You fallback palette for Android 10–11.
- Pinned the stable Compose 2026.06.01 BOM / Compose UI 1.11.4 / Material 3 1.4.0 dependency line and compatible Activity Compose / AndroidX Core versions for the existing AGP 8.13.2 + compile SDK 36 toolchain.
- Added a Material 3 top app bar, bottom navigation, large page headings, tonal/elevated cards, accessible touch targets, and consistent button/input shapes.
- Reworked the welcome flow, device report, distro/desktop/display selection, profile review, dashboard, tools, package manager, settings, and activity console.
- Added a more visual Linux profile dashboard with install state, storage usage, RAM indicators, and quick navigation.
- Added a three-way appearance preference: System, Light, and Dark.
- Preserved Bahasa Indonesia, English, and automatic language selection.
- Migrated the app UI to Compose Material 3 instead of the legacy Android View-based Material Components library.
- Preserved the existing Termux RUN_COMMAND and PRoot-Distro installation / package maintenance engine.
- Updated the Android app to version 0.4.0 / versionCode 4 and renamed the CI artifact.

## 0.3.0 — Major feature update

- Raised Android app version to 0.3.0 / versionCode 3.
- Added system-auto language preference plus Bahasa Indonesia and English selection; localized common navigation, wizard, labels, and actions.
- Added dark/light appearance setting.
- Added quick navigation for Home, Tools, Packages, and Settings.
- Expanded device inspection with kernel, screen resolution, battery state, storage usage, and app version.
- Added storage usage meters and RAM-aware first-desktop guidance.
- Added System Tools page with Termux/X11 launch shortcuts, RUN_COMMAND state, local setup health check, copyable Termux configuration, diagnostics sharing, and documentation links.
- Added Package Manager page with validated package-name input, install/remove, installed-package listing, disk usage checks, package-index refresh, system upgrade, and package-cache cleanup for Debian/Ubuntu, Alpine, and Arch.
- Added separate maintenance task states so a failed package task does not falsely mark the installed Linux environment as removed.
- Added share/export actions for activity logs and profile metadata. Explicitly labels profile export as metadata-only, not a filesystem backup.
- Added clear-log confirmation and improved page back navigation.

## 0.2.0

- Fixed the Kotlin compile error caused by Android `View.getDisplay()` shadowing the app's display string property. The selected output is now stored as `displayMode`.
- Added Termux RUN_COMMAND integration for real commands.
- Added the PRoot-Distro install pipeline for Debian, Ubuntu, Alpine and Arch Linux.
- Added desktop package install mappings for XFCE, LXQt, LXDE, MATE and Openbox.
- Added Termux:X11 launch flow, environment start/stop/remove actions, profile compatibility checks and status broadcasts back to DroidDistro.
- Added persistent install/activity logs and Termux permission setup guidance.
- Clarified that embedded VNC is not yet available; graphical mode uses Termux:X11.
