# DroidDistro

**DroidDistro 0.4.0** is a Material You-inspired Android control center for installing and managing rootless Linux userlands through Termux and PRoot-Distro. The UI is built with Jetpack Compose and Material 3. Linux root filesystems and packages are hosted by Termux.

## What's new in 0.4.0

### Material You interface
- Full Jetpack Compose + Material 3 interface, replacing the old hand-built Android View UI.
- Android 12+ dynamic color drawn from the device wallpaper, using the stable Compose 1.11 / Material 3 1.4 release line for AGP 8.13.2 and compile SDK 36.
- Seeded Material 3 light/dark fallback palette on Android 10 and 11.
- System, Light, and Dark appearance modes.
- Redesigned onboarding, setup wizard, profile dashboard, tools, package manager, settings, and activity console.
- Material 3 navigation bar, large page headings, tonal cards, selectable option tiles, rounded fields, and accessible touch targets.
- Retains Auto, Bahasa Indonesia, and English language preference.

### Linux environment management
- Guided distro selection: Debian, Ubuntu, Alpine Linux, and Arch Linux.
- Desktop selection: XFCE, LXQt, LXDE, MATE, Openbox, or terminal-only.
- Real PRoot-Distro installation delegated to Termux through its RUN_COMMAND API.
- Termux:X11 launch path for graphical sessions (the Android X11 app is installed separately).
- Start, stop, repair/reinstall, and remove the selected Linux environment.
- Local status events and activity logs.

### System tools
- Device report with Android/API level, CPU ABI, RAM, storage, kernel, screen resolution, battery state, and Termux/Termux:X11 detection.
- Termux RUN_COMMAND permission checklist and copyable Termux configuration command.
- Direct launch shortcuts for Termux and Termux:X11.
- Shareable diagnostic report and documentation links.
- Local setup health check for Termux, RUN_COMMAND permission, X11 app, available storage, and selected-profile consistency.

### Package maintenance
- Install or remove up to 20 package names in one operation.
- List installed packages and inspect Linux filesystem disk usage.
- Refresh package indexes, upgrade installed packages, and clean package cache.
- Package task states remain separate from the installed-environment state.

## Requirements

1. Android 10 or newer (minimum SDK 29).
2. Install Termux from a trusted official distribution source and open it once.
3. Enable external app commands in Termux by adding `allow-external-apps = true` to `~/.termux/termux.properties`, then run `termux-reload-settings`.
4. Grant DroidDistro the **Run commands in Termux environment** permission in Android Settings > Apps > DroidDistro > Permissions.
5. For graphical sessions, install the Termux:X11 Android app separately.
6. Keep sufficient free storage and use a stable network connection. Root filesystem and desktop package sizes vary and can require multiple gigabytes.

## First installation

1. Open DroidDistro and start the guided setup.
2. Choose a distribution, desktop, and display backend.
3. Complete the Termux configuration and RUN_COMMAND permission checks.
4. Start **Install Linux Environment** and keep the Termux session open while installation runs.
5. Install/open the Termux:X11 Android app separately if you selected a graphical desktop.
6. Return to the dashboard and start the environment.

## Important limitations

- **No embedded VNC/RFB viewer:** graphical sessions use the separate Termux:X11 app.
- **No native dual boot or kernel replacement:** PRoot runs a Linux userland on the existing Android kernel.
- **No full filesystem backup/restore:** profile export contains settings metadata only.
- **No multiple independent distro profiles:** one selected PRoot-Distro environment is managed at a time.
- **No live stdout viewer inside DroidDistro:** complete command output remains in the Termux session; the app receives summarized status events.
- Desktop/package compatibility depends on distro repositories and device architecture.

## Build configuration

- Android Gradle Plugin: 8.13.2
- Activity Compose: 1.12.4
- AndroidX Core KTX: 1.17.0
- Kotlin: 2.2.20
- Compose BOM: 2026.07.00 (Compose UI 1.11.4)
- Compose Material 3: BOM-managed
- JDK: 17
- Android compile SDK: 36
- Android target SDK: 35
- Android minimum SDK: 29 (Android 10)
- Application ID: `com.droiddistro.app`
- Version: `0.4.0` (versionCode `4`)

GitHub Actions builds a debug APK on pushes to `main` and pull requests. Download the `DroidDistro-v0.4.0-debug` artifact from the workflow run.

## References

- Termux RUN_COMMAND API: https://github.com/termux/termux-app/wiki/RUN_COMMAND-Intent
- Termux:X11: https://github.com/termux/termux-x11
- PRoot-Distro: https://github.com/termux/proot-distro
- Jetpack Compose Material 3: https://developer.android.com/jetpack/androidx/releases/compose-material3
