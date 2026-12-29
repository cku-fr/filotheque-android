package com.filotheque.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Gradient
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.filotheque.app.data.local.entity.ThreadEntity
import com.filotheque.app.domain.color.ColorUtils
import com.filotheque.app.ui.theme.FilothequeTheme
import com.filotheque.app.ui.theme.TextPrimary
import com.filotheque.app.ui.theme.withTabularNumbers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreadDetailSheet(
    thread: ThreadEntity,
    equivalents: List<ThreadEntity>,
    onDismiss: () -> Unit,
    onAdjustQuantity: (Int) -> Unit,
    onToggleShoppingList: () -> Unit,
    onUpdateNote: (String) -> Unit,
    onEditCustomThread: (() -> Unit)? = null,
    onDeleteCustomThread: (() -> Unit)? = null
) {
    val onSwatchColor = if (ColorUtils.isLightColor(thread.hexColor)) TextPrimary else Color.White
    var noteText by remember(thread.id) { mutableStateOf(thread.note) }
    var showDeleteConfirm by remember(thread.id) { mutableStateOf(false) }
    val isCustomThread = thread.brandId != "DMC" && thread.brandId != "ANCHOR"
    val extColors = FilothequeTheme.colors
    val haptic = LocalHapticFeedback.current

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(swatchBrush(thread))
                    .border(1.dp, extColors.swatchBorder, RoundedCornerShape(16.dp))
            ) {
                if (thread.isGlitter) {
                    GlitterOverlay(isLightBackground = ColorUtils.isLightColor(thread.hexColor))
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .padding(14.dp)
                ) {
                    Column(modifier = Modifier.align(Alignment.BottomStart)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = thread.brandName.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = onSwatchColor.copy(alpha = 0.88f)
                            )
                            if (thread.isGlitter) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Pailleté",
                                    tint = onSwatchColor.copy(alpha = 0.9f),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "PAILLETÉ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = onSwatchColor.copy(alpha = 0.88f)
                                )
                            }
                            if (thread.gradientColors.isNotBlank()) {
                                Icon(
                                    imageVector = Icons.Default.Gradient,
                                    contentDescription = "Multicolore",
                                    tint = onSwatchColor.copy(alpha = 0.9f),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "MULTICOLORE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = onSwatchColor.copy(alpha = 0.88f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${thread.code} — ${thread.name}",
                            style = MaterialTheme.typography.titleLarge.withTabularNumbers(),
                            color = onSwatchColor,
                            modifier = Modifier.semantics { heading() }
                        )
                    }
                    Text(
                        text = thread.colorFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = onSwatchColor.copy(alpha = 0.88f),
                        modifier = Modifier.align(Alignment.TopEnd)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Quantité en stock",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAdjustQuantity(-1)
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Retirer une échevette")
                        }
                    }
                    Text(
                        text = thread.quantity.toString(),
                        style = MaterialTheme.typography.titleLarge.withTabularNumbers(),
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAdjustQuantity(1)
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Ajouter une échevette")
                        }
                    }
                }
            }

            if (equivalents.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Équivalence(s) DMC / Anchor",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        equivalents.forEach { eq ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(parseComposeColor(eq.hexColor))
                                            .border(0.8.dp, extColors.swatchBorder, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${eq.brandName} ${eq.code} (${eq.name})",
                                        style = MaterialTheme.typography.bodySmall.withTabularNumbers()
                                    )
                                }
                                if (eq.quantity > 0) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = extColors.successContainer) {
                                        Text(
                                            text = "×${eq.quantity} en stock",
                                            style = MaterialTheme.typography.labelMedium.withTabularNumbers(),
                                            color = extColors.success,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = noteText,
                onValueChange = {
                    noteText = it
                    onUpdateNote(it)
                },
                label = { Text("Note personnelle") },
                placeholder = { Text("Ex : boîte du haut, fil entamé…") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleShoppingList()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (thread.isOnShoppingList) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    contentColor = if (thread.isOnShoppingList) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (thread.isOnShoppingList) "Retirer de la liste de courses"
                    else "Ajouter à la liste de courses"
                )
            }

            if (isCustomThread && (onEditCustomThread != null || onDeleteCustomThread != null)) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onEditCustomThread != null) {
                        OutlinedButton(
                            onClick = onEditCustomThread,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Modifier")
                        }
                    }
                    if (onDeleteCustomThread != null) {
                        OutlinedButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = extColors.danger
                            )
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Supprimer")
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm && onDeleteCustomThread != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Supprimer ce fil ?") },
            text = {
                Text(
                    "« ${thread.brandName} ${thread.code} — ${thread.name} » sera définitivement supprimé du nuancier, de votre inventaire, de la liste de courses et des bracelets associés."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteCustomThread()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extColors.danger,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Supprimer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}
