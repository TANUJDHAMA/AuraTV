param(
    [switch]$Root,
    [switch]$RunInstall,
    [int]$Port = 5555,
    [int]$TimeoutMs = 900
)

$ErrorActionPreference = "Stop"
if (-not (Get-Command adb -ErrorAction SilentlyContinue)) {
    throw "adb not found on PATH. Install Android Platform Tools first."
}

# Detect active IPv4 subnet automatically (prefers hotspot / Wi-Fi LAN)
$localIp = Get-NetIPAddress -AddressFamily IPv4 |
    Where-Object { $_.IPAddress -notmatch "^(127\.|169\.254\.)" -and $_.InterfaceAlias -notmatch "Loopback|vEthernet|WSL|Bluetooth" } |
    Sort-Object { if ($_.InterfaceAlias -match "Wi-Fi|WLAN|Ethernet") { 0 } else { 1 } } |
    Select-Object -First 1 -ExpandProperty IPAddress

if (-not $localIp) {
    throw "Could not detect an active IPv4 network interface."
}

$octets = $localIp -split "\."
$prefix = "$($octets[0]).$($octets[1]).$($octets[2])"
Write-Host "Scanning $prefix.1-254 on port $Port (local PC: $localIp)..."

$tasks = @()
1..254 | ForEach-Object {
    $addr = "$prefix.$_"
    if ($addr -eq $localIp) { return }
    $c = New-Object System.Net.Sockets.TcpClient
    $ar = $c.BeginConnect($addr, $Port, $null, $null)
    $tasks += [pscustomobject]@{ IP = $addr; Client = $c; Async = $ar }
}
Start-Sleep -Milliseconds $TimeoutMs

$found = @()
foreach ($t in $tasks) {
    if ($t.Async.IsCompleted -and $t.Client.Connected) { $found += $t.IP }
    $t.Client.Close()
}

if ($found.Count -eq 0) {
    Write-Host "No TV with ADB port $Port found on $prefix.0/24." -ForegroundColor Yellow
    exit 1
}

$tvIp = $found[0]
$target = "${tvIp}:${Port}"
Write-Host "Found TV at $target — connecting..." -ForegroundColor Green
adb connect $target

if ($Root) {
    adb -s $target root | Out-Null
    Start-Sleep -Seconds 2
    adb connect $target | Out-Null
}

if ($RunInstall) {
    $installScript = Join-Path (Split-Path -Parent $PSScriptRoot) "install-all.ps1"
    & $installScript -TvHost $tvIp
} else {
    Write-Host "Ready! Run: adb -s $target shell" -ForegroundColor Cyan
}
