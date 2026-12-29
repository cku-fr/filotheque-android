package com.filotheque.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.filotheque.app.R
import com.filotheque.app.data.local.entity.ProjectWithThreads
import com.filotheque.app.data.local.entity.ThreadEntity
import com.filotheque.app.domain.color.ColorUtils
import com.filotheque.app.ui.components.GlitterOverlay
import com.filotheque.app.ui.components.MultiSelectThreadPickerDialog
import com.filotheque.app.ui.components.ThreadSpecialIcons
import com.filotheque.app.ui.components.swatchBrush
import com.filotheque.app.ui.components.threadSemanticSummary
import com.filotheque.app.ui.theme.FilothequeTheme
import com.filotheque.app.ui.theme.withTabularNumbers
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun BraceletsScreen(
    projects: List<ProjectWithThreads>,
    allThreads: List<ThreadEntity>,
    selectedProjectId: Long?,
    showCreateSheet: Boolean,
    onShowCreateSheetChange: (Boolean) -> Unit,
    onSelectProject: (Long?) -> Unit,
    onCreateProject: (name: String, source: String, threadIds: List<Long>) -> Unit,
    onSyncProjectThreads: (projectId: Long, currentIds: Set<Long>, targetIds: Set<Long>) -> Unit,
    onRemoveThreadFromProject: (Long, Long) -> Unit,
    onAddThreadToProject: (Long, Long) -> Unit,
    onDeleteProject: (ProjectWithThreads) -> Unit,
    onAddMissingToShoppingList: (ProjectWithThreads) -> Unit,
    onOpenThreadDetail: (ThreadEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var projectToDelete by remember { mutableStateOf<ProjectWithThreads?>(null) }
    val extColors = FilothequeTheme.colors

    if (projects.isEmpty()) {
        EmptyStateIllustration(
            drawableRes = R.drawable.empty_bracelets,
            title = "Aucun projet de bracelet",
            message = "Créez un bracelet pour voir en un coup d'œil les fils déjà en stock et ceux qui manquent.",
            actionLabel = "Nouveau bracelet",
            onAction = { onShowCreateSheetChange(true) },
            modifier = modifier
        )
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(projects, key = { it.project.id }) { pwt ->
                val owned = pwt.threads.count { it.quantity > 0 }
                val total = pwt.threads.size
                val allReady = total > 0 && owned == total
                val progress = if (total == 0) 0f else owned.toFloat() / total.toFloat()

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectProject(pwt.project.id) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pwt.project.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (pwt.project.patternSource.isNotBlank()) {
                                    Text(
                                        text = pwt.project.patternSource,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (allReady) extColors.successContainer else extColors.dangerContainer
                                ) {
                                    Text(
                                        text = if (allReady) "Prêt" else "${total - owned} manquant(s)",
                                        style = MaterialTheme.typography.labelMedium.withTabularNumbers(),
                                        color = if (allReady) extColors.success else extColors.danger,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { projectToDelete = pwt },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Supprimer le bracelet ${pwt.project.name}",
                                        tint = extColors.danger,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        if (pwt.threads.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                pwt.threads.forEach { t ->
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(swatchBrush(t))
                                            .border(
                                                width = if (t.quantity == 0) 2.dp else 1.dp,
                                                color = if (t.quantity == 0) extColors.danger else extColors.swatchBorder,
                                                shape = CircleShape
                                            )
                                            .semantics {
                                                contentDescription = threadSemanticSummary(t)
                                            }
                                    ) {
                                        if (t.isGlitter) {
                                            GlitterOverlay(isLightBackground = ColorUtils.isLightColor(t.hexColor))
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            color = if (allReady) extColors.success else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = "$owned / $total fils en stock",
                            style = MaterialTheme.typography.bodySmall.withTabularNumbers(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    val selectedProject = projects.find { it.project.id == selectedProjectId }
    if (selectedProject != null) {
        var showEditPicker by remember { mutableStateOf(false) }
        val sheetSnackbarHostState = remember(selectedProject.project.id) { SnackbarHostState() }
        val sheetScope = rememberCoroutineScope()
        val missingCount = selectedProject.threads.count { it.quantity == 0 }
        val missingNotInCart = selectedProject.threads.count { it.quantity == 0 && !it.isOnShoppingList }

        ModalBottomSheet(onDismissRequest = { onSelectProject(null) }) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp)
                ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedProject.project.name,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.semantics { heading() }
                        )
                        if (selectedProject.project.patternSource.isNotBlank()) {
                            Text(
                                text = selectedProject.project.patternSource,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = { projectToDelete = selectedProject }) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "Supprimer le bracelet ${selectedProject.project.name}",
                            tint = extColors.danger
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                selectedProject.threads.forEach { t ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenThreadDetail(t) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(swatchBrush(t))
                                .border(1.dp, extColors.swatchBorder, RoundedCornerShape(8.dp))
                        ) {
                            if (t.isGlitter) {
                                GlitterOverlay(isLightBackground = ColorUtils.isLightColor(t.hexColor))
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${t.brandName} ${t.code}",
                                    style = MaterialTheme.typography.titleSmall.withTabularNumbers()
                                )
                                ThreadSpecialIcons(thread = t)
                            }
                            Text(
                                text = if (t.isOnShoppingList) "${t.name} · Dans les courses" else t.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (t.isOnShoppingList) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (t.isOnShoppingList) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Dans les courses",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (t.quantity > 0) extColors.successContainer else extColors.dangerContainer
                        ) {
                            Text(
                                text = if (t.quantity > 0) "×${t.quantity}" else "Manquant",
                                style = MaterialTheme.typography.labelMedium.withTabularNumbers(),
                                color = if (t.quantity > 0) extColors.success else extColors.danger,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                onRemoveThreadFromProject(selectedProject.project.id, t.id)
                                sheetScope.launch {
                                    val res = sheetSnackbarHostState.showSnackbar(
                                        message = "${t.brandName} ${t.code} retiré du bracelet",
                                        actionLabel = "Annuler",
                                        duration = SnackbarDuration.Short
                                    )
                                    if (res == SnackbarResult.ActionPerformed) {
                                        onAddThreadToProject(selectedProject.project.id, t.id)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Retirer ${t.brandName} ${t.code} du bracelet",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                if (missingNotInCart > 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onAddMissingToShoppingList(selectedProject)
                            onSelectProject(null)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ajouter les $missingNotInCart manquant(s) aux courses")
                    }
                } else if (missingCount > 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extColors.successContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = extColors.success,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Tous les fils manquants sont déjà dans les courses",
                                color = extColors.success,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { showEditPicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.ColorLens, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ajouter / modifier les fils (${selectedProject.threads.size})")
                }
                }
                SnackbarHost(
                    hostState = sheetSnackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                )
            }
        }

        if (showEditPicker) {
            val currentIds = selectedProject.threads.map { it.id }.toSet()
            MultiSelectThreadPickerDialog(
                allThreads = allThreads,
                initialSelectedIds = currentIds,
                onDismiss = { showEditPicker = false },
                onConfirm = { targetIds ->
                    onSyncProjectThreads(selectedProject.project.id, currentIds, targetIds)
                    showEditPicker = false
                }
            )
        }
    }

    projectToDelete?.let { pwt ->
        AlertDialog(
            onDismissRequest = { projectToDelete = null },
            title = { Text("Supprimer ce bracelet ?") },
            text = {
                Text("« ${pwt.project.name} » sera supprimé. Vos fils et votre inventaire ne seront pas modifiés.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        projectToDelete = null
                        onDeleteProject(pwt)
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
                TextButton(onClick = { projectToDelete = null }) {
                    Text("Annuler")
                }
            }
        )
    }

    if (showCreateSheet) {
        var name by remember { mutableStateOf("") }
        var source by remember { mutableStateOf("") }
        var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
        var showCreatePicker by remember { mutableStateOf(false) }

        ModalBottomSheet(onDismissRequest = { onShowCreateSheetChange(false) }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = "Nouveau bracelet",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { heading() }
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom du bracelet") },
                    placeholder = { Text("Ex : Bracelet Épi Pastel") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = source,
                    onValueChange = { source = it },
                    label = { Text("Modèle / Source (optionnel)") },
                    placeholder = { Text("Ex : BraceletBook #45120") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (selectedIds.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        allThreads.filter { it.id in selectedIds }.forEach { t ->
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(swatchBrush(t))
                                    .border(1.dp, extColors.swatchBorder, CircleShape)
                                    .semantics { contentDescription = "${t.brandName} ${t.code}" }
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = { showCreatePicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.ColorLens, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (selectedIds.isEmpty()) "Choisir les fils du bracelet"
                        else "Modifier les fils (${selectedIds.size} sélectionnés)"
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onCreateProject(name, source, selectedIds.toList())
                            onShowCreateSheetChange(false)
                        }
                    },
                    enabled = name.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Créer le bracelet")
                }
            }
        }

        if (showCreatePicker) {
            MultiSelectThreadPickerDialog(
                allThreads = allThreads,
                initialSelectedIds = selectedIds,
                onDismiss = { showCreatePicker = false },
                onConfirm = { newIds ->
                    selectedIds = newIds
                    showCreatePicker = false
                }
            )
        }
    }
}
