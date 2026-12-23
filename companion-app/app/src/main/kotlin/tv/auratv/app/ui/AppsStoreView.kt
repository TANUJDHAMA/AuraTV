package tv.auratv.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tv.auratv.app.data.RemoteTvApp

private fun appCategoryIcon(category: String): ImageVector = when {
    category.contains("Live", ignoreCase = true) -> Icons.Rounded.LiveTv
    category.contains("Movie", ignoreCase = true) -> Icons.Rounded.Movie
    category.contains("Video", ignoreCase = true) -> Icons.Rounded.PlayArrow
    else -> Icons.Rounded.Apps
}

@Composable
fun AppsStoreView(
    state: MainUiState,
    vm: MainViewModel,
    onGoStudio: () -> Unit,
) {
    LaunchedEffect(Unit) {
        vm.loadAppsCatalog(force = false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            "TV Apps",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = AuraColors.TextPrimary,
        )
        Text(
            "Downloaded on demand from GitHub and pushed wirelessly to your TV.",
            fontSize = 13.sp,
            color = AuraColors.TextSecondary,
        )

        if (state.deviceInfo == null) {
            Surface(
                color = Color(0x33FF7A45),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0x66FF7A45)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Connect a TV in Studio to install apps.",
                        fontSize = 12.sp,
                        color = AuraColors.TextPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onGoStudio) {
                        Text("Connect", color = Color(0xFFFFB085), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        when {
            state.catalogLoading && state.catalogApps.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = AuraColors.Magenta,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(32.dp),
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("Loading catalog from GitHub…", color = AuraColors.TextSecondary, fontSize = 13.sp)
                    }
                }
            }
            state.catalogError != null && state.catalogApps.isEmpty() -> {
                Surface(
                    color = AuraColors.Surface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, AuraColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = AuraColors.TextSecondary, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("Internet required", fontWeight = FontWeight.SemiBold, color = AuraColors.TextPrimary)
                        Spacer(Modifier.height(4.dp))
                        Text(state.catalogError, fontSize = 12.sp, color = AuraColors.TextSecondary)
                        Spacer(Modifier.height(12.dp))
                        TextButton(onClick = { vm.loadAppsCatalog(force = true) }) {
                            Text("Retry", color = AuraColors.Magenta, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            else -> {
                state.catalogApps.forEach { app ->
                    val installState = state.appInstallStates[app.id] ?: AppInstallState()
                    AppCatalogCard(
                        app = app,
                        installState = installState,
                        canInstall = state.deviceInfo != null && !installState.busy,
                        onInstall = { vm.downloadAndInstallApp(app) },
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun AppCatalogCard(
    app: RemoteTvApp,
    installState: AppInstallState,
    canInstall: Boolean,
    onInstall: () -> Unit,
) {
    Surface(
        color = AuraColors.Surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, AuraColors.Border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x26FF3D81)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        appCategoryIcon(app.category),
                        contentDescription = null,
                        tint = AuraColors.Magenta,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        app.name,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = AuraColors.TextPrimary,
                    )
                    Text(
                        "${app.category} · ${app.sizeLabel}",
                        fontSize = 12.sp,
                        color = AuraColors.TextSecondary,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .then(
                            when {
                                installState.installed -> Modifier.background(Color(0x2E2ED573))
                                canInstall -> Modifier.background(AuraColors.AuraGradient)
                                else -> Modifier.background(Color(0xFF252236))
                            },
                        )
                        .clickable(enabled = canInstall && !installState.busy) { onInstall() }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (installState.installed) Icons.Rounded.Check else Icons.Rounded.CloudDownload,
                            contentDescription = null,
                            tint = when {
                                installState.installed -> AuraColors.Emerald
                                canInstall -> Color.White
                                else -> AuraColors.TextSecondary
                            },
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            when {
                                installState.installed -> "Installed"
                                installState.busy -> "Busy…"
                                installState.error != null -> "Retry"
                                else -> "Install"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = when {
                                installState.installed -> AuraColors.Emerald
                                canInstall -> Color.White
                                else -> AuraColors.TextSecondary
                            },
                        )
                    }
                }
            }
            if (app.description.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(app.description, fontSize = 12.sp, color = AuraColors.TextSecondary, lineHeight = 16.sp)
            }
            if (installState.busy) {
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { installState.progress },
                    color = AuraColors.Magenta,
                    trackColor = Color(0xFF242038),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp)),
                )
                Spacer(Modifier.height(4.dp))
                Text(installState.status, fontSize = 11.sp, color = AuraColors.TextSecondary)
            } else if (installState.error != null) {
                Spacer(Modifier.height(6.dp))
                Text(installState.error, fontSize = 11.sp, color = Color(0xFFFF6B81))
            }
        }
    }
}
