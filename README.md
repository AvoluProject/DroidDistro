# DroidDistro

DroidDistro is an Android 10+ manager for rootless Linux userlands hosted by Termux and PRoot-Distro.

## Current version: 0.3.0

### New in 0.3.0: Linux Control Center

- **Real container inventory:** reads the installed aliases from `proot-distro list --quiet`, rather than treating the setup wizard's selected profile as the entire system.
- **Named OCI container installation:** create additional independent PRoot-Distro environments from an OCI image reference with a custom alias.
- **Per-container shell and diagnostics:** open a rootfs and inspect its distribution, kernel/architecture, filesystem capacity, available memory and detected package manager.
- **Session controls:** query PRoot-Distro sessions with `proot-distro ps` and stop the selected container's sessions.
- **Package maintenance:** update repositories, upgrade guest packages and install package lists using apt, apk, pacman, dnf or zypper.
- **Linux command runner:** execute commands in the selected guest rootfs and collect the result in the app.
- **Rootfs backup and restore:** use PRoot-Distro backup/restore commands when the installed CLI exposes them; backup archives are saved under `Download/DroidDistroBackups`.
- **Image cache management:** clear PRoot-Distro's download cache without deleting installed containers.
- **Authenticated operation events:** control-center status, inventory and output are isolated from the original installer state.

### Existing features retained

- Native Android setup wizard and device inspection.
- Debian, Ubuntu, Alpine Linux and Arch Linux setup.
- XFCE, LXQt, LXDE, MATE, Openbox or terminal-only profiles.
- Actual PRoot-Distro installation through Termux's `RUN_COMMAND` API.
- Termux:X11 desktop launch path.
- Start shell/desktop, stop sessions, remove the configured environment and persistent activity log.
- GitHub Actions debug APK build.

## Requirements

1. Android 10 or newer.
2. Termux installed and opened once. Use a current Termux build from an official source.
3. Enable external app commands in Termux by adding this line to `~/.termux/termux.properties`:

   ```properties
   allow-external-apps = true
   ```

   Then run `termux-reload-settings`.
4. Grant DroidDistro **Run commands in Termux environment** in Android Settings > Apps > DroidDistro > Permissions > Additional permissions (wording may vary).
5. For graphical desktops, install the Termux:X11 Android APK. DroidDistro installs the Termux-side companion package during desktop setup.

## Linux Control Center

Open **Environment Manager > Linux Control Center**. The app queries PRoot-Distro for its real installed container list. Select a rootfs before running its maintenance operations.

To add another environment, enter a valid alias and OCI image reference, such as `debian-lab` and `debian:stable`. Large images and desktop environments can use significant mobile data and storage.

### Backup and restore

- Run `termux-setup-storage` inside Termux before creating a backup.
- Backups are written to `/sdcard/Download/DroidDistroBackups`.
- Availability depends on the PRoot-Distro version installed in Termux. The app checks the runtime CLI before invoking backup or restore and reports when the command is unavailable.
- Restoring an archive may replace a container with the same alias. Keep a separate copy of important files before restoring.
- Removing a container permanently deletes its root filesystem.

### Package management and command execution

Package maintenance runs inside the selected guest rootfs. Custom commands also run inside that guest, not in Android's host shell. Avoid commands you do not understand, especially commands that remove files or alter system configuration.

## Display support

Termux:X11 is the supported graphical display backend. An embedded VNC/RFB viewer is **not** included in this release. The Android Termux:X11 app must be installed separately.

## Architecture and limitations

PRoot provides a Linux userland while Android continues to run its existing kernel. DroidDistro does not replace Android, install a new kernel or provide a virtual machine.

The Termux `RUN_COMMAND` API starts jobs in Termux. DroidDistro receives authenticated state and result broadcasts; this release displays the latest command result rather than streaming every stdout line live.

## Build configuration

- Android Gradle Plugin: 8.13.2
- Gradle: 8.13
- JDK: 17
- Android compile SDK: 36
- Android target SDK: 35
- Android minimum SDK: 29 (Android 10)
- Package: `com.droiddistro.app`

GitHub Actions builds a debug APK on pushes to `main`, pull requests targeting `main`, and manual workflow dispatch. Download the `DroidDistro-debug` artifact from the workflow run.
