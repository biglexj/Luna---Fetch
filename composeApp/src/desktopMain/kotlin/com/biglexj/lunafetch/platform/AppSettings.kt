package com.biglexj.lunafetch.platform

import java.io.File
import java.util.prefs.Preferences

/**
 * Desktop-only settings stored in Java Preferences (HKCU on Windows).
 * Each property reads/writes synchronously; values survive app restarts.
 */
class AppSettings internal constructor(
    private val prefs: Preferences = Preferences.userRoot().node("com/biglexj/lunafetch/settings"),
    private val osName: String = System.getProperty("os.name").orEmpty(),
    private val executablePath: () -> String? = {
        System.getProperty("jpackage.app-path")
            ?: ProcessHandle.current().info().command().orElse(null)
    },
    private val executeAutoStart: (Array<String>) -> Unit = { command ->
        val process = ProcessBuilder(*command).redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().use { it.readText() }
        check(process.waitFor() == 0) { output }
    },
) {
    // Se necesita durante init: declararlo después hacía que Windows usara
    // por error la rama de Linux al reparar el arranque automático.
    private val isWindows = osName.lowercase().contains("win")

    init {
        // Enforce autostart registry key on startup if enabled
        if (autoStart) {
            applyAutoStart(true)
        }
    }

    /** Minimise to system tray instead of quitting when the window is closed. */
    var minimizeToTray: Boolean
        get() = prefs.getBoolean("minimizeToTray", true)
        set(v) = prefs.putBoolean("minimizeToTray", v)

    /** Register (or remove) a Windows auto-start registry entry. */
    var autoStart: Boolean
        get() = prefs.getBoolean("autoStart", true)
        set(v) {
            prefs.putBoolean("autoStart", v)
            applyAutoStart(v)
        }

    /** Show OS notification when downloads finish or fail. */
    var showNotifications: Boolean
        get() = prefs.getBoolean("showNotifications", true)
        set(v) = prefs.putBoolean("showNotifications", v)

    /** Window dimensions, position and maximized state persistence (Core window-state.md). */
    fun hasSavedWindowBounds(): Boolean =
        prefs.get("windowWidth", null) != null && prefs.get("windowHeight", null) != null

    var windowWidth: Int
        get() = prefs.getInt("windowWidth", 1080)
        set(v) = prefs.putInt("windowWidth", v.coerceAtLeast(480))

    var windowHeight: Int
        get() = prefs.getInt("windowHeight", 720)
        set(v) = prefs.putInt("windowHeight", v.coerceAtLeast(520))

    var windowIsMaximized: Boolean
        get() = prefs.getBoolean("windowIsMaximized", false)
        set(v) = prefs.putBoolean("windowIsMaximized", v)

    var windowPositionX: Int?
        get() {
            val raw = prefs.get("windowPositionX", null) ?: return null
            return raw.toIntOrNull()
        }
        set(v) {
            if (v != null) prefs.put("windowPositionX", v.toString()) else prefs.remove("windowPositionX")
        }

    var windowPositionY: Int?
        get() {
            val raw = prefs.get("windowPositionY", null) ?: return null
            return raw.toIntOrNull()
        }
        set(v) {
            if (v != null) prefs.put("windowPositionY", v.toString()) else prefs.remove("windowPositionY")
        }

    /** Whether the native messaging host manifest is installed for Chrome/Edge/Chromium. */
    val isNativeHostInstalled: Boolean
        get() {
            if (isWindows) {
                val key = "HKCU\\Software\\Google\\Chrome\\NativeMessagingHosts\\com.biglexj.lunafetch"
                return runCatching {
                    val proc = Runtime.getRuntime().exec(arrayOf("reg", "query", key))
                    proc.waitFor() == 0
                }.getOrDefault(false)
            } else {
                val userHome = System.getProperty("user.home") ?: return false
                val chromeHost = File(userHome, ".config/google-chrome/NativeMessagingHosts/com.biglexj.lunafetch.json")
                val chromiumHost = File(userHome, ".config/chromium/NativeMessagingHosts/com.biglexj.lunafetch.json")
                return chromeHost.exists() || chromiumHost.exists()
            }
        }

    /**
     * Writes the native messaging host JSON manifest and registers it for browsers.
     *
     * @param exePath Absolute path to the host executable.
     */
    fun installNativeHost(exePath: String) {
        val userHome = System.getProperty("user.home") ?: "."
        val escapedExePath = if (isWindows) exePath.replace("\\", "\\\\") else exePath
        val manifestContent = """
            {
              "name": "com.biglexj.lunafetch",
              "description": "Luna Fetch native messaging host",
              "path": "$escapedExePath",
              "type": "stdio",
              "allowed_origins": [
                "chrome-extension://",
                "edge-extension://"
              ]
            }
        """.trimIndent()

        if (isWindows) {
            val manifestDir = File(System.getenv("APPDATA") ?: userHome, "LunaFetch")
            manifestDir.mkdirs()
            val manifest = File(manifestDir, "com.biglexj.lunafetch.json")
            manifest.writeText(manifestContent)

            for (browser in listOf("Google\\Chrome", "Microsoft\\Edge")) {
                val key = "HKCU\\Software\\$browser\\NativeMessagingHosts\\com.biglexj.lunafetch"
                Runtime.getRuntime().exec(
                    arrayOf("reg", "add", key, "/ve", "/t", "REG_SZ", "/d", manifest.absolutePath, "/f")
                )
            }
        } else {
            val targetDirs = listOf(
                File(userHome, ".config/google-chrome/NativeMessagingHosts"),
                File(userHome, ".config/chromium/NativeMessagingHosts"),
                File(userHome, ".config/BraveSoftware/Brave-Browser/NativeMessagingHosts"),
                File(userHome, ".config/microsoft-edge/NativeMessagingHosts")
            )
            for (dir in targetDirs) {
                dir.mkdirs()
                File(dir, "com.biglexj.lunafetch.json").writeText(manifestContent)
            }
        }
        prefs.putBoolean("nativeHostInstalled", true)
    }

    fun uninstallNativeHost() {
        if (isWindows) {
            for (browser in listOf("Google\\Chrome", "Microsoft\\Edge")) {
                val key = "HKCU\\Software\\$browser\\NativeMessagingHosts\\com.biglexj.lunafetch"
                runCatching { Runtime.getRuntime().exec(arrayOf("reg", "delete", key, "/f")) }
            }
        } else {
            val userHome = System.getProperty("user.home") ?: "."
            val targetDirs = listOf(
                File(userHome, ".config/google-chrome/NativeMessagingHosts"),
                File(userHome, ".config/chromium/NativeMessagingHosts"),
                File(userHome, ".config/BraveSoftware/Brave-Browser/NativeMessagingHosts"),
                File(userHome, ".config/microsoft-edge/NativeMessagingHosts")
            )
            for (dir in targetDirs) {
                File(dir, "com.biglexj.lunafetch.json").takeIf { it.exists() }?.delete()
            }
        }
        prefs.putBoolean("nativeHostInstalled", false)
    }

    private fun applyAutoStart(enable: Boolean) {
        runCatching {
            val exePath = executablePath() ?: return
            // Ignore java runner during development
            if (exePath.endsWith("java.exe", ignoreCase = true) || exePath.endsWith("javaw.exe", ignoreCase = true) ||
                exePath.endsWith("/java", ignoreCase = true)) {
                return
            }
            if (isWindows) {
                val key = "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Run"
                val valueName = "LunaFetch"
                if (enable) {
                    executeAutoStart(
                        arrayOf("reg", "add", key, "/v", valueName, "/t", "REG_SZ", "/d", "\"$exePath\" --autostart", "/f")
                    )
                } else {
                    executeAutoStart(
                        arrayOf("reg", "delete", key, "/v", valueName, "/f")
                    )
                }
            } else {
                val userHome = System.getProperty("user.home") ?: return
                val autostartDir = File(userHome, ".config/autostart")
                val desktopFile = File(autostartDir, "lunafetch.desktop")
                if (enable) {
                    autostartDir.mkdirs()
                    desktopFile.writeText(
                        """
                        [Desktop Entry]
                        Type=Application
                        Name=Luna Fetch
                        Exec="$exePath" --autostart
                        Icon=lunafetch
                        Comment=Luna Fetch Media Downloader
                        Terminal=false
                        Categories=AudioVideo;Utility;
                        """.trimIndent()
                    )
                } else {
                    if (desktopFile.exists()) {
                        desktopFile.delete()
                    }
                }
            }
        }.onFailure { System.err.println("[Luna Fetch] No se pudo actualizar el inicio automático: ${it.message}") }
    }
}
