# Changelog

## 0.3.0

### Added
- **Linux Control Center:** new native screen for real PRoot-Distro container operations.
- Installed-container inventory from `proot-distro list --quiet`.
- Additional named OCI image installation.
- Per-container shell, system report and session list/stop controls.
- Guest package maintenance for apt, apk, pacman, dnf and zypper.
- Guest command runner with captured and copyable output.
- Compressed rootfs backup and restore, gated by runtime PRoot-Distro command support.
- PRoot image download cache cleanup.
- Control-center-specific receiver events and preferences, isolated from installer status.
- Dashboard entry point to the Linux Control Center.

### Changed
- App version is now 0.3.0 (versionCode 3).
- README documents the new engine operations and their prerequisites/limitations.

## 0.2.0
- Fixed the Kotlin compile error caused by Android `View.getDisplay()` shadowing the app's display string property. The selected output is now stored as `displayMode`.
- Added Termux RUN_COMMAND integration for real commands.
- Added the PRoot-Distro install pipeline for Debian, Ubuntu, Alpine and Arch Linux.
- Added desktop package install mappings for XFCE, LXQt, LXDE, MATE and Openbox.
- Added Termux:X11 launch flow, environment start/stop/remove actions, profile compatibility checks and status broadcasts back to DroidDistro.
- Added persistent install/activity logs and Termux permission setup guidance.
- Clarified that embedded VNC is not yet available; graphical mode uses Termux:X11.
