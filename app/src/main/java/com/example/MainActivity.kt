package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.ChemicalsScreen
import com.example.ui.screens.ExperimentsScreen
import com.example.ui.screens.MaterialsScreen
import com.example.ui.screens.WorkbenchScreen
import com.example.ui.theme.ChemLabTheme
import com.example.viewmodel.ChemLabViewModel
import com.example.viewmodel.LabTab

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ChemLabViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            ChemLabTheme(darkTheme = uiState.darkTheme) {
                ChemLabApp(viewModel = viewModel)
            }
        }
    }
}

private data class NavItem(
    val tab: LabTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChemLabApp(viewModel: ChemLabViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    // Return to main Lab Bench when pressing system Back from secondary tabs
    BackHandler(enabled = uiState.currentTab != LabTab.BENCH) {
        viewModel.selectTab(LabTab.BENCH)
    }

    val navItems = remember {
        listOf(
            NavItem(LabTab.BENCH, R.string.nav_bench, Icons.Filled.Science, Icons.Outlined.Science, "nav_bench"),
            NavItem(LabTab.CHEMICALS, R.string.nav_chemicals, Icons.Filled.Inventory2, Icons.Outlined.Inventory2, "nav_chemicals"),
            NavItem(LabTab.MATERIALS, R.string.nav_materials, Icons.Filled.Build, Icons.Outlined.Build, "nav_materials"),
            NavItem(LabTab.EXPERIMENTS, R.string.nav_experiments, Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_experiments")
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Science,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(id = R.string.app_name),
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    },
                    actions = {
                        Surface(
                            onClick = { viewModel.cycleTempUnit() },
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .testTag("toggle_temp_unit")
                        ) {
                            Text(
                                text = uiState.tempUnit.symbol,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        IconButton(
                            onClick = { viewModel.toggleDarkTheme() },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("toggle_theme_button")
                        ) {
                            Icon(
                                imageVector = if (uiState.darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = if (uiState.darkTheme) "Switch to light mode" else "Switch to dark mode"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { item ->
                            val selected = uiState.currentTab == item.tab
                            val label = stringResource(id = item.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navItems.forEach { item ->
                            val selected = uiState.currentTab == item.tab
                            val label = stringResource(id = item.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (uiState.currentTab) {
                        LabTab.BENCH -> WorkbenchScreen(
                            uiState = uiState,
                            allChemicals = viewModel.allChemicals,
                            formatTemp = { viewModel.formatTemp(it) },
                            onCycleTempUnit = { viewModel.cycleTempUnit() },
                            onSelectVessel = { viewModel.selectVessel(it) },
                            onAddChemical = { viewModel.addChemical(it) },
                            onSetPortionMultiplier = { viewModel.setPortionMultiplier(it) },
                            onTriggerTool = { viewModel.triggerToolAction(it) },
                            onBurnerIntensityChange = { viewModel.setBurnerIntensity(it) },
                            onOpenQuickAdd = { viewModel.openQuickAddSheet(it) },
                            onDismissExperiment = { viewModel.dismissActiveExperiment() }
                        )
                        LabTab.CHEMICALS -> ChemicalsScreen(
                            allChemicals = viewModel.allChemicals,
                            searchQuery = uiState.chemicalSearchQuery,
                            selectedCategory = uiState.selectedChemicalCategory,
                            onSearchChange = { viewModel.updateChemicalSearch(it) },
                            onSelectCategory = { viewModel.selectChemicalCategory(it) },
                            onAddChemicalToBench = { chem, amt ->
                                viewModel.addChemical(chem, customAmount = amt, switchToBench = true)
                            }
                        )
                        LabTab.MATERIALS -> MaterialsScreen(
                            allMaterials = viewModel.allMaterials,
                            activeVessel = uiState.selectedVessel,
                            searchQuery = uiState.materialSearchQuery,
                            selectedCategory = uiState.selectedMaterialCategory,
                            onSearchChange = { viewModel.updateMaterialSearch(it) },
                            onSelectCategory = { viewModel.selectMaterialCategory(it) },
                            onActivateMaterial = { viewModel.activateMaterialOnBench(it) }
                        )
                        LabTab.EXPERIMENTS -> ExperimentsScreen(
                            experiments = viewModel.allExperiments,
                            completedIds = uiState.completedExperiments,
                            discoveredReactionCount = uiState.discoveredReactions.size,
                            onLoadExperiment = { viewModel.loadGuidedExperiment(it) }
                        )
                    }
                }
            }
        }
    }
}
