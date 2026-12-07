package com.biglexj.lunafetch.feature.header

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.biglexj.lunafetch.core.theme.AppTheme
import com.biglexj.lunafetch.core.theme.ThemeMode
import com.biglexj.lunafetch.feature.components.ActionButton
import com.biglexj.lunafetch.domain.LunaFetchPresenter
import com.biglexj.lunafetch.domain.PlatformBindings

enum class MobileSettingsPage(val title: String) {
    General("Ajustes"),
    Synapse("Synapse"),
    About("Acerca de"),
}

@Composable
fun SettingsScreen(
    platform: PlatformBindings,
    presenter: LunaFetchPresenter,
    appTheme: AppTheme,
    onAppThemeSelected: (AppTheme) -> Unit,
    themeMode: ThemeMode,
    onThemeSelected: (ThemeMode) -> Unit,
) {
    var selectedTab by remember { mutableStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        Text("Ajustes", Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
            style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        TabRow(selectedTabIndex = selectedTab) {
            listOf("General", "Synapse", "Acerca de").forEachIndexed { index, title ->
                Tab(selected = selectedTab == index, onClick = { selectedTab = index }, text = { Text(title) })
            }
        }
        BoxWithConstraints(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
            when (selectedTab) {
                0 -> GeneralSettings(platform, appTheme, onAppThemeSelected, themeMode, onThemeSelected, maxWidth >= 720.dp)
                1 -> SynapseSettings(platform, presenter)
                else -> AboutUpdatesContent(platform, presenter)
            }
        }
    }
}

@Composable
fun MobileTopBar(
    title: String,
    activeMenuPage: MobileSettingsPage?,
    hasAvailableUpdate: Boolean,
    onBack: (() -> Unit)?,
    onSelectMenuPage: (MobileSettingsPage) -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = if (onBack != null) 4.dp else 16.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    AboutAccessIcon("arrow_back", tint = MaterialTheme.colorScheme.onSurface, sizeDp = 22)
                }
            }
            Text(
                title,
                style = if (onBack != null) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
        }
        Box {
            IconButton(onClick = { menuExpanded = true }) {
                if (hasAvailableUpdate && activeMenuPage != MobileSettingsPage.About) {
                    BadgedBox(badge = { Badge() }) {
                        AboutAccessIcon("more_vert", tint = MaterialTheme.colorScheme.onSurface, sizeDp = 22)
                    }
                } else {
                    AboutAccessIcon("more_vert", tint = MaterialTheme.colorScheme.onSurface, sizeDp = 22)
                }
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                MobileSettingsPage.entries.forEach { option ->
                    val isSelected = activeMenuPage == option
                    val itemColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    DropdownMenuItem(
                        text = {
                            Text(
                                option.title,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        },
                        leadingIcon = {
                            when (option) {
                                MobileSettingsPage.General -> NavigationGlyph(LunaGlyph.Settings, Modifier.size(18.dp))
                                MobileSettingsPage.Synapse -> AboutAccessIcon("synapse", tint = itemColor, sizeDp = 18)
                                MobileSettingsPage.About -> AboutAccessIcon("info", tint = itemColor, sizeDp = 18)
                            }
                        },
                        trailingIcon = if (option == MobileSettingsPage.About && hasAvailableUpdate) {
                            {
                                Box(
                                    Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                )
                            }
                        } else null,
                        colors = MenuDefaults.itemColors(
                            textColor = itemColor,
                            leadingIconColor = itemColor,
                        ),
                        onClick = {
                            menuExpanded = false
                            onSelectMenuPage(option)
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun MobileSettingsContent(
    section: MobileSettingsPage,
    platform: PlatformBindings,
    presenter: LunaFetchPresenter,
    appTheme: AppTheme,
    onAppThemeSelected: (AppTheme) -> Unit,
    themeMode: ThemeMode,
    onThemeSelected: (ThemeMode) -> Unit,
) {
    key(section) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (section) {
                MobileSettingsPage.General -> GeneralSettings(
                    platform = platform,
                    appTheme = appTheme,
                    onAppThemeSelected = onAppThemeSelected,
                    mode = themeMode,
                    onMode = onThemeSelected,
                    wide = false,
                )
                MobileSettingsPage.Synapse -> SynapseSettings(platform, presenter)
                MobileSettingsPage.About -> AboutUpdatesContent(platform, presenter, showHeader = false)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GeneralSettings(
    platform: PlatformBindings,
    appTheme: AppTheme,
    onAppThemeSelected: (AppTheme) -> Unit,
    mode: ThemeMode,
    onMode: (ThemeMode) -> Unit,
    wide: Boolean,
) {
    var autoStart by remember { mutableStateOf(platform.isAutoStartEnabled ?: false) }
    var tray by remember { mutableStateOf(platform.isMinimizeToTrayEnabled ?: false) }
    var notifications by remember { mutableStateOf(platform.isNotificationsEnabled ?: true) }
    var extension by remember { mutableStateOf(platform.isNativeHostInstalled ?: false) }
    val appearance: @Composable () -> Unit = {
        SettingsSection("Apariencia") {
            Text("Tema de la aplicación", style = MaterialTheme.typography.bodyMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                AppTheme.entries.forEach { preset ->
                    ChoicePill(
                        label = preset.label,
                        selected = preset == appTheme,
                        onClick = { onAppThemeSelected(preset) },
                    )
                }
            }
            Text("Modo de color", style = MaterialTheme.typography.bodyMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                ThemeMode.entries.forEach { theme ->
                    ChoicePill(
                        label = when (theme) {
                            ThemeMode.System -> "Sistema"
                            ThemeMode.Light -> "Claro"
                            ThemeMode.Dark -> "Oscuro"
                        },
                        selected = theme == mode,
                        onClick = { onMode(theme) },
                    )
                }
            }
        }
        if (platform.isNativeHostInstalled != null) SettingsSection("Navegador") {
            SettingsRow("Extensión de navegador", "Conecta Chrome o Edge con Luna Fetch.", extension) {
                if (it) platform.installNativeHost() else platform.uninstallNativeHost()
                extension = platform.isNativeHostInstalled ?: false
            }
            ActionButton(
                text = "Cómo instalar la extensión",
                onClick = { platform.openUrl("https://github.com/biglexj/Luna---Fetch/tree/main/browser-extension#readme") },
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    val system: @Composable () -> Unit = {
        if (platform.isAutoStartEnabled != null || platform.isMinimizeToTrayEnabled != null || platform.isNotificationsEnabled != null) {
            SettingsSection("Comportamiento") {
                if (platform.isAutoStartEnabled != null) SettingsRow("Iniciar con Windows", "Inicia en la bandeja al entrar en Windows.", autoStart) {
                    platform.setAutoStart(it); autoStart = platform.isAutoStartEnabled ?: false
                }
                if (platform.isMinimizeToTrayEnabled != null) SettingsRow("Cerrar en la bandeja", "Al cerrar la ventana, las descargas continúan.", tray) {
                    platform.setMinimizeToTray(it); tray = it
                }
                if (platform.isNotificationsEnabled != null) SettingsRow("Notificaciones", "Avisa cuando una descarga termina o falla.", notifications) {
                    platform.setNotificationsEnabled(it); notifications = it
                }
            }
        }
    }
    if (wide) Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(20.dp)) { system() }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(20.dp)) { appearance() }
    } else Column(verticalArrangement = Arrangement.spacedBy(20.dp)) { appearance(); system() }
}

@Composable
private fun SynapseSettings(platform: PlatformBindings, presenter: LunaFetchPresenter) {
    val state by presenter.state.collectAsState()
    SettingsSection("Synapse") {
        Text("Comparte descargas y sincroniza el historial entre tus dispositivos de la red local.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(platform.deviceName, style = MaterialTheme.typography.titleSmall)
        if (state.discoveredPeers.isEmpty()) {
            Text("Buscando dispositivos… Conecta tus equipos a la misma red y abre Luna Fetch en ellos.",
                style = MaterialTheme.typography.bodyMedium)
        }
        state.discoveredPeers.forEach { peer ->
            HorizontalDivider()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${peer.icon} ${peer.name}", fontWeight = FontWeight.SemiBold)
                Text(peer.ip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedButton(onClick = { presenter.syncHistoryWithPeer(peer) }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Sincronizar historial")
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            content()
        }
    }
}

/**
 * Fila de ajuste con contenedor propio: borde redondeado y padding interno.
 *
 * El Surface recorta la indicacion de hover/ripple a la forma redondeada, de modo que
 * el realce queda contenido dentro de la caja en lugar de un rectangulo recto sobre la tarjeta.
 */
@Composable
private fun SettingsRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(Modifier.fillMaxWidth().heightIn(min = 60.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = null)
        }
    }
}
