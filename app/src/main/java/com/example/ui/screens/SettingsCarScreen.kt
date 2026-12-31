package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.model.DisplayScale
import com.example.data.model.TemperatureUnit
import com.example.data.model.ThemeMode
import com.example.data.model.WindUnit
import com.example.data.remote.AppReleaseInfo
import com.example.data.remote.UpdateDownloadState
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.viewmodel.AppUpdateUiState
import kotlin.math.roundToInt

/**
 * Settings panel faithfully styled after the dark Android Auto reference card (left-docked matte
 * charcoal surface `#202124`, hairline `#383B42` dividers, Google Sans list rows with outline icons,
 * subtle right-edge scrollbar thumb, `#A8C7FA` primary pill CTA, and `#353941` circular info button).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsOverlayScreen(
    tempUnit: TemperatureUnit,
    windUnit: WindUnit,
    themeMode: ThemeMode,
    displayScale: DisplayScale,
    githubRepo: String = "",
    appUpdateState: AppUpdateUiState = AppUpdateUiState.Idle,
    updateDownloadState: UpdateDownloadState = UpdateDownloadState.Idle,
    onSetTempUnit: (TemperatureUnit) -> Unit,
    onSetWindUnit: (WindUnit) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDisplayScale: (DisplayScale) -> Unit,
    onSetGithubRepo: (String) -> Unit = {},
    onCheckForUpdate: (String?) -> Unit = {},
    onDownloadAndInstallUpdate: (AppReleaseInfo) -> Unit = {},
    onRetryInstallApk: () -> Unit = {},
    onOpenContact: () -> Unit = {},
    isCarHost: Boolean = false,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    val isDark = LocalIsDarkTheme.current

    // Exact Android Auto / Google Maps card palette from reference screenshot
    val cardBg = if (isDark) Color(0xFF202124) else Color(0xFFFFFFFF)
    val cardBorder = if (isDark) Color(0xFF383B42) else Color(0xFFDADCE0)
    val dividerColor = if (isDark) Color(0xFF383B42) else Color(0xFFE0E2E6)
    val primaryInk = if (isDark) Color(0xFFE8EAED) else Color(0xFF202124)
    val secondaryInk = if (isDark) Color(0xFF9AA0A6) else Color(0xFF5F6368)
    val rowIconTint = if (isDark) Color(0xFFC4C7C5) else Color(0xFF5F6368)
    val primaryPillBg = if (isDark) Color(0xFFA8C7FA) else Color(0xFF0B57D0)
    val primaryPillInk = if (isDark) Color(0xFF062E6F) else Color(0xFFFFFFFF)
    val secondaryPillBg = if (isDark) Color(0xFF353941) else Color(0xFFE8EAED)
    val chipUnselectedBg = if (isDark) Color(0xFF303134) else Color(0xFFF1F3F4)
    val chipUnselectedInk = if (isDark) Color(0xFFE8EAED) else Color(0xFF3C4043)
    val scrollbarThumbColor = if (isDark) Color(0xFF5F6368) else Color(0xFFBDC1C6)
    val successColor = if (isDark) Color(0xFF81C995) else Color(0xFF137333)
    val errorColor = if (isDark) Color(0xFFF28B82) else Color(0xFFB3261E)

    val scrollState = rememberScrollState()
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (isDark) 0.28f else 0.18f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
            .then(
                if (isCarHost) Modifier.padding(10.dp)
                else Modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(12.dp)
            )
    ) {
        val isWide = maxWidth >= 560.dp
        val cardAlignment = if (isWide) Alignment.CenterStart else Alignment.Center
        val cardModifier = if (isWide) {
            Modifier
                .align(cardAlignment)
                .fillMaxHeight()
                .widthIn(min = 320.dp, max = 420.dp)
                .fillMaxWidth(0.52f)
        } else {
            Modifier
                .align(cardAlignment)
                .fillMaxWidth()
                .heightIn(max = maxHeight)
                .fillMaxHeight(0.90f)
        }

        Surface(
            modifier = cardModifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            ),
            shape = RoundedCornerShape(24.dp),
            color = cardBg,
            border = BorderStroke(1.dp, cardBorder)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header: ← Réglages  (i)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("settings_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Retour",
                                tint = primaryInk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = "Réglages",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 21.sp
                            ),
                            color = primaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onOpenContact,
                        modifier = Modifier.testTag("settings_header_info_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "À propos et contact développeur",
                            tint = rowIconTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = dividerColor)

                // Scrollable rows with thin vertical scrollbar thumb matching reference screenshot
                val viewportHeightPx = remember { androidx.compose.runtime.mutableIntStateOf(0) }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .onSizeChanged { viewportHeightPx.intValue = it.height }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(start = 16.dp, end = 18.dp, top = 12.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Display scale
                        CarSettingsRowSection(
                            icon = Icons.Rounded.FormatSize,
                            title = "Taille d'affichage",
                            subtitle = "Aperçu : 19° (×${String.format("%.2f", displayScale.fontFactor)})",
                            iconTint = rowIconTint,
                            primaryInk = primaryInk,
                            secondaryInk = secondaryInk
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DisplayScale.entries.forEach { scale ->
                                    val tag = when (scale) {
                                        DisplayScale.NORMAL -> "scale_normal_chip"
                                        DisplayScale.LARGE -> "scale_large_chip"
                                        DisplayScale.XLARGE -> "scale_xlarge_chip"
                                    }
                                    CarOptionPill(
                                        label = scale.labelFr,
                                        selected = displayScale == scale,
                                        selectedBg = primaryPillBg,
                                        selectedInk = primaryPillInk,
                                        unselectedBg = chipUnselectedBg,
                                        unselectedInk = chipUnselectedInk,
                                        onClick = { onSetDisplayScale(scale) },
                                        testTag = tag
                                    )
                                }
                            }
                        }

                        // Theme
                        CarSettingsRowSection(
                            icon = Icons.Outlined.Palette,
                            title = "Thème",
                            subtitle = null,
                            iconTint = rowIconTint,
                            primaryInk = primaryInk,
                            secondaryInk = secondaryInk
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CarOptionPill(
                                    label = "Sombre",
                                    selected = themeMode == ThemeMode.DARK,
                                    selectedBg = primaryPillBg,
                                    selectedInk = primaryPillInk,
                                    unselectedBg = chipUnselectedBg,
                                    unselectedInk = chipUnselectedInk,
                                    onClick = { onSetThemeMode(ThemeMode.DARK) },
                                    testTag = "theme_dark_chip"
                                )
                                CarOptionPill(
                                    label = "Clair",
                                    selected = themeMode == ThemeMode.LIGHT,
                                    selectedBg = primaryPillBg,
                                    selectedInk = primaryPillInk,
                                    unselectedBg = chipUnselectedBg,
                                    unselectedInk = chipUnselectedInk,
                                    onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                                    testTag = "theme_light_chip"
                                )
                                CarOptionPill(
                                    label = "Système",
                                    selected = themeMode == ThemeMode.SYSTEM,
                                    selectedBg = primaryPillBg,
                                    selectedInk = primaryPillInk,
                                    unselectedBg = chipUnselectedBg,
                                    unselectedInk = chipUnselectedInk,
                                    onClick = { onSetThemeMode(ThemeMode.SYSTEM) },
                                    testTag = "theme_system_chip"
                                )
                            }
                        }

                        // Temperature unit
                        CarSettingsRowSection(
                            icon = Icons.Rounded.DeviceThermostat,
                            title = "Température",
                            subtitle = null,
                            iconTint = rowIconTint,
                            primaryInk = primaryInk,
                            secondaryInk = secondaryInk
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CarOptionPill(
                                    label = "Celsius (°C)",
                                    selected = tempUnit == TemperatureUnit.CELSIUS,
                                    selectedBg = primaryPillBg,
                                    selectedInk = primaryPillInk,
                                    unselectedBg = chipUnselectedBg,
                                    unselectedInk = chipUnselectedInk,
                                    onClick = { onSetTempUnit(TemperatureUnit.CELSIUS) },
                                    testTag = "unit_celsius_chip"
                                )
                                CarOptionPill(
                                    label = "Fahrenheit (°F)",
                                    selected = tempUnit == TemperatureUnit.FAHRENHEIT,
                                    selectedBg = primaryPillBg,
                                    selectedInk = primaryPillInk,
                                    unselectedBg = chipUnselectedBg,
                                    unselectedInk = chipUnselectedInk,
                                    onClick = { onSetTempUnit(TemperatureUnit.FAHRENHEIT) },
                                    testTag = "unit_fahrenheit_chip"
                                )
                            }
                        }

                        // Wind unit
                        CarSettingsRowSection(
                            icon = Icons.Rounded.Air,
                            title = "Vitesse du vent",
                            subtitle = null,
                            iconTint = rowIconTint,
                            primaryInk = primaryInk,
                            secondaryInk = secondaryInk
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CarOptionPill(
                                    label = "km/h",
                                    selected = windUnit == WindUnit.KMH,
                                    selectedBg = primaryPillBg,
                                    selectedInk = primaryPillInk,
                                    unselectedBg = chipUnselectedBg,
                                    unselectedInk = chipUnselectedInk,
                                    onClick = { onSetWindUnit(WindUnit.KMH) },
                                    testTag = "unit_kmh_chip"
                                )
                                CarOptionPill(
                                    label = "mph",
                                    selected = windUnit == WindUnit.MPH,
                                    selectedBg = primaryPillBg,
                                    selectedInk = primaryPillInk,
                                    unselectedBg = chipUnselectedBg,
                                    unselectedInk = chipUnselectedInk,
                                    onClick = { onSetWindUnit(WindUnit.MPH) },
                                    testTag = "unit_mph_chip"
                                )
                            }
                        }

                        // Updates status row
                        CarSettingsRowSection(
                            icon = Icons.Rounded.SystemUpdate,
                            title = "Version v${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE})",
                            subtitle = when (appUpdateState) {
                                is AppUpdateUiState.UpToDate -> "À jour (${appUpdateState.latestTag})."
                                is AppUpdateUiState.Error -> appUpdateState.message
                                is AppUpdateUiState.Checking -> "Vérification en cours…"
                                is AppUpdateUiState.Available -> "Nouvelle version : ${appUpdateState.release.tagName}"
                                else -> "Mises à jour directes depuis GitHub (you553ph553/CarWeather)."
                            },
                            iconTint = rowIconTint,
                            primaryInk = primaryInk,
                            secondaryInk = when (appUpdateState) {
                                is AppUpdateUiState.UpToDate -> successColor
                                is AppUpdateUiState.Error -> errorColor
                                is AppUpdateUiState.Available -> primaryPillBg
                                else -> secondaryInk
                            }
                        ) {
                            val release = (appUpdateState as? AppUpdateUiState.Available)?.release
                            if (release != null) {
                                if (release.releaseNotes.isNotBlank()) {
                                    Text(
                                        text = release.releaseNotes,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = OutfitFontFamily),
                                        color = secondaryInk,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                when (updateDownloadState) {
                                    is UpdateDownloadState.Downloading -> {
                                        val mbDone = updateDownloadState.downloadedBytes / (1024f * 1024f)
                                        val mbTotal = updateDownloadState.totalBytes / (1024f * 1024f)
                                        if (updateDownloadState.totalBytes > 0L) {
                                            LinearProgressIndicator(
                                                progress = { updateDownloadState.progressPercent / 100f },
                                                modifier = Modifier.fillMaxWidth(),
                                                color = primaryPillBg,
                                                trackColor = secondaryPillBg
                                            )
                                            Text(
                                                text = "Téléchargement : ${updateDownloadState.progressPercent}% (${String.format("%.1f", mbDone)} / ${String.format("%.1f", mbTotal)} Mo)",
                                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = OutfitFontFamily),
                                                color = secondaryInk
                                            )
                                        } else {
                                            LinearProgressIndicator(
                                                modifier = Modifier.fillMaxWidth(),
                                                color = primaryPillBg,
                                                trackColor = secondaryPillBg
                                            )
                                            Text(
                                                text = "Téléchargement… (${String.format("%.1f", mbDone)} Mo)",
                                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = OutfitFontFamily),
                                                color = secondaryInk
                                            )
                                        }
                                    }
                                    is UpdateDownloadState.Error -> {
                                        Text(
                                            text = updateDownloadState.message,
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = OutfitFontFamily),
                                            color = errorColor
                                        )
                                    }
                                    else -> Unit
                                }
                            }
                        }

                        // Contact developer row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenContact)
                                .padding(vertical = 6.dp)
                                .testTag("settings_contact_row"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = rowIconTint,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Contactez le développeur",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 16.sp
                                    ),
                                    color = primaryInk
                                )
                                Text(
                                    text = "QR code & e-mail pour vos propositions",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = OutfitFontFamily),
                                    color = secondaryInk
                                )
                            }
                        }
                    }

                    // Thin right-edge scrollbar thumb mirroring reference screenshot
                    if (scrollState.maxValue > 0 && viewportHeightPx.intValue > 0) {
                        val trackH = viewportHeightPx.intValue.toFloat()
                        val totalContent = trackH + scrollState.maxValue
                        val thumbH = (trackH * (trackH / totalContent)).coerceIn(with(density) { 36.dp.toPx() }, trackH * 0.65f)
                        val fraction = (scrollState.value.toFloat() / scrollState.maxValue.toFloat()).coerceIn(0f, 1f)
                        val thumbOffsetY = ((trackH - thumbH) * fraction).roundToInt()
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 5.dp, top = 4.dp, bottom = 4.dp)
                                .offset { IntOffset(0, thumbOffsetY) }
                                .width(3.dp)
                                .height(with(density) { thumbH.toDp() })
                                .background(scrollbarThumbColor, CircleShape)
                        )
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = dividerColor)

                // Pinned bottom bar: primary #A8C7FA pill CTA + secondary #353941 circular (i) button
                val availableRelease = (appUpdateState as? AppUpdateUiState.Available)?.release
                val isDownloading = updateDownloadState is UpdateDownloadState.Downloading
                val isReadyToInstall = updateDownloadState is UpdateDownloadState.ReadyToInstall
                val isChecking = appUpdateState is AppUpdateUiState.Checking

                val ctaLabel = when {
                    isChecking -> "Vérification…"
                    isDownloading -> {
                        val pct = (updateDownloadState as UpdateDownloadState.Downloading).progressPercent
                        if (pct > 0) "Téléchargement $pct%" else "Téléchargement…"
                    }
                    isReadyToInstall -> "Installer ${(updateDownloadState as UpdateDownloadState.ReadyToInstall).tagName}"
                    availableRelease != null && availableRelease.apkDownloadUrl != null -> {
                        if (updateDownloadState is UpdateDownloadState.Error) "Réessayer ${availableRelease.tagName}"
                        else "Installer ${availableRelease.tagName}"
                    }
                    availableRelease != null -> "Ouvrir ${availableRelease.tagName}"
                    else -> "Vérifier les màj"
                }

                val ctaIcon: ImageVector = when {
                    isReadyToInstall -> Icons.Rounded.InstallMobile
                    availableRelease != null && availableRelease.apkDownloadUrl != null -> Icons.Rounded.Download
                    availableRelease != null -> Icons.Rounded.OpenInBrowser
                    else -> Icons.Rounded.SystemUpdate
                }

                val ctaBg = if (isReadyToInstall) successColor else primaryPillBg
                val ctaInk = if (isReadyToInstall && isDark) Color(0xFF042616) else primaryPillInk
                val ctaTag = when {
                    isReadyToInstall -> "install_apk_button"
                    availableRelease != null -> "download_update_button"
                    else -> "check_update_button"
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !isChecking && !isDownloading) {
                                when {
                                    isReadyToInstall -> onRetryInstallApk()
                                    availableRelease != null && availableRelease.apkDownloadUrl != null ->
                                        onDownloadAndInstallUpdate(availableRelease)
                                    availableRelease != null -> {
                                        val target = availableRelease.preferredOpenUrl
                                        if (target.isNotBlank()) {
                                            runCatching {
                                                context.startActivity(
                                                    Intent(Intent.ACTION_VIEW, Uri.parse(target)).apply {
                                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    else -> onCheckForUpdate(null)
                                }
                            }
                            .testTag(ctaTag),
                        shape = CircleShape,
                        color = ctaBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                        ) {
                            if (isChecking || isDownloading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = ctaInk,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = ctaIcon,
                                    contentDescription = null,
                                    tint = ctaInk,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = ctaLabel,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                ),
                                color = ctaInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenContact)
                            .testTag("settings_footer_info_button"),
                        shape = CircleShape,
                        color = secondaryPillBg
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "Contacter le développeur",
                                tint = primaryInk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CarSettingsRowSection(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    iconTint: Color,
    primaryInk: Color,
    secondaryInk: Color,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp
                    ),
                    color = primaryInk
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = OutfitFontFamily),
                        color = secondaryInk
                    )
                }
            }
        }
        Box(modifier = Modifier.padding(start = 36.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun CarOptionPill(
    label: String,
    selected: Boolean,
    selectedBg: Color,
    selectedInk: Color,
    unselectedBg: Color,
    unselectedInk: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = CircleShape,
        color = if (selected) selectedBg else unselectedBg
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (selected) selectedInk else unselectedInk,
                maxLines = 1
            )
        }
    }
}
