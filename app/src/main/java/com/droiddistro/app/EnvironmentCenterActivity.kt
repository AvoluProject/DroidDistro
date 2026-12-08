package com.droiddistro.app

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.UUID

/** Real multi-container PRoot-Distro control and maintenance screen. */
class EnvironmentCenterActivity : Activity() {
    private val bg = Color.rgb(8, 12, 18)
    private val panel = Color.rgb(17, 24, 34)
    private val alt = Color.rgb(22, 32, 44)
    private val accent = Color.rgb(111, 240, 174)
    private val foreground = Color.rgb(238, 244, 248)
    private val muted = Color.rgb(151, 166, 180)
    private val prefs by lazy { getSharedPreferences("droiddistro", Context.MODE_PRIVATE) }
    private var selected = ""
    private var output = ""
    private var state = "Ready"
    private lateinit var body: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        selected = prefs.getString("centerSelectedContainer", "") ?: ""
        output = prefs.getString("centerOutput", "") ?: ""
        state = prefs.getString("centerStatus", "Ready") ?: "Ready"
        render()
        refreshInventory()
    }

    override fun onResume() {
        super.onResume()
        selected = prefs.getString("centerSelectedContainer", selected) ?: selected
        output = prefs.getString("centerOutput", output) ?: output
        state = prefs.getString("centerStatus", state) ?: state
        if (::body.isInitialized) render()
    }

    private fun render() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        val scroll = ScrollView(this).apply { isFillViewport = true; clipToPadding = false }
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(28))
        }
        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        label(body, "DROID DISTRO  /  ENGINE ROOM", 12, accent, true)
        label(body, "Linux Control Center", 28, foreground, true, 7)
        label(body, "Container fleet • package operations • rootfs tools", 12, muted, false, 5)
        gap(body, 16)

        val list = inventory()
        if (selected !in list) selected = list.firstOrNull().orEmpty()
        prefs.edit().putString("centerSelectedContainer", selected).apply()

        card(body) {
            label(this, "SELECTED ROOT FILESYSTEM", 10, accent, true)
            label(this, selected.ifBlank { "No installed container detected" }, 22, foreground, true, 7)
            label(this, state, 12, muted, false, 5)
            gap(this, 10)
            row(this) {
                button(this, "REFRESH", false, 8) { refreshInventory() }
                button(this, "ADD CONTAINER", true, 8) { installDialog() }
            }
        }
        label(body, "INSTALLED CONTAINERS  /  " + list.size, 11, accent, true, 12)
        if (list.isEmpty()) {
            card(body) {
                label(this, "No PRoot-Distro containers were reported.", 14, foreground, true)
                label(this, "Install one through the setup wizard or add a named OCI image here.", 12, muted, false, 7)
            }
        } else list.forEach { name ->
            option(body, name, if (name == selected) "Selected" else "Tap to manage this rootfs", name == selected) {
                selected = name
                prefs.edit().putString("centerSelectedContainer", name).apply()
                render()
            }
        }

        label(body, "SESSION & DIAGNOSTICS", 11, accent, true, 18)
        card(body) {
            button(this, "OPEN LINUX SHELL", true) { openShell() }
            gap(this, 8)
            row(this) {
                button(this, "SYSTEM REPORT", false, 8) { systemReport() }
                button(this, "LIVE SESSIONS", false, 8) { sessions() }
            }
            gap(this, 8)
            button(this, "STOP SELECTED CONTAINER", false) { stopContainer() }
        }

        label(body, "PACKAGE MANAGEMENT", 11, accent, true, 14)
        card(body) {
            label(this, "Detects apt, apk, pacman, dnf or zypper inside the guest rootfs.", 12, muted, false)
            gap(this, 10)
            button(this, "UPDATE + UPGRADE SYSTEM", true) { updateSystem() }
            gap(this, 8)
            button(this, "INSTALL PACKAGES", false) { packagesDialog() }
        }

        label(body, "ROOTFS MAINTENANCE", 11, accent, true, 14)
        card(body) {
            button(this, "RUN LINUX COMMAND", false) { commandDialog() }
            gap(this, 8)
            button(this, "CREATE COMPRESSED BACKUP", false) { backup() }
            gap(this, 8)
            button(this, "RESTORE BACKUP ARCHIVE", false) { restoreDialog() }
            gap(this, 8)
            button(this, "CLEAR IMAGE DOWNLOAD CACHE", false) { clearCache() }
            gap(this, 8)
            button(this, "REMOVE SELECTED CONTAINER", false) { removeContainer() }
        }

        label(body, "LATEST COMMAND OUTPUT", 11, accent, true, 18)
        card(body) {
            label(this, output.ifBlank { "No output yet. Run a diagnostic or maintenance task." }, 11, Color.rgb(170, 238, 190), false, mono = true)
            gap(this, 10)
            row(this) {
                button(this, "COPY OUTPUT", false, 8) { copyOutput() }
                button(this, "CLEAR", false, 8) {
                    output = ""
                    prefs.edit().putString("centerOutput", "").apply()
                    render()
                }
            }
        }
        gap(body, 14)
        button(body, "BACK TO ENVIRONMENT MANAGER", false) { finish() }
        label(body, "PRoot uses Android's existing kernel. This is a Linux userland, not a VM or native dual boot.", 11, muted, false, 14)
    }

    private fun inventory(): List<String> =
        (prefs.getString("containerInventory", "") ?: "").lineSequence()
            .map { it.trim() }
            .filter { it.matches(Regex("[A-Za-z0-9][A-Za-z0-9_.-]{0,31}")) }
            .distinct().toList()

    private fun refreshInventory() {
        val command = """
            if ! command -v proot-distro >/dev/null 2>&1; then
              echo 'PRoot-Distro is not installed. Run: pkg install proot-distro'
              emit INVENTORY ""
              exit 127
            fi
            LIST="@D@(proot-distro list --quiet 2>&1)"
            CODE="@D@?"
            emit INVENTORY "@D@LIST"
            printf '%s\n' "@D@LIST"
            exit "@D@CODE"
        """.trimIndent().replace("@D@", DOLLAR)
        runHost("Refresh container inventory", command)
    }

    private fun selectedContainer(): String? {
        if (selected.isBlank()) {
            toast("Install or refresh a Linux container first")
            return null
        }
        return selected
    }

    private fun openShell() {
        val name = selectedContainer() ?: return
        submit("proot-distro login " + quote(name), "Open $name shell")
    }

    private fun systemReport() {
        val name = selectedContainer() ?: return
        val cmd = """
            echo '=== DISTRIBUTION ==='
            cat /etc/os-release 2>/dev/null || true
            echo
            echo '=== KERNEL / ARCHITECTURE ==='
            uname -a
            echo
            echo '=== FILESYSTEM SPACE ==='
            df -h /
            echo
            echo '=== MEMORY ==='
            free -h 2>/dev/null || echo 'free is not installed'
            echo
            echo '=== PACKAGE MANAGER ==='
            command -v apt-get || command -v apk || command -v pacman || command -v dnf || command -v zypper || true
        """.trimIndent()
        guest(name, "System report", cmd)
    }

    private fun sessions() {
        runHost("List PRoot sessions", """
            if proot-distro ps >/dev/null 2>&1; then proot-distro ps
            else echo 'This PRoot-Distro build does not expose the session list command'; exit 2
            fi
        """.trimIndent())
    }

    private fun stopContainer() {
        val name = selectedContainer() ?: return
        AlertDialog.Builder(this)
            .setTitle("Stop $name?")
            .setMessage("Stops running PRoot-Distro sessions for this container. Unsaved work may be lost.")
            .setPositiveButton("STOP") { _, _ -> runHost("Stop $name", "proot-distro kill " + quote(name)) }
            .setNegativeButton("CANCEL", null).show()
    }

    private fun updateSystem() {
        val name = selectedContainer() ?: return
        val cmd = """
            if command -v apt-get >/dev/null 2>&1; then
              apt-get update && DEBIAN_FRONTEND=noninteractive apt-get upgrade -y
            elif command -v apk >/dev/null 2>&1; then
              apk update && apk upgrade
            elif command -v pacman >/dev/null 2>&1; then
              pacman -Syu --noconfirm
            elif command -v dnf >/dev/null 2>&1; then
              dnf upgrade --refresh -y
            elif command -v zypper >/dev/null 2>&1; then
              zypper refresh && zypper update -y
            else echo 'Unsupported package manager'; exit 127
            fi
        """.trimIndent()
        AlertDialog.Builder(this)
            .setTitle("Update $name?")
            .setMessage("Refresh package repositories and upgrade the guest system. Downloads may be large.")
            .setPositiveButton("UPDATE") { _, _ -> guest(name, "System upgrade", cmd) }
            .setNegativeButton("CANCEL", null).show()
    }

    private fun packagesDialog() {
        val name = selectedContainer() ?: return
        val field = EditText(this).apply {
            hint = "git python nano"
            setTextColor(foreground); setHintTextColor(muted); setSingleLine(true)
            setPadding(dp(12), dp(10), dp(12), dp(10)); background = rounded(alt, 10)
        }
        AlertDialog.Builder(this)
            .setTitle("Install packages in $name")
            .setMessage("Package names separated by spaces. Shell operators are rejected.")
            .setView(field)
            .setPositiveButton("INSTALL") { _, _ ->
                val names = field.text.toString().trim().split(Regex("\\s+")).filter { it.isNotBlank() }
                if (names.isEmpty() || names.any { !it.matches(Regex("[A-Za-z0-9+._:-]{1,80}")) }) {
                    toast("Invalid package name")
                    return@setPositiveButton
                }
                val list = quote(names.joinToString(" "))
                val cmd = """
                    PACKAGES=$list
                    if command -v apt-get >/dev/null 2>&1; then
                      DEBIAN_FRONTEND=noninteractive apt-get install -y -- @D@PACKAGES
                    elif command -v apk >/dev/null 2>&1; then apk add -- @D@PACKAGES
                    elif command -v pacman >/dev/null 2>&1; then pacman -S --noconfirm --needed @D@PACKAGES
                    elif command -v dnf >/dev/null 2>&1; then dnf install -y @D@PACKAGES
                    elif command -v zypper >/dev/null 2>&1; then zypper install -y @D@PACKAGES
                    else echo 'Unsupported package manager'; exit 127
                    fi
                """.trimIndent().replace("@D@", DOLLAR)
                guest(name, "Install packages", cmd)
            }
            .setNegativeButton("CANCEL", null).show()
    }

    private fun commandDialog() {
        val name = selectedContainer() ?: return
        val field = EditText(this).apply {
            hint = "uname -a"; setTextColor(foreground); setHintTextColor(muted)
            minLines = 3; gravity = Gravity.TOP
            setPadding(dp(12), dp(10), dp(12), dp(10)); background = rounded(alt, 10)
        }
        AlertDialog.Builder(this)
            .setTitle("Run command inside $name")
            .setMessage("Runs inside the selected Linux rootfs, not in Android's host shell.")
            .setView(field)
            .setPositiveButton("RUN") { _, _ ->
                val cmd = field.text.toString().trim()
                if (cmd.isBlank()) toast("Enter a command")
                else guest(name, "Custom Linux command", cmd)
            }
            .setNegativeButton("CANCEL", null).show()
    }

    private fun backup() {
        val name = selectedContainer() ?: return
        val qName = quote(name)
        val cmd = """
            if ! proot-distro backup --help >/dev/null 2>&1; then
              echo 'Backup is not supported by this PRoot-Distro version. Update Termux and PRoot-Distro.'
              exit 2
            fi
            if [ ! -L "@D@HOME/storage/shared" ]; then
              echo 'Shared storage is not configured. Run termux-setup-storage in Termux.'
              exit 3
            fi
            DEST="@D@HOME/storage/shared/Download/DroidDistroBackups"
            mkdir -p "@D@DEST" || exit 4
            FILE="@D@DEST/$name-@D@(date +%Y%m%d-%H%M%S).tar.xz"
            proot-distro backup $qName --output "@D@FILE" --compress xz
            CODE="@D@?"
            [ "@D@CODE" -eq 0 ] && echo "Backup saved to Download/DroidDistroBackups/@D@(basename "@D@FILE")"
            exit "@D@CODE"
        """.trimIndent().replace("@D@", DOLLAR)
        AlertDialog.Builder(this)
            .setTitle("Back up $name?")
            .setMessage("Creates a compressed rootfs archive in Download/DroidDistroBackups. Enable Termux shared storage and check free space first.")
            .setPositiveButton("CREATE BACKUP") { _, _ -> runHost("Backup $name", cmd) }
            .setNegativeButton("CANCEL", null).show()
    }

    private fun restoreDialog() {
        val field = EditText(this).apply {
            hint = "/sdcard/Download/DroidDistroBackups/debian.tar.xz"
            setTextColor(foreground); setHintTextColor(muted); setSingleLine(true)
            setPadding(dp(12), dp(10), dp(12), dp(10)); background = rounded(alt, 10)
        }
        AlertDialog.Builder(this)
            .setTitle("Restore a rootfs archive")
            .setMessage("Enter a shared-storage archive path (.tar, .tar.gz, .tar.xz, .tar.bz2 or .tar.zst).")
            .setView(field)
            .setPositiveButton("CONTINUE") { _, _ ->
                val path = field.text.toString().trim()
                val extensions = listOf(".tar", ".tar.gz", ".tgz", ".tar.xz", ".txz", ".tar.bz2", ".tbz2", ".tar.zst", ".tzst")
                val valid = path.length in 8..500 && extensions.any { path.endsWith(it) } &&
                    (path.startsWith("/sdcard/") || path.startsWith("/storage/emulated/0/") || path.startsWith("~/storage/shared/"))
                if (!valid) toast("Choose a supported archive under shared storage") else confirmRestore(path)
            }
            .setNegativeButton("CANCEL", null).show()
    }

    private fun confirmRestore(path: String) {
        AlertDialog.Builder(this)
            .setTitle("Restore this archive?")
            .setMessage("Restore may replace an existing container and overwrite its files. Only restore archives you trust.")
            .setPositiveButton("RESTORE") { _, _ ->
                val pathInTermux = when {
                    path.startsWith("~/storage/shared/") -> TERMUX_HOME + "/storage/shared/" + path.removePrefix("~/storage/shared/")
                    path.startsWith("/sdcard/") -> TERMUX_HOME + "/storage/shared/" + path.removePrefix("/sdcard/")
                    else -> TERMUX_HOME + "/storage/shared/" + path.removePrefix("/storage/emulated/0/")
                }
                val qPath = quote(pathInTermux)
                val cmd = """
                    BACKUP_PATH=$qPath
                    if [ ! -f "@D@BACKUP_PATH" ]; then echo "File not found: @D@BACKUP_PATH"; exit 2; fi
                    if ! proot-distro restore --help >/dev/null 2>&1; then
                      echo 'Restore is not supported by this PRoot-Distro version. Update Termux and PRoot-Distro.'
                      exit 3
                    fi
                    proot-distro restore "@D@BACKUP_PATH"
                """.trimIndent().replace("@D@", DOLLAR)
                runHost("Restore rootfs archive", cmd)
            }
            .setNegativeButton("CANCEL", null).show()
    }

    private fun clearCache() {
        AlertDialog.Builder(this)
            .setTitle("Clear PRoot image cache?")
            .setMessage("Removes cached image layers and manifests. Installed containers are not deleted.")
            .setPositiveButton("CLEAR CACHE") { _, _ -> runHost("Clear PRoot download cache", "proot-distro clear-cache") }
            .setNegativeButton("CANCEL", null).show()
    }

    private fun removeContainer() {
        val name = selectedContainer() ?: return
        AlertDialog.Builder(this)
            .setTitle("Remove $name permanently?")
            .setMessage("Deletes this container's full Linux root filesystem. Back up important files first.")
            .setPositiveButton("REMOVE") { _, _ -> runHost("Remove $name", "proot-distro remove " + quote(name)) }
            .setNegativeButton("CANCEL", null).show()
    }

    private fun installDialog() {
        val alias = EditText(this).apply {
            hint = "Container name, e.g. debian-lab"
            setTextColor(foreground); setHintTextColor(muted); setSingleLine(true)
            setPadding(dp(12), dp(10), dp(12), dp(10)); background = rounded(alt, 10)
        }
        val image = EditText(this).apply {
            hint = "OCI image, e.g. debian:stable"
            setTextColor(foreground); setHintTextColor(muted); setSingleLine(true)
            setPadding(dp(12), dp(10), dp(12), dp(10)); background = rounded(alt, 10)
        }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0)
            addView(alias, LinearLayout.LayoutParams(-1, dp(50)))
            addView(View(this@EnvironmentCenterActivity), LinearLayout.LayoutParams(1, dp(8)))
            addView(image, LinearLayout.LayoutParams(-1, dp(50)))
        }
        AlertDialog.Builder(this)
            .setTitle("Install another Linux environment")
            .setMessage("Creates a separate named PRoot-Distro container from an OCI image. It does not replace the selected rootfs.")
            .setView(box)
            .setPositiveButton("INSTALL") { _, _ ->
                val aliasName = alias.text.toString().trim()
                val imageRef = image.text.toString().trim()
                val validAlias = aliasName.matches(Regex("[A-Za-z0-9][A-Za-z0-9_.-]{0,31}"))
                val validImage = imageRef.matches(Regex("[A-Za-z0-9][A-Za-z0-9._/:@+-]{0,179}"))
                when {
                    !validAlias -> toast("Invalid container name")
                    !validImage -> toast("Invalid OCI image reference")
                    aliasName in inventory() -> toast("That container name already exists")
                    else -> {
                        val qAlias = quote(aliasName)
                        val qImage = quote(imageRef)
                        val cmd = """
                            NAME=$qAlias
                            IMAGE=$qImage
                            if proot-distro install --help 2>&1 | grep -q -- '--name'; then
                              proot-distro install "@D@IMAGE" --name "@D@NAME"
                            else
                              proot-distro install --override-alias "@D@NAME" "@D@IMAGE"
                            fi
                        """.trimIndent().replace("@D@", DOLLAR)
                        runHost("Install $aliasName from $imageRef", cmd)
                    }
                }
            }
            .setNegativeButton("CANCEL", null).show()
    }

    private fun guest(name: String, title: String, command: String) {
        val hostCommand = "proot-distro login " + quote(name) + " -- /bin/sh -lc " + quote(command)
        runHost(title, hostCommand)
    }

    private fun runHost(title: String, command: String) {
        val token = quote(eventToken())
        val qTitle = quote(title)
        val qDone = quote(title + " completed")
        val qFailed = quote(title + " failed. Inspect the output.")
        val script = """
            set +e
            TOKEN=$token
            emit() {
              EVENT="@D@1"; shift
              MESSAGE="$(printf '%s' "@D@*" | cut -c1-4500)"
              /system/bin/am broadcast --user 0 -n com.droiddistro.app/.TermuxEventReceiver \
                -a com.droiddistro.app.TERMUX_EVENT --es token "@D@TOKEN" \
                --es state "@D@EVENT" --es message "@D@MESSAGE" \
                --es source control-center >/dev/null 2>&1 || true
            }
            mkdir -p "@D@HOME/.droiddistro"
            OUT="@D@HOME/.droiddistro/control-center-output.log"
            emit CENTER_RUNNING $qTitle
            ( $command ) > "@D@OUT" 2>&1
            CODE="@D@?"
            RESULT="$(tail -c 3800 "@D@OUT" 2>/dev/null)"
            emit OUTPUT "@D@RESULT"
            if [ "@D@CODE" -eq 0 ]; then emit CENTER_DONE $qDone
            else emit CENTER_ERROR $qFailed
            fi
            exit "@D@CODE"
        """.trimIndent().replace("@D@", DOLLAR)
        if (submit(script, title)) {
            state = "Running: " + title
            prefs.edit().putString("centerStatus", state).apply()
            render()
        }
    }

    private fun submit(script: String, title: String): Boolean {
        if (!installedPackage(TERMUX_PACKAGE)) {
            AlertDialog.Builder(this).setTitle("Termux is required")
                .setMessage("Install Termux, open it once and complete its initial setup.")
                .setPositiveButton("OPEN DOWNLOAD") { _, _ -> openUrl(TERMUX_URL) }
                .setNegativeButton("CLOSE", null).show()
            return false
        }
        if (checkSelfPermission(RUN_COMMAND_PERMISSION) != PackageManager.PERMISSION_GRANTED) {
            AlertDialog.Builder(this).setTitle("Termux permission required")
                .setMessage("Grant DroidDistro the Run commands in Termux environment permission. Also enable allow-external-apps = true in ~/.termux/termux.properties, then run termux-reload-settings.")
                .setPositiveButton("OPEN APP INFO") { _, _ ->
                    try { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))) }
                    catch (_: Exception) { }
                }
                .setNegativeButton("CLOSE", null).show()
            return false
        }
        return try {
            val intent = Intent().apply {
                setClassName(TERMUX_PACKAGE, "com.termux.app.RunCommandService")
                action = "com.termux.RUN_COMMAND"
                putExtra("com.termux.RUN_COMMAND_PATH", TERMUX_BASH)
                putExtra("com.termux.RUN_COMMAND_ARGUMENTS", emptyArray<String>())
                putExtra("com.termux.RUN_COMMAND_STDIN", script)
                putExtra("com.termux.RUN_COMMAND_WORKDIR", TERMUX_HOME)
                putExtra("com.termux.RUN_COMMAND_BACKGROUND", false)
                putExtra("com.termux.RUN_COMMAND_SESSION_ACTION", "0")
                putExtra("com.termux.RUN_COMMAND_COMMAND_LABEL", title)
                putExtra("com.termux.RUN_COMMAND_COMMAND_DESCRIPTION", "DroidDistro Linux Control Center.")
            }
            startService(intent)
            true
        } catch (e: SecurityException) {
            toast("Termux denied the command. Check its external-app setting and permission.")
            false
        } catch (e: Exception) {
            toast("Could not start Termux: " + (e.message ?: "unknown error"))
            false
        }
    }

    private fun eventToken(): String {
        val old = prefs.getString("eventToken", null)
        if (!old.isNullOrBlank()) return old
        val token = UUID.randomUUID().toString().replace("-", "")
        prefs.edit().putString("eventToken", token).apply()
        return token
    }

    private fun installedPackage(name: String): Boolean = try {
        @Suppress("DEPRECATION")
        packageManager.getPackageInfo(name, 0)
        true
    } catch (_: PackageManager.NameNotFoundException) { false }

    private fun copyOutput() {
        val clip = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clip.setPrimaryClip(ClipData.newPlainText("DroidDistro output", output))
        toast("Output copied")
    }

    private fun openUrl(url: String) {
        try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        catch (_: Exception) { toast("Could not open link") }
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    private fun card(parent: LinearLayout, block: LinearLayout.() -> Unit) {
        val view = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(15), dp(15), dp(15))
            background = shape(panel, 17)
        }
        parent.addView(view, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(9) })
        view.block()
    }

    private fun option(parent: LinearLayout, title: String, subtitle: String, active: Boolean, click: () -> Unit) {
        val view = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = shape(if (active) Color.rgb(24, 55, 44) else panel, 14, if (active) accent else null)
            isClickable = true; isFocusable = true; setOnClickListener { click() }
        }
        parent.addView(view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })
        label(view, (if (active) "●  " else "○  ") + title, 15, if (active) accent else foreground, true)
        label(view, subtitle, 11, muted, false, 4)
    }

    private fun button(parent: LinearLayout, title: String, primary: Boolean, weight: Int = 0, click: () -> Unit) {
        val view = TextView(this).apply {
            text = title; textSize = 12f; typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER; setPadding(dp(8), dp(13), dp(8), dp(13))
            setTextColor(if (primary) Color.rgb(7, 19, 14) else foreground)
            background = shape(if (primary) accent else alt, 13, if (primary) accent else null)
            isClickable = true; isFocusable = true; setOnClickListener { click() }
        }
        val params = if (weight > 0) LinearLayout.LayoutParams(0, -2, weight.toFloat())
            .apply { marginStart = dp(5); marginEnd = dp(5) }
        else LinearLayout.LayoutParams(-1, -2)
        parent.addView(view, params)
    }

    private fun row(parent: LinearLayout, block: LinearLayout.() -> Unit) {
        val view = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        parent.addView(view, LinearLayout.LayoutParams(-1, -2))
        view.block()
    }

    private fun label(parent: LinearLayout, value: String, size: Int, color: Int, bold: Boolean, top: Int = 0, mono: Boolean = false) {
        val view = TextView(this).apply {
            text = value; textSize = size.toFloat(); setTextColor(color)
            typeface = if (mono) Typeface.MONOSPACE else if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            setLineSpacing(dp(3).toFloat(), 1f)
        }
        parent.addView(view, LinearLayout.LayoutParams(-1, -2).apply { if (top > 0) topMargin = dp(top) })
    }

    private fun gap(parent: LinearLayout, value: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(value)))
    }

    private fun shape(color: Int, radius: Int, stroke: Int? = null) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
        if (stroke != null) setStroke(dp(1), stroke)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
    private fun quote(value: String): String = "'" + value.replace("'", "'\\''") + "'"

    companion object {
        private const val DOLLAR = "$"
        private const val TERMUX_PACKAGE = "com.termux"
        private const val RUN_COMMAND_PERMISSION = "com.termux.permission.RUN_COMMAND"
        private const val TERMUX_BASH = "/data/data/com.termux/files/usr/bin/bash"
        private const val TERMUX_HOME = "/data/data/com.termux/files/home"
        private const val TERMUX_URL = "https://github.com/termux/termux-app"
    }
}
