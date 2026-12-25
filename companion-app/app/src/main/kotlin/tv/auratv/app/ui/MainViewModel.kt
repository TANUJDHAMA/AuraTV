package tv.auratv.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tv.auratv.adb.session.AdbTvSession
import tv.auratv.adb.session.ProfileMatcher
import tv.auratv.adb.session.RestorePoint
import tv.auratv.adb.session.TvDeviceInfo
import tv.auratv.adb.session.TvProfile
import tv.auratv.adb.wire.AdbConnection
import tv.auratv.app.data.AppStorage
import tv.auratv.app.data.AppUpdater
import tv.auratv.app.data.ProfileLoader
import tv.auratv.app.data.RemoteTvApp
import tv.auratv.app.data.RemoteVersionInfo
import tv.auratv.app.data.TvAppsCatalog
import tv.auratv.app.discovery.DiscoveredTv
import tv.auratv.app.discovery.TvDiscovery

enum class AppStep {
    CONNECT,
    ANALYSE,
    APPLYING,
    DONE,
}

data class SetupOptions(
    val installLauncher: Boolean = true,
    val disableBloat: Boolean = true,
    val speedTunings: Boolean = true,
    val adGuardDns: Boolean = true,
    val switchDefaultHome: Boolean = true,
    val pushConfigOverlay: Boolean = true,
    val rootEnableHiddenApi: Boolean = false,
)

data class AppInstallState(
    val status: String = "",
    val progress: Float = 0f,
    val busy: Boolean = false,
    val installed: Boolean = false,
    val error: String? = null,
)

