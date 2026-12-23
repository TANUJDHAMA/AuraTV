param(
    [string]$TvHost = "",
    [switch]$SkipDebloat,
    [switch]$SkipBootAnim,
    [switch]$SkipApps,
    [switch]$SkipRemap
)

$ErrorActionPreference = "Stop"
$root = $PSScriptRoot

function Resolve-Target([string]$HostIp) {
    if ($HostIp) {
        $t = if ($HostIp -match ":") { $HostIp } else { "${HostIp}:5555" }
        adb connect $t | Out-Null
        return $t
    }
    $lines = @(adb devices | Select-String "^\S+\s+device$" | ForEach-Object { ($_ -split "\s+")[0] })
    if ($lines.Count -eq 1) {
        Write-Host "Auto-detected connected TV: $($lines[0])"
        return $lines[0]
    }
    $entered = (Read-Host "Enter your TV IP address (e.g. 192.168.1.50)").Trim()
    if (-not $entered) { throw "No TV IP provided." }
    $t = if ($entered -match ":") { $entered } else { "${entered}:5555" }
    adb connect $t | Out-Null
    return $t
}

if (-not (Get-Command adb -ErrorAction SilentlyContinue)) {
    throw "adb not found on PATH. Install Android Platform Tools first."
}

$target = Resolve-Target $TvHost
adb -s $target wait-for-device

Write-Host "`n[1/6] Requesting root ADB access & backing up original TV files..."
adb -s $target root | Out-Null
Start-Sleep -Seconds 2
adb connect $target | Out-Null
adb -s $target wait-for-device

$stamp = Get-Date -Format "yyyyMMdd-HHmmss"
$bakDir = Join-Path $root "tv-backup-$stamp"
New-Item -ItemType Directory -Force -Path $bakDir | Out-Null
adb -s $target shell "pm list packages" | Out-File -Encoding utf8 "$bakDir\packages.txt"
adb -s $target shell "settings list global" | Out-File -Encoding utf8 "$bakDir\settings_global.txt"
adb -s $target shell "settings list secure" | Out-File -Encoding utf8 "$bakDir\settings_secure.txt"
adb -s $target shell "settings list system" | Out-File -Encoding utf8 "$bakDir\settings_system.txt"
adb -s $target pull /vendor/build.prop "$bakDir\vendor_build.prop.orig" 2>$null | Out-Null
adb -s $target pull /vendor/usr/keylayout/Vendor_0001_Product_0001.kl "$bakDir\Vendor_0001_Product_0001.kl.orig" 2>$null | Out-Null
adb -s $target pull /atv/bootvideo/bootanimation.zip "$bakDir\bootanimation.zip.orig" 2>$null | Out-Null
Write-Host "Backups saved to $bakDir"

if (-not $SkipDebloat) {
    Write-Host "`n[2/6] Disabling stock launcher & unused bloat + applying speed tunings..."
    $disableList = @(
        "com.vstv.pisces.wave.launcher",
        "com.netflix.mediaclient",
        "com.amazon.amazonvideo.livingroom",
        "in.startv.hotstar",
        "com.vstv.tv.assistant",
        "com.google.android.katniss",
        "com.vstv.appstore",
        "com.vstv.diagnosis",
        "com.vstv.hotel",
        "com.vstv.tvwizard",
        "com.vstv.hi.ota",
        "com.vstv.upgradecenter",
        "com.vstv.factory",
        "com.hisilicon.tv.vsfactorytest",
        "org.vs.indic.input.method",
        "com.android.browser",
        "com.android.bips",
        "com.android.bluetoothmidiservice",
        "com.android.simappdialog",
        "com.android.pacprocessor",
        "com.android.proxyhandler",
        "com.android.wallpaperbackup",
        "com.android.backupconfirm",
        "com.android.sharedstoragebackup",
        "com.android.onetimeinitializer",
        "com.android.providers.contacts",
        "com.android.providers.blockednumber",
        "com.android.cts.ctsshim",
        "com.android.cts.priv.ctsshim"
    )
    foreach ($pkg in $disableList) {
        adb -s $target shell "pm disable-user --user 0 $pkg 2>/dev/null || true" | Out-Null
    }
}

adb -s $target shell "settings put global window_animation_scale 0.4"
adb -s $target shell "settings put global transition_animation_scale 0.4"
adb -s $target shell "settings put global animator_duration_scale 0.5"
adb -s $target shell "settings put global assisted_gps_enabled 0"
adb -s $target shell "settings put secure location_providers_allowed ''"
adb -s $target shell "settings put global mobile_data_always_on 0"
adb -s $target shell "settings put global wifi_networks_available_notification_on 0"
adb -s $target shell "settings put global send_action_app_error 0"
adb -s $target shell "settings put global private_dns_mode opportunistic"
adb -s $target shell "settings put global private_dns_specifier dns.adguard-dns.com"

