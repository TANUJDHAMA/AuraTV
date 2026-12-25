package tv.auratv.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import tv.auratv.adb.session.RestorePoint
import tv.auratv.adb.session.TvProfile
import tv.auratv.app.R
import java.text.DateFormat
import java.util.Date

private enum class AuraTab(val label: String, val icon: ImageVector) {
    STUDIO("Studio", Icons.Rounded.Tune),
    APPS("Apps", Icons.Rounded.Apps),
    REMOTE("Remote", Icons.Rounded.SettingsRemote),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AuraTheme {
                AuraAppShell()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuraAppShell(vm: MainViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    var activeTab by remember { mutableStateOf(AuraTab.STUDIO) }
    var showBackups by remember { mutableStateOf(false) }
    var showProfilesSheet by remember { mutableStateOf(false) }
    var infoSheetType by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0E0B1A),
                        Color(0xFF151026),
                        Color(0xFF090710),
                    ),
                ),
            ),
    ) {
        // Matching soft magenta-violet radial aura from the app icon wallpaper
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0x33FF3D81),
                            Color(0x1F7B61FF),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        // Subtle seasonal background particles matching time of year
        SeasonalBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Original left-aligned AuraTV brand header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_launcher_background),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Icon(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                        contentDescription = "AuraTV",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(46.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("AuraTV", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = AuraColors.TextPrimary)
                    Text(
                        text = state.deviceInfo?.let { "Connected · ${it.displayName}" } ?: "Wireless TV Studio",
                        fontSize = 12.sp,
                        color = if (state.deviceInfo != null) AuraColors.Emerald else AuraColors.TextSecondary,
                    )
                }
                if (!showBackups && activeTab == AuraTab.STUDIO && state.step == AppStep.CONNECT) {
                    IconButton(onClick = { vm.startDiscovery() }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Rescan", tint = AuraColors.TextSecondary)
                    }
                } else if (!showBackups && activeTab == AuraTab.APPS) {
                    IconButton(onClick = { vm.loadAppsCatalog(force = true) }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh catalog", tint = AuraColors.TextSecondary)
                    }
                }
                IconButton(onClick = { showBackups = !showBackups }) {
                    Icon(
                        Icons.Rounded.History,
                        contentDescription = "Backups",
                        tint = if (showBackups) AuraColors.Magenta else AuraColors.TextSecondary,
                    )
                }
            }

            // Tab body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp),
            ) {
                if (showBackups) {
                    BackupsView(
                        points = state.restorePoints,
                        vm = vm,
                        onRestore = {
                            showBackups = false
                            activeTab = AuraTab.STUDIO
                            vm.restore(it)
                        },
                        onDelete = { vm.deleteRestorePoint(it.id) },
                        onImportJson = { raw -> vm.importRestorePoints(raw) },
                    )
                } else {
                    when (activeTab) {
                        AuraTab.STUDIO -> when {
                            state.awaitingApproval -> ApprovalView(vm)
                            state.step == AppStep.CONNECT -> StudioConnectView(
                            state = state,
                            vm = vm,
                            onShowProfiles = { showProfilesSheet = true },
                            onShowInfo = { infoSheetType = it },
                        )
                            state.step == AppStep.ANALYSE -> StudioConfigureView(state, vm)
                            state.step == AppStep.APPLYING -> StudioProgressView(state)
                            else -> StudioCompleteView(state, vm)
                        }
                        AuraTab.APPS -> AppsStoreView(state, vm, onGoStudio = { activeTab = AuraTab.STUDIO })
                        AuraTab.REMOTE -> RemoteControlView(state, vm, onGoStudio = { activeTab = AuraTab.STUDIO })
                    }
                }
            }

            // Floating pill bottom navigation bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                Surface(
                    color = Color(0xE6151322),
                    shape = RoundedCornerShape(30.dp),
                    border = BorderStroke(1.dp, AuraColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        AuraTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(24.dp))
                                    .then(
                                        if (selected) Modifier.background(AuraColors.AuraGradient) else Modifier,
                                    )
                                    .clickable {
                                        showBackups = false
                                        activeTab = tab
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        tab.icon,
                                        contentDescription = tab.label,
                                        tint = if (selected) Color.White else AuraColors.TextSecondary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        tab.label,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (selected) Color.White else AuraColors.TextSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.showBloatPicker) {
        ModalBottomSheet(onDismissRequest = { vm.toggleBloatPicker(false) }, containerColor = AuraColors.Surface) {
            PackagePickerSheet(state, vm)
        }
    }

    if (state.showWirelessPairGuide) {
        ModalBottomSheet(onDismissRequest = { vm.toggleWirelessPairGuide(false) }, containerColor = AuraColors.Surface) {
            PairingGuideSheet { vm.toggleWirelessPairGuide(false) }
        }
    }

    if (showProfilesSheet) {
        ModalBottomSheet(onDismissRequest = { showProfilesSheet = false }, containerColor = AuraColors.Surface) {
            SupportedProfilesSheet(state.allProfiles)
        }
    }

    infoSheetType?.let { type ->
        ModalBottomSheet(onDismissRequest = { infoSheetType = null }, containerColor = AuraColors.Surface) {
            if (type == "offline") {
                FeatureInfoSheet(
                    title = "Works 100% Offline",
                    subtitle = "No laptop, no USB cables, no cloud servers.",
                    bullets = listOf(
                        "Bundled Launcher APK" to "AuraTV Home is built right inside this phone app and pushed directly to your TV over local Wi-Fi.",
                        "All 30 TV Profiles Built In" to "Device detection, bloat rules, and safe config overlays work completely without internet.",
                        "Optional Apps Tab Only" to "Only the optional extra apps in the Apps tab (like AuraTV Player, SmartTube, MovieBox) download from GitHub when you're online.",
                        "Private & Local" to "Your ADB key and TV restore points stay strictly on this phone — nothing is uploaded anywhere.",
                    ),
                    onClose = { infoSheetType = null },
                )
            } else {
                FeatureInfoSheet(
                    title = "Auto-Undo & Backups",
                    subtitle = "Protected by a 150-second safety watchdog.",
                    bullets = listOf(
                        "Automatic Snapshot First" to "Before disabling any package or switching Home, AuraTV saves your original launcher, animation scales, DNS, and package list locally.",
                        "150 s Safety Watchdog" to "If switching default Home ever gets stuck or disconnects, the TV automatically rolls back to your stock launcher after 150 seconds.",
                        "Top-Right Backups Icon" to "Tap the History icon in the top-right corner anytime to view saved restore points, restore your TV with one tap, import a backup JSON, or delete old snapshots.",
                    ),
                    onClose = { infoSheetType = null },
                )
            }
        }
    }
    state.availableUpdate?.let { upd ->
        val ctx = LocalContext.current
        val curVer = remember { tv.auratv.app.data.AppUpdater.currentVersionName(ctx) }
        ModalBottomSheet(
            onDismissRequest = { vm.dismissUpdateDialog() },
            containerColor = AuraColors.Surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 26.dp),
            ) {
                Text("Update Available", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = AuraColors.TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    "AuraTV v$curVer → v${upd.versionName}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AuraColors.Magenta,
                )
                if (upd.changelog.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    AuraCard {
                        Text(
                            upd.changelog,
                            fontSize = 13.sp,
                            color = AuraColors.TextSecondary,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }
                if (state.updateDownloading) {
                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { state.updateProgress },
                        color = AuraColors.Magenta,
                        trackColor = AuraColors.SurfaceRaised,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(state.updateStatus, fontSize = 12.sp, color = AuraColors.TextSecondary)
                } else if (state.updateError != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(state.updateError.orEmpty(), fontSize = 12.sp, color = Color(0xFFFF6B81))
                }
                Spacer(Modifier.height(16.dp))
                GradientButton(
                    text = if (state.updateDownloading) "Downloading…" else "Update Now",
                    enabled = !state.updateDownloading,
                    onClick = { vm.downloadAndInstallSelfUpdate() },
                )
                if (!state.updateDownloading) {
                    Spacer(Modifier.height(6.dp))
                    TextButton(
                        onClick = { vm.dismissUpdateDialog() },
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    ) {
                        Text("Later", color = AuraColors.TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioConnectView(
    state: MainUiState,
    vm: MainViewModel,
    onShowProfiles: () -> Unit,
    onShowInfo: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Spacer(Modifier.height(4.dp))
        Text(
            "Tune your TV\nwithout a laptop.",
            fontSize = 30.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Bold,
            color = AuraColors.TextPrimary,
        )
        Spacer(Modifier.height(14.dp))

        // Quick-stat strip (all 3 interactive)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatBadge(
                label = "${state.allProfiles.size} Profiles",
                modifier = Modifier.weight(1f),
                onClick = onShowProfiles,
            )
            StatBadge(
                label = "Offline APK",
                modifier = Modifier.weight(1f),
                onClick = { onShowInfo("offline") },
            )
            StatBadge(
                label = "Auto-Undo",
                modifier = Modifier.weight(1f),
                onClick = { onShowInfo("undo") },
            )
        }

        Spacer(Modifier.height(18.dp))
        Text("NEARBY TELEVISIONS", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = AuraColors.TextMuted)
        Spacer(Modifier.height(8.dp))

        AuraCard {
            if (state.discoveredTvs.isEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (state.scanning) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = AuraColors.Magenta)
                        Spacer(Modifier.width(12.dp))
                        Text("Scanning local Wi-Fi for Android TVs…", fontSize = 13.sp, color = AuraColors.TextSecondary)
                    } else {
                        Text("No TV detected yet. Enter an IP address below.", fontSize = 13.sp, color = AuraColors.TextSecondary)
                    }
                }
            } else {
                state.discoveredTvs.forEachIndexed { i, tv ->
                    if (i > 0) AuraDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { vm.connect("${tv.host}:${tv.port}") }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(CircleShape).background(AuraColors.SurfaceRaised),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Tv, contentDescription = null, tint = AuraColors.Coral, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tv.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AuraColors.TextPrimary)
                            Text("${tv.host}:${tv.port} · ${tv.source}", fontSize = 12.sp, color = AuraColors.TextSecondary)
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = AuraColors.TextMuted)
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = state.manualHost,
            onValueChange = { vm.updateManualHost(it) },
            placeholder = { Text("Manual IP:PORT (e.g. 192.168.1.50)", color = AuraColors.TextMuted, fontSize = 14.sp) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = AuraColors.Surface,
                unfocusedContainerColor = AuraColors.Surface,
                focusedBorderColor = AuraColors.Magenta,
                unfocusedBorderColor = AuraColors.Border,
                focusedTextColor = AuraColors.TextPrimary,
                unfocusedTextColor = AuraColors.TextPrimary,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        state.error?.let { err ->
            Spacer(Modifier.height(8.dp))
            Text(err, color = AuraColors.Danger, fontSize = 13.sp)
        }

        Spacer(Modifier.height(12.dp))
        GradientButton(
            text = if (state.connecting) "Connecting…" else "Connect TV",
            enabled = !state.connecting && state.manualHost.isNotBlank(),
            onClick = { vm.connect(state.manualHost) },
        )
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            TextButton(onClick = { vm.toggleWirelessPairGuide(true) }) {
                Text("Android 11–14 pairing steps", color = AuraColors.Violet, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(Modifier.height(10.dp))
        AuthorCard(vm)
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun ApprovalView(vm: MainViewModel) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(modifier = Modifier.size(46.dp), strokeWidth = 3.dp, color = AuraColors.Coral)
        Spacer(Modifier.height(22.dp))
        Text("Approve on your TV", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = AuraColors.TextPrimary)
        Spacer(Modifier.height(8.dp))
        Text(
            "Check \"Always allow\" and tap OK on the debugging prompt shown on your television.",
            fontSize = 14.sp,
            color = AuraColors.TextSecondary,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        Spacer(Modifier.height(28.dp))
        TextButton(onClick = { vm.backToConnect() }) {
            Text("Cancel", color = AuraColors.TextSecondary)
        }
    }
}

@Composable
private fun StudioConfigureView(state: MainUiState, vm: MainViewModel) {
    val info = state.deviceInfo ?: return
    val profile = state.matchedProfile ?: return
    val opts = state.options

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        AuraCard {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(info.displayName, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = AuraColors.TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Android ${info.androidVersion} · ${info.abi} · ${info.totalRamMb} MB RAM" +
                        if (info.hasStandardTvInput) " · ${info.detectedInputCount} TIF inputs" else " · OEM source panel",
                    fontSize = 12.sp,
                    color = AuraColors.TextSecondary,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "${profile.name}" + if (info.isUserDebug) " · Root mode" else "",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AuraColors.Coral,
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("CUSTOMISE SETUP", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = AuraColors.TextMuted)
        Spacer(Modifier.height(8.dp))

        AuraCard {
            ToggleItem("Install AuraTV Launcher", "Offline bundled APK", opts.installLauncher) {
                vm.updateOptions { o -> o.copy(installLauncher = it) }
            }
            AuraDivider()
            ToggleItem("Apply brand config.json", "Ambient glow & settings fallbacks", opts.pushConfigOverlay) {
                vm.updateOptions { o -> o.copy(pushConfigOverlay = it) }
            }
            AuraDivider()
            ToggleItem("Disable bloat packages", "${state.selectedBloatPackages.size} selected (reversible)", opts.disableBloat) {
                vm.updateOptions { o -> o.copy(disableBloat = it) }
            }
            if (opts.disableBloat) {
                AuraDivider()
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { vm.toggleBloatPicker(true) }.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Pick individual packages", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = AuraColors.Violet, modifier = Modifier.weight(1f))
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = AuraColors.Violet, modifier = Modifier.size(18.dp))
                }
            }
            AuraDivider()
            ToggleItem("Speed & animation tuning", "0.4× transitions for low-RAM TVs", opts.speedTunings) {
                vm.updateOptions { o -> o.copy(speedTunings = it) }
            }
            AuraDivider()
            ToggleItem("AdGuard Private DNS", "System-wide ad & tracker filter", opts.adGuardDns) {
                vm.updateOptions { o -> o.copy(adGuardDns = it) }
            }
            AuraDivider()
            ToggleItem(
                "Switch default Home",
                if (profile.allowHomeSwitch) "Protected by 150 s auto-rollback" else "Clean-up only recommended",
                opts.switchDefaultHome,
            ) {
                vm.updateOptions { o -> o.copy(switchDefaultHome = it) }
            }
            if (info.isUserDebug) {
                AuraDivider()
                ToggleItem("Root hidden API policy", "Enables deeper system tweaks", opts.rootEnableHiddenApi) {
                    vm.updateOptions { o -> o.copy(rootEnableHiddenApi = it) }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        GradientButton("Apply AuraTV Setup", enabled = true) { vm.applySetup() }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = { vm.backToConnect() }, modifier = Modifier.fillMaxWidth()) {
            Text("Switch TV", color = AuraColors.TextSecondary)
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun StudioProgressView(state: MainUiState) {
    Column(modifier = Modifier.fillMaxSize()) {
        Spacer(Modifier.height(12.dp))
        Text("Configuring TV…", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = AuraColors.TextPrimary)
        Spacer(Modifier.height(14.dp))
        LinearProgressIndicator(
            progress = { state.progress },
            color = AuraColors.Magenta,
            trackColor = AuraColors.Border,
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
        )
        Spacer(Modifier.height(18.dp))
        AuraCard(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.logs.forEach { Text(it, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = AuraColors.TextSecondary) }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun StudioCompleteView(state: MainUiState, vm: MainViewModel) {
    val failed = state.error != null
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    ) {
        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(if (failed) AuraColors.Danger else AuraColors.Emerald),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(if (failed) "Setup interrupted" else "TV is tuned.", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = AuraColors.TextPrimary)
        Spacer(Modifier.height(6.dp))
        Text(
            state.error ?: "Restore point saved on this phone. Everything can be undone anytime from the Backups tab.",
            fontSize = 13.sp,
            color = AuraColors.TextSecondary,
        )
        Spacer(Modifier.height(18.dp))
        AuraCard {
            state.logs.takeLast(5).forEachIndexed { idx, line ->
                if (idx > 0) AuraDivider()
                Text(line, fontSize = 12.sp, color = AuraColors.TextPrimary, modifier = Modifier.padding(14.dp))
            }
        }
        Spacer(Modifier.height(20.dp))
        GradientButton("Done", enabled = true) { vm.backToConnect() }
    }
}

@Composable
private fun RemoteControlView(state: MainUiState, vm: MainViewModel, onGoStudio: () -> Unit) {
    if (state.deviceInfo == null) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(Icons.Rounded.SettingsRemote, contentDescription = null, tint = AuraColors.Violet, modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(14.dp))
            Text("Connect a TV first", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AuraColors.TextPrimary)
            Spacer(Modifier.height(6.dp))
            Text("Use the Studio tab to connect over Wi-Fi.", fontSize = 13.sp, color = AuraColors.TextSecondary)
            Spacer(Modifier.height(16.dp))
            GradientButton("Open Studio", enabled = true, onClick = onGoStudio)
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        if (state.remoteStatus.isNotBlank()) {
            Text(
                state.remoteStatus,
                fontSize = 12.sp,
                color = if (state.remoteStatus.startsWith("Failed")) AuraColors.Danger else AuraColors.Emerald,
            )
        }
        // Power row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            RemoteKeyBtn(Icons.Rounded.ArrowBack, "Back") { vm.sendRemoteKey(4, "Back") }
            RemoteKeyBtn(Icons.Rounded.Home, "Home") { vm.sendRemoteKey(3, "Home") }
            RemoteKeyBtn(Icons.Rounded.PowerSettingsNew, "Power") { vm.sendRemoteKey(26, "Power") }
        }

        // Circular D-Pad
        Box(
            modifier = Modifier
                .size(220.dp)
                .clip(CircleShape)
                .background(AuraColors.Surface)
                .border(1.dp, AuraColors.Border, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            IconButton(onClick = { vm.sendRemoteKey(19, "Up") }, modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp)) {
                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Up", tint = AuraColors.TextPrimary)
            }
            IconButton(onClick = { vm.sendRemoteKey(20, "Down") }, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)) {
                Icon(Icons.Rounded.ArrowDownward, contentDescription = "Down", tint = AuraColors.TextPrimary)
            }
            IconButton(onClick = { vm.sendRemoteKey(21, "Left") }, modifier = Modifier.align(Alignment.CenterStart).padding(start = 12.dp)) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Left", tint = AuraColors.TextPrimary)
            }
            IconButton(onClick = { vm.sendRemoteKey(22, "Right") }, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 12.dp)) {
                Icon(Icons.Rounded.ArrowForward, contentDescription = "Right", tint = AuraColors.TextPrimary)
            }
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(AuraColors.AuraGradient)
                    .clickable { vm.sendRemoteKey(23, "OK") },
                contentAlignment = Alignment.Center,
            ) {
                Text("OK", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            }
        }

        // Volume row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            RemoteKeyBtn(Icons.Rounded.VolumeDown, "Vol -") { vm.sendRemoteKey(25, "Vol -") }
            RemoteKeyBtn(Icons.Rounded.VolumeOff, "Mute") { vm.sendRemoteKey(164, "Mute") }
            RemoteKeyBtn(Icons.Rounded.VolumeUp, "Vol +") { vm.sendRemoteKey(24, "Vol +") }
        }
    }
}

@Composable
private fun RemoteKeyBtn(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            color = AuraColors.Surface,
            shape = CircleShape,
            border = BorderStroke(1.dp, AuraColors.Border),
            modifier = Modifier.size(56.dp).clickable(onClick = onClick),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = AuraColors.TextPrimary)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 11.sp, color = AuraColors.TextSecondary)
    }
}

@Composable
private fun BackupsView(
    points: List<RestorePoint>,
    vm: MainViewModel,
    onRestore: (RestorePoint) -> Unit,
    onDelete: (RestorePoint) -> Unit,
    onImportJson: (String) -> Result<Int>,
) {
    val context = LocalContext.current
    val importPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: error("Could not read file")
            val count = onImportJson(raw).getOrThrow()
            Toast.makeText(context, "Imported $count backup(s)", Toast.LENGTH_SHORT).show()
        }.onFailure { err ->
            Toast.makeText(context, "Import failed: ${err.message}", Toast.LENGTH_SHORT).show()
        }
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Restore Points", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = AuraColors.TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text("Saved locally on this phone before changing your TV.", fontSize = 13.sp, color = AuraColors.TextSecondary)
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                color = AuraColors.SurfaceRaised,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AuraColors.Border),
                modifier = Modifier.clickable { importPicker.launch(arrayOf("application/json", "text/plain", "*/*")) },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.FileUpload, contentDescription = "Import", tint = AuraColors.Magenta, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Import", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AuraColors.TextPrimary)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        if (points.isEmpty()) {
            AuraCard {
                Text("No backups saved yet.", fontSize = 14.sp, color = AuraColors.TextSecondary, modifier = Modifier.padding(18.dp))
            }
        } else {
            AuraCard {
                points.forEachIndexed { idx, rp ->
                    if (idx > 0) AuraDivider()
                    Row(
                        modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rp.tvDisplayName, fontWeight = FontWeight.SemiBold, color = AuraColors.TextPrimary)
                            Text(
                                "${DateFormat.getDateTimeInstance().format(Date(rp.timestampMs))} · ${rp.disabledPackages.size} pkgs",
                                fontSize = 12.sp,
                                color = AuraColors.TextSecondary,
                            )
                        }
                        TextButton(onClick = { onRestore(rp) }) {
                            Text("Restore", color = AuraColors.Coral, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { onDelete(rp) }) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete backup",
                                tint = Color(0xFFFF6B81),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        AuthorCard(vm)
    }
}

@Composable
private fun FeatureInfoSheet(
    title: String,
    subtitle: String,
    bullets: List<Pair<String, String>>,
    onClose: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = AuraColors.TextPrimary)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, fontSize = 13.sp, color = AuraColors.TextSecondary)
        Spacer(Modifier.height(14.dp))
        AuraCard {
            bullets.forEachIndexed { idx, (head, body) ->
                if (idx > 0) AuraDivider()
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(head, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AuraColors.TextPrimary)
                    Spacer(Modifier.height(2.dp))
                    Text(body, fontSize = 12.sp, color = AuraColors.TextSecondary, lineHeight = 17.sp)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        GradientButton("Got it", enabled = true, onClick = onClose)
        Spacer(Modifier.height(22.dp))
    }
}

