package com.biglexj.lunafetch.domain

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class UpdateRelease(
    val version: String,
    val downloadUrl: String,
    val exeDownloadUrl: String = "",
    val releasePageUrl: String,
    val body: String = "",
)

object UpdateChecker {
    private val jsonParser = Json { ignoreUnknownKeys = true }

    fun parseUpdateRelease(json: String, preferredAbi: String? = null): UpdateRelease? {
        val root = runCatching { jsonParser.parseToJsonElement(json).jsonObject }.getOrNull() ?: return null
        val tagName = root["tag_name"]?.jsonPrimitive?.content ?: return null
        val htmlUrl = root["html_url"]?.jsonPrimitive?.content ?: return null
        val body = root["body"]?.jsonPrimitive?.content.orEmpty()

        val assets = root["assets"]?.jsonArray.orEmpty()
        val apkAsset = if (!preferredAbi.isNullOrBlank()) {
            assets.firstOrNull { asset ->
                val url = asset.jsonObject["browser_download_url"]?.jsonPrimitive?.content.orEmpty()
                val name = asset.jsonObject["name"]?.jsonPrimitive?.content.orEmpty()
                (url.endsWith(".apk", ignoreCase = true) || name.endsWith(".apk", ignoreCase = true)) &&
                    (name.contains(preferredAbi, ignoreCase = true) || url.contains(preferredAbi, ignoreCase = true))
            } ?: assets.firstOrNull { asset ->
                val url = asset.jsonObject["browser_download_url"]?.jsonPrimitive?.content.orEmpty()
                val name = asset.jsonObject["name"]?.jsonPrimitive?.content.orEmpty()
                url.endsWith(".apk", ignoreCase = true) || name.endsWith(".apk", ignoreCase = true)
            }
        } else {
            assets.firstOrNull { asset ->
                val url = asset.jsonObject["browser_download_url"]?.jsonPrimitive?.content.orEmpty()
                val name = asset.jsonObject["name"]?.jsonPrimitive?.content.orEmpty()
                url.endsWith(".apk", ignoreCase = true) || name.endsWith(".apk", ignoreCase = true)
            }
        }

        val exeAsset = assets.firstOrNull { asset ->
            val url = asset.jsonObject["browser_download_url"]?.jsonPrimitive?.content.orEmpty()
            val name = asset.jsonObject["name"]?.jsonPrimitive?.content.orEmpty()
            url.endsWith(".exe", ignoreCase = true) || name.endsWith(".exe", ignoreCase = true)
        }

        val apkUrl = apkAsset?.jsonObject?.get("browser_download_url")?.jsonPrimitive?.content.orEmpty()
        val exeUrl = exeAsset?.jsonObject?.get("browser_download_url")?.jsonPrimitive?.content.orEmpty()

        val cleanVersion = tagName.removePrefix("v").trim()
        return UpdateRelease(
            version = cleanVersion,
            downloadUrl = apkUrl,
            exeDownloadUrl = exeUrl,
            releasePageUrl = htmlUrl,
            body = body,
        )
    }

    fun isNewerVersion(current: String, remote: String): Boolean {
        val currentParts = current.split(".").mapNotNull { it.takeWhile { char -> char.isDigit() }.toIntOrNull() }
        val remoteParts = remote.split(".").mapNotNull { it.takeWhile { char -> char.isDigit() }.toIntOrNull() }
        val maxLen = maxOf(currentParts.size, remoteParts.size)
        for (i in 0 until maxLen) {
            val c = currentParts.getOrElse(i) { 0 }
            val r = remoteParts.getOrElse(i) { 0 }
            if (r > c) return true
            if (c > r) return false
        }
        return false
    }

    fun isAheadVersion(current: String, remote: String): Boolean =
        isNewerVersion(remote, current)

    fun formatUpdateStatus(
        currentVersion: String,
        remoteRelease: UpdateRelease?,
        isChecking: Boolean,
        hasChecked: Boolean,
        isDevBuild: Boolean,
    ): String {
        if (isChecking) return "Buscando actualizaciones…"
        if (isDevBuild) {
            return when {
                !hasChecked -> "Versión de desarrollo · v$currentVersion"
                remoteRelease != null -> "Versión de desarrollo · publicada v${remoteRelease.version}"
                else -> "No se pudo comprobar las actualizaciones."
            }
        }
        if (!hasChecked) return "Versión instalada · v$currentVersion"
        if (remoteRelease == null) return "No se pudo comprobar las actualizaciones."
        return when {
            isNewerVersion(currentVersion, remoteRelease.version) ->
                "v${remoteRelease.version} disponible · fuente oficial"
            isAheadVersion(currentVersion, remoteRelease.version) ->
                "Estás en la última versión · v$currentVersion"
            else -> "Estás en la última versión"
        }
    }
}
