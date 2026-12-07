package com.biglexj.lunafetch.feature.history

import com.biglexj.lunafetch.feature.components.LunaCard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biglexj.lunafetch.domain.HistoryPaginator
import com.biglexj.lunafetch.domain.LocalFileState
import com.biglexj.lunafetch.domain.LunaFetchPresenter
import com.biglexj.lunafetch.domain.LunaFetchState
import com.biglexj.lunafetch.domain.PlatformBindings
import com.biglexj.lunafetch.domain.synapse.lan.SynapseDevice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

private val WINDOWS_PATH_REGEX = Regex("^[a-zA-Z]:[/\\\\].*")

private fun isPathFromDifferentOs(path: String, deviceOs: String): Boolean =
    (WINDOWS_PATH_REGEX.matches(path) && deviceOs == "android") ||
        (path.startsWith("content://") && deviceOs != "android")

@Composable
fun HistoryCard(
    state: LunaFetchState,
    presenter: LunaFetchPresenter,
    platform: PlatformBindings,
    compact: Boolean = false,
    fileStateCache: SnapshotStateMap<String, LocalFileState> = remember(platform) { mutableStateMapOf() },
) {
    if (state.history.isEmpty()) {
        LunaCard(modifier = Modifier.fillMaxWidth()) {
            if (!compact) {
                Text("Historial de descargas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
            }
            Text(
                "Aún no hay descargas en el historial.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val totalHeight = maxHeight
        val headerHeight = 40.dp
        val footerHeight = 40.dp
        val cardPadding = 40.dp
        val availableForRows = totalHeight - headerHeight - footerHeight - cardPadding
        val rowHeight = 42.dp
        val dynamicPageSize = (availableForRows / rowHeight).toInt().coerceIn(3, 40)

        val pageCount = HistoryPaginator.pageCount(state.history.size, dynamicPageSize)
        var page by remember(state.history.firstOrNull()?.id, dynamicPageSize) { mutableStateOf(0) }
        val currentPage = page.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
        val pageItems = HistoryPaginator.itemsForPage(state.history, currentPage, dynamicPageSize)

        val pageCheckKey = pageItems.map { Triple(it.id, it.path, it.timestampMs) }
        LaunchedEffect(pageCheckKey, platform) {
            val paths = pageItems
                .asSequence()
                .map { it.path }
                .filter { it.isNotBlank() && !isPathFromDifferentOs(it, platform.deviceOs) }
                .distinct()
                .toList()
            if (paths.isNotEmpty()) {
                val resolved = withContext(Dispatchers.IO) {
                    coroutineScope {
                        paths.map { path -> async { path to platform.localFileState(path) } }.awaitAll()
                    }
                }
                for ((path, stateValue) in resolved) {
                    if (fileStateCache[path] != stateValue) {
                        fileStateCache[path] = stateValue
                    }
                }
            }
        }

        LunaCard(modifier = Modifier.fillMaxSize(), fillHeight = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (compact) {
                    Text(
                        "${state.history.size} descargas",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text("Historial de descargas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = presenter::clearHistory) {
                    Text("Limpiar todo", style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(8.dp))

            Column(Modifier.weight(1f).fillMaxWidth()) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                ) {
                    pageItems.forEach { item ->
                        HistoryRow(
                            item = item,
                            discoveredPeers = state.discoveredPeers,
                            cachedFileState = fileStateCache[item.path],
                            presenter = presenter,
                            platform = platform,
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                    }
                }
                if (pageCount > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = { page = (currentPage - 1).coerceAtLeast(0) },
                            enabled = currentPage > 0,
                        ) {
                            Text("‹ Anterior")
                        }
                        Text(
                            if (compact) "${currentPage + 1} / $pageCount"
                            else "Página ${currentPage + 1} de $pageCount · ${state.history.size} descargas",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(
                            onClick = { page = (currentPage + 1).coerceAtMost(pageCount - 1) },
                            enabled = currentPage < pageCount - 1,
                        ) {
                            Text("Siguiente ›")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(
    item: com.biglexj.lunafetch.domain.DownloadHistoryItem,
    discoveredPeers: List<SynapseDevice>,
    cachedFileState: LocalFileState?,
    presenter: LunaFetchPresenter,
    platform: PlatformBindings,
    modifier: Modifier = Modifier,
) {
    val isWindowsPath = WINDOWS_PATH_REGEX.matches(item.path)
    val isAndroidContent = item.path.startsWith("content://")
    val isDifferentOsPath = (isWindowsPath && platform.deviceOs == "android") ||
        (isAndroidContent && platform.deviceOs != "android")
    val fileState = when {
        item.path.isBlank() || isDifferentOsPath -> LocalFileState.Missing
        cachedFileState != null -> cachedFileState
        else -> LocalFileState.Present
    }
    val isLocal = fileState != LocalFileState.Missing
    val isDamaged = fileState == LocalFileState.Empty
    val isFromOtherDevice = (item.originDevice.isNotBlank() && !item.originDevice.equals(platform.deviceName, ignoreCase = true)) ||
        (!isLocal && isDifferentOsPath)
    val deviceLabel = if (item.originDevice.isNotBlank() && !item.originDevice.equals(platform.deviceName, ignoreCase = true)) {
        item.originDevice
    } else if (isWindowsPath && platform.deviceOs == "android") {
        discoveredPeers.firstOrNull { it.os.contains("win", ignoreCase = true) || it.type == "desktop" }?.name ?: "biglexj"
    } else if (isAndroidContent && platform.deviceOs != "android") {
        discoveredPeers.firstOrNull { it.os.contains("android", ignoreCase = true) || it.type == "mobile" }?.name ?: "Móvil"
    } else {
        item.originDevice.ifBlank { platform.deviceName }
    }
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                item.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val platformBadge = getPlatformBadge(item.url)
                if (platformBadge.isNotBlank()) {
                    Text(
                        platformBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "•",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    )
                }
                Text(
                    item.formatLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (isFromOtherDevice) {
                    val icon = getDeviceIcon(deviceLabel, item.path)
                    Text(
                        "• $icon $deviceLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else if (isDamaged) {
                    Text(
                        "• ⚠️ Archivo dañado (vacío)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else if (!isLocal && item.path.isNotBlank()) {
                    Text(
                        "• ⚠️ Archivo movido o eliminado",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (item.url.isNotBlank()) {
                HistoryActionButton(
                    icon = "🌐",
                    tooltip = "Ver enlace original en la web",
                    onClick = { platform.openUrl(item.url) },
                )
            }
            if (isLocal && !isDamaged) {
                HistoryActionButton(
                    icon = "▶️",
                    tooltip = "Reproducir",
                    onClick = { presenter.playInPrisma(item.path) },
                )
                HistoryActionButton(
                    icon = "📁",
                    tooltip = "Abrir ubicación",
                    onClick = { platform.openDestinationFolder(item.path) },
                )
            } else if (isDamaged) {
                HistoryActionButton(
                    icon = "♻️",
                    tooltip = "Rehacer la descarga y reemplazar el archivo",
                    onClick = { presenter.repairHistoryItem(item) },
                )
                HistoryActionButton(
                    icon = "📁",
                    tooltip = "Abrir ubicación",
                    onClick = { platform.openDestinationFolder(item.path) },
                )
            } else if (item.url.isNotBlank()) {
                HistoryActionButton(
                    icon = if (isFromOtherDevice) "⬇️" else "🔄",
                    tooltip = if (isFromOtherDevice) "Descargar en este equipo" else "Volver a descargar (archivo no encontrado)",
                    onClick = { presenter.redownloadHistoryItem(item) },
                )
            }
            HistoryActionButton(
                icon = "🗑️",
                tooltip = "Eliminar del historial",
                onClick = { presenter.removeFromHistory(item.id) },
            )
        }
    }
}

@Composable
private fun HistoryActionButton(
    icon: String,
    tooltip: String,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(32.dp),
    ) {
        Text(icon, fontSize = 14.sp)
    }
}

private fun getDeviceIcon(name: String, path: String = ""): String {
    val combined = name.lowercase()
    return when {
        combined.contains("linux") || combined.contains("ubuntu") || combined.contains("debian") || combined.contains("fedora") || combined.contains("arch") || combined.contains("mint") || combined.contains("manjaro") -> "🐧"
        combined.contains("mac") || combined.contains("apple") || combined.contains("darwin") -> "🍎"
        combined.contains("motorola") || combined.contains("phone") || combined.contains("android") || combined.contains("samsung") || combined.contains("xiaomi") || combined.contains("redmi") || combined.contains("pixel") || path.startsWith("content://") -> "📱"
        else -> "💻"
    }
}

private fun getPlatformBadge(url: String): String {
    if (url.isBlank()) return ""
    val lower = url.lowercase()
    return when {
        lower.contains("youtube.com") || lower.contains("youtu.be") -> "YouTube"
        lower.contains("tiktok.com") -> "TikTok"
        lower.contains("instagram.com") -> "Instagram"
        lower.contains("x.com") || lower.contains("twitter.com") -> "X / Twitter"
        lower.contains("facebook.com") || lower.contains("fb.watch") -> "Facebook"
        lower.contains("vimeo.com") -> "Vimeo"
        lower.contains("twitch.tv") -> "Twitch"
        lower.contains("bilibili.com") -> "BiliBili"
        lower.contains("nicovideo.jp") -> "NicoVideo"
        lower.contains("soundcloud.com") -> "SoundCloud"
        lower.contains("bandcamp.com") -> "Bandcamp"
        lower.contains("pornhub.com") -> "Pornhub"
        lower.contains("xvideos.com") -> "XVideos"
        lower.contains("spankbang.com") -> "SpankBang"
        lower.contains("eporner.com") -> "EPorner"
        lower.contains("rule34video.com") -> "Rule34"
        else -> runCatching {
            val host = url.substringAfter("://").substringBefore("/").removePrefix("www.")
            host.split(".").firstOrNull()?.replaceFirstChar { it.uppercase() } ?: "Web"
        }.getOrDefault("Web")
    }
}
