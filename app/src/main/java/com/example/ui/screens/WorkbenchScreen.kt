package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Chemical
import com.example.model.ChemicalCategory
import com.example.model.ToolAction
import com.example.model.VesselType
import com.example.ui.components.LabVesselCanvas
import com.example.ui.components.phToStripColor
import com.example.viewmodel.LabUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorkbenchScreen(
    uiState: LabUiState,
    allChemicals: List<Chemical>,
    formatTemp: (Double) -> String,
    onCycleTempUnit: () -> Unit,
    onSelectVessel: (VesselType) -> Unit,
    onAddChemical: (Chemical) -> Unit,
    onSetPortionMultiplier: (Double) -> Unit,
    onTriggerTool: (ToolAction) -> Unit,
    onBurnerIntensityChange: (Float) -> Unit,
    onOpenQuickAdd: (Boolean) -> Unit,
    onDismissExperiment: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isVesselPickerOpen by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 760.dp
        val scrollState = rememberScrollState()

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Left Pane: Vessel Stage + Telemetry
                Column(
                    modifier = Modifier
                        .weight(1.05f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActiveExperimentBanner(uiState = uiState, onDismiss = onDismissExperiment)
                    TelemetryStrip(uiState = uiState, formatTemp = formatTemp, onCycleTempUnit = onCycleTempUnit)
                    VesselStageCard(
                        uiState = uiState,
                        onOpenVesselPicker = { isVesselPickerOpen = true },
                        onOpenQuickAdd = { onOpenQuickAdd(true) }
                    )
                    QuickReagentShelfCard(
                        allChemicals = allChemicals,
                        onAddChemical = onAddChemical,
                        onOpenQuickAdd = { onOpenQuickAdd(true) }
                    )
                }

                // Right Pane: Apparatus Dock + Contents + Equations
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ApparatusControlsCard(
                        uiState = uiState,
                        onSetPortionMultiplier = onSetPortionMultiplier,
                        onTriggerTool = onTriggerTool,
                        onBurnerIntensityChange = onBurnerIntensityChange
                    )
                    VesselContentsCard(uiState = uiState, onOpenQuickAdd = { onOpenQuickAdd(true) })
                    ReactionLogCard(uiState = uiState)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActiveExperimentBanner(uiState = uiState, onDismiss = onDismissExperiment)
                TelemetryStrip(uiState = uiState, formatTemp = formatTemp, onCycleTempUnit = onCycleTempUnit)
                VesselStageCard(
                    uiState = uiState,
                    onOpenVesselPicker = { isVesselPickerOpen = true },
                    onOpenQuickAdd = { onOpenQuickAdd(true) }
                )
                QuickReagentShelfCard(
                    allChemicals = allChemicals,
                    onAddChemical = onAddChemical,
                    onOpenQuickAdd = { onOpenQuickAdd(true) }
                )
                ApparatusControlsCard(
                    uiState = uiState,
                    onSetPortionMultiplier = onSetPortionMultiplier,
                    onTriggerTool = onTriggerTool,
                    onBurnerIntensityChange = onBurnerIntensityChange
                )
                VesselContentsCard(uiState = uiState, onOpenQuickAdd = { onOpenQuickAdd(true) })
                ReactionLogCard(uiState = uiState)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // Quick-Add Chemical ModalBottomSheet
    if (uiState.isQuickAddSheetOpen) {
        QuickAddChemicalSheet(
            allChemicals = allChemicals,
            portionMultiplier = uiState.portionMultiplier,
            onDismiss = { onOpenQuickAdd(false) },
            onAddChemical = { chem ->
                onAddChemical(chem)
            }
        )
    }

    // Vessel Switcher ModalBottomSheet
    if (isVesselPickerOpen) {
        ModalBottomSheet(
            onDismissRequest = { isVesselPickerOpen = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Select Laboratory Vessel",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Switch glassware or porcelain without losing your current mixture.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                VesselType.entries.forEach { vessel ->
                    val selected = vessel == uiState.selectedVessel
                    Surface(
                        onClick = {
                            onSelectVessel(vessel)
                            isVesselPickerOpen = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vessel_option_${vessel.name}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Science,
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = vessel.title,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = vessel.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ActiveExperimentBanner(
    uiState: LabUiState,
    onDismiss: () -> Unit
) {
    val exp = uiState.activeExperiment ?: return
    val doneCount = uiState.completedStepsForActive.size
    val totalCount = exp.steps.size
    val progress = if (totalCount > 0) doneCount.toFloat() / totalCount else 0f

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "GUIDED EXPERIMENT • $doneCount/$totalCount",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = exp.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close guided experiment")
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
            )
            exp.steps.forEachIndexed { idx, step ->
                val isDone = idx in uiState.completedStepsForActive
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = step.instruction,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryStrip(
    uiState: LabUiState,
    formatTemp: (Double) -> String,
    onCycleTempUnit: () -> Unit
) {
    val ph = uiState.simulation.computedPh
    val phColor = phToStripColor(ph)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Temperature Readout
        Surface(
            onClick = onCycleTempUnit,
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier
                .weight(1f)
                .testTag("telemetry_temp")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Thermostat,
                    contentDescription = "Temperature",
                    tint = when {
                        uiState.temperatureC >= 60.0 -> Color(0xFFFF7043)
                        uiState.temperatureC <= 8.0 -> Color(0xFF4DD0E1)
                        else -> MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text("TEMP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = formatTemp(uiState.temperatureC),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // pH Meter Readout
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier
                .weight(1f)
                .testTag("telemetry_ph")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(phColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("pH METER", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = if (uiState.vesselContents.isEmpty()) "—" else "%.2f".format(ph),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Volume / Conductivity Readout
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.weight(1.1f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.WaterDrop,
                    contentDescription = "Volume",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text("VOL / MASS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val volText = buildString {
                        append("${uiState.simulation.totalLiquidMl.toInt()}mL")
                        if (uiState.simulation.totalSolidGrams > 0.0) {
                            append(" + ${"%.1f".format(uiState.simulation.totalSolidGrams)}g")
                        }
                    }
                    Text(
                        text = volText,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun VesselStageCard(
    uiState: LabUiState,
    onOpenVesselPicker: () -> Unit,
    onOpenQuickAdd: () -> Unit
) {
    val sim = uiState.simulation

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
                .padding(14.dp)
        ) {
            // Top-left Vessel selector chip
            Surface(
                onClick = onOpenVesselPicker,
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .testTag("vessel_picker_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Science,
                        contentDescription = "Change Vessel",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = uiState.selectedVessel.title,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            // Top-right Add Chemical CTA
            Button(
                onClick = onOpenQuickAdd,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .minimumInteractiveComponentSize()
                    .testTag("quick_add_chemical_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Chemical")
            }

            // Central Animated Canvas
            LabVesselCanvas(
                vesselType = uiState.selectedVessel,
                simulation = sim,
                isBurnerOn = uiState.isBurnerOn,
                burnerIntensity = uiState.burnerIntensity,
                isIceBathOn = uiState.isIceBathOn,
                isStirring = uiState.isStirring,
                isElectrolysisOn = uiState.isElectrolysisOn,
                isFlameTestLoopActive = uiState.isFlameTestLoopActive,
                phStripResultPh = uiState.phStripResultPh,
                isDarkTheme = uiState.darkTheme,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 34.dp)
            )

            // Bottom indicator badges (Gas, Precipitate, Flame Spectrum, pH Strip)
            Column(
                modifier = Modifier.align(Alignment.BottomStart),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (uiState.isFlameTestLoopActive && uiState.isBurnerOn) {
                    StageBadge(
                        text = sim.flameTestLabel ?: "Standard Blue Flame",
                        accent = sim.flameTestColor ?: Color(0xFF40C4FF)
                    )
                }
                if (sim.gasFormula != null && sim.gasBubbleRate > 0.1f) {
                    StageBadge(
                        text = "Gas: ${sim.gasFormula}↑",
                        accent = Color(0xFF80DEEA)
                    )
                }
                if (sim.precipitateLabel != null) {
                    StageBadge(
                        text = "Precipitate: ${sim.precipitateLabel}",
                        accent = sim.precipitateColor ?: Color.White
                    )
                }
                if (uiState.phStripResultPh != null) {
                    StageBadge(
                        text = "pH Strip: ${"%.2f".format(uiState.phStripResultPh)}",
                        accent = phToStripColor(uiState.phStripResultPh)
                    )
                }
            }

            // Empty hint
            if (uiState.vesselContents.isEmpty()) {
                Text(
                    text = "Tap + Add Chemical to start experimenting",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun StageBadge(text: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ApparatusControlsCard(
    uiState: LabUiState,
    onSetPortionMultiplier: (Double) -> Unit,
    onTriggerTool: (ToolAction) -> Unit,
    onBurnerIntensityChange: (Float) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Apparatus & Lab Controls",
                    style = MaterialTheme.typography.titleMedium
                )
                // Pipette / Portion Dose Selector
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(0.5 to "½×", 1.0 to "1×", 2.0 to "2×").forEach { (mult, label) ->
                        val selected = uiState.portionMultiplier == mult
                        Surface(
                            onClick = { onSetPortionMultiplier(mult) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.testTag("portion_${label}")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ApparatusToggleChip(
                    label = "Bunsen Burner",
                    icon = Icons.Default.LocalFireDepartment,
                    active = uiState.isBurnerOn,
                    activeColor = Color(0xFFFF7043),
                    tag = "tool_burner",
                    onClick = { onTriggerTool(ToolAction.TOGGLE_BURNER) }
                )
                ApparatusToggleChip(
                    label = "Ice Bath",
                    icon = Icons.Default.AcUnit,
                    active = uiState.isIceBathOn,
                    activeColor = Color(0xFF4DD0E1),
                    tag = "tool_ice_bath",
                    onClick = { onTriggerTool(ToolAction.TOGGLE_ICE_BATH) }
                )
                ApparatusToggleChip(
                    label = "Mag Stirrer",
                    icon = Icons.Default.Sync,
                    active = uiState.isStirring,
                    activeColor = MaterialTheme.colorScheme.primary,
                    tag = "tool_stirrer",
                    onClick = { onTriggerTool(ToolAction.TOGGLE_STIRRER) }
                )
                ApparatusToggleChip(
                    label = "Flame Loop",
                    icon = Icons.Default.Colorize,
                    active = uiState.isFlameTestLoopActive,
                    activeColor = Color(0xFFFFB74D),
                    tag = "tool_flame_loop",
                    onClick = { onTriggerTool(ToolAction.FLAME_TEST_LOOP) }
                )
                ApparatusToggleChip(
                    label = "pH Strip",
                    icon = Icons.Default.Science,
                    active = uiState.phStripResultPh != null,
                    activeColor = Color(0xFF66BB6A),
                    tag = "tool_ph_strip",
                    onClick = { onTriggerTool(ToolAction.DIP_PH_STRIP) }
                )
                ApparatusToggleChip(
                    label = "Electrolysis",
                    icon = Icons.Default.Bolt,
                    active = uiState.isElectrolysisOn,
                    activeColor = Color(0xFF42A5F5),
                    tag = "tool_electrolysis",
                    onClick = { onTriggerTool(ToolAction.TOGGLE_ELECTROLYSIS) }
                )
                OutlinedButton(
                    onClick = { onTriggerTool(ToolAction.RINSE_VESSEL) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("tool_rinse")
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Rinse Vessel", style = MaterialTheme.typography.labelLarge)
                }
            }

            AnimatedVisibility(visible = uiState.isBurnerOn) {
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Flame Intensity", style = MaterialTheme.typography.bodySmall)
                        Text("${(uiState.burnerIntensity * 100).toInt()}%", style = MaterialTheme.typography.labelMedium)
                    }
                    Slider(
                        value = uiState.burnerIntensity,
                        onValueChange = onBurnerIntensityChange,
                        valueRange = 0.25f..1.0f
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickReagentShelfCard(
    allChemicals: List<Chemical>,
    onAddChemical: (Chemical) -> Unit,
    onOpenQuickAdd: () -> Unit
) {
    val featuredIds = remember {
        listOf(
            "h2o", "hcl", "naoh", "cuso4", "pbno3_2", "ki",
            "h2o2", "fecl3", "kscn", "phenolphthalein", "na_metal", "universal_indicator"
        )
    }
    val featured = remember(allChemicals) {
        featuredIds.mapNotNull { id -> allChemicals.find { it.id == id } }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quick Reagent Shelf",
                    style = MaterialTheme.typography.titleMedium
                )
                Surface(
                    onClick = onOpenQuickAdd,
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "All ${allChemicals.size} Chemicals",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(featured, key = { it.id }) { chem ->
                    Surface(
                        onClick = { onAddChemical(chem) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            chem.color.copy(alpha = 0.65f)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("shelf_${chem.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(chem.color)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Column {
                                Text(
                                    text = chem.formula,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = chem.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
private fun ApparatusToggleChip(
    label: String,
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    tag: String,
    onClick: () -> Unit
) {
    FilterChip(
        selected = active,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(17.dp)
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = activeColor.copy(alpha = 0.22f),
            selectedLabelColor = activeColor,
            selectedLeadingIconColor = activeColor
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(tag)
    )
}

@Composable
private fun VesselContentsCard(
    uiState: LabUiState,
    onOpenQuickAdd: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Contents in ${uiState.selectedVessel.title}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${uiState.vesselContents.size} reagents",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (uiState.vesselContents.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenQuickAdd() }
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Vessel is clean and empty. Tap to add chemicals.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.vesselContents.forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                item.chemical.color.copy(alpha = 0.7f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(item.chemical.color)
                                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                                Column {
                                    Text(
                                        text = item.chemical.formula,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val amtStr = if (item.amount % 1.0 == 0.0) item.amount.toInt().toString() else "%.1f".format(item.amount)
                                    Text(
                                        text = "$amtStr ${item.chemical.unitLabel} • ${item.chemical.name}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
private fun ReactionLogCard(uiState: LabUiState) {
    val activeReactions = uiState.simulation.activeReactions
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Live Reaction Equations & Lab Notes",
                style = MaterialTheme.typography.titleMedium
            )

            if (activeReactions.isNotEmpty()) {
                activeReactions.forEach { rx ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = rx.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = rx.equation,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = rx.observation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                uiState.observationLog.take(6).forEachIndexed { idx, line ->
                    Text(
                        text = "• $line",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (idx == 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickAddChemicalSheet(
    allChemicals: List<Chemical>,
    portionMultiplier: Double,
    onDismiss: () -> Unit,
    onAddChemical: (Chemical) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf<ChemicalCategory?>(null) }

    val filtered = remember(query, selectedCat, allChemicals) {
        allChemicals.filter { chem ->
            val matchesCat = selectedCat == null || chem.category == selectedCat
            val matchesQ = query.isBlank() ||
                chem.name.contains(query, ignoreCase = true) ||
                chem.formula.contains(query, ignoreCase = true)
            matchesCat && matchesQ
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(520.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Add Chemicals to Vessel",
                style = MaterialTheme.typography.headlineSmall
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search formula or chemical (e.g. NaOH, CuSO₄, HCl)...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_add_search_input")
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCat == null,
                        onClick = { selectedCat = null },
                        label = { Text("All (${allChemicals.size})") }
                    )
                }
                items(ChemicalCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCat == cat,
                        onClick = { selectedCat = if (selectedCat == cat) null else cat },
                        label = { Text(cat.label) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filtered, key = { it.id }) { chem ->
                    val dose = chem.defaultPortion * portionMultiplier
                    val doseStr = if (dose % 1.0 == 0.0) dose.toInt().toString() else "%.1f".format(dose)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(chem.color)
                                    .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = chem.name,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "${chem.formula} • ${chem.state.label} • ${chem.hazard.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { onAddChemical(chem) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("quick_add_${chem.id}")
                            ) {
                                Text("+ $doseStr ${chem.unitLabel}")
                            }
                        }
                    }
                }
            }
        }
    }
}