@Composable
private fun StatBadge(
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Surface(
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        color = AuraColors.Surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (onClick != null) AuraColors.Magenta.copy(alpha = 0.45f) else AuraColors.Border),
    ) {
        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
            Text(
                label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (onClick != null) AuraColors.TextPrimary else AuraColors.TextSecondary,
            )
        }
    }
}

@Composable
private fun SupportedProfilesSheet(profiles: List<TvProfile>) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(profiles, query) {
        val q = query.trim().lowercase()
        val sorted = profiles.sortedBy { it.name.lowercase() }
        if (q.isEmpty()) sorted
        else sorted.filter {
            it.name.lowercase().contains(q) ||
                it.description.lowercase().contains(q) ||
                it.matchBrands.any { b -> b.lowercase().contains(q) }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Supported TVs",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = AuraColors.TextPrimary,
                modifier = Modifier.weight(1f),
            )
            Surface(
                color = Color(0x26FF3D81),
                shape = RoundedCornerShape(50),
            ) {
                Text(
                    "${profiles.size} profiles",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AuraColors.Magenta,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search brand or chipset…", fontSize = 13.sp, color = AuraColors.TextMuted) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AuraColors.Magenta,
                unfocusedBorderColor = AuraColors.Border,
                focusedContainerColor = AuraColors.SurfaceRaised,
                unfocusedContainerColor = AuraColors.SurfaceRaised,
                focusedTextColor = AuraColors.TextPrimary,
                unfocusedTextColor = AuraColors.TextPrimary,
                cursorColor = AuraColors.Magenta,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        AuraCard {
            if (filtered.isEmpty()) {
                Text(
                    "No matching profiles.",
                    fontSize = 13.sp,
                    color = AuraColors.TextSecondary,
                    modifier = Modifier.padding(16.dp),
                )
            } else {
                filtered.forEachIndexed { idx, p ->
                    if (idx > 0) AuraDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                p.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AuraColors.TextPrimary,
                            )
                            if (p.description.isNotBlank()) {
                                Text(
                                    p.description,
                                    fontSize = 11.sp,
                                    color = AuraColors.TextSecondary,
                                    lineHeight = 15.sp,
                                )
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                buildString {
                                    if (p.disablePackages.isNotEmpty()) append("${p.disablePackages.size} bloat rules · ")
                                    append(if (p.allowHomeSwitch) "Home switch supported" else "Safe mode")
                                },
                                fontSize = 10.sp,
                                color = if (p.allowHomeSwitch) AuraColors.Emerald else AuraColors.Coral,
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun AuraCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = AuraColors.Surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, AuraColors.Border),
    ) { Column { content() } }
}

@Composable
private fun AuraDivider() {
    HorizontalDivider(thickness = 1.dp, color = AuraColors.Border)
}

@Composable
private fun ToggleItem(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AuraColors.TextPrimary)
            Text(subtitle, fontSize = 12.sp, color = AuraColors.TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AuraColors.Magenta,
                uncheckedThumbColor = AuraColors.TextSecondary,
                uncheckedTrackColor = AuraColors.SurfaceRaised,
            ),
        )
    }
}

