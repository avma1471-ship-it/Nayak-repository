package com.example.model

import androidx.compose.ui.graphics.Color

enum class ChemicalCategory(val label: String) {
    ACIDS("Acids"),
    BASES("Bases & Alkalis"),
    METALS("Metals"),
    SALTS("Salts & Reagents"),
    OXIDIZERS("Oxidizers & Halogens"),
    INDICATORS("Indicators & Dyes"),
    SOLVENTS("Solvents & Organics")
}

enum class MatterState(val label: String) {
    AQUEOUS("Aqueous"),
    LIQUID("Liquid"),
    POWDER("Powder"),
    CRYSTALS("Crystals"),
    RIBBON("Metal Ribbon"),
    GRANULES("Metal Granules"),
    CHUNK("Reactive Metal")
}

enum class HazardType(val label: String) {
    SAFE("Low Hazard"),
    CORROSIVE("Corrosive"),
    OXIDIZER("Oxidizer"),
    FLAMMABLE("Flammable"),
    TOXIC("Toxic"),
    WATER_REACTIVE("Water-Reactive")
}

data class Chemical(
    val id: String,
    val name: String,
    val formula: String,
    val category: ChemicalCategory,
    val state: MatterState,
    val color: Color,
    val opacity: Float = 0.35f,
    val molarMass: Double,
    val basePh: Double?,
    val concentrationM: Double = 1.0,
    val hazard: HazardType,
    val flameColor: Color? = null,
    val flameDescription: String? = null,
    val description: String,
    val unitLabel: String = "mL",
    val defaultPortion: Double = 10.0
)

enum class MaterialCategory(val label: String) {
    GLASSWARE("Glassware"),
    PORCELAIN("Porcelain & Heat"),
    HEATING_COOLING("Heating & Cooling"),
    MEASURING("Analytical & Probes"),
    TOOLS("Handling & Apparatus")
}

enum class VesselType(
    val title: String,
    val capacityMl: Double,
    val supportsFlame: Boolean = true,
    val description: String
) {
    BEAKER_250("Beaker (250 mL)", 250.0, true, "Wide-mouth borosilicate vessel for mixing, heating, and precipitations."),
    ERLENMEYER_250("Erlenmeyer Flask (250 mL)", 250.0, true, "Conical flask ideal for swirling, titrations, and gas capture."),
    TEST_TUBE_50("Test Tube (50 mL)", 50.0, true, "Narrow borosilicate tube for small-scale qualitative tests & flame heating."),
    ROUND_BOTTOM_500("Round-Bottom Flask (500 mL)", 500.0, true, "Uniform-heating distillation and reflux flask."),
    GRADUATED_CYLINDER_100("Graduated Cylinder (100 mL)", 100.0, false, "Precision volumetric cylinder for measuring liquid reagents."),
    CRUCIBLE_50("Porcelain Crucible (50 mL)", 50.0, true, "High-temperature ceramic vessel for ignition and ash reactions."),
    EVAPORATING_DISH_100("Evaporating Dish (100 mL)", 100.0, true, "Shallow glazed dish for crystallization and solvent evaporation."),
    VOLUMETRIC_FLASK_250("Volumetric Flask (250 mL)", 250.0, false, "Calibrated neck flask for exact standard molar solutions.")
}

enum class ToolAction(val title: String) {
    TOGGLE_BURNER("Bunsen Burner"),
    TOGGLE_ICE_BATH("Ice Bath"),
    TOGGLE_STIRRER("Magnetic Stirrer"),
    FLAME_TEST_LOOP("Flame Test Loop"),
    DIP_PH_STRIP("pH Indicator Strip"),
    TOGGLE_ELECTROLYSIS("DC Electrolysis"),
    RINSE_VESSEL("Rinse & Empty")
}

data class LabMaterial(
    val id: String,
    val name: String,
    val category: MaterialCategory,
    val materialSpec: String,
    val capacityOrRange: String,
    val purpose: String,
    val vesselType: VesselType? = null,
    val toolAction: ToolAction? = null
)

data class VesselContent(
    val chemical: Chemical,
    val amount: Double
)

data class ReactionEvent(
    val id: String,
    val title: String,
    val equation: String,
    val observation: String,
    val gasFormula: String? = null,
    val precipitateName: String? = null,
    val precipitateColor: Color? = null,
    val solutionOverrideColor: Color? = null,
    val deltaTempC: Double = 0.0,
    val vaporColor: Color? = null,
    val vaporLabel: String? = null,
    val sparkColor: Color? = null
)

data class ExperimentStep(
    val instruction: String,
    val requiredChemicalId: String? = null,
    val requiredToolAction: ToolAction? = null,
    val minTempC: Double? = null
)

data class GuidedExperiment(
    val id: String,
    val title: String,
    val category: String,
    val difficulty: String,
    val recommendedVessel: VesselType,
    val summary: String,
    val equation: String,
    val steps: List<ExperimentStep>,
    val scienceNote: String
)

enum class TemperatureUnit(val symbol: String) {
    CELSIUS("°C"),
    KELVIN("K"),
    FAHRENHEIT("°F")
}