data class MainUiState(
    val step: AppStep = AppStep.CONNECT,
    val scanning: Boolean = false,
    val discoveredTvs: List<DiscoveredTv> = emptyList(),
    val manualHost: String = "",
    val connecting: Boolean = false,
    val awaitingApproval: Boolean = false,
    val error: String? = null,
    val deviceInfo: TvDeviceInfo? = null,
    val matchedProfile: TvProfile? = null,
    val allProfiles: List<TvProfile> = emptyList(),
    val options: SetupOptions = SetupOptions(),
    val selectedBloatPackages: Set<String> = emptySet(),
    val showBloatPicker: Boolean = false,
    val showWirelessPairGuide: Boolean = false,
    val remoteStatus: String = "",
    val progress: Float = 0f,
    val logs: List<String> = emptyList(),
    val restorePoints: List<RestorePoint> = emptyList(),
    val showRestoreSheet: Boolean = false,
    val catalogApps: List<RemoteTvApp> = emptyList(),
    val catalogLoading: Boolean = false,
    val catalogError: String? = null,
    val appInstallStates: Map<String, AppInstallState> = emptyMap(),
    val availableUpdate: RemoteVersionInfo? = null,
    val updateDownloading: Boolean = false,
    val updateProgress: Float = 0f,
    val updateStatus: String = "",
    val updateError: String? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = AppStorage(application)
    private val profiles = ProfileLoader.loadAll(application)
    private var stopMdns: (() -> Unit)? = null
    private var activeSession: AdbTvSession? = null

    private val _state = MutableStateFlow(
        MainUiState(
            allProfiles = profiles,
            restorePoints = storage.loadRestorePoints(),
        ),
    )
    val state: StateFlow<MainUiState> = _state.asStateFlow()

    init {
        startDiscovery()
        checkForSelfUpdate()
    }

    fun checkForSelfUpdate(onResult: ((String) -> Unit)? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val manifest = AppUpdater.fetchManifest()
                val remote = manifest.companion
                val localCode = AppUpdater.currentVersionCode(getApplication())
                val localName = AppUpdater.currentVersionName(getApplication())
                if (remote != null && remote.versionCode > localCode) {
                    _state.update { it.copy(availableUpdate = remote, updateError = null) }
                    onResult?.invoke("Update found: v${remote.versionName}")
                } else {
                    onResult?.invoke("Up to date (v$localName)")
                }
            } catch (t: Throwable) {
                onResult?.invoke("Could not check updates: ${t.message ?: "offline"}")
            }
        }
    }

    fun dismissUpdateDialog() {
        if (!_state.value.updateDownloading) {
            _state.update { it.copy(availableUpdate = null, updateError = null) }
        }
    }

    fun downloadAndInstallSelfUpdate() {
        val info = _state.value.availableUpdate ?: return
        if (_state.value.updateDownloading) return
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(updateDownloading = true, updateProgress = 0f, updateStatus = "Downloading…", updateError = null) }
            try {
                val apk = AppUpdater.downloadUpdateApk(
                    context = getApplication(),
                    info = info,
                    fileName = "AuraTV-v${info.versionName}.apk",
                ) { done, total ->
                    val pct = if (total > 0) (done.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
                    _state.update { it.copy(updateProgress = pct, updateStatus = "Downloading ${(pct * 100).toInt()}%…") }
                }
                _state.update { it.copy(updateDownloading = false, updateProgress = 1f, updateStatus = "Opening installer…") }
                AppUpdater.promptInstallApk(getApplication(), apk)
            } catch (t: Throwable) {
                _state.update {
                    it.copy(
                        updateDownloading = false,
                        updateProgress = 0f,
                        updateStatus = "",
                        updateError = t.message ?: "Update failed",
                    )
                }
            }
        }
    }

    fun startDiscovery() {
        stopMdns?.invoke()
        stopMdns = TvDiscovery.startMdns(getApplication()) { tv ->
            _state.update { cur ->
                val next = (cur.discoveredTvs.filterNot { it.host == tv.host } + tv).sortedBy { it.host }
                cur.copy(discoveredTvs = next)
            }
        }
        viewModelScope.launch {
            _state.update { it.copy(scanning = true, error = null) }
            val lan = TvDiscovery.scanLan()
            _state.update { cur ->
                val merged = (cur.discoveredTvs + lan).distinctBy { it.host }.sortedBy { it.host }
                cur.copy(scanning = false, discoveredTvs = merged)
            }
        }
    }

    fun updateManualHost(value: String) {
        _state.update { it.copy(manualHost = value.trim(), error = null) }
    }

    fun updateOptions(transform: (SetupOptions) -> SetupOptions) {
        _state.update { it.copy(options = transform(it.options)) }
    }

    fun selectProfile(profile: TvProfile) {
        _state.update { it.copy(matchedProfile = profile) }
    }

    fun toggleRestoreSheet(show: Boolean) {
        _state.update { it.copy(showRestoreSheet = show, restorePoints = storage.loadRestorePoints()) }
    }

    fun deleteRestorePoint(id: String) {
        storage.deleteRestorePoint(id)
        _state.update { it.copy(restorePoints = storage.loadRestorePoints()) }
    }

    fun importRestorePoints(rawJson: String): Result<Int> = runCatching {
        val count = storage.importRestorePointsJson(rawJson)
        _state.update { it.copy(restorePoints = storage.loadRestorePoints()) }
        count
    }

    fun toggleBloatPicker(show: Boolean) {
        _state.update { it.copy(showBloatPicker = show) }
    }

    fun toggleWirelessPairGuide(show: Boolean) {
        _state.update { it.copy(showWirelessPairGuide = show) }
    }

    fun toggleBloatPackage(pkg: String) {
        _state.update { cur ->
            val next = if (cur.selectedBloatPackages.contains(pkg)) {
                cur.selectedBloatPackages - pkg
            } else {
                cur.selectedBloatPackages + pkg
            }
            cur.copy(selectedBloatPackages = next)
        }
    }

    fun connect(rawHost: String) {
        val cleaned = rawHost.trim()
        if (cleaned.isEmpty()) {
            _state.update { it.copy(error = "Enter a TV IP address or tap a discovered TV.") }
            return
        }
        val host = cleaned.substringBefore(":")
        val port = cleaned.substringAfter(":", "5555").toIntOrNull() ?: 5555

        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(connecting = true, awaitingApproval = false, error = null) }
            try {
                activeSession?.close()
                val kp = storage.loadOrCreateKeyPair()
                val conn = AdbConnection(
                    host = host,
                    port = port,
                    keyPair = kp,
                    onAwaitingApproval = {
                        _state.update { it.copy(awaitingApproval = true) }
                    },
                )
                conn.connect()
                val session = AdbTvSession(host, conn)
                activeSession = session
                val info = session.fingerprint()
                val matched = ProfileMatcher.match(info, profiles)
                val presentBloat = matched.disablePackages.filter { info.installedPackages.contains(it) }.toSet()
                _state.update {
                    it.copy(
                        connecting = false,
                        awaitingApproval = false,
                        step = AppStep.ANALYSE,
                        deviceInfo = info,
                        matchedProfile = matched,
                        selectedBloatPackages = presentBloat,
                        options = it.options.copy(
                            switchDefaultHome = matched.allowHomeSwitch,
                            rootEnableHiddenApi = info.isUserDebug,
                        ),
                    )
                }
            } catch (t: Throwable) {
                _state.update {
                    it.copy(
                        connecting = false,
                        awaitingApproval = false,
                        error = t.message ?: "Could not connect to $host:$port",
                    )
                }
            }
        }
    }

    fun applySetup() {
        val session = activeSession ?: return
        val info = _state.value.deviceInfo ?: return
        val profile = _state.value.matchedProfile ?: return
        val opts = _state.value.options

        viewModelScope.launch(Dispatchers.IO) {
            val logList = mutableListOf<String>()
            fun log(msg: String, prog: Float? = null) {
                logList.add(msg)
                _state.update {
                    it.copy(
                        logs = logList.toList(),
                        progress = prog ?: it.progress,
                    )
                }
            }

            _state.update { it.copy(step = AppStep.APPLYING, logs = emptyList(), progress = 0.05f, error = null) }
            try {
                val targetDisable = if (opts.disableBloat) _state.value.selectedBloatPackages.toList() else emptyList()
                log("Saving restore point for ${info.displayName}...", 0.1f)
                val rp = session.captureRestorePoint(info, targetDisable)
                storage.saveRestorePoint(rp)
                _state.update { it.copy(restorePoints = storage.loadRestorePoints()) }

                if (opts.switchDefaultHome && profile.allowHomeSwitch) {
                    log("Arming 150 s Home-switch safety watchdog...", 0.18f)
                    session.armHomeWatchdog(info.currentHomeComponent, profile.stockLaunchers)
                }

                if (opts.installLauncher) {
                    log("Pushing AuraTV Launcher 1.0.1 APK...", 0.25f)
                    val ctx = getApplication<Application>()
                    val apkBytes = ctx.assets.open("launcher/AuraTV-Launcher-v1.apk").use { it.readBytes() }
                    val total = apkBytes.size.toLong()
                    val installOut = session.installApk(apkBytes.inputStream(), total) { sent, tot ->
                        if (tot > 0) {
                            val pct = 0.25f + (sent.toFloat() / tot.toFloat()) * 0.30f
                            _state.update { cur -> cur.copy(progress = pct) }
                        }
                    }
                    if (!installOut.contains("Success", ignoreCase = true)) {
                        val reason = installOut.lineSequence()
                            .map { it.trim() }
                            .firstOrNull { it.isNotEmpty() }
                            ?: "Unknown package manager error"
                        throw IllegalStateException("Launcher install failed: $reason")
                    }
                    log("Launcher install: Success", 0.58f)
                    session.grantLauncherPermissions()
                    log("Granted ACCESS_FINE_LOCATION & WRITE_SECURE_SETTINGS", 0.64f)
                    if (opts.pushConfigOverlay && profile.launcherConfigJson.isNotBlank()) {
                        log("Pushing brand config.json overlay (ambient glow, fallbacks)...", 0.66f)
                        session.pushLauncherConfig(profile.launcherConfigJson)
                    }
                }

                if (opts.disableBloat) {
                    val present = targetDisable.filter { info.installedPackages.contains(it) }
                    log("Disabling ${present.size} bloat/telemetry packages...", 0.68f)
                    present.forEachIndexed { idx, pkg ->
                        session.disablePackage(pkg)
                        val p = 0.68f + ((idx + 1).toFloat() / present.size.coerceAtLeast(1)) * 0.15f
                        _state.update { cur -> cur.copy(progress = p) }
                    }
                }

                if (opts.speedTunings) {
                    log("Applying low-RAM animation & speed tunings...", 0.86f)
                    session.applySpeedTunings()
                }

                if (opts.adGuardDns) {
                    log("Enabling AdGuard Private DNS...", 0.90f)
                    session.enableAdGuardDns()
                }

                if (opts.rootEnableHiddenApi && info.isUserDebug) {
                    log("Applying root-mode hidden API policy...", 0.92f)
                    session.shell("settings put global hidden_api_policy_p_apps 1")
                    session.shell("settings put global hidden_api_policy_pre_p_apps 1")
                }

                if (opts.switchDefaultHome && profile.allowHomeSwitch) {
                    log("Switching default Home to AuraTV Launcher...", 0.94f)
                    session.switchDefaultHome()
                    log("Disarming safety watchdog (switch verified)...", 0.98f)
                    session.cancelHomeWatchdog()
                }

                log("All done! Your TV is clean and ready.", 1.0f)
                _state.update { it.copy(step = AppStep.DONE, progress = 1.0f) }
            } catch (t: Throwable) {
                log("Error: ${t.message ?: "Unknown failure"}", null)
                _state.update { it.copy(error = t.message ?: "Setup failed", step = AppStep.DONE) }
            }
        }
    }

    fun restore(point: RestorePoint) {
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(showRestoreSheet = false, step = AppStep.APPLYING, logs = listOf("Connecting to ${point.tvHost}..."), progress = 0.2f) }
            try {
                val session = activeSession?.takeIf { it.host == point.tvHost } ?: run {
                    val kp = storage.loadOrCreateKeyPair()
                    val conn = AdbConnection(point.tvHost, 5555, kp)
                    conn.connect()
                    AdbTvSession(point.tvHost, conn).also { activeSession = it }
                }
                session.restore(point)
                _state.update {
                    it.copy(
                        step = AppStep.DONE,
                        progress = 1f,
                        logs = it.logs + "Restored ${point.disabledPackages.size} packages & original Home/DNS/animations.",
                    )
                }
            } catch (t: Throwable) {
                _state.update {
                    it.copy(
                        step = AppStep.DONE,
                        error = t.message ?: "Restore failed",
                        logs = it.logs + "Error: ${t.message}",
                    )
                }
            }
        }
    }

    fun backToConnect() {
        _state.update { it.copy(step = AppStep.CONNECT, error = null) }
    }

    fun sendRemoteKey(keyCode: Int, label: String = "Key $keyCode") {
        val host = _state.value.deviceInfo?.host ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                var session = activeSession
                if (session == null) {
                    val kp = storage.loadOrCreateKeyPair()
                    val conn = AdbConnection(host, 5555, kp)
                    conn.connect()
                    session = AdbTvSession(host, conn)
                    activeSession = session
                }
                try {
                    session.shell("input keyevent $keyCode")
                } catch (_: Throwable) {
                    // Auto-reconnect once if TV closed idle ADB socket
                    runCatching { session.close() }
                    val kp = storage.loadOrCreateKeyPair()
                    val conn = AdbConnection(host, 5555, kp)
                    conn.connect()
                    val fresh = AdbTvSession(host, conn)
                    activeSession = fresh
                    fresh.shell("input keyevent $keyCode")
                }
                _state.update { it.copy(remoteStatus = "Sent $label") }
            } catch (t: Throwable) {
                _state.update { it.copy(remoteStatus = "Failed: ${t.message ?: "disconnected"}") }
            }
        }
    }

    val hasActiveSession: Boolean get() = activeSession != null

    fun loadAppsCatalog(force: Boolean = false) {
        if (!force && (_state.value.catalogApps.isNotEmpty() || _state.value.catalogLoading)) return
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(catalogLoading = true, catalogError = null) }
            try {
                val list = TvAppsCatalog.fetchCatalog()
                _state.update { it.copy(catalogApps = list, catalogLoading = false, catalogError = null) }
            } catch (t: Throwable) {
                _state.update {
                    it.copy(
                        catalogLoading = false,
                        catalogError = t.message ?: "Connect to the internet to load TV apps.",
                    )
                }
            }
        }
    }

    fun downloadAndInstallApp(app: RemoteTvApp) {
        val host = _state.value.deviceInfo?.host
        if (host == null) {
            _state.update {
                it.copy(
                    appInstallStates = it.appInstallStates + (app.id to AppInstallState(
                        error = "Connect to your TV first in Studio.",
                    )),
                )
            }
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            fun setSt(st: AppInstallState) {
                _state.update { it.copy(appInstallStates = it.appInstallStates + (app.id to st)) }
            }
            setSt(AppInstallState(status = "Downloading…", progress = 0f, busy = true))
            try {
                val apkFile = TvAppsCatalog.downloadApk(getApplication(), app) { done, total ->
                    val pct = if (total > 0) (done.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
                    setSt(
                        AppInstallState(
                            status = "Downloading ${(pct * 100).toInt()}%",
                            progress = pct * 0.55f,
                            busy = true,
                        ),
                    )
                }
                setSt(AppInstallState(status = "Connecting to TV…", progress = 0.58f, busy = true))
                var session = activeSession
                if (session == null) {
                    val kp = storage.loadOrCreateKeyPair()
                    val conn = AdbConnection(host, 5555, kp)
                    conn.connect()
                    session = AdbTvSession(host, conn)
                    activeSession = session
                }
                val total = apkFile.length()
                apkFile.inputStream().use { stream ->
                    val out = session.installApk(stream, total) { sent, tot ->
                        val pct = if (tot > 0) (sent.toFloat() / tot.toFloat()).coerceIn(0f, 1f) else 0f
                        setSt(
                            AppInstallState(
                                status = "Installing ${(pct * 100).toInt()}%",
                                progress = 0.58f + pct * 0.40f,
                                busy = true,
                            ),
                        )
                    }
                    if (!out.contains("Success", ignoreCase = true)) {
                        throw IllegalStateException(out.lineSequence().lastOrNull().orEmpty().ifBlank { "Install failed" })
                    }
                }
                setSt(AppInstallState(status = "Installed on TV", progress = 1f, busy = false, installed = true))
            } catch (t: Throwable) {
                setSt(
                    AppInstallState(
                        status = "",
                        progress = 0f,
                        busy = false,
                        error = t.message ?: "Failed to install ${app.name}",
                    ),
                )
            }
        }
    }

    override fun onCleared() {
        stopMdns?.invoke()
        activeSession?.close()
        super.onCleared()
    }
}
