package com.filotheque.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.filotheque.app.R
import com.filotheque.app.data.local.entity.ThreadEntity
import com.filotheque.app.domain.color.ColorUtils
import com.filotheque.app.ui.components.GlitterOverlay
import com.filotheque.app.ui.components.ThreadSpecialIcons
import com.filotheque.app.ui.components.swatchBrush
import com.filotheque.app.ui.theme.FilothequeTheme
import com.filotheque.app.ui.theme.withTabularNumbers

@Composable
fun ShoppingListScreen(
    items: List<ThreadEntity>,
    onMarkPurchased: (ThreadEntity) -> Unit,
    onRemoveItem: (ThreadEntity) -> Unit,
    onOpenCharts: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val extColors = FilothequeTheme.colors

    if (items.isEmpty()) {
        EmptyStateIllustration(
            drawableRes = R.drawable.empty_shopping,
            title = "Liste de courses vide",
            message = "Ajoutez des fils à acheter depuis les nuanciers ou depuis vos bracelets.",
            actionLabel = "Parcourir les nuanciers",
            onAction = onOpenCharts,
            modifier = modifier
        )
        return
    }

    val grouped = items.groupBy { it.brandName }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "share_header") {
            OutlinedButton(
                onClick = {
                    val shareText = buildString {
                        appendLine("Liste de fils à acheter :")
                        grouped.forEach { (brand, list) ->
                            appendLine("\n$brand :")
                            list.forEach { t -> appendLine("- ${t.code} (${t.name})") }
                        }
                    }
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, "Partager la liste"))
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Partager la liste (${items.size} fils)")
            }
        }

        grouped.forEach { (brand, brandItems) ->
            item(key = "header_$brand") {
                Text(
                    text = "${brand.uppercase()} (${brandItems.size})",
                    style = MaterialTheme.typography.labelLarge.withTabularNumbers(),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(top = 8.dp, bottom = 2.dp)
                        .semantics { heading() }
                )
            }
            items(brandItems, key = { it.id }) { thread ->
                Card(
                    modifier = Modifier.animateItem(),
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
                                .size(40.dp)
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
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = thread.code,
                                    style = MaterialTheme.typography.titleSmall.withTabularNumbers(),
                                    fontWeight = FontWeight.Bold
                                )
                                ThreadSpecialIcons(thread = thread)
                            }
                            Text(
                                text = "${thread.name} · Stock : ${thread.quantity}",
                                style = MaterialTheme.typography.bodySmall.withTabularNumbers(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onMarkPurchased(thread)
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extColors.successContainer,
                                contentColor = extColors.success
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Acheté", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        IconButton(onClick = { onRemoveItem(thread) }) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Retirer ${thread.brandName} ${thread.code} de la liste de courses",
                                tint = extColors.danger
                            )
                        }
                    }
                }
            }
        }
    }
}
