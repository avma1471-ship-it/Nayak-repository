package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChemicalCatalog
import com.example.data.ExperimentsCatalog
import com.example.data.LabPreferencesRepository
import com.example.data.MaterialsCatalog
import com.example.engine.ReactionEngine
import com.example.engine.SimulationResult
import com.example.model.Chemical
import com.example.model.ChemicalCategory
import com.example.model.GuidedExperiment
import com.example.model.LabMaterial
import com.example.model.MaterialCategory
import com.example.model.TemperatureUnit
import com.example.model.ToolAction
import com.example.model.VesselContent
import com.example.model.VesselType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LabTab {
    BENCH,
    CHEMICALS,
    MATERIALS,
    EXPERIMENTS
}

data class LabUiState(
    val currentTab: LabTab = LabTab.BENCH,
    val selectedVessel: VesselType = VesselType.BEAKER_250,
    val vesselContents: List<VesselContent> = emptyList(),
    val temperatureC: Double = 22.0,
    val isBurnerOn: Boolean = false,
    val burnerIntensity: Float = 0.75f,
    val isIceBathOn: Boolean = false,
    val isStirring: Boolean = false,
    val isElectrolysisOn: Boolean = false,
    val isFlameTestLoopActive: Boolean = false,
    val phStripResultPh: Double? = null,
    val portionMultiplier: Double = 1.0,
    val simulation: SimulationResult = ReactionEngine.simulate(emptyList(), 22.0, false, false, false),
    val observationLog: List<String> = listOf("Workbench ready. Add chemicals from the Stockroom or load a Guided Experiment."),
    val activeExperiment: GuidedExperiment? = null,
    val completedStepsForActive: Set<Int> = emptySet(),
    val chemicalSearchQuery: String = "",
    val selectedChemicalCategory: ChemicalCategory? = null,
    val materialSearchQuery: String = "",
    val selectedMaterialCategory: MaterialCategory? = null,
    val isQuickAddSheetOpen: Boolean = false,
    val darkTheme: Boolean = true,
    val tempUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val completedExperiments: Set<String> = emptySet(),
    val discoveredReactions: Set<String> = emptySet(),
    val statusBannerMessage: String? = null
)

class ChemLabViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = LabPreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(LabUiState())
    val uiState: StateFlow<LabUiState> = _uiState.asStateFlow()

    val allChemicals: List<Chemical> = ChemicalCatalog.allChemicals
    val allMaterials: List<LabMaterial> = MaterialsCatalog.allMaterials
    val allExperiments: List<GuidedExperiment> = ExperimentsCatalog.allExperiments

    init {
        viewModelScope.launch {
            prefsRepo.darkThemeFlow.collect { dark ->
                _uiState.update { it.copy(darkTheme = dark) }
            }
        }
        viewModelScope.launch {
            prefsRepo.tempUnitFlow.collect { unit ->
                _uiState.update { it.copy(tempUnit = unit) }
            }
        }
        viewModelScope.launch {
            prefsRepo.completedExperimentsFlow.collect { completed ->
                _uiState.update { it.copy(completedExperiments = completed) }
            }
        }
        viewModelScope.launch {
            prefsRepo.discoveredReactionsFlow.collect { discovered ->
                _uiState.update { it.copy(discoveredReactions = discovered) }
            }
        }

        // Thermal simulation loop: gently moves vessel temperature toward target thermal equilibrium
        viewModelScope.launch {
            while (true) {
                delay(450L)
                tickThermalSimulation()
            }
        }
    }

    private fun tickThermalSimulation() {
        val state = _uiState.value
        val reactionHeatOffset = state.simulation.heatDeltaC * 0.4
        val targetTemp = when {
            state.isBurnerOn && state.selectedVessel.supportsFlame ->
                (22.0 + 95.0 * state.burnerIntensity + reactionHeatOffset).coerceAtMost(140.0)
            state.isIceBathOn ->
                (1.5 + reactionHeatOffset * 0.25).coerceIn(0.0, 25.0)
            else ->
                (22.0 + reactionHeatOffset).coerceIn(4.0, 95.0)
        }
        val diff = targetTemp - state.temperatureC
        if (kotlin.math.abs(diff) > 0.25) {
            val nextTemp = state.temperatureC + diff * 0.16
            val newSim = ReactionEngine.simulate(
                contents = state.vesselContents,
                currentTempC = nextTemp,
                isStirring = state.isStirring,
                isElectrolysisOn = state.isElectrolysisOn,
                isBurnerOn = state.isBurnerOn
            )
            _uiState.update { current ->
                current.copy(
                    temperatureC = nextTemp,
                    simulation = newSim
                )
            }
            evaluateActiveExperimentProgress(newSim = newSim, latestTempC = nextTemp)
        }
    }

    fun selectTab(tab: LabTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun openQuickAddSheet(open: Boolean) {
        _uiState.update { it.copy(isQuickAddSheetOpen = open) }
    }

    fun selectVessel(vessel: VesselType) {
        _uiState.update { state ->
            val disableBurner = if (!vessel.supportsFlame) false else state.isBurnerOn
            val newSim = ReactionEngine.simulate(
                contents = state.vesselContents,
                currentTempC = state.temperatureC,
                isStirring = state.isStirring,
                isElectrolysisOn = state.isElectrolysisOn,
                isBurnerOn = disableBurner
            )
            state.copy(
                selectedVessel = vessel,
                isBurnerOn = disableBurner,
                simulation = newSim,
                observationLog = listOf("Switched vessel to ${vessel.title}.") + state.observationLog.take(14)
            )
        }
    }

    fun setPortionMultiplier(multiplier: Double) {
        _uiState.update { it.copy(portionMultiplier = multiplier) }
    }

    fun addChemical(chemical: Chemical, customAmount: Double? = null, switchToBench: Boolean = false) {
        val addAmount = customAmount ?: (chemical.defaultPortion * _uiState.value.portionMultiplier)
        _uiState.update { state ->
            val updatedContents = state.vesselContents.toMutableList()
            val existingIdx = updatedContents.indexOfFirst { it.chemical.id == chemical.id }
            if (existingIdx >= 0) {
                val existing = updatedContents[existingIdx]
                updatedContents[existingIdx] = existing.copy(amount = existing.amount + addAmount)
            } else {
                updatedContents.add(VesselContent(chemical, addAmount))
            }

            val simBefore = state.simulation
            val initialSim = ReactionEngine.simulate(
                contents = updatedContents,
                currentTempC = state.temperatureC,
                isStirring = state.isStirring,
                isElectrolysisOn = state.isElectrolysisOn,
                isBurnerOn = state.isBurnerOn
            )

            // Instant thermal kick from newly triggered exothermic/endothermic reactions
            val addedDelta = initialSim.heatDeltaC - simBefore.heatDeltaC
            val newTemp = (state.temperatureC + addedDelta * 0.65).coerceIn(0.0, 145.0)
            val finalSim = if (kotlin.math.abs(addedDelta) > 0.1) {
                ReactionEngine.simulate(
                    contents = updatedContents,
                    currentTempC = newTemp,
                    isStirring = state.isStirring,
                    isElectrolysisOn = state.isElectrolysisOn,
                    isBurnerOn = state.isBurnerOn
                )
            } else initialSim

            val newLogs = mutableListOf<String>()
            newLogs.add("Added ${formatAmount(addAmount)} ${chemical.unitLabel} ${chemical.name} (${chemical.formula}).")
            finalSim.activeReactions.forEach { rx ->
                if (simBefore.activeReactions.none { it.id == rx.id }) {
                    newLogs.add("⚗️ ${rx.title}: ${rx.equation}")
                }
            }

            val nextTab = if (switchToBench) LabTab.BENCH else state.currentTab
            state.copy(
                currentTab = nextTab,
                vesselContents = updatedContents,
                temperatureC = newTemp,
                simulation = finalSim,
                phStripResultPh = null,
                observationLog = (newLogs.reversed() + state.observationLog).take(20),
                statusBannerMessage = if (switchToBench) "Added ${chemical.name} to ${state.selectedVessel.title}" else null
            )
        }

        val currentSim = _uiState.value.simulation
        if (currentSim.activeReactions.isNotEmpty()) {
            viewModelScope.launch {
                prefsRepo.recordDiscoveredReactions(currentSim.activeReactions.map { it.id }.toSet())
            }
        }
        evaluateActiveExperimentProgress(addedChemId = chemical.id, newSim = currentSim, latestTempC = _uiState.value.temperatureC)
    }

    fun triggerToolAction(action: ToolAction, switchToBench: Boolean = false) {
        when (action) {
            ToolAction.TOGGLE_BURNER -> {
                _uiState.update { state ->
                    if (!state.selectedVessel.supportsFlame) {
                        return@update state.copy(
                            currentTab = if (switchToBench) LabTab.BENCH else state.currentTab,
                            statusBannerMessage = "${state.selectedVessel.title} is volumetric/unheated—switch to Beaker, Flask, Test Tube, or Crucible to heat."
                        )
                    }
                    val nextBurner = !state.isBurnerOn
                    val nextIce = if (nextBurner) false else state.isIceBathOn
                    val newSim = ReactionEngine.simulate(
                        state.vesselContents, state.temperatureC, state.isStirring, state.isElectrolysisOn, nextBurner
                    )
                    val msg = if (nextBurner) "Bunsen Burner ignited under ${state.selectedVessel.title}." else "Bunsen Burner turned off."
                    state.copy(
                        currentTab = if (switchToBench) LabTab.BENCH else state.currentTab,
                        isBurnerOn = nextBurner,
                        isIceBathOn = nextIce,
                        isFlameTestLoopActive = if (!nextBurner) false else state.isFlameTestLoopActive,
                        simulation = newSim,
                        observationLog = (listOf(msg) + state.observationLog).take(20)
                    )
                }
                evaluateActiveExperimentProgress(usedTool = ToolAction.TOGGLE_BURNER)
            }

            ToolAction.TOGGLE_ICE_BATH -> {
                _uiState.update { state ->
                    val nextIce = !state.isIceBathOn
                    val nextBurner = if (nextIce) false else state.isBurnerOn
                    val newSim = ReactionEngine.simulate(
                        state.vesselContents, state.temperatureC, state.isStirring, state.isElectrolysisOn, nextBurner
                    )
                    val msg = if (nextIce) "Placed ${state.selectedVessel.title} into 0°C Ice-Water Cooling Bath." else "Removed from Ice Bath."
                    state.copy(
                        currentTab = if (switchToBench) LabTab.BENCH else state.currentTab,
                        isIceBathOn = nextIce,
                        isBurnerOn = nextBurner,
                        isFlameTestLoopActive = if (nextIce) false else state.isFlameTestLoopActive,
                        simulation = newSim,
                        observationLog = (listOf(msg) + state.observationLog).take(20)
                    )
                }
                evaluateActiveExperimentProgress(usedTool = ToolAction.TOGGLE_ICE_BATH)
            }

            ToolAction.TOGGLE_STIRRER -> {
                _uiState.update { state ->
                    val nextStir = !state.isStirring
                    val newSim = ReactionEngine.simulate(
                        state.vesselContents, state.temperatureC, nextStir, state.isElectrolysisOn, state.isBurnerOn
                    )
                    val msg = if (nextStir) "Magnetic Stirrer active (800 RPM vortex)." else "Magnetic Stirrer paused."
                    state.copy(
                        currentTab = if (switchToBench) LabTab.BENCH else state.currentTab,
                        isStirring = nextStir,
                        simulation = newSim,
                        observationLog = (listOf(msg) + state.observationLog).take(20)
                    )
                }
                evaluateActiveExperimentProgress(usedTool = ToolAction.TOGGLE_STIRRER)
            }

            ToolAction.FLAME_TEST_LOOP -> {
                _uiState.update { state ->
                    val nextLoop = !state.isFlameTestLoopActive
                    val enableBurner = if (nextLoop && state.selectedVessel.supportsFlame) true else state.isBurnerOn
                    val flameDesc = state.simulation.flameTestLabel ?: "Standard Blue Oxidizing Flame (no metal emission ion)"
                    val msg = if (nextLoop) {
                        "Flame Test Loop inserted: $flameDesc"
                    } else {
                        "Removed Nichrome Flame Test Loop."
                    }
                    state.copy(
                        currentTab = if (switchToBench) LabTab.BENCH else state.currentTab,
                        isFlameTestLoopActive = nextLoop,
                        isBurnerOn = enableBurner,
                        isIceBathOn = if (enableBurner) false else state.isIceBathOn,
                        observationLog = (listOf(msg) + state.observationLog).take(20)
                    )
                }
                evaluateActiveExperimentProgress(usedTool = ToolAction.FLAME_TEST_LOOP)
            }

            ToolAction.DIP_PH_STRIP -> {
                _uiState.update { state ->
                    if (state.vesselContents.isEmpty()) {
                        return@update state.copy(
                            currentTab = if (switchToBench) LabTab.BENCH else state.currentTab,
                            statusBannerMessage = "Vessel is empty—add a liquid or aqueous solution before testing pH."
                        )
                    }
                    val ph = state.simulation.computedPh
                    val nature = when {
                        ph < 6.5 -> "Acidic"
                        ph > 7.5 -> "Alkaline / Basic"
                        else -> "Neutral"
                    }
                    state.copy(
                        currentTab = if (switchToBench) LabTab.BENCH else state.currentTab,
                        phStripResultPh = ph,
                        observationLog = (listOf("pH Strip test: pH ${"%.2f".format(ph)} ($nature).") + state.observationLog).take(20)
                    )
                }
                evaluateActiveExperimentProgress(usedTool = ToolAction.DIP_PH_STRIP)
            }

            ToolAction.TOGGLE_ELECTROLYSIS -> {
                _uiState.update { state ->
                    val nextElec = !state.isElectrolysisOn
                    val newSim = ReactionEngine.simulate(
                        state.vesselContents, state.temperatureC, state.isStirring, nextElec, state.isBurnerOn
                    )
                    val msg = if (nextElec) {
                        "9V DC Electrolysis electrodes immersed in vessel."
                    } else {
                        "DC Electrolysis power switched off."
                    }
                    state.copy(
                        currentTab = if (switchToBench) LabTab.BENCH else state.currentTab,
                        isElectrolysisOn = nextElec,
                        simulation = newSim,
                        observationLog = (listOf(msg) + state.observationLog).take(20)
                    )
                }
                val sim = _uiState.value.simulation
                if (sim.activeReactions.isNotEmpty()) {
                    viewModelScope.launch {
                        prefsRepo.recordDiscoveredReactions(sim.activeReactions.map { it.id }.toSet())
                    }
                }
                evaluateActiveExperimentProgress(usedTool = ToolAction.TOGGLE_ELECTROLYSIS, newSim = sim)
            }

            ToolAction.RINSE_VESSEL -> {
                rinseVessel(switchToBench)
            }
        }
    }

    fun activateMaterialOnBench(material: LabMaterial) {
        when {
            material.vesselType != null -> {
                selectVessel(material.vesselType)
                _uiState.update {
                    it.copy(
                        currentTab = LabTab.BENCH,
                        statusBannerMessage = "Equipped ${material.name}"
                    )
                }
            }
            material.toolAction != null -> {
                triggerToolAction(material.toolAction, switchToBench = true)
            }
            else -> {
                _uiState.update {
                    it.copy(
                        currentTab = LabTab.BENCH,
                        statusBannerMessage = "${material.name} active on workbench."
                    )
                }
            }
        }
    }

    fun rinseVessel(switchToBench: Boolean = false) {
        _uiState.update { state ->
            state.copy(
                currentTab = if (switchToBench) LabTab.BENCH else state.currentTab,
                vesselContents = emptyList(),
                temperatureC = 22.0,
                isBurnerOn = false,
                isIceBathOn = false,
                isStirring = false,
                isElectrolysisOn = false,
                isFlameTestLoopActive = false,
                phStripResultPh = null,
                simulation = ReactionEngine.simulate(emptyList(), 22.0, false, false, false),
                observationLog = listOf("Rinsed ${state.selectedVessel.title} with distilled water.")
            )
        }
    }

    fun loadGuidedExperiment(experiment: GuidedExperiment) {
        _uiState.update { state ->
            state.copy(
                currentTab = LabTab.BENCH,
                selectedVessel = experiment.recommendedVessel,
                vesselContents = emptyList(),
                temperatureC = 22.0,
                isBurnerOn = false,
                isIceBathOn = false,
                isStirring = false,
                isElectrolysisOn = false,
                isFlameTestLoopActive = false,
                phStripResultPh = null,
                activeExperiment = experiment,
                completedStepsForActive = emptySet(),
                simulation = ReactionEngine.simulate(emptyList(), 22.0, false, false, false),
                observationLog = listOf("Loaded Experiment: ${experiment.title}. Follow the step guide above!")
            )
        }
    }

    fun dismissActiveExperiment() {
        _uiState.update { it.copy(activeExperiment = null, completedStepsForActive = emptySet()) }
    }

    private fun evaluateActiveExperimentProgress(
        addedChemId: String? = null,
        usedTool: ToolAction? = null,
        newSim: SimulationResult? = null,
        latestTempC: Double = _uiState.value.temperatureC
    ) {
        val state = _uiState.value
        val exp = state.activeExperiment ?: return
        val presentChemIds = state.vesselContents.map { it.chemical.id }.toSet()
        val updatedSteps = state.completedStepsForActive.toMutableSet()

        exp.steps.forEachIndexed { idx, step ->
            val chemOk = step.requiredChemicalId == null ||
                step.requiredChemicalId == addedChemId ||
                step.requiredChemicalId in presentChemIds
            val toolOk = step.requiredToolAction == null || step.requiredToolAction == usedTool ||
                (step.requiredToolAction == ToolAction.TOGGLE_BURNER && state.isBurnerOn) ||
                (step.requiredToolAction == ToolAction.TOGGLE_ICE_BATH && state.isIceBathOn) ||
                (step.requiredToolAction == ToolAction.TOGGLE_STIRRER && state.isStirring) ||
                (step.requiredToolAction == ToolAction.FLAME_TEST_LOOP && state.isFlameTestLoopActive) ||
                (step.requiredToolAction == ToolAction.TOGGLE_ELECTROLYSIS && state.isElectrolysisOn)
            val tempOk = step.minTempC == null || latestTempC >= step.minTempC

            // Observation-only final step auto-completes once previous steps are complete
            val isObservationOnly = step.requiredChemicalId == null && step.requiredToolAction == null && step.minTempC == null
            if (isObservationOnly) {
                val allPreviousDone = (0 until idx).all { it in updatedSteps }
                if (allPreviousDone) updatedSteps.add(idx)
            } else if (chemOk && toolOk && tempOk) {
                updatedSteps.add(idx)
            }
        }

        if (updatedSteps != state.completedStepsForActive) {
            _uiState.update { it.copy(completedStepsForActive = updatedSteps) }
            if (updatedSteps.size == exp.steps.size) {
                viewModelScope.launch {
                    prefsRepo.markExperimentCompleted(exp.id)
                }
                _uiState.update {
                    it.copy(statusBannerMessage = "Experiment Complete: ${exp.title}!")
                }
            }
        }
    }

    fun setBurnerIntensity(intensity: Float) {
        _uiState.update { it.copy(burnerIntensity = intensity.coerceIn(0.2f, 1.0f)) }
    }

    fun updateChemicalSearch(query: String) {
        _uiState.update { it.copy(chemicalSearchQuery = query) }
    }

    fun selectChemicalCategory(category: ChemicalCategory?) {
        _uiState.update { it.copy(selectedChemicalCategory = category) }
    }

    fun updateMaterialSearch(query: String) {
        _uiState.update { it.copy(materialSearchQuery = query) }
    }

    fun selectMaterialCategory(category: MaterialCategory?) {
        _uiState.update { it.copy(selectedMaterialCategory = category) }
    }

    fun toggleDarkTheme() {
        val next = !_uiState.value.darkTheme
        viewModelScope.launch { prefsRepo.setDarkTheme(next) }
    }

    fun cycleTempUnit() {
        val current = _uiState.value.tempUnit
        viewModelScope.launch { prefsRepo.cycleTempUnit(current) }
    }

    fun clearBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    fun formatTemp(tempC: Double, unit: TemperatureUnit = _uiState.value.tempUnit): String {
        return when (unit) {
            TemperatureUnit.CELSIUS -> "${"%.1f".format(tempC)} °C"
            TemperatureUnit.KELVIN -> "${"%.1f".format(tempC + 273.15)} K"
            TemperatureUnit.FAHRENHEIT -> "${"%.1f".format(tempC * 9.0 / 5.0 + 32.0)} °F"
        }
    }

    private fun formatAmount(value: Double): String {
        return if (value % 1.0 == 0.0) value.toInt().toString() else "%.1f".format(value)
    }
}