@Composable
private fun GradientButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .then(
                if (enabled) Modifier.background(AuraColors.AuraGradient) else Modifier.background(AuraColors.SurfaceRaised),
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = if (enabled) Color.White else AuraColors.TextMuted)
    }
}

@Composable
private fun AuthorCard(vm: MainViewModel? = null) {
    val context = LocalContext.current
    fun open(url: String) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }
    AuraCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Built with \u2764\ufe0f by TANUJ DHAMA", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = AuraColors.TextPrimary)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SocialPill(R.drawable.ic_github, "GitHub") { open("https://github.com/TANUJDHAMA/AuraTV") }
                SocialPill(R.drawable.ic_telegram, "Telegram") { open("https://t.me/hr_dhama") }
            }
            if (vm != null) {
                Spacer(Modifier.height(6.dp))
                TextButton(
                    onClick = {
                        vm.checkForSelfUpdate { msg ->
                            android.os.Handler(android.os.Looper.getMainLooper()).post {
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                ) {
                    Text(
                        "v${tv.auratv.app.data.AppUpdater.currentVersionName(context)} · Check for updates",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = AuraColors.Magenta,
                    )
                }
            }
        }
    }
}

@Composable
private fun SocialPill(iconRes: Int, label: String, onClick: () -> Unit) {
    Surface(
        color = AuraColors.SurfaceRaised,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, AuraColors.Border),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painter = painterResource(iconRes), contentDescription = label, tint = AuraColors.TextPrimary, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = AuraColors.TextPrimary)
        }
    }
}

