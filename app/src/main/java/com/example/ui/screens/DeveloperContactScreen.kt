package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.OutfitFontFamily
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.delay

const val DEVELOPER_EMAIL = "abboubi.youssef.de@gmail.com"
const val DEVELOPER_MAILTO_URI = "mailto:$DEVELOPER_EMAIL"

/**
 * Encodes [content] into a crisp zero-margin ZXing [BitMatrix] using Error Correction Level H
 * so the QR code remains effortlessly scannable even with a small centered badge.
 */
internal fun encodeQrBitMatrix(content: String = DEVELOPER_MAILTO_URI): BitMatrix {
    val hints = mapOf(
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
        EncodeHintType.CHARACTER_SET to "UTF-8",
        EncodeHintType.MARGIN to 0
    )
    return QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 0, 0, hints)
}

/**
 * Developer contact screen faithfully styled after the dark Android Auto QR sign-in card:
 * back arrow + title header, 2-column message + scannable white rounded QR card, and dual pill actions.
 */
@Composable
fun DeveloperContactScreen(
    isCarHost: Boolean = false,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    val isDark = LocalIsDarkTheme.current

    // Exact Android Auto dark charcoal palette matching the reference QR card
    val cardBg = if (isDark) Color(0xFF202124) else Color(0xFFFFFFFF)
    val cardBorder = if (isDark) Color(0xFF383B42) else Color(0xFFDADCE0)
    val primaryInk = if (isDark) Color(0xFFE8EAED) else Color(0xFF202124)
    val secondaryInk = if (isDark) Color(0xFFC4C7C5) else Color(0xFF5F6368)
    val tertiaryInk = if (isDark) Color(0xFF9AA0A6) else Color(0xFF70757A)
    val linkBlue = if (isDark) Color(0xFFA8C7FA) else Color(0xFF0B57D0)
    val pillBg = if (isDark) Color(0xFF353941) else Color(0xFFE8EAED)
    val qrAccentBlue = Color(0xFF0284C7)

    val qrMatrix = remember {
        runCatching { encodeQrBitMatrix(DEVELOPER_MAILTO_URI) }.getOrNull()
    }

    var copiedRecently by remember { mutableStateOf(false) }
    LaunchedEffect(copiedRecently) {
        if (copiedRecently) {
            delay(2200)
            copiedRecently = false
        }
    }

    val copyEmail: () -> Unit = {
        runCatching {
            val clipboard = context.getSystemService(ClipboardManager::class.java)
            clipboard?.setPrimaryClip(ClipData.newPlainText("E-mail développeur", DEVELOPER_EMAIL))
            copiedRecently = true
        }
    }

    val sendEmail: () -> Unit = {
        runCatching {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse(DEVELOPER_MAILTO_URI)).apply {
                putExtra(Intent.EXTRA_EMAIL, arrayOf(DEVELOPER_EMAIL))
                putExtra(Intent.EXTRA_SUBJECT, "Proposition — Météo Auto v${BuildConfig.VERSION_NAME}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (isDark) 0.50f else 0.28f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
            .then(if (isCarHost) Modifier.padding(10.dp) else Modifier.safeDrawingPadding().padding(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            shape = RoundedCornerShape(26.dp),
            color = cardBg,
            border = BorderStroke(1.dp, cardBorder)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth >= 520.dp
                val isShort = maxHeight < 420.dp
                val qrSize: Dp = when {
                    isShort -> 146.dp
                    isWide -> 184.dp
                    else -> 210.dp
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = if (isShort) 18.dp else 24.dp, vertical = if (isShort) 12.dp else 18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Header row: ← À propos & Contact
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("contact_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Retour",
                                tint = primaryInk,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = "À propos & Contact",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = if (isShort) 20.sp else 23.sp
                            ),
                            color = primaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Body: 2-column on landscape/Android Auto, stacked on portrait phone
                    if (isWide) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(horizontal = 12.dp, vertical = if (isShort) 6.dp else 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(if (isShort) 8.dp else 12.dp)
                            ) {
                                Text(
                                    text = "Contactez le développeur pour vos propositions",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = if (isShort) 21.sp else 25.sp,
                                        lineHeight = if (isShort) 26.sp else 32.sp
                                    ),
                                    color = primaryInk
                                )
                                Text(
                                    text = DEVELOPER_EMAIL,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        textDecoration = TextDecoration.Underline,
                                        fontSize = if (isShort) 16.sp else 18.sp
                                    ),
                                    color = linkBlue,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable(onClick = sendEmail)
                                        .testTag("contact_email_link")
                                )
                                Text(
                                    text = "Scannez le QR code avec votre téléphone pour envoyer vos idées ou suggestions.",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontSize = if (isShort) 14.sp else 15.sp,
                                        lineHeight = if (isShort) 20.sp else 22.sp
                                    ),
                                    color = secondaryInk
                                )
                                Text(
                                    text = "Météo Auto v${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE})",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = OutfitFontFamily
                                    ),
                                    color = tertiaryInk
                                )
                            }

                            QrCodeCard(
                                matrix = qrMatrix,
                                cardSize = qrSize,
                                accentColor = qrAccentBlue,
                                moduleColor = Color(0xFF202124)
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 8.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
                        ) {
                            Text(
                                text = "Contactez le développeur pour vos propositions",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 22.sp,
                                    lineHeight = 28.sp
                                ),
                                color = primaryInk
                            )
                            QrCodeCard(
                                matrix = qrMatrix,
                                cardSize = qrSize,
                                accentColor = qrAccentBlue,
                                moduleColor = Color(0xFF202124)
                            )
                            Text(
                                text = DEVELOPER_EMAIL,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    textDecoration = TextDecoration.Underline
                                ),
                                color = linkBlue,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(onClick = sendEmail)
                                    .testTag("contact_email_link")
                            )
                            Text(
                                text = "Scannez le QR code avec votre téléphone pour envoyer vos idées ou suggestions.",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = OutfitFontFamily),
                                color = secondaryInk
                            )
                            Text(
                                text = "Météo Auto v${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE})",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = OutfitFontFamily),
                                color = tertiaryInk
                            )
                        }
                    }

                    // Bottom dual pill buttons matching reference QR sign-in card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (isWide) 12.dp else 0.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .clip(CircleShape)
                                .clickable(onClick = copyEmail)
                                .testTag("copy_email_button"),
                            shape = CircleShape,
                            color = pillBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                            ) {
                                Icon(
                                    imageVector = if (copiedRecently) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    tint = primaryInk,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (copiedRecently) "E-mail copié !" else "Copier l'e-mail",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = primaryInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .clip(CircleShape)
                                .clickable(onClick = sendEmail)
                                .testTag("send_email_button"),
                            shape = CircleShape,
                            color = pillBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Email,
                                    contentDescription = null,
                                    tint = primaryInk,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Envoyer un e-mail",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = primaryInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QrCodeCard(
    matrix: BitMatrix?,
    cardSize: Dp,
    accentColor: Color,
    moduleColor: Color
) {
    Surface(
        modifier = Modifier
            .size(cardSize)
            .testTag("developer_qr_code_card"),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFDADCE0))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            if (matrix != null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val count = matrix.width
                    val cell = size.width / count.toFloat()

                    // Data modules outside the 3 finder pattern corners
                    for (y in 0 until count) {
                        for (x in 0 until count) {
                            val inTopLeft = x < 7 && y < 7
                            val inTopRight = x >= count - 7 && y < 7
                            val inBottomLeft = x < 7 && y >= count - 7
                            if (inTopLeft || inTopRight || inBottomLeft) continue
                            if (matrix.get(x, y)) {
                                drawRoundRect(
                                    color = moduleColor,
                                    topLeft = Offset(x * cell, y * cell),
                                    size = Size(cell * 1.04f, cell * 1.04f),
                                    cornerRadius = CornerRadius(cell * 0.24f, cell * 0.24f)
                                )
                            }
                        }
                    }

                    // Rounded sky-blue finder patterns matching the reference card aesthetic
                    val finderOrigins = listOf(
                        0 to 0,
                        count - 7 to 0,
                        0 to count - 7
                    )
                    for ((ox, oy) in finderOrigins) {
                        val left = ox * cell
                        val top = oy * cell
                        val outerSize = 7f * cell
                        val strokeW = cell
                        drawRoundRect(
                            color = accentColor,
                            topLeft = Offset(left + strokeW / 2f, top + strokeW / 2f),
                            size = Size(outerSize - strokeW, outerSize - strokeW),
                            cornerRadius = CornerRadius(cell * 1.6f, cell * 1.6f),
                            style = Stroke(width = strokeW)
                        )
                        drawRoundRect(
                            color = moduleColor,
                            topLeft = Offset(left + 2f * cell, top + 2f * cell),
                            size = Size(3f * cell, 3f * cell),
                            cornerRadius = CornerRadius(cell * 0.9f, cell * 0.9f)
                        )
                    }
                }

                // Centered circular mail emblem (safe within ErrorCorrectionLevel.H 30% tolerance)
                Box(
                    modifier = Modifier
                        .size(cardSize * 0.19f)
                        .background(Color.White, CircleShape)
                        .padding(3.dp)
                        .background(Color(0xFF38BDF8), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = "QR code e-mail développeur",
                        tint = Color.White,
                        modifier = Modifier.size(cardSize * 0.095f)
                    )
                }
            } else {
                Spacer(Modifier.height(1.dp))
                Text(
                    text = DEVELOPER_EMAIL,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF202124)
                )
            }
        }
    }
}
