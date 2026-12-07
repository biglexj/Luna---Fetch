package com.biglexj.lunafetch.feature.header

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.Image
import org.jetbrains.compose.resources.painterResource
import lunafetch.composeapp.generated.resources.Res
import lunafetch.composeapp.generated.resources.luna_fetch_icon
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.biglexj.lunafetch.domain.AppConfig
import com.biglexj.lunafetch.feature.components.ActionButton
import com.biglexj.lunafetch.domain.EngineChannel
import com.biglexj.lunafetch.domain.LunaFetchPresenter
import com.biglexj.lunafetch.domain.LunaFetchState
import com.biglexj.lunafetch.domain.PlatformBindings
import com.biglexj.lunafetch.domain.UpdateChecker
import kotlinx.coroutines.launch

/**
 * Información y actualizaciones integradas en Configuración.
 *
 * Disposición vertical: ficha del proyecto, actualizaciones de Luna, motor de Luna (yt-dlp)
 * y canales oficiales apilados en filas de ancho completo.
 */
@Composable
fun AboutUpdatesContent(
    platform: PlatformBindings,
    presenter: LunaFetchPresenter,
    showHeader: Boolean = true,
) {
    val state by presenter.state.collectAsState()
    var componentStatus by remember { mutableStateOf("") }
    var componentMessage by remember { mutableStateOf<String?>(null) }
    var isUpdatingComponents by remember { mutableStateOf(false) }
    var selectedChannel by remember { mutableStateOf(EngineChannel.STABLE) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        componentStatus = platform.getEngineComponentStatus()
        selectedChannel = EngineChannel.fromWire(platform.getEngineChannel())
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (showHeader) {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AboutAccessIcon("info", tint = MaterialTheme.colorScheme.primary, sizeDp = 18)
                    Text("Acerca de Luna Fetch", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Text(
                    "Información del producto, licencia y canales oficiales",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        AboutIdentityCard()

        UpdateCard(state, presenter, isDevBuild = platform.isDevBuild())

        EngineCard(
            componentStatus = componentStatus,
            componentMessage = componentMessage,
            isUpdating = isUpdatingComponents,
            selectedChannel = selectedChannel,
            onChannelSelected = { channel ->
                selectedChannel = channel
                scope.launch { platform.setEngineChannel(channel.wire) }
            },
            onUpdate = {
                isUpdatingComponents = true
                componentMessage = null
                scope.launch {
                    val res = platform.updateEngineComponents(selectedChannel.wire)
                    componentMessage = res.getOrDefault("Componentes al día")
                    componentStatus = platform.getEngineComponentStatus()
                    selectedChannel = EngineChannel.fromWire(platform.getEngineChannel())
                    isUpdatingComponents = false
                }
            },
        )

        AboutCard(title = null) {
            EcosystemAboutSupport("Luna Fetch", "luna-fetch", "Luna---Fetch", platform::openUrl)
        }

        AboutLicensesFooter("Luna Fetch", "MIT", "Kotlin + Compose Multiplatform. Motor yt-dlp y FFmpeg.")
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AboutIdentityCard() {
    AboutCard(title = null) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Image(
                painterResource(Res.drawable.luna_fetch_icon),
                contentDescription = "Logo de Luna Fetch",
                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)),
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Luna Fetch", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Descarga vídeos, audio y listas con yt-dlp y convierte archivos con FFmpeg.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    IdentityChip("v${AppConfig.APP_VERSION}", MaterialTheme.colorScheme.primary)
                    IdentityChip("Escritorio · Android", Color(0xFF38BDF8))
                    IdentityChip("Licencia MIT", Color(0xFF10B981))
                    IdentityChip("biglexj © 2026", MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun IdentityChip(text: String, color: Color) {
    Surface(color = color.copy(alpha = 0.15f), shape = CircleShape) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
        )
    }
}

/** Actualizaciones de Luna: buscar una versión nueva y ver el resultado. */
@Composable
private fun UpdateCard(state: LunaFetchState, presenter: LunaFetchPresenter, isDevBuild: Boolean) {
    val available = state.availableUpdate.takeUnless { isDevBuild }
    val statusText = when {
        state.isCheckingUpdates -> UpdateChecker.formatUpdateStatus(
            currentVersion = AppConfig.APP_VERSION,
            remoteRelease = null,
            isChecking = true,
            hasChecked = false,
            isDevBuild = isDevBuild,
        )
        available != null -> "v${available.version} disponible · fuente oficial"
        state.updateMessage != null -> state.updateMessage
        else -> UpdateChecker.formatUpdateStatus(
            currentVersion = AppConfig.APP_VERSION,
            remoteRelease = null,
            isChecking = false,
            hasChecked = false,
            isDevBuild = isDevBuild,
        )
    }
    val statusColor = when {
        available != null -> MaterialTheme.colorScheme.primary
        statusText.startsWith("No se pudo") -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    AboutCard(title = null) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val wide = maxWidth >= 460.dp
            val statusBlock: @Composable (Modifier) -> Unit = { blockModifier ->
                Column(blockModifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AboutAccessIcon("clock", tint = MaterialTheme.colorScheme.primary, sizeDp = 16)
                        Text("Actualizaciones", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColor,
                    )
                }
            }
            val actionBlock: @Composable (Modifier, androidx.compose.ui.unit.Dp) -> Unit = { buttonModifier, minHeight ->
                if (available != null) {
                    Button(
                        onClick = { presenter.openUpdateModal() },
                        modifier = buttonModifier.heightIn(min = minHeight),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        Text("Actualizar")
                    }
                } else {
                    OutlinedButton(
                        onClick = { presenter.checkForUpdates(manual = true) },
                        enabled = !state.isCheckingUpdates,
                        modifier = buttonModifier.heightIn(min = minHeight),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        AboutAccessIcon("refresh", sizeDp = 14)
                        Spacer(Modifier.width(6.dp))
                        Text(if (statusText.startsWith("No se pudo")) "Reintentar" else "Buscar actualizaciones")
                    }
                }
            }
            if (wide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    statusBlock(Modifier.weight(1f))
                    actionBlock(Modifier, 34.dp)
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    statusBlock(Modifier.fillMaxWidth())
                    actionBlock(Modifier.fillMaxWidth(), 40.dp)
                }
            }
        }
    }
}

/** Motor de Luna (yt-dlp): estado de componentes, canal y actualización. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EngineCard(
    componentStatus: String,
    componentMessage: String?,
    isUpdating: Boolean,
    selectedChannel: EngineChannel,
    onChannelSelected: (EngineChannel) -> Unit,
    onUpdate: () -> Unit,
) {
    AboutCard(
        title = "Motor de Luna",
        subtitle = "Componentes de extracción y conversión (yt-dlp y ffmpeg).",
    ) {
        Text(
            if (componentStatus.isNotBlank()) "Estado: $componentStatus" else "yt-dlp y ffmpeg integrados.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth >= 460.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    EngineChannel.entries.forEach { channel ->
                        ChoicePill(
                            label = channel.label,
                            selected = selectedChannel == channel,
                            onClick = { onChannelSelected(channel) },
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    ActionButton(
                        text = if (isUpdating) "Actualizando…" else "Actualizar motor",
                        onClick = onUpdate,
                        enabled = !isUpdating,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        EngineChannel.entries.forEach { channel ->
                            ChoicePill(
                                label = channel.label,
                                selected = selectedChannel == channel,
                                onClick = { onChannelSelected(channel) },
                            )
                        }
                    }
                    ActionButton(
                        text = if (isUpdating) "Actualizando…" else "Actualizar motor",
                        onClick = onUpdate,
                        enabled = !isUpdating,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
        }
        componentMessage?.let { message ->
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

/** Tarjeta base del panel: mismo lenguaje visual que el resto de Ajustes. */
@Composable
private fun AboutCard(
    title: String? = null,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            title?.let {
                Text(it, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            subtitle?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            content()
        }
    }
}
