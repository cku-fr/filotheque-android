package com.filotheque.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.filotheque.app.data.local.entity.ThreadEntity
import com.filotheque.app.ui.components.AddThreadSheet
import com.filotheque.app.ui.components.AddThreadTab
import com.filotheque.app.ui.components.EditCustomThreadSheet
import com.filotheque.app.ui.components.PhotoColorPickerSheet
import com.filotheque.app.ui.components.SettingsBackupSheet
import com.filotheque.app.ui.components.ThreadDetailSheet
import com.filotheque.app.ui.theme.FilothequeTheme
import com.filotheque.app.ui.viewmodel.BrandFilter
import com.filotheque.app.ui.viewmodel.ChartStatusFilter
import com.filotheque.app.ui.viewmodel.ProjectViewModel
import com.filotheque.app.ui.viewmodel.SortMode
import com.filotheque.app.ui.viewmodel.ThreadViewModel
import com.filotheque.app.ui.viewmodel.ViewMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class MainTab(val label: String) {
    INVENTORY("Inventaire"),
    CHARTS("Nuanciers"),
    SHOPPING("Courses"),
    BRACELETS("Bracelets")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    threadViewModel: ThreadViewModel,
    projectViewModel: ProjectViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val dismissKeyboard: () -> Unit = {
        focusManager.clearFocus()
        keyboardController?.hide()
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val extColors = FilothequeTheme.colors

    var currentTab by rememberSaveable { mutableStateOf(MainTab.INVENTORY) }
    var showAddThreadSheet by remember { mutableStateOf(false) }
    var showPhotoPickerSheet by remember { mutableStateOf(false) }
    var showCreateBraceletSheet by remember { mutableStateOf(false) }
    var showFiltersMenu by remember { mutableStateOf(false) }
    var editingCustomThread by remember { mutableStateOf<ThreadEntity?>(null) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var pendingImportJson by remember { mutableStateOf<String?>(null) }

    val filter by threadViewModel.filter.collectAsStateWithLifecycle()
    val isLoaded by threadViewModel.isLoaded.collectAsStateWithLifecycle()
    val allThreads by threadViewModel.allThreads.collectAsStateWithLifecycle()
    val inventoryThreads by threadViewModel.inventoryThreads.collectAsStateWithLifecycle()
    val chartThreads by threadViewModel.chartThreads.collectAsStateWithLifecycle()
    val shoppingList by threadViewModel.shoppingList.collectAsStateWithLifecycle()
    val selectedThread by threadViewModel.selectedThread.collectAsStateWithLifecycle()
    val equivalents by threadViewModel.equivalents.collectAsStateWithLifecycle()
    val closestDmc by threadViewModel.closestDmcSuggestion.collectAsStateWithLifecycle()
    val snackbarMessage by threadViewModel.snackbarMessage.collectAsStateWithLifecycle()

    val projects by projectViewModel.projects.collectAsStateWithLifecycle()
    val selectedProjectId by projectViewModel.selectedProjectId.collectAsStateWithLifecycle()

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            threadViewModel.clearSnackbar()
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val json = threadViewModel.exportBackupJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray())
                    } ?: error("Flux de sortie indisponible")
                }
                snackbarHostState.showSnackbar("Sauvegarde exportée")
            } catch (_: Exception) {
                snackbarHostState.showSnackbar("Erreur lors de l'export de la sauvegarde")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val raw = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }
                if (raw != null) {
                    pendingImportJson = raw
                } else {
                    snackbarHostState.showSnackbar("Impossible de lire le fichier sélectionné")
                }
            } catch (_: Exception) {
                snackbarHostState.showSnackbar("Impossible de lire le fichier sélectionné")
            }
        }
    }

    Scaffold(
        modifier = Modifier.pointerInput(Unit) {
            detectTapGestures(onTap = { dismissKeyboard() })
        },
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    title = {
                        Text(
                            text = when (currentTab) {
                                MainTab.INVENTORY -> "Filothèque"
                                MainTab.CHARTS -> "Nuanciers"
                                MainTab.SHOPPING -> "Liste de courses"
                                MainTab.BRACELETS -> "Mes Bracelets"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    },
                    actions = {
                        IconButton(onClick = {
                            dismissKeyboard()
                            showSettingsSheet = true
                        }) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = "Statistiques et sauvegarde"
                            )
                        }
                    }
                )

                // Row 1 of compact 2-tier header: search + camera pipette + sort/filter menu
                if (currentTab == MainTab.INVENTORY || currentTab == MainTab.CHARTS) {
                    val hasActiveBrandOrStatus = if (currentTab == MainTab.INVENTORY) {
                        filter.brandFilter != BrandFilter.ALL
                    } else {
                        filter.chartBrand != BrandFilter.DMC || filter.chartStatus != ChartStatusFilter.ALL
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 8.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = filter.searchQuery,
                            onValueChange = threadViewModel::setSearchQuery,
                            placeholder = {
                                Text(
                                    text = "Code (310, E334…) ou nom",
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            trailingIcon = {
                                if (filter.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { threadViewModel.setSearchQuery("") }) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Effacer la recherche",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { dismissKeyboard() }),
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(onClick = {
                            dismissKeyboard()
                            showPhotoPickerSheet = true
                        }) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Reconnaître un fil par photo",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = {
                            dismissKeyboard()
                            showFiltersMenu = true
                        }) {
                            BadgedBox(
                                badge = {
                                    if (hasActiveBrandOrStatus) {
                                        Badge(containerColor = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "Filtres et tri"
                                )
                            }
                            DropdownMenu(
                                expanded = showFiltersMenu,
                                onDismissRequest = { showFiltersMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (filter.sortMode == SortMode.BY_SHADE) "Tri : par nuances"
                                            else "Tri : par code"
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            if (filter.sortMode == SortMode.BY_SHADE) Icons.Default.Palette
                                            else Icons.AutoMirrored.Filled.Sort,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        threadViewModel.toggleSortMode()
                                        showFiltersMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (filter.viewMode == ViewMode.GRID) "Passer en vue liste"
                                            else "Passer en vue grille"
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            if (filter.viewMode == ViewMode.GRID) Icons.AutoMirrored.Filled.ViewList
                                            else Icons.Default.GridView,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        threadViewModel.toggleViewMode()
                                        showFiltersMenu = false
                                    }
                                )
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                Text(
                                    text = "Marque",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                                )
                                val brands = if (currentTab == MainTab.INVENTORY) {
                                    BrandFilter.entries
                                } else {
                                    listOf(BrandFilter.DMC, BrandFilter.ANCHOR, BrandFilter.CUSTOM)
                                }
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    brands.forEach { brand ->
                                        val isSelected = if (currentTab == MainTab.INVENTORY) {
                                            filter.brandFilter == brand
                                        } else {
                                            filter.chartBrand == brand
                                        }
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                if (currentTab == MainTab.INVENTORY) {
                                                    threadViewModel.setBrandFilter(brand)
                                                } else {
                                                    threadViewModel.setChartBrand(brand)
                                                }
                                            },
                                            label = { Text(brand.label, fontSize = 11.5.sp) }
                                        )
                                    }
                                }
                                if (currentTab == MainTab.CHARTS) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Statut",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                                    )
                                    Column(modifier = Modifier.padding(horizontal = 8.dp)) {
                                        ChartStatusFilter.entries.chunked(2).forEach { pair ->
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                pair.forEach { st ->
                                                    FilterChip(
                                                        selected = filter.chartStatus == st,
                                                        onClick = { threadViewModel.setChartStatus(st) },
                                                        label = { Text(st.label, fontSize = 11.5.sp) }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            when (currentTab) {
                MainTab.INVENTORY, MainTab.CHARTS -> {
                    ExtendedFloatingActionButton(
                        onClick = {
                            dismissKeyboard()
                            showAddThreadSheet = true
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("Ajouter") }
                    )
                }
                MainTab.BRACELETS -> {
                    ExtendedFloatingActionButton(
                        onClick = {
                            dismissKeyboard()
                            showCreateBraceletSheet = true
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("Nouveau") }
                    )
                }
                MainTab.SHOPPING -> Unit
            }
        },
        bottomBar = {
            NavigationBar(containerColor = extColors.navSurface) {
                val itemColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                NavigationBarItem(
                    selected = currentTab == MainTab.INVENTORY,
                    onClick = {
                        dismissKeyboard()
                        currentTab = MainTab.INVENTORY
                    },
                    icon = { Icon(Icons.Default.Inventory2, contentDescription = null) },
                    label = { Text(MainTab.INVENTORY.label) },
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = currentTab == MainTab.CHARTS,
                    onClick = {
                        dismissKeyboard()
                        currentTab = MainTab.CHARTS
                    },
                    icon = { Icon(Icons.Default.ColorLens, contentDescription = null) },
                    label = { Text(MainTab.CHARTS.label) },
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = currentTab == MainTab.SHOPPING,
                    onClick = {
                        dismissKeyboard()
                        currentTab = MainTab.SHOPPING
                    },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (shoppingList.isNotEmpty()) {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ) {
                                        Text(shoppingList.size.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null)
                        }
                    },
                    label = { Text(MainTab.SHOPPING.label) },
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = currentTab == MainTab.BRACELETS,
                    onClick = {
                        dismissKeyboard()
                        currentTab = MainTab.BRACELETS
                    },
                    icon = { Icon(Icons.Default.Style, contentDescription = null) },
                    label = { Text(MainTab.BRACELETS.label) },
                    colors = itemColors
                )
            }
        }
    ) { innerPadding ->
        Crossfade(
            targetState = currentTab,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            label = "mainTabCrossfade"
        ) { tab ->
            when (tab) {
                MainTab.INVENTORY -> {
                    ThreadCollectionView(
                        threads = inventoryThreads,
                        viewMode = filter.viewMode,
                        selectedColorFamily = filter.colorFamily,
                        isLoaded = isLoaded,
                        emptyTitle = "Votre boîte est vide",
                        emptyMessage = "Ajoutez vos premières échevettes depuis les nuanciers ou avec le bouton Ajouter.",
                        emptyActionLabel = "Ouvrir les nuanciers",
                        onEmptyAction = { currentTab = MainTab.CHARTS },
                        onSelectColorFamily = {
                            dismissKeyboard()
                            threadViewModel.setColorFamily(it)
                        },
                        onThreadClick = {
                            dismissKeyboard()
                            threadViewModel.selectThread(it)
                        },
                        onAdjustQuantity = threadViewModel::adjustQuantity
                    )
                }

                MainTab.CHARTS -> {
                    ThreadCollectionView(
                        threads = chartThreads,
                        viewMode = filter.viewMode,
                        selectedColorFamily = filter.colorFamily,
                        isLoaded = isLoaded,
                        emptyTitle = "Aucun fil trouvé",
                        emptyMessage = "Essayez une autre famille de couleur ou réinitialisez les filtres.",
                        emptyActionLabel = "Réinitialiser les filtres",
                        onEmptyAction = {
                            threadViewModel.setSearchQuery("")
                            threadViewModel.setColorFamily("Toutes")
                            threadViewModel.setChartStatus(ChartStatusFilter.ALL)
                        },
                        onSelectColorFamily = {
                            dismissKeyboard()
                            threadViewModel.setColorFamily(it)
                        },
                        onThreadClick = {
                            dismissKeyboard()
                            threadViewModel.selectThread(it)
                        },
                        onAdjustQuantity = threadViewModel::adjustQuantity
                    )
                }

                MainTab.SHOPPING -> {
                    ShoppingListScreen(
                        items = shoppingList,
                        onMarkPurchased = threadViewModel::markPurchased,
                        onRemoveItem = { thread ->
                            threadViewModel.removeFromShoppingList(thread)
                            scope.launch {
                                val res = snackbarHostState.showSnackbar(
                                    message = "${thread.brandName} ${thread.code} retiré des courses",
                                    actionLabel = "Annuler",
                                    duration = SnackbarDuration.Short
                                )
                                if (res == SnackbarResult.ActionPerformed) {
                                    threadViewModel.restoreToShoppingList(thread)
                                }
                            }
                        },
                        onOpenCharts = { currentTab = MainTab.CHARTS }
                    )
                }

                MainTab.BRACELETS -> {
                    BraceletsScreen(
                        projects = projects,
                        allThreads = allThreads,
                        selectedProjectId = selectedProjectId,
                        showCreateSheet = showCreateBraceletSheet,
                        onShowCreateSheetChange = { showCreateBraceletSheet = it },
                        onSelectProject = projectViewModel::selectProject,
                        onCreateProject = projectViewModel::createProject,
                        onSyncProjectThreads = projectViewModel::syncProjectThreads,
                        onRemoveThreadFromProject = projectViewModel::removeThreadFromProject,
                        onAddThreadToProject = projectViewModel::addThreadToProject,
                        onDeleteProject = { projectViewModel.deleteProject(it.project) },
                        onAddMissingToShoppingList = { project ->
                            projectViewModel.addMissingToShoppingList(project) { count ->
                                scope.launch {
                                    snackbarHostState.showSnackbar("$count fil(s) ajouté(s) aux courses")
                                }
                            }
                        },
                        onOpenThreadDetail = threadViewModel::selectThread
                    )
                }
            }
        }
    }

    selectedThread?.let { thread ->
        ThreadDetailSheet(
            thread = thread,
            equivalents = equivalents,
            onDismiss = { threadViewModel.selectThread(null) },
            onAdjustQuantity = { delta -> threadViewModel.adjustQuantity(thread.id, delta) },
            onToggleShoppingList = { threadViewModel.toggleShoppingList(thread) },
            onUpdateNote = { note -> threadViewModel.updateNote(thread.id, note) },
            onEditCustomThread = {
                editingCustomThread = thread
                threadViewModel.selectThread(null)
            },
            onDeleteCustomThread = { threadViewModel.deleteCustomThread(thread) }
        )
    }

    editingCustomThread?.let { thread ->
        EditCustomThreadSheet(
            thread = thread,
            allThreads = allThreads,
            closestDmc = closestDmc,
            onColorChanged = threadViewModel::computeClosestDmc,
            onSave = { brand, code, name, hex, isGlitter ->
                threadViewModel.updateCustomThread(thread, brand, code, name, hex, isGlitter)
            },
            onDismiss = { editingCustomThread = null }
        )
    }

    if (showAddThreadSheet) {
        val activeBrand = if (currentTab == MainTab.CHARTS) filter.chartBrand else filter.brandFilter
        val initialTab = if (activeBrand == BrandFilter.CUSTOM) AddThreadTab.CUSTOM else AddThreadTab.CODES
        val initialBrandId = if (activeBrand == BrandFilter.ANCHOR) "ANCHOR" else "DMC"

        AddThreadSheet(
            allThreads = allThreads,
            closestDmc = closestDmc,
            initialTab = initialTab,
            initialBrandId = initialBrandId,
            onColorChanged = threadViewModel::computeClosestDmc,
            onBatchSubmit = threadViewModel::batchAddByCodes,
            onPhotoThreadSelected = { thread -> threadViewModel.selectThread(thread) },
            onCustomSave = threadViewModel::addCustomThread,
            onDismiss = { showAddThreadSheet = false }
        )
    }

    if (showPhotoPickerSheet) {
        PhotoColorPickerSheet(
            allThreads = allThreads,
            pickColorOnly = false,
            onDismiss = { showPhotoPickerSheet = false },
            onThreadSelected = { thread -> threadViewModel.selectThread(thread) }
        )
    }

    if (showSettingsSheet) {
        SettingsBackupSheet(
            allThreads = allThreads,
            onDismiss = { showSettingsSheet = false },
            onExportClick = { exportLauncher.launch("filotheque-sauvegarde.json") },
            onImportClick = { importLauncher.launch(arrayOf("application/json")) }
        )
    }

    pendingImportJson?.let { raw ->
        AlertDialog(
            onDismissRequest = { pendingImportJson = null },
            title = { Text("Importer cette sauvegarde ?") },
            text = {
                Text("Les quantités, notes et listes de courses des fils présents dans le fichier seront restaurées. Les projets existants portant le même nom seront fusionnés sans doublon.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingImportJson = null
                        threadViewModel.importBackupJson(raw)
                    }
                ) {
                    Text("Importer")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingImportJson = null }) {
                    Text("Annuler")
                }
            }
        )
    }
}
