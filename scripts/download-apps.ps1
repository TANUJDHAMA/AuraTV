param(
    [string]$TvHost = "",
    [string]$DownloadDir = (Join-Path (Split-Path -Parent $PSScriptRoot) "tv_apps"),
    [switch]$Install
)

$ErrorActionPreference = "Stop"
New-Item -ItemType Directory -Force -Path $DownloadDir | Out-Null

# Verified armeabi-v7a open-source TV releases for Foxsky Smart TV (Hi3751V350, Android 9, 32-bit ARM)
$apps = @(
    @{
        Name = "SmartTube (Ad-free YouTube TV)"
        File = "smarttube-armeabi-v7a.apk"
        Url  = "https://github.com/yuliskov/SmartTube/releases/latest/download/smarttube_stable_armeabi-v7a.apk"
    },
    @{
        Name = "TV Bro (Lightweight WebView TV Browser, geckoExcluded)"
        File = "tvbro-geckoExcluded.apk"
        Url  = "https://github.com/truefedex/tv-bro/releases/download/v3.2.0/tvbro-3.2.0-generic-geckoExcluded.apk"
    },
    @{
        Name = "LocalSend (Local Wi-Fi File Transfer)"
        File = "LocalSend-arm32v7.apk"
        Url  = "https://github.com/localsend/localsend/releases/download/v1.19.1/LocalSend-1.19.1-android-arm32v7.apk"
    }
)

foreach ($app in $apps) {
    $dest = Join-Path $DownloadDir $app.File
    Write-Host "Downloading $($app.Name)..."
    Invoke-WebRequest -Uri $app.Url -OutFile $dest
}

if ($Install) {
    if (-not $TvHost) { throw "Pass -TvHost <tv ip> when using -Install." }
    $target = "${TvHost}:5555"
    adb connect $target
    foreach ($app in $apps) {
        $dest = Join-Path $DownloadDir $app.File
        Write-Host "Installing $($app.File)..."
        adb -s $target install -r $dest
    }
    adb -s $target shell "cmd package compile -m speed -f com.phlox.tvwebbrowser"
    adb -s $target shell "cmd package compile -m speed-profile -f org.localsend.localsend_app"
    adb -s $target shell "cmd package compile -m speed-profile -f org.smarttube.stable"
}

Write-Host "Done! APKs saved to $DownloadDir"
