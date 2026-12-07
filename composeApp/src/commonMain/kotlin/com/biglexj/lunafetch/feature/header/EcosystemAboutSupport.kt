package com.biglexj.lunafetch.feature.header

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun AboutAccessIcon(name: String, tint: Color = LocalContentColor.current, sizeDp: Int = 16) {
    if (name == "web") {
        val brand = remember {
            ImageVector.Builder("biglexj-web", sizeDp.dp, sizeDp.dp, 84f, 120f)
                .addPath(
                    pathData = PathParser().parsePathString("M17,4.887C20.09,3.103 23.91,3.103 27,4.887L73.5,31.734C78.753,34.767 82,40.39 82,46.456L82,79.381C82,82.236 80.472,84.882 78,86.309L54.25,100.021C54.022,100.153 53.763,100.222 53.5,100.222C52.677,100.222 52,99.545 52,98.722L52,60.928C52,56.646 49.708,52.677 46,50.536L5.5,27.153C3.337,25.904 2,23.589 2,21.091L2,19.321C2,15.752 3.91,12.444 7,10.66L17,4.887Z").toNodes(),
                    fill = SolidColor(Color.Black),
                )
                .addPath(
                    pathData = PathParser().parsePathString("M43.5,72.38C43.956,72.116 44.473,71.978 45,71.978C46.646,71.978 48,73.332 48,74.978L48,97.552C48,100.05 46.663,102.366 44.5,103.614L22.913,116.078C20.819,117.286 18.444,117.922 16.027,117.922C8.47,117.922 2.252,111.704 2.252,104.147C2.252,99.233 4.882,94.677 9.138,92.219L43.5,72.38Z").toNodes(),
                    fill = SolidColor(Color.Black),
                )
                .addPath(
                    pathData = PathParser().parsePathString("M2,40.488C2,39.281 2.993,38.288 4.2,38.288C4.586,38.288 4.966,38.39 5.3,38.583L26.167,50.631C29.773,52.712 32.002,56.572 32.002,60.736C32.002,64.9 29.773,68.76 26.167,70.841L5.3,82.889C4.966,83.082 4.586,83.184 4.2,83.184C2.993,83.184 2,82.191 2,80.984L2,40.488Z").toNodes(),
                    fill = SolidColor(Color.Black),
                )
                .build()
        }
        Icon(brand, contentDescription = null, tint = tint, modifier = Modifier.size(sizeDp.dp))
        return
    }
    val filledData = when (name) {
        "info" -> "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z"
        "clock" -> "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm3.55 13.8L11 13.07V7h1.5v5.25l3.82 2.29-.77 1.26z"
        "heart" -> "M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"
        "coffee" -> "M18.5 3H6c-1.1 0-2 .9-2 2v5.71c0 3.83 2.95 7.18 6.78 7.29 3.96.12 7.22-3.06 7.22-7v-1h.5c1.93 0 3.5-1.57 3.5-3.5S20.43 3 18.5 3zM16 5v3H6V5h10zm2.5 3H18V5h.5c.83 0 1.5.67 1.5 1.5S19.33 8 18.5 8zM4 19h16v2H4z"
        "github" -> "M12 2C6.477 2 2 6.484 2 12.017c0 4.425 2.865 8.18 6.839 9.504.5.092.682-.217.682-.483 0-.237-.008-.868-.013-1.703-2.782.605-3.369-1.343-3.369-1.343-.454-1.158-1.11-1.466-1.11-1.466-.908-.62.069-.608.069-.608 1.003.07 1.53 1.032 1.53 1.032.892 1.53 2.341 1.088 2.91.832.092-.647.35-1.088.636-1.338-2.22-.253-4.555-1.113-4.555-4.951 0-1.093.39-1.988 1.029-2.688-.103-.253-.446-1.272.098-2.65 0 0 .84-.27 2.75 1.026A9.564 9.564 0 0 1 12 6.844a9.59 9.59 0 0 1 2.504.337c1.909-1.296 2.747-1.027 2.747-1.027.546 1.379.202 2.398.1 2.651.64.7 1.028 1.595 1.028 2.688 0 3.848-2.339 4.695-4.566 4.943.359.309.678.92.678 1.855 0 1.338-.012 2.419-.012 2.747 0 .268.18.58.688.482A10.019 10.019 0 0 0 22 12.017C22 6.484 17.522 2 12 2Z"
        "more_vert" -> "M12 8c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2zm0 2c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm0 6c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z"
        else -> null
    }
    if (filledData != null) {
        val image = remember(filledData, sizeDp) {
            ImageVector.Builder(name, sizeDp.dp, sizeDp.dp, 24f, 24f)
                .addPath(
                    pathData = PathParser().parsePathString(filledData).toNodes(),
                    fill = SolidColor(Color.Black),
                    pathFillType = PathFillType.EvenOdd,
                )
                .build()
        }
        Icon(image, contentDescription = null, tint = tint, modifier = Modifier.size(sizeDp.dp))
        return
    }
    val data = when (name) {
        "bug" -> "M9 3l1 3m5-3-1 3M6 13H2m20 0h-4M6 9 3 7m15 2 3-2M6 17l-3 3m15-3 3 3M12 8v12m-6-9a6 6 0 0 1 12 0v4a6 6 0 0 1-12 0Z"
        "shield" -> "M12 22s8-4 8-11V5l-8-3-8 3v6c0 7 8 11 8 11Zm-4-10 3 3 5-6"
        "refresh" -> "M21 12a9 9 0 1 1-2.64-6.36M21 3v6h-6"
        "chevron_right" -> "M9 18l6-6-6-6"
        "chevron_down" -> "M6 9l6 6 6-6"
        "arrow_back" -> "M19 12H5m0 0 7 7m-7-7 7-7"
        "synapse" -> "M8 12h8M9 8H7a4 4 0 0 0 0 8h2m6-8h2a4 4 0 0 1 0 8h-2"
        else -> "M15 3h6v6m0-6L10 14M9 3H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-4"
    }
    val image = remember(data, sizeDp) {
        ImageVector.Builder(name, sizeDp.dp, sizeDp.dp, 24f, 24f)
            .addPath(
                pathData = PathParser().parsePathString(data).toNodes(),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }
    Icon(image, contentDescription = null, tint = tint, modifier = Modifier.size(sizeDp.dp))
}

/** Distribución de apoyo oficial alineada con Prisma Upscaler. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EcosystemAboutSupport(
    appName: String,
    appId: String,
    repository: String,
    openUrl: (String) -> Unit,
) {
    val pink = Color(0xFFEC4899)
    val amber = Color(0xFFF59E0B)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AboutAccessIcon("heart", tint = MaterialTheme.colorScheme.primary, sizeDp = 15)
            Text("Apoyo y comunidad", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        Text(
            "Gracias por usar $appName. Puedes apoyar su desarrollo.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        BoxWithConstraints {
            val card: @Composable (Modifier, String, Color, String, String, String) -> Unit = { modifier, icon, accent, title, note, url ->
                Row(
                    modifier = modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.14f))
                        .border(1.dp, accent.copy(alpha = 0.34f), RoundedCornerShape(12.dp))
                        .clickable { openUrl(url) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.16f))
                            .border(1.dp, accent.copy(alpha = 0.34f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        AboutAccessIcon(icon, tint = accent, sizeDp = 16)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    AboutAccessIcon("external", tint = MaterialTheme.colorScheme.onSurfaceVariant, sizeDp = 14)
                }
            }
            if (maxWidth >= 480.dp) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                card(Modifier.weight(1f), "heart", pink, "Donaciones Oficiales", "Yape, Plin y transferencias directas", "https://www.biglexj.com/donaciones")
                card(Modifier.weight(1f), "coffee", amber, "Buy Me a Coffee", "Apoyo para café y servidores", "https://buymeacoffee.com/biglexj")
            } else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                card(Modifier.fillMaxWidth(), "heart", pink, "Donaciones Oficiales", "Yape, Plin y transferencias directas", "https://www.biglexj.com/donaciones")
                card(Modifier.fillMaxWidth(), "coffee", amber, "Buy Me a Coffee", "Apoyo para café y servidores", "https://buymeacoffee.com/biglexj")
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(Triple("web", "biglexj.com", "https://biglexj.com/desarrollo/$appId"),
                Triple("github", "@biglexj", "https://github.com/biglexj"),
                Triple("external", "Repositorio", "https://github.com/biglexj/$repository"),
                Triple("bug", "Reportar un problema", "https://github.com/biglexj/$repository/issues")).forEach { (icon, label, url) ->
                OutlinedButton(
                    onClick = { openUrl(url) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    AboutAccessIcon(icon, sizeDp = 14); Spacer(Modifier.width(6.dp)); Text(label)
                }
            }
        }
    }
}

@Composable
internal fun AboutLicensesFooter(appName: String, license: String, technical: String) {
    var showLicense by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { showLicense = !showLicense }
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AboutAccessIcon(
                if (showLicense) "chevron_down" else "chevron_right",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                sizeDp = 14,
            )
            AboutAccessIcon("shield", tint = MaterialTheme.colorScheme.onSurfaceVariant, sizeDp = 14)
            Text(
                "Licencias y componentes de terceros",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (showLicense) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    "$appName · Licencia $license · biglexj © 2026. $technical",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
    }
}