@Composable
private fun PackagePickerSheet(state: MainUiState, vm: MainViewModel) {
    val info = state.deviceInfo ?: return
    val profile = state.matchedProfile ?: return
    val present = profile.disablePackages.filter { info.installedPackages.contains(it) }
    Column(modifier = Modifier.fillMaxWidth().padding(20.dp).verticalScroll(rememberScrollState())) {
        Text("Select Packages", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = AuraColors.TextPrimary)
        Spacer(Modifier.height(10.dp))
        AuraCard {
            present.forEachIndexed { idx, pkg ->
                if (idx > 0) AuraDivider()
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { vm.toggleBloatPackage(pkg) }.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = state.selectedBloatPackages.contains(pkg),
                        onCheckedChange = { vm.toggleBloatPackage(pkg) },
                        colors = CheckboxDefaults.colors(checkedColor = AuraColors.Magenta, checkmarkColor = Color.White),
                    )
                    Text(pkg, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = AuraColors.TextPrimary)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        GradientButton("Save (${state.selectedBloatPackages.size} selected)", true) { vm.toggleBloatPicker(false) }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun PairingGuideSheet(onClose: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
        Text("Android 11–14 Pairing", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = AuraColors.TextPrimary)
        Spacer(Modifier.height(6.dp))
        Text("Run these 3 commands once from a computer:", fontSize = 13.sp, color = AuraColors.TextSecondary)
        Spacer(Modifier.height(12.dp))
        AuraCard {
            Text(
                "adb pair <TV_IP>:<PAIR_PORT> <CODE>\nadb connect <TV_IP>:<CONNECT_PORT>\nadb tcpip 5555",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = AuraColors.Coral,
                modifier = Modifier.padding(16.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        GradientButton("Got it", true, onClose)
        Spacer(Modifier.height(16.dp))
    }
}
