package com.filotheque.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Gradient
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.filotheque.app.data.local.entity.ThreadEntity
import com.filotheque.app.domain.color.ColorUtils
import com.filotheque.app.ui.theme.FilothequeTheme
import com.filotheque.app.ui.theme.TextPrimary
import com.filotheque.app.ui.theme.withTabularNumbers

fun parseComposeColor(hex: String): Color {
    val (r, g, b) = ColorUtils.parseHex(hex)
    return Color(r, g, b)
}

fun swatchBrush(thread: ThreadEntity): Brush {
    val parts = thread.gradientColors
        .split(',')
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { parseComposeColor(it) }
    return if (parts.size >= 2) {
        Brush.linearGradient(colors = parts)
    } else {
        SolidColor(parseComposeColor(thread.hexColor))
    }
}

fun threadSemanticSummary(thread: ThreadEntity): String = buildString {
    append("${thread.brandName} ${thread.code} ${thread.name}")
    if (thread.isGlitter) append(", pailleté")
    if (thread.gradientColors.isNotBlank()) append(", multicolore")
    when (thread.quantity) {
        0 -> append(", absent du stock")
        1 -> append(", 1 échevette en stock")
        else -> append(", ${thread.quantity} échevettes en stock")
    }
    if (thread.isOnShoppingList) append(", dans la liste de courses")
}

fun colorFamilyDotBrush(family: String): Brush = when (family) {
    "Toutes" -> Brush.sweepGradient(
        listOf(
            Color(0xFFC96F53),
            Color(0xFFD9B166),
            Color(0xFF7B9E87),
            Color(0xFF7B9BB0),
            Color(0xFFA086B0),
            Color(0xFFC96F53)
        )
    )
    "Blanc" -> SolidColor(Color(0xFFFAF8F4))
    "Noir/Gris" -> SolidColor(Color(0xFF4A4643))
    "Rouge" -> SolidColor(Color(0xFFC04843))
    "Rose" -> SolidColor(Color(0xFFD98FA0))
    "Orange" -> SolidColor(Color(0xFFD98245))
    "Jaune" -> SolidColor(Color(0xFFE0C258))
    "Vert" -> SolidColor(Color(0xFF6B966E))
    "Bleu" -> SolidColor(Color(0xFF5D84A8))
    "Violet" -> SolidColor(Color(0xFF8C6FA3))
    "Marron" -> SolidColor(Color(0xFF8F684A))
    else -> SolidColor(Color(0xFFA69D93))
}

@Composable
fun ThreadSpecialIcons(
    thread: ThreadEntity,
    tint: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    val hasGlitter = thread.isGlitter
    val hasGradient = thread.gradientColors.isNotBlank()
    if (!hasGlitter && !hasGradient) return

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (hasGlitter) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "Fil pailleté",
                tint = tint,
                modifier = Modifier.size(12.dp)
            )
        }
        if (hasGradient) {
            Icon(
                imageVector = Icons.Default.Gradient,
                contentDescription = "Fil multicolore",
                tint = tint,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@Composable
fun GlitterOverlay(
    isLightBackground: Boolean = false,
    modifier: Modifier = Modifier
) {
    val sparkleColor = if (isLightBackground) Color(0xFFD99A1E) else Color.White
    val secondaryColor = if (isLightBackground) Color.White else Color(0xFFFFF3B0)
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val dots = listOf(
            Triple(0.14f, 0.24f, 2.2f),
            Triple(0.35f, 0.72f, 1.8f),
            Triple(0.55f, 0.22f, 2.4f),
            Triple(0.78f, 0.65f, 2.0f),
            Triple(0.88f, 0.28f, 1.6f),
            Triple(0.24f, 0.52f, 1.5f),
            Triple(0.66f, 0.80f, 1.6f)
        )
        dots.forEachIndexed { idx, (fx, fy, r) ->
            val cx = w * fx
            val cy = h * fy
            val color = if (idx % 2 == 0) sparkleColor else secondaryColor
            val alpha = if (idx % 2 == 0) 0.85f else 0.7f
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = r.dp.toPx() * 0.55f,
                center = Offset(cx, cy)
            )
        }
        val stars = listOf(
            Triple(0.28f, 0.30f, 4.5f),
            Triple(0.72f, 0.44f, 5.2f)
        )
        stars.forEach { (fx, fy, arm) ->
            val cx = w * fx
            val cy = h * fy
            val len = arm.dp.toPx()
            val stroke = 1.2.dp.toPx()
            drawLine(
                color = sparkleColor.copy(alpha = 0.9f),
                start = Offset(cx - len, cy),
                end = Offset(cx + len, cy),
                strokeWidth = stroke
            )
            drawLine(
                color = sparkleColor.copy(alpha = 0.9f),
                start = Offset(cx, cy - len),
                end = Offset(cx, cy + len),
                strokeWidth = stroke
            )
        }
    }
}

@Composable
fun ThreadGridCard(
    thread: ThreadEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extColors = FilothequeTheme.colors
    val summary = threadSemanticSummary(thread)

    Card(
        modifier = modifier
            .semantics(mergeDescendants = true) { contentDescription = summary }
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            // Color block (generous skein card proportion)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .padding(start = 6.dp, end = 6.dp, top = 6.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(swatchBrush(thread))
                    .border(1.dp, extColors.swatchBorder, RoundedCornerShape(10.dp))
            ) {
                if (thread.isGlitter) {
                    GlitterOverlay(isLightBackground = ColorUtils.isLightColor(thread.hexColor))
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                ) {
                    if (thread.isOnShoppingList) {
                        Surface(
                            modifier = Modifier.align(Alignment.TopStart),
                            shape = RoundedCornerShape(7.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "À acheter",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(3.dp).size(12.dp)
                            )
                        }
                    }
                    if (thread.quantity > 0) {
                        Surface(
                            modifier = Modifier.align(Alignment.TopEnd),
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xF0FFFFFF),
                            border = BorderStroke(0.5.dp, Color(0x22231F1D))
                        ) {
                            Text(
                                text = "×${thread.quantity}",
                                style = MaterialTheme.typography.labelMedium.withTabularNumbers(),
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            // Neutral cartonnette label band below swatch
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 7.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = thread.code,
                        style = MaterialTheme.typography.titleSmall.withTabularNumbers(),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    ThreadSpecialIcons(
                        thread = thread,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = thread.name,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ThreadListRow(
    thread: ThreadEntity,
    onClick: () -> Unit,
    onAdjustQuantity: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val extColors = FilothequeTheme.colors
    val haptic = LocalHapticFeedback.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(swatchBrush(thread))
                    .border(1.dp, extColors.swatchBorder, RoundedCornerShape(10.dp))
            ) {
                if (thread.isGlitter) {
                    GlitterOverlay(isLightBackground = ColorUtils.isLightColor(thread.hexColor))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "${thread.brandName} ${thread.code}",
                        style = MaterialTheme.typography.titleSmall.withTabularNumbers(),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    ThreadSpecialIcons(thread = thread)
                    if (thread.isOnShoppingList) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "À acheter",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = thread.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAdjustQuantity(-1)
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Remove,
                            contentDescription = "Retirer une échevette de ${thread.code}",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = thread.quantity.toString(),
                    style = MaterialTheme.typography.titleSmall.withTabularNumbers(),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAdjustQuantity(1)
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Ajouter une échevette de ${thread.code}",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
