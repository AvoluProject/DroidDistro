package com.droiddistro.app

import android.app.Activity
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

private const val UI_PAGE_WELCOME = 0
private const val UI_PAGE_DEVICE = 1
private const val UI_PAGE_DISTRO = 2
private const val UI_PAGE_DESKTOP = 3
private const val UI_PAGE_DISPLAY = 4
private const val UI_PAGE_REVIEW = 5
private const val UI_PAGE_DASHBOARD = 6
private const val UI_PAGE_BOOT = 7
private const val UI_PAGE_LOGS = 8
private const val UI_PAGE_TOOLS = 9
private const val UI_PAGE_SETTINGS = 10
private const val UI_PAGE_PACKAGES = 11

@Composable
fun DroidDistroTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val scheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else if (darkTheme) {
        darkColorScheme(
            primary = Color(0xFFD0BCFF),
            onPrimary = Color(0xFF381E72),
            primaryContainer = Color(0xFF4F378B),
            onPrimaryContainer = Color(0xFFEADDFF),
            secondary = Color(0xFFCCC2DC),
            surface = Color(0xFF141218),
            surfaceVariant = Color(0xFF49454F)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF6750A4),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFEADDFF),
            onPrimaryContainer = Color(0xFF21005D),
            secondary = Color(0xFF625B71),
            surface = Color(0xFFFFFBFE),
            surfaceVariant = Color(0xFFE7E0EC)
        )
    }
    val view = LocalView.current
    SideEffect {
        val activity = view.context as? Activity
        if (activity != null && !view.isInEditMode) {
            activity.window.statusBarColor = scheme.surface.toArgb()
            activity.window.navigationBarColor = scheme.surface.toArgb()
            val controller = WindowCompat.getInsetsController(activity.window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }
    MaterialTheme(colorScheme = scheme, content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DroidDistroScreen(
    page: Int,
    configured: Boolean,
    pageTitle: String,
    profileName: String,
    distro: String,
    desktop: String,
    displayMode: String,
    installState: String,
    lastMessage: String,
    logText: String,
    environmentInstalled: Boolean,
    totalRam: Long,
    availableRam: Long,
    totalStorage: Long,
    freeStorage: Long,
    kernel: String,
    battery: String,
    screen: String,
    androidVersion: String,
    architecture: String,
    termuxInstalled: Boolean,
    x11Installed: Boolean,
    runCommandGranted: Boolean,
    languageLabel: String,
    themeLabel: String,
    tr: (String) -> String,
    onNavigate: (Int) -> Unit,
    onBack: () -> Unit,
    onStartSetup: () -> Unit,
    onOpenManager: () -> Unit,
    onInstall: () -> Unit,
    onRepair: () -> Unit,
    onStartLinux: () -> Unit,
    onStopLinux: () -> Unit,
    onRemoveLinux: () -> Unit,
    onCheckTermux: () -> Unit,
    onHealthCheck: () -> Unit,
    onOpenTermux: () -> Unit,
    onOpenX11: () -> Unit,
    onCopyTermuxConfig: () -> Unit,
    onShareDiagnostics: () -> Unit,
    onOpenRunCommandGuide: () -> Unit,
    onOpenProotDocs: () -> Unit,
    onPackageAction: (String, String) -> Unit,
    onChooseLanguage: () -> Unit,
    onChooseTheme: () -> Unit,
    onRestartWizard: () -> Unit,
    onExportProfile: () -> Unit,
    onAbout: () -> Unit,
    onRefreshLogs: () -> Unit,
    onShareLogs: () -> Unit,
    onClearLogs: () -> Unit,
    onSaveProfile: (String) -> Unit,
    onSelectDistro: (String) -> Unit,
    onSelectDesktop: (String) -> Unit,
    onSelectDisplay: (String) -> Unit
) {
    val inWizard = page in UI_PAGE_WELCOME..UI_PAGE_REVIEW
    val showNavigation = configured && !inWizard
    BackHandler(enabled = page != UI_PAGE_WELCOME && page != UI_PAGE_DASHBOARD) { onBack() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(15.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Terminal,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(9.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("DroidDistro", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("LINUX • ANDROID • PROOT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.1.sp)
                        }
                    }
                },
                navigationIcon = {
                    if (page != UI_PAGE_WELCOME && page != UI_PAGE_DASHBOARD && !inWizard) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            if (showNavigation) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    val entries = listOf(
                        Triple(UI_PAGE_DASHBOARD, "Home", Icons.Filled.Home),
                        Triple(UI_PAGE_TOOLS, "Tools", Icons.Filled.Build),
                        Triple(UI_PAGE_PACKAGES, "Packages", Icons.Filled.Apps),
                        Triple(UI_PAGE_SETTINGS, "Settings", Icons.Filled.Settings)
                    )
                    entries.forEach { entry ->
                        NavigationBarItem(
                            selected = page == entry.first,
                            onClick = { onNavigate(entry.first) },
                            icon = { Icon(entry.third, contentDescription = tr(entry.second)) },
                            label = { Text(tr(entry.second), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            alwaysShowLabel = true
                        )
                    }
                }
            }
        }
    ) { scaffoldPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(scaffoldPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            PageHeading(pageTitle = pageTitle, page = page, tr = tr)
            when (page) {
                UI_PAGE_WELCOME -> WelcomePage(tr, onStartSetup, onOpenManager)
                UI_PAGE_DEVICE -> DevicePage(totalRam, availableRam, totalStorage, freeStorage, androidVersion, architecture, kernel, battery, screen, termuxInstalled, x11Installed, tr) {
                    onBack()
                }.also { }
                UI_PAGE_DISTRO -> ChoicePage(
                    title = tr("Choose a Linux distribution"),
                    subtitle = tr("Choose the Linux userland to install using PRoot-Distro."),
                    values = listOf(
                        "Debian" to "Stable base • recommended first environment",
                        "Ubuntu" to "General-purpose environment",
                        "Alpine Linux" to "Small and minimalist",
                        "Arch Linux" to "Rolling-release environment"
                    ),
                    selected = distro,
                    tr = tr,
                    onSelect = onSelectDistro,
                    onBack = onBack,
                    onContinue = { onNavigate(UI_PAGE_DESKTOP) }
                )
                UI_PAGE_DESKTOP -> ChoicePage(
                    title = tr("Choose a desktop environment"),
                    subtitle = tr("Choose the graphical desktop or a terminal-only environment."),
                    values = listOf(
                        "XFCE" to "Balanced desktop • recommended for the first run",
                        "LXQt" to "Lightweight Qt desktop",
                        "LXDE" to "Classic lightweight desktop",
                        "MATE" to "Traditional full desktop",
                        "Openbox" to "Minimal window manager",
                        "Terminal only" to "No graphical desktop packages"
                    ),
                    selected = desktop,
                    tr = tr,
                    onSelect = onSelectDesktop,
                    onBack = onBack,
                    onContinue = { onNavigate(UI_PAGE_DISPLAY) }
                )
                UI_PAGE_DISPLAY -> ChoicePage(
                    title = tr("Choose a display backend"),
                    subtitle = tr("Choose how to display the Linux session."),
                    values = listOf(
                        "Termux:X11" to "Available backend • opens the separate X11 app",
                        "Terminal only" to "Run the Linux shell in a Termux session",
                        "Built-in VNC" to "Not available yet • use Termux:X11 for a graphical session"
                    ),
                    selected = displayMode,
                    tr = tr,
                    onSelect = onSelectDisplay,
                    onBack = onBack,
                    onContinue = { onNavigate(UI_PAGE_REVIEW) }
                )
                UI_PAGE_REVIEW -> ReviewPage(profileName, distro, desktop, displayMode, tr, onBack, onSaveProfile)
                UI_PAGE_DASHBOARD -> DashboardPage(
                    profileName, distro, desktop, displayMode, installState, lastMessage,
                    environmentInstalled, totalRam, availableRam, totalStorage, freeStorage, tr,
                    onInstall, onRepair, onStartLinux, onStopLinux, onRemoveLinux, onCheckTermux,
                    onNavigate
                )
                UI_PAGE_TOOLS -> ToolsPage(
                    androidVersion, architecture, kernel, battery, screen, totalRam, availableRam,
                    totalStorage, freeStorage, termuxInstalled, x11Installed, runCommandGranted, tr,
                    onHealthCheck, onCheckTermux, onCopyTermuxConfig, onOpenTermux, onOpenX11,
                    onShareDiagnostics, onOpenRunCommandGuide, onOpenProotDocs
                )
                UI_PAGE_PACKAGES -> PackagesPage(tr, onPackageAction, onStartLinux)
                UI_PAGE_SETTINGS -> SettingsPage(languageLabel, themeLabel, tr, onChooseLanguage, onChooseTheme, onRestartWizard, onExportProfile, onAbout)
                UI_PAGE_BOOT, UI_PAGE_LOGS -> LogsPage(
                    logText, page == UI_PAGE_BOOT, tr, onRefreshLogs, onShareLogs, onClearLogs,
                    { onNavigate(UI_PAGE_DASHBOARD) }
                )
            }
            Text(
                "PRoot runs a Linux userland on the Android kernel. It does not replace Android or perform native dual boot.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 10.dp)
            )
        }
    }
}

@Composable
private fun PageHeading(pageTitle: String, page: Int, tr: (String) -> String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text("MATERIAL YOU  •  0.4.0", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
        Text(pageTitle, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            when (page) {
                UI_PAGE_WELCOME -> tr("Build your Android Linux environment with a guided setup.")
                UI_PAGE_DASHBOARD -> tr("Manage your Linux environment from one place.")
                UI_PAGE_TOOLS -> tr("System tools and diagnostics")
                UI_PAGE_PACKAGES -> tr("Package manager and maintenance")
                UI_PAGE_SETTINGS -> tr("Personalize language, appearance and app preferences.")
                UI_PAGE_LOGS, UI_PAGE_BOOT -> tr("Review environment events and maintenance output.")
                UI_PAGE_DEVICE -> tr("Check compatibility and device resources before installing.")
                UI_PAGE_DISTRO -> tr("Choose a Linux userland for your Android device.")
                UI_PAGE_DESKTOP -> tr("Choose a desktop that fits your device resources.")
                UI_PAGE_DISPLAY -> tr("Choose how your Linux desktop will be displayed.")
                else -> tr("Review the profile before installation.")
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun WelcomePage(tr: (String) -> String, onStartSetup: () -> Unit, onOpenManager: () -> Unit) {
    HeroCard(
        eyebrow = "ROOTLESS LINUX • ANDROID 10+",
        title = tr("Personal Linux workspace"),
        body = tr("A guided control center for Linux distributions, desktop sessions and packages, powered by Termux and PRoot-Distro."),
        icon = Icons.Filled.Terminal
    )
    InfoCard {
        Text(tr("What you can do"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        FeatureLine(Icons.Filled.Computer, tr("Install Debian, Ubuntu, Alpine or Arch Linux"))
        FeatureLine(Icons.Filled.Apps, tr("Choose XFCE, LXQt, LXDE, MATE, Openbox or terminal"))
        FeatureLine(Icons.Filled.Storage, tr("Manage packages, maintenance and storage"))
    }
    PrimaryAction(tr("Start guided setup"), Icons.Filled.ArrowBack, onStartSetup)
    SecondaryAction(tr("Open environment manager"), onOpenManager)
}

@Composable
private fun DevicePage(
    totalRam: Long, availableRam: Long, totalStorage: Long, freeStorage: Long,
    androidVersion: String, architecture: String, kernel: String, battery: String, screen: String,
    termuxInstalled: Boolean, x11Installed: Boolean, tr: (String) -> String, onBack: () -> Unit
) {
    InfoCard {
        Text(tr("Device overview"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        InfoRow("Android", androidVersion)
        InfoRow("CPU ABI", architecture)
        InfoRow("Kernel", kernel)
        InfoRow("Screen", screen)
        InfoRow("Battery", battery)
        InfoRow("Termux", if (termuxInstalled) "Detected" else "Not detected")
        InfoRow("Termux:X11", if (x11Installed) "Detected" else "Not detected")
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MetricTile(tr("Total RAM"), formatBytesUi(totalRam), Icons.Filled.Memory, Modifier.weight(1f))
        MetricTile(tr("Available RAM"), formatBytesUi(availableRam), Icons.Filled.Memory, Modifier.weight(1f))
    }
    StorageCard(totalStorage, freeStorage, tr)
    InfoCard {
        Text(tr("Recommended starting point"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
            if (availableRam < 1200L * 1024L * 1024L) tr("Your available RAM is limited. Terminal-only or Openbox may be a lighter first choice.")
            else tr("Debian with XFCE is a balanced starting configuration for many Android devices."),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
    SecondaryAction(tr("Back"), onBack)
}

@Composable
private fun ChoicePage(
    title: String,
    subtitle: String,
    values: List<Pair<String, String>>,
    selected: String,
    tr: (String) -> String,
    onSelect: (String) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    values.forEach { (name, description) ->
        ChoiceTile(name, tr(description), selected == name) { onSelect(name) }
    }
    PrimaryAction(tr("Continue"), Icons.Filled.ArrowBack, onContinue)
    SecondaryAction(tr("Back"), onBack)
}

@Composable
private fun ReviewPage(
    profileName: String, distro: String, desktop: String, displayMode: String,
    tr: (String) -> String, onBack: () -> Unit, onSave: (String) -> Unit
) {
    var name by rememberSaveable(profileName) { mutableStateOf(profileName) }
    OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text(tr("Profile name")) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(18.dp)
    )
    InfoCard {
        Text(tr("Selected configuration"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        InfoRow(tr("Profile"), name.ifBlank { "My Linux" })
        InfoRow(tr("Distribution"), distro)
        InfoRow(tr("Desktop"), desktop)
        InfoRow(tr("Display"), displayMode)
        InfoRow("Engine", "PRoot-Distro")
        InfoRow("Host", "Termux")
    }
    PrimaryAction(tr("Save profile"), Icons.Filled.CheckCircle) { onSave(name) }
    SecondaryAction(tr("Back"), onBack)
}

@Composable
private fun DashboardPage(
    profileName: String, distro: String, desktop: String, displayMode: String,
    installState: String, lastMessage: String, installed: Boolean,
    totalRam: Long, availableRam: Long, totalStorage: Long, freeStorage: Long,
    tr: (String) -> String,
    onInstall: () -> Unit, onRepair: () -> Unit, onStart: () -> Unit, onStop: () -> Unit,
    onRemove: () -> Unit, onCheckTermux: () -> Unit, onNavigate: (Int) -> Unit
) {
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(30.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(tr("LINUX PROFILE"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
                StatusPill(if (installed) tr("Ready to use") else tr("Not installed yet"), installed)
            }
            Text(profileName, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
            Text("$distro  •  $desktop  •  $displayMode", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text(installState, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.SemiBold)
            Text(lastMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
            if (installed) {
                Button(onClick = onStart, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp), shape = RoundedCornerShape(18.dp)) {
                    Icon(Icons.Filled.PlayArrow, null); Spacer(Modifier.width(8.dp)); Text(if (desktop == "Terminal only" || displayMode == "Terminal only") tr("Start Linux shell") else tr("Start Linux desktop"))
                }
            } else {
                Button(onClick = onInstall, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp), shape = RoundedCornerShape(18.dp)) {
                    Icon(Icons.Filled.PlayArrow, null); Spacer(Modifier.width(8.dp)); Text(tr("Install Linux environment"))
                }
                TextButton(onClick = onCheckTermux) { Text(tr("Check Termux connection")) }
            }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MetricTile(tr("Available RAM"), formatBytesUi(availableRam), Icons.Filled.Memory, Modifier.weight(1f))
        MetricTile(tr("Free storage"), formatBytesUi(freeStorage), Icons.Filled.Storage, Modifier.weight(1f))
    }
    StorageCard(totalStorage, freeStorage, tr)
    if (installed) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onRepair, modifier = Modifier.weight(1f).heightIn(min = 50.dp), shape = RoundedCornerShape(16.dp)) { Text(tr("Repair environment")) }
            OutlinedButton(onClick = onStop, modifier = Modifier.weight(1f).heightIn(min = 50.dp), shape = RoundedCornerShape(16.dp)) { Icon(Icons.Filled.Stop, null); Spacer(Modifier.width(5.dp)); Text(tr("Stop session")) }
        }
        OutlinedButton(onClick = onRemove, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Icon(Icons.Filled.Delete, null); Spacer(Modifier.width(8.dp)); Text(tr("Remove environment"))
        }
    }
    Text(tr("Quick actions"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        QuickTile(tr("Packages"), Icons.Filled.Apps, Modifier.weight(1f)) { onNavigate(UI_PAGE_PACKAGES) }
        QuickTile(tr("Tools"), Icons.Filled.Build, Modifier.weight(1f)) { onNavigate(UI_PAGE_TOOLS) }
    }
    InfoCard {
        Text(tr("Recent activity"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(lastMessage, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
    Text(
        tr("PRoot runs Linux without replacing Android. Your installed files remain inside the Termux environment."),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodySmall
    )
}

@Composable
private fun ToolsPage(
    androidVersion: String, architecture: String, kernel: String, battery: String, screen: String,
    totalRam: Long, availableRam: Long, totalStorage: Long, freeStorage: Long,
    termuxInstalled: Boolean, x11Installed: Boolean, permissionGranted: Boolean, tr: (String) -> String,
    onHealth: () -> Unit, onCheckTermux: () -> Unit, onCopyConfig: () -> Unit,
    onOpenTermux: () -> Unit, onOpenX11: () -> Unit, onShare: () -> Unit,
    onRunGuide: () -> Unit, onProotDocs: () -> Unit
) {
    InfoCard {
        Text(tr("LIVE DEVICE SNAPSHOT"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        InfoRow("Android", androidVersion)
        InfoRow("Architecture", architecture)
        InfoRow("Kernel", kernel)
        InfoRow("Screen", screen)
        InfoRow("Battery", battery)
        InfoRow(tr("Total RAM"), formatBytesUi(totalRam))
        InfoRow(tr("Available RAM"), formatBytesUi(availableRam))
        InfoRow(tr("Free storage"), formatBytesUi(freeStorage))
    }
    InfoCard {
        Text(tr("Termux integration"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        StatusRow("Termux", termuxInstalled)
        StatusRow("RUN_COMMAND permission", permissionGranted)
        StatusRow("Termux:X11", x11Installed)
    }
    PrimaryAction(tr("Run setup health check"), Icons.Filled.CheckCircle, onHealth)
    SecondaryAction(tr("Check Termux connection"), onCheckTermux)
    SecondaryAction(tr("Copy Termux configuration command"), onCopyConfig)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = onOpenTermux, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) { Text(tr("Open Termux")) }
        OutlinedButton(onClick = onOpenX11, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) { Text(tr("Open Termux:X11")) }
    }
    SecondaryAction(tr("Share diagnostic report"), onShare)
    SecondaryAction(tr("RUN_COMMAND guide"), onRunGuide)
    SecondaryAction(tr("PRoot-Distro documentation"), onProotDocs)
}

@Composable
private fun PackagesPage(tr: (String) -> String, onTask: (String, String) -> Unit, onStartLinux: () -> Unit) {
    var packages by rememberSaveable { mutableStateOf("") }
    InfoCard {
        Text(tr("Package manager and maintenance"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(tr("Enter up to 20 package names separated by spaces. Only ordinary package-name characters are accepted."), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(
            value = packages,
            onValueChange = { packages = it },
            label = { Text(tr("Package names")) },
            placeholder = { Text("git curl python3") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(18.dp)
        )
        Text(tr("Package operations run inside the selected Linux distribution through Termux."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    PrimaryAction(tr("Install packages"), Icons.Filled.PlayArrow) { onTask("install", packages) }
    SecondaryAction(tr("Remove packages")) { onTask("remove", packages) }
    Text(tr("Maintenance"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    SecondaryAction(tr("List installed packages")) { onTask("list", "") }
    SecondaryAction(tr("Check disk usage")) { onTask("disk", "") }
    SecondaryAction(tr("Update package lists")) { onTask("update", "") }
    SecondaryAction(tr("Upgrade installed packages")) { onTask("upgrade", "") }
    SecondaryAction(tr("Clean package cache")) { onTask("clean", "") }
    OutlinedButton(onClick = onStartLinux, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Text(tr("Open Linux shell")) }
}

@Composable
private fun SettingsPage(
    languageLabel: String, themeLabel: String, tr: (String) -> String,
    onLanguage: () -> Unit, onTheme: () -> Unit, onWizard: () -> Unit,
    onExport: () -> Unit, onAbout: () -> Unit
) {
    InfoCard {
        Text(tr("Preferences"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        SettingRow(Icons.Filled.Language, tr("Language"), languageLabel, onLanguage)
        Divider(color = MaterialTheme.colorScheme.outlineVariant)
        SettingRow(Icons.Filled.LightMode, tr("Appearance"), themeLabel, onTheme)
    }
    SecondaryAction(tr("Restart setup wizard"), onWizard)
    SecondaryAction(tr("Export profile settings"), onExport)
    SecondaryAction(tr("About DroidDistro"), onAbout)
}

@Composable
private fun LogsPage(
    logText: String, boot: Boolean, tr: (String) -> String,
    onRefresh: () -> Unit, onShare: () -> Unit, onClear: () -> Unit, onBack: () -> Unit
) {
    InfoCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(if (boot) "DROID DISTRO // SYSTEM CONSOLE" else tr("Latest events"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            AssistChip(onClick = onRefresh, label = { Text(tr("Refresh")) }, leadingIcon = { Icon(Icons.Filled.Refresh, null) })
        }
        Text(
            logText.ifBlank { tr("No events recorded yet.") },
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, lineHeight = 18.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    PrimaryAction(tr("Share log"), Icons.Filled.Share, onShare)
    SecondaryAction(tr("Clear log"), onClear)
    SecondaryAction(tr("Back to manager"), onBack)
}

@Composable
private fun HeroCard(eyebrow: String, title: String, body: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(30.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(34.dp))
            Text(eyebrow, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
            Text(title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
            Text(body, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}

@Composable
private fun InfoCard(content: @Composable () -> Unit) {
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
private fun PrimaryAction(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector? = null, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
        shape = RoundedCornerShape(18.dp),
        contentPadding = ButtonDefaults.ContentPadding
    ) {
        if (icon != null) { Icon(icon, null); Spacer(Modifier.width(8.dp)) }
        Text(text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SecondaryAction(text: String, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = RoundedCornerShape(18.dp)
    ) { Text(text, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun ChoiceTile(title: String, description: String, selected: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            RadioButton(selected = selected, onClick = onClick)
        }
    }
}

@Composable
private fun MetricTile(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
    ) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun StorageCard(total: Long, free: Long, tr: (String) -> String) {
    val usedPercent = if (total > 0) (((total - free).coerceAtLeast(0) * 100) / total).toInt().coerceIn(0, 100) else 0
    InfoCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(tr("Device storage"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("$usedPercent%", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        androidx.compose.material3.LinearProgressIndicator(
            progress = { usedPercent / 100f },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
        )
        Text("${formatBytesUi(free)} ${tr("free")} • ${formatBytesUi(total)} ${tr("total")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StatusPill(text: String, good: Boolean) {
    Surface(
        color = if (good) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
        shape = CircleShape
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            color = if (good) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.9f))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiMedium, modifier = Modifier.weight(1.1f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
    }
}

@Composable
private fun FeatureLine(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun StatusRow(label: String, ready: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        StatusPill(if (ready) "Ready" else "Missing", ready)
    }
}

@Composable
private fun SettingRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Text(value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TextButton(onClick = onClick) { Text("Change") }
    }
}

@Composable
private fun QuickTile(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier.height(104.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
            Text(label, color = MaterialTheme.colorScheme.onSecondaryContainer, fontWeight = FontWeight.SemiBold)
        }
    }
}

private fun formatBytesUi(bytes: Long): String {
    var size = bytes.coerceAtLeast(0L).toDouble()
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    var index = 0
    while (size >= 1024.0 && index < units.lastIndex) { size /= 1024.0; index++ }
    return String.format(java.util.Locale.US, "%.1f %s", size, units[index])
}
