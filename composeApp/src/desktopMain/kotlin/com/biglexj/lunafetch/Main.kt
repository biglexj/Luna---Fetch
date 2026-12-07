package com.biglexj.lunafetch

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.biglexj.lunafetch.domain.LunaFetchPresenter
import com.biglexj.lunafetch.feature.LunaFetchApp
import com.biglexj.lunafetch.platform.DesktopDownloadEngine
import com.biglexj.lunafetch.platform.DesktopPlatformBindings
import com.biglexj.lunafetch.platform.LunaSocketServer
import com.biglexj.lunafetch.platform.ModernTrayManager
import com.biglexj.lunafetch.platform.NativeMessagingHost
import lunafetch.composeapp.generated.resources.Res
import lunafetch.composeapp.generated.resources.luna_fetch_icon
import org.jetbrains.compose.resources.painterResource

import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import com.biglexj.lunafetch.domain.synapse.SynapseAction
import com.biglexj.lunafetch.domain.synapse.SynapseUriParser
import com.biglexj.lunafetch.platform.AppSettings
import com.biglexj.lunafetch.platform.SingleInstanceLock
import com.biglexj.lunafetch.platform.synapse.SynapseDispatcherServer

fun main(args: Array<String>) {
    // ── Native Messaging Host mode (launched by the browser) ────────────────
    if (args.contains("--native-host")) {
        NativeMessagingHost.run()
        return
    }

    // ── Single Instance Lock & Aurora Synapse Dispatch Guarantee ────────────
    if (!SingleInstanceLock.acquireOrTransfer(args)) {
        kotlin.system.exitProcess(0)
    }

    // ── Normal GUI mode / First Instance ────────────────────────────────────
    val directUri = args.firstOrNull { it.startsWith("luna://", true) || it.startsWith("aurora-synapse://", true) }
    val initialUrl = args.firstOrNull { it.startsWith("--download-url=") }?.removePrefix("--download-url=")
    val isAutostart = args.contains("--autostart")

    val initialSynapseAction = when {
        directUri != null -> SynapseUriParser.parse(directUri)
        args.contains("--synapse-action") -> {
            val idx = args.indexOf("--synapse-action")
            if (idx != -1 && idx + 1 < args.size) SynapseUriParser.parse(args[idx + 1]) else null
        }
        initialUrl != null -> SynapseAction.EnqueueDownload(url = initialUrl)
        else -> null
    }

    application {
        val bindings = remember { DesktopPlatformBindings() }
        val presenter = remember(bindings) { LunaFetchPresenter(bindings) }
        val appSettings = remember { AppSettings() }
        var isVisible by remember { mutableStateOf(!isAutostart) }

        val icon = painterResource(Res.drawable.luna_fetch_icon)

        // ── Window State Persistence (Core window-state.md) ────────
        val screenInfos = remember {
            runCatching {
                val ge = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
                val toolkit = java.awt.Toolkit.getDefaultToolkit()
                ge.screenDevices.map { dev ->
                    val gc = dev.defaultConfiguration
                    val b = gc.bounds
                    val insets = toolkit.getScreenInsets(gc)
                    val work = java.awt.Rectangle(
                        b.x + insets.left,
                        b.y + insets.top,
                        (b.width - insets.left - insets.right).coerceAtLeast(1),
                        (b.height - insets.top - insets.bottom).coerceAtLeast(1),
                    )
                    b to work
                }
            }.getOrDefault(emptyList())
        }
        val (defaultW, defaultH) = remember(screenInfos) {
            val primary = runCatching {
                val gc = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .defaultScreenDevice.defaultConfiguration
                val b = gc.bounds
                val insets = java.awt.Toolkit.getDefaultToolkit().getScreenInsets(gc)
                val workW = (b.width - insets.left - insets.right).coerceAtLeast(1)
                val workH = (b.height - insets.top - insets.bottom).coerceAtLeast(1)
                intArrayOf(b.width, b.height, workW, workH)
            }.getOrNull()
            if (primary == null) {
                1080 to 720
            } else {
                val sw = primary[0].toDouble()
                val sh = primary[1].toDouble()
                val aw = primary[2].toDouble()
                val ah = primary[3].toDouble()
                val refH = if (sw >= sh) sh * 2.0 / 3.0 else minOf(sw, sh) * 2.0 / 3.0
                val minH32 = maxOf(520.0, 480.0 * 2.0 / 3.0)
                val maxH32 = minOf(ah, aw * 2.0 / 3.0)
                if (minH32 <= maxH32) {
                    val h = kotlin.math.round(refH.coerceIn(minH32, maxH32)).toInt().coerceIn(520, aw.toInt().coerceAtLeast(520)).coerceAtMost(ah.toInt().coerceAtLeast(1))
                    val w = kotlin.math.round(h * 1.5).toInt().coerceIn(480, aw.toInt().coerceAtLeast(480))
                    w to h
                } else {
                    val w = kotlin.math.round((refH * 1.5).coerceIn(minOf(480.0, aw), aw)).toInt()
                    val h = kotlin.math.round(refH.coerceIn(minOf(520.0, ah), ah)).toInt()
                    w to h
                }
            }
        }
        val (safeW, safeH, safePos) = remember(screenInfos, defaultW, defaultH) {
            if (!appSettings.hasSavedWindowBounds()) {
                Triple(defaultW, defaultH, WindowPosition(androidx.compose.ui.Alignment.Center))
            } else {
                val w = appSettings.windowWidth.coerceIn(480, 3840)
                val h = appSettings.windowHeight.coerceIn(520, 2160)
                val px = appSettings.windowPositionX
                val py = appSettings.windowPositionY
                if (px != null && py != null) {
                    val rect = java.awt.Rectangle(px, py, w, h)
                    val targetScreen = screenInfos.firstOrNull { (scr, _) ->
                        val inter = scr.intersection(rect)
                        !inter.isEmpty && inter.width >= 120 && inter.height >= 80 && py >= scr.y
                    }?.first
                    if (targetScreen != null) {
                        val clampedW = w.coerceAtMost(targetScreen.width).coerceAtLeast(480)
                        val clampedH = h.coerceAtMost(targetScreen.height).coerceAtLeast(520)
                        Triple(clampedW, clampedH, WindowPosition(px.dp, py.dp))
                    } else {
                        Triple(defaultW, defaultH, WindowPosition(androidx.compose.ui.Alignment.Center))
                    }
                } else {
                    Triple(w, h, WindowPosition(androidx.compose.ui.Alignment.Center))
                }
            }
        }
        val initialPlacement = if (appSettings.windowIsMaximized) WindowPlacement.Maximized else WindowPlacement.Floating
        val windowState = rememberWindowState(
            placement = initialPlacement,
            position = safePos,
            width = safeW.dp,
            height = safeH.dp,
        )

        fun saveWindowState() {
            if (windowState.placement == WindowPlacement.Maximized) {
                appSettings.windowIsMaximized = true
            } else {
                appSettings.windowIsMaximized = false
                appSettings.windowWidth = windowState.size.width.value.toInt()
                appSettings.windowHeight = windowState.size.height.value.toInt()
                val pos = windowState.position
                if (pos is WindowPosition.Absolute) {
                    appSettings.windowPositionX = pos.x.value.toInt()
                    appSettings.windowPositionY = pos.y.value.toInt()
                }
            }
        }

        // ── Aurora Synapse Dispatcher Server (127.0.0.1:49282) ───────────────
        val synapseServer = remember {
            SynapseDispatcherServer(
                port = SynapseDispatcherServer.SYNAPSE_PORT,
                onActionReceived = { action ->
                    presenter.handleSynapseAction(action)
                },
                onBringToFront = {
                    isVisible = true
                    windowState.isMinimized = false
                },
            ).also { it.startListening() }
        }

        // Listen for legacy lock requests (127.0.0.1:51235)
        remember {
            SingleInstanceLock.listenForLegacyRequests { payload ->
                val action = SynapseUriParser.parse(payload) ?: SynapseAction.Focus
                isVisible = true
                windowState.isMinimized = false
                presenter.handleSynapseAction(action)
            }
        }

        // Process initial action if launched with URI or Synapse argument
        LaunchedEffect(initialSynapseAction) {
            initialSynapseAction?.let { action ->
                presenter.handleSynapseAction(action)
            }
        }

        // Start local socket server so the browser extension can query qualities and trigger silent downloads
        remember {
            LunaSocketServer(
                onDownloadRequest = { url, format, quality, cookieFile ->
                    presenter.startDirectDownload(url, format, quality, cookieFile = cookieFile)
                },
                onDownloadWithOptions = { url, format, quality, cookieFile, downloadLyrics ->
                    presenter.startDirectDownload(url, format, quality, cookieFile = cookieFile, downloadLyrics = downloadLyrics)
                },
                onAnalyzeRequest = { url, cookieFile ->
                    val info = (bindings.engine as? DesktopDownloadEngine)?.analyzeWithCookieFile(url, cookieFile)
                        ?: bindings.engine.analyze(url)
                    val vq = com.biglexj.lunafetch.domain.FormatCatalog.qualities(com.biglexj.lunafetch.domain.MediaFormat.Mp4)
                    val aq = com.biglexj.lunafetch.domain.FormatCatalog.qualities(com.biglexj.lunafetch.domain.MediaFormat.Mp3)
                    vq to aq
                },
                onPendingRequest = { presenter.pendingCount() }
            ).also { it.start() }
        }

        // Modern System Tray Menu with Fluent dark theme & turquoise hover accents
        LaunchedEffect(Unit) {
            javax.swing.SwingUtilities.invokeLater {
                val trayImage = runCatching {
                    val stream = Thread.currentThread().contextClassLoader.getResourceAsStream("composeResources/lunafetch.composeapp.generated.resources/drawable/luna_fetch_icon.png")
                        ?: Thread.currentThread().contextClassLoader.getResourceAsStream("drawable/luna_fetch_icon.png")
                        ?: DesktopPlatformBindings::class.java.getResourceAsStream("/drawable/luna_fetch_icon.png")
                    if (stream != null) {
                        stream.use { javax.imageio.ImageIO.read(it) }
                    } else null
                }.getOrNull() ?: java.awt.image.BufferedImage(16, 16, java.awt.image.BufferedImage.TYPE_INT_ARGB).apply {
                    val g = createGraphics()
                    g.color = java.awt.Color(0x06, 0xB6, 0xD4)
                    g.fillOval(2, 2, 12, 12)
                    g.dispose()
                }

                ModernTrayManager.setupTray(
                    image = trayImage,
                    tooltip = "Luna Fetch",
                    onOpenApp = {
                        isVisible = true
                        windowState.isMinimized = false
                    },
                    onOpenDownloadsFolder = { bindings.openDestinationFolder(bindings.defaultDestination) },
                    onQuitApp = {
                        saveWindowState()
                        synapseServer.stop()
                        SingleInstanceLock.release()
                        ModernTrayManager.removeTray()
                        exitApplication()
                    },
                )
            }
        }

        androidx.compose.runtime.DisposableEffect(Unit) {
            onDispose {
                ModernTrayManager.removeTray()
            }
        }

        Window(
            onCloseRequest = {
                saveWindowState()
                if (bindings.isMinimizeToTrayEnabled == true) {
                    isVisible = false
                } else {
                    synapseServer.stop()
                    SingleInstanceLock.release()
                    ModernTrayManager.removeTray()
                    exitApplication()
                }
            },
            title = if (SingleInstanceLock.isDevMode()) "Luna Fetch [DEV]" else "Luna Fetch",
            icon = icon,
            state = windowState,
            visible = isVisible,
        ) {
            LaunchedEffect(Unit) {
                window.minimumSize = java.awt.Dimension(480, 520)
            }
            LunaFetchApp(
                platform = bindings,
                presenter = presenter,
                quickDownloadUrl = initialUrl,
            )
        }
    }
}