Write-Host "`n[3/6] Installing AuraTV (/system/priv-app/AuraTV) + privapp-permissions + Aerial theme + Google TV boot splash..."
$apk = Join-Path $root "prebuilt\AuraTV-Launcher-v1.apk"
$privXml = Join-Path $root "prebuilt\privapp-permissions-auratv.xml"
adb -s $target shell "mount -o rw,remount /"
adb -s $target shell "rm -rf /system/app/AuraTV && mkdir -p /system/priv-app/AuraTV && chmod 0755 /system/priv-app/AuraTV && chcon u:object_r:system_file:s0 /system/priv-app/AuraTV"
adb -s $target push $apk /system/priv-app/AuraTV/AuraTV.apk
adb -s $target push $privXml /system/etc/permissions/privapp-permissions-auratv.xml
adb -s $target push (Join-Path $root "scripts\clear_vol_ctrl.sh") /system/bin/clear_vol_ctrl.sh
adb -s $target push (Join-Path $root "scripts\clear_vol_ctrl.rc") /system/etc/init/clear_vol_ctrl.rc
adb -s $target shell "chmod 0644 /system/priv-app/AuraTV/AuraTV.apk /system/etc/permissions/privapp-permissions-auratv.xml /system/etc/init/clear_vol_ctrl.rc && chmod 0755 /system/bin/clear_vol_ctrl.sh && chcon u:object_r:system_file:s0 /system/priv-app/AuraTV/AuraTV.apk /system/etc/permissions/privapp-permissions-auratv.xml /system/etc/init/clear_vol_ctrl.rc /system/bin/clear_vol_ctrl.sh"

$themeDir = "/sdcard/Android/data/com.gathin.tvhome/files"
adb -s $target shell "mkdir -p $themeDir/wallpapers"
adb -s $target push (Join-Path $root "theme\config.json") "$themeDir/config.json"
Get-ChildItem (Join-Path $root "theme\wallpapers") -File | ForEach-Object {
    adb -s $target push $_.FullName "$themeDir/wallpapers/$($_.Name)"
}
adb -s $target shell "printf '%s' 'aerial-custom-1' > $themeDir/theme_revision"

if (-not $SkipBootAnim) {
    & (Join-Path $root "bootlogo\patch-logo.ps1") -Device $target
    $bootVid = Join-Path $root "bootanimation\bootvideo.mp4"
    if (Test-Path $bootVid) {
        adb -s $target shell "mount -o rw,remount /vendor"
        adb -s $target push $bootVid /vendor/stream/bootvideo.mp4
        adb -s $target shell "chmod 0644 /vendor/stream/bootvideo.mp4 && chcon u:object_r:vendor_file:s0 /vendor/stream/bootvideo.mp4 && sync && mount -o ro,remount /vendor"
    }
}

if (-not $SkipApps) {
    Write-Host "`n[4/6] Downloading & installing lightweight open-source TV apps..."
    $ipOnly = ($target -split ":")[0]
    & (Join-Path $root "scripts\download-apps.ps1") -TvHost $ipOnly -Install
}

if (-not $SkipRemap) {
    Write-Host "`n[5/6] Remapping unused vendor remote buttons natively (0 RAM overhead)..."
    $installed = adb -s $target shell "pm list packages"
    $app1 = if ($installed -match "com\.cxinventor\.file\.explorer") { "com.cxinventor.file.explorer" } else { "org.smarttube.stable" }
    $app4 = "com.phlox.tvwebbrowser"
    $app12 = if ($installed -match "com\.community\.mbox\.tv") { "com.community.mbox.tv" } else { "org.localsend.localsend_app" }
    $app13 = if ($installed -match "com\.streamhub\.streamhub_app") { "com.streamhub.streamhub_app" } else { "com.android.vending" }
    $ipOnly = ($target -split ":")[0]
    & (Join-Path $root "scripts\remap-remote.ps1") -TvHost $ipOnly -App1Package $app1 -App4Package $app4 -App12Package $app12 -App13Package $app13 -NoReboot
}

Write-Host "`n[6/6] Syncing, rebooting once, and finalizing launcher optimization..."
adb -s $target shell "sync"
adb -s $target reboot
Start-Sleep -Seconds 28
for ($i = 0; $i -lt 20; $i++) {
    $out = adb connect $target 2>&1
    if ($out -match "connected to") { break }
    Start-Sleep -Seconds 2
}
adb -s $target wait-for-device
for ($j = 0; $j -lt 15; $j++) {
    $b = (adb -s $target shell "getprop sys.boot_completed" 2>&1).Trim()
    if ($b -eq "1") { break }
    Start-Sleep -Seconds 2
}
Start-Sleep -Seconds 4
adb -s $target shell "cmd package set-home-activity com.gathin.tvhome/.MainActivity"
adb -s $target shell "pm grant com.gathin.tvhome android.permission.ACCESS_FINE_LOCATION 2>/dev/null || true"
adb -s $target shell "pm grant com.gathin.tvhome android.permission.READ_EXTERNAL_STORAGE 2>/dev/null || true"
adb -s $target shell "cmd package compile -m speed -f com.gathin.tvhome"
adb -s $target shell "settings put secure screensaver_components com.gathin.tvhome/.ClockDream"
adb -s $target shell "settings put secure screensaver_default_component com.gathin.tvhome/.ClockDream"
adb -s $target shell "input keyevent 3"

Write-Host "`nAll done! Your TV is now running AuraTV, Aerial wallpapers, Google TV boot splash + Google boot animation, lightweight TV apps, and remapped remote hotkeys."
Write-Host "Note: Original backups were saved in $bakDir (and .bak copies on TV). Revert anytime with .\scripts\restore.ps1 -TvHost <IP>"
