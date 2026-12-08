package com.example.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.example.model.ChemicalCategory
import com.example.model.MatterState
import com.example.model.ReactionEvent
import com.example.model.VesselContent
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min

data class SimulationResult(
    val computedPh: Double,
    val solutionColor: Color,
    val solutionOpacity: Float,
    val totalLiquidMl: Double,
    val totalSolidGrams: Double,
    val precipitateColor: Color?,
    val precipitateLabel: String?,
    val precipitateAmount: Float,
    val gasBubbleRate: Float,
    val gasFormula: String?,
    val vaporColor: Color?,
    val vaporLabel: String?,
    val sparkColor: Color?,
    val activeReactions: List<ReactionEvent>,
    val flameTestColor: Color?,
    val flameTestLabel: String?,
    val conductivityUsCm: Int,
    val heatDeltaC: Double
)

object ReactionEngine {

    private val strongAcidIds = setOf("hcl", "h2so4", "hno3")
    private val weakAcidIds = setOf("ch3cooh", "h3po4", "citric_acid", "h3bo3")
    private val allAcidIds = strongAcidIds + weakAcidIds
    private val strongBaseIds = setOf("naoh", "koh")
    private val weakBaseIds = setOf("nh3", "caoh2", "nahco3", "na2co3")
    private val allBaseIds = strongBaseIds + weakBaseIds
    private val chlorideIds = setOf("hcl", "nacl", "fecl3", "bacl2", "cacl2", "srcl2", "cocl2", "nh4cl")
    private val sulfateIds = setOf("h2so4", "cuso4", "feso4")
    private val alkaliMetalIds = setOf("na_metal", "k_metal", "li_metal")

    fun simulate(
        contents: List<VesselContent>,
        currentTempC: Double,
        isStirring: Boolean,
        isElectrolysisOn: Boolean,
        isBurnerOn: Boolean
    ): SimulationResult {
        if (contents.isEmpty()) {
            return SimulationResult(
                computedPh = 7.0,
                solutionColor = Color.Transparent,
                solutionOpacity = 0f,
                totalLiquidMl = 0.0,
                totalSolidGrams = 0.0,
                precipitateColor = null,
                precipitateLabel = null,
                precipitateAmount = 0f,
                gasBubbleRate = 0f,
                gasFormula = null,
                vaporColor = null,
                vaporLabel = null,
                sparkColor = null,
                activeReactions = emptyList(),
                flameTestColor = null,
                flameTestLabel = null,
                conductivityUsCm = 0,
                heatDeltaC = 0.0
            )
        }

        val amountById = mutableMapOf<String, Double>()
        contents.forEach { item ->
            amountById[item.chemical.id] = (amountById[item.chemical.id] ?: 0.0) + item.amount
        }
        val ids = amountById.keys

        var totalLiquidMl = 0.0
        var totalSolidGrams = 0.0
        var unweightedSolidColor: Color? = null

        contents.forEach { (chem, amt) ->
            when (chem.state) {
                MatterState.AQUEOUS, MatterState.LIQUID -> totalLiquidMl += amt
                else -> {
                    totalSolidGrams += amt
                    unweightedSolidColor = chem.color
                }
            }
        }

        val hasAqueousMedium = totalLiquidMl > 0.5 || ids.any {
            val st = contents.firstOrNull { c -> c.chemical.id == it }?.chemical?.state
            st == MatterState.AQUEOUS || it == "h2o"
        }

        // --- 1. Calculate acid/base equivalents & pH ---
        var hPlusMol = 0.0
        var ohMinusMol = 0.0

        contents.forEach { (chem, amt) ->
            val liters = amt / 1000.0
            when (chem.id) {
                "hcl", "hno3" -> hPlusMol += liters * chem.concentrationM
                "h2so4" -> hPlusMol += liters * chem.concentrationM * 1.6
                "h3po4" -> hPlusMol += liters * chem.concentrationM * 0.35
                "ch3cooh" -> hPlusMol += liters * chem.concentrationM * 0.08
                "citric_acid" -> hPlusMol += (amt / chem.molarMass) * 0.12
                "h3bo3" -> hPlusMol += (amt / chem.molarMass) * 0.01
                "naoh", "koh" -> ohMinusMol += liters * chem.concentrationM
                "caoh2" -> ohMinusMol += liters * 0.04
                "nh3" -> ohMinusMol += liters * chem.concentrationM * 0.12
                "nahco3" -> ohMinusMol += (amt / chem.molarMass) * 0.04
                "na2co3" -> ohMinusMol += (amt / chem.molarMass) * 0.25
                "fecl3" -> hPlusMol += liters * 0.05
                "cuso4" -> hPlusMol += liters * 0.008
            }
        }

        // Alkali metal + water generates OH-
        if (hasAqueousMedium) {
            alkaliMetalIds.forEach { metalId ->
                amountById[metalId]?.let { g ->
                    val molMass = if (metalId == "li_metal") 6.94 else if (metalId == "na_metal") 22.99 else 39.10
                    ohMinusMol += (g / molMass) * 0.8
                }
            }
            amountById["ca_metal"]?.let { g ->
                ohMinusMol += (g / 40.08) * 0.5
            }
        }

        // Brine electrolysis generates NaOH at cathode
        if (isElectrolysisOn && hasAqueousMedium && ids.contains("nacl")) {
            ohMinusMol += 0.015
        }

        val volumeL = max(totalLiquidMl, 10.0) / 1000.0
        val netMol = hPlusMol - ohMinusMol
        val computedPh = when {
            abs(netMol) < 1e-6 -> {
                val basePhs = contents.mapNotNull { it.chemical.basePh }
                if (basePhs.isNotEmpty()) basePhs.average().coerceIn(0.5, 13.8) else 7.0
            }
            netMol > 0 -> {
                val molarH = (netMol / volumeL).coerceIn(1e-7, 2.0)
                (-log10(molarH)).coerceIn(0.2, 6.95)
            }
            else -> {
                val molarOh = (-netMol / volumeL).coerceIn(1e-7, 2.0)
                (14.0 + log10(molarOh)).coerceIn(7.05, 13.8)
            }
        }

        // --- 2. Evaluate chemical reactions ---
        val reactions = mutableListOf<ReactionEvent>()
        var precipitateColor: Color? = null
        var precipitateLabel: String? = null
        var precipitateAmount = 0f
        var gasRate = 0f
        var gasFormula: String? = null
        var vaporColor: Color? = null
        var vaporLabel: String? = null
        var sparkColor: Color? = null
        var solutionOverride: Color? = null
        var heatDelta = 0.0

        // Golden Rain: Pb(NO3)2 + 2KI -> PbI2↓
        if (ids.contains("pbno3_2") && ids.contains("ki")) {
            if (currentTempC >= 75.0) {
                reactions += ReactionEvent(
                    id = "rx_golden_rain_dissolve",
                    title = "Lead(II) Iodide Hot Dissolution",
                    equation = "PbI₂(s) + Heat ⇌ Pb²⁺(aq) + 2I⁻(aq)",
                    observation = "Yellow PbI₂ dissolves at high temperature into a clear pale-gold solution. Cool in an Ice Bath to rain golden crystals!",
                    solutionOverrideColor = Color(0xFFFFEE99),
                    deltaTempC = 0.0
                )
            } else {
                reactions += ReactionEvent(
                    id = "rx_golden_rain",
                    title = "Golden Rain Precipitation",
                    equation = "Pb(NO₃)₂(aq) + 2KI(aq) → PbI₂(s)↓ + 2KNO₃(aq)",
                    observation = "Dense shimmering golden-yellow Lead(II) Iodide platelets precipitate.",
                    precipitateName = "PbI₂ (Golden Crystals)",
                    precipitateColor = Color(0xFFFFD600),
                    solutionOverrideColor = Color(0xFFFFF3B0)
                )
                precipitateColor = Color(0xFFFFD600)
                precipitateLabel = "PbI₂ Golden Crystals"
                precipitateAmount = 0.85f
                solutionOverride = Color(0xFFFFF3B0)
            }
        }

        // Catalytic H2O2 Decomposition
        if (ids.contains("h2o2") && (ids.contains("ki") || ids.contains("mno2") || ids.contains("fecl3"))) {
            val cat = when {
                ids.contains("mno2") -> "MnO₂"
                ids.contains("ki") -> "KI"
                else -> "Fe³⁺"
            }
            reactions += ReactionEvent(
                id = "rx_h2o2_decomp",
                title = "Catalytic Peroxide Decomposition",
                equation = "2H₂O₂(aq) —[$cat]→ 2H₂O(l) + O₂(g)↑",
                observation = "Rapid oxygen gas effervescence and steam plume with strong exothermic heat!",
                gasFormula = "O₂↑",
                deltaTempC = 32.0,
                vaporColor = Color(0xFFE0F7FA),
                vaporLabel = "Warm O₂ / H₂O Steam"
            )
            gasRate = 1.0f
            gasFormula = "O₂"
            vaporColor = Color(0xFFE0F7FA)
            vaporLabel = "Steam + O₂"
            heatDelta += 32.0
        }

        // Alkali / Alkaline Earth Metals + Water/Acid
        if (hasAqueousMedium) {
            if (ids.contains("k_metal")) {
                reactions += ReactionEvent(
                    id = "rx_k_water",
                    title = "Potassium + Water Ignition",
                    equation = "2K(s) + 2H₂O(l) → 2KOH(aq) + H₂(g)↑",
                    observation = "Violent exothermic fizzing; escaping H₂ ignites with a lilac-violet potassium flame!",
                    gasFormula = "H₂↑",
                    deltaTempC = 52.0,
                    sparkColor = Color(0xFFD580FF)
                )
                gasRate = max(gasRate, 0.95f)
                gasFormula = "H₂"
                sparkColor = Color(0xFFD580FF)
                heatDelta += 52.0
            }
            if (ids.contains("na_metal")) {
                reactions += ReactionEvent(
                    id = "rx_na_water",
                    title = "Sodium + Water Reaction",
                    equation = "2Na(s) + 2H₂O(l) → 2NaOH(aq) + H₂(g)↑",
                    observation = "Sodium melts into a silvery sphere skittering on the surface, releasing H₂ gas and golden sparks.",
                    gasFormula = "H₂↑",
                    deltaTempC = 44.0,
                    sparkColor = Color(0xFFFFC400)
                )
                gasRate = max(gasRate, 0.9f)
                gasFormula = "H₂"
                sparkColor = sparkColor ?: Color(0xFFFFC400)
                heatDelta += 44.0
            }
            if (ids.contains("li_metal")) {
                reactions += ReactionEvent(
                    id = "rx_li_water",
                    title = "Lithium + Water Reaction",
                    equation = "2Li(s) + 2H₂O(l) → 2LiOH(aq) + H₂(g)↑",
                    observation = "Lithium fizzes briskly across the water surface releasing hydrogen gas.",
                    gasFormula = "H₂↑",
                    deltaTempC = 25.0,
                    sparkColor = Color(0xFFFF1E56)
                )
                gasRate = max(gasRate, 0.7f)
                gasFormula = gasFormula ?: "H₂"
                heatDelta += 25.0
            }
            if (ids.contains("ca_metal")) {
                reactions += ReactionEvent(
                    id = "rx_ca_water",
                    title = "Calcium + Water Reaction",
                    equation = "Ca(s) + 2H₂O(l) → Ca(OH)₂(s)↓ + H₂(g)↑",
                    observation = "Calcium sinks and bubbles steadily, turning the solution milky white with Ca(OH)₂.",
                    gasFormula = "H₂↑",
                    precipitateName = "Ca(OH)₂",
                    precipitateColor = Color(0xFFF5F5F5),
                    deltaTempC = 18.0
                )
                gasRate = max(gasRate, 0.65f)
                gasFormula = gasFormula ?: "H₂"
                precipitateColor = precipitateColor ?: Color(0xFFF5F5F5)
                precipitateLabel = precipitateLabel ?: "Ca(OH)₂"
                precipitateAmount = max(precipitateAmount, 0.45f)
                heatDelta += 18.0
            }
        }

        // Prussian Blue: FeCl3 + K4[Fe(CN)6]
        if (ids.contains("fecl3") && ids.contains("k4fe_cn6")) {
            reactions += ReactionEvent(
                id = "rx_prussian_blue",
                title = "Prussian Blue Synthesis",
                equation = "4FeCl₃(aq) + 3K₄[Fe(CN)₆](aq) → Fe₄[Fe(CN)₆]₃(s)↓ + 12KCl",
                observation = "Instantaneous deep Prussian Blue coordination polymer precipitate forms!",
                precipitateName = "Fe₄[Fe(CN)₆]₃ (Prussian Blue)",
                precipitateColor = Color(0xFF002D72),
                solutionOverrideColor = Color(0xFF0A47A9)
            )
            precipitateColor = Color(0xFF002D72)
            precipitateLabel = "Prussian Blue"
            precipitateAmount = 0.85f
            solutionOverride = Color(0xFF0A47A9)
        }

        // Blood Red Complex: FeCl3 + KSCN
        if (ids.contains("fecl3") && ids.contains("kscn")) {
            reactions += ReactionEvent(
                id = "rx_ferric_thiocyanate",
                title = "Ferric Thiocyanate Complex",
                equation = "[Fe(H₂O)₆]³⁺ + SCN⁻ ⇌ [Fe(SCN)(H₂O)₅]²⁺ + H₂O",
                observation = "Solution turns intense blood-red due to charge-transfer [Fe(SCN)]²⁺ complex formation.",
                solutionOverrideColor = Color(0xFF8B0000)
            )
            solutionOverride = Color(0xFF9E0B0F)
        }

        // Copper + Ammonia Complex
        if (ids.contains("cuso4") && ids.contains("nh3")) {
            reactions += ReactionEvent(
                id = "rx_cu_ammonia",
                title = "Tetraamminecopper(II) Complex",
                equation = "[Cu(H₂O)₆]²⁺ + 4NH₃ → [Cu(NH₃)₄(H₂O)₂]²⁺ + 4H₂O",
                observation = "Pale blue Cu²⁺ intensifies into a luminous deep royal-sapphire complex.",
                solutionOverrideColor = Color(0xFF1434CB)
            )
            solutionOverride = Color(0xFF1A3BDB)
        } else if (ids.contains("cuso4") && (ids.contains("naoh") || ids.contains("koh"))) {
            if (currentTempC >= 75.0) {
                reactions += ReactionEvent(
                    id = "rx_cuoh2_heat",
                    title = "Thermal Dehydration to CuO",
                    equation = "Cu(OH)₂(s) —[Heat]→ CuO(s)↓ + H₂O(l)",
                    observation = "Blue Copper(II) Hydroxide decomposes upon heating into black Copper(II) Oxide.",
                    precipitateName = "CuO (Black Oxide)",
                    precipitateColor = Color(0xFF1D1F21)
                )
                precipitateColor = Color(0xFF1D1F21)
                precipitateLabel = "CuO (Black)"
                precipitateAmount = 0.65f
            } else {
                reactions += ReactionEvent(
                    id = "rx_cuoh2",
                    title = "Copper(II) Hydroxide Precipitation",
                    equation = "CuSO₄(aq) + 2NaOH(aq) → Cu(OH)₂(s)↓ + Na₂SO₄(aq)",
                    observation = "Thick sky-blue gelatinous Copper(II) Hydroxide precipitate forms.",
                    precipitateName = "Cu(OH)₂",
                    precipitateColor = Color(0xFF00B4D8)
                )
                precipitateColor = Color(0xFF00B4D8)
                precipitateLabel = "Cu(OH)₂"
                precipitateAmount = 0.7f
            }
        }

        // Single Displacement: CuSO4 + Fe or Zn
        if (ids.contains("cuso4") && (ids.contains("fe_filings") || ids.contains("zn_granules"))) {
            val metal = if (ids.contains("zn_granules")) "Zn" else "Fe"
            val prodColor = if (ids.contains("zn_granules")) Color(0xFFD8EFF5) else Color(0xFF88D4AB)
            reactions += ReactionEvent(
                id = "rx_cu_displacement",
                title = "Metal Single Displacement",
                equation = "$metal(s) + CuSO₄(aq) → ${metal}SO₄(aq) + Cu(s)↓",
                observation = "Reddish-brown metallic Copper deposits onto $metal as blue Cu²⁺ fades.",
                precipitateName = "Cu(s) Copper Deposit",
                precipitateColor = Color(0xFFB85D3B),
                solutionOverrideColor = prodColor,
                deltaTempC = 10.0
            )
            precipitateColor = Color(0xFFB85D3B)
            precipitateLabel = "Cu(s) Deposit"
            precipitateAmount = 0.6f
            solutionOverride = prodColor
            heatDelta += 10.0
        }

        // Silver Halides
        if (ids.contains("agno3")) {
            when {
                ids.contains("ki") -> {
                    reactions += ReactionEvent(
                        id = "rx_agi",
                        title = "Silver Iodide Precipitation",
                        equation = "AgNO₃(aq) + KI(aq) → AgI(s)↓ + KNO₃(aq)",
                        observation = "Pale butter-yellow Silver Iodide precipitate settles out.",
                        precipitateName = "AgI",
                        precipitateColor = Color(0xFFFFF176)
                    )
                    precipitateColor = precipitateColor ?: Color(0xFFFFF176)
                    precipitateLabel = precipitateLabel ?: "AgI"
                    precipitateAmount = max(precipitateAmount, 0.7f)
                }
                ids.any { it in chlorideIds } -> {
                    reactions += ReactionEvent(
                        id = "rx_agcl",
                        title = "Silver Chloride Halide Test",
                        equation = "Ag⁺(aq) + Cl⁻(aq) → AgCl(s)↓",
                        observation = "Dense curdy white Silver Chloride precipitate confirms chloride ions!",
                        precipitateName = "AgCl (White Curdy)",
                        precipitateColor = Color(0xFFF8FAFC)
                    )
                    precipitateColor = precipitateColor ?: Color(0xFFF8FAFC)
                    precipitateLabel = precipitateLabel ?: "AgCl (White)"
                    precipitateAmount = max(precipitateAmount, 0.75f)
                }
                ids.contains("cu_turnings") -> {
                    reactions += ReactionEvent(
                        id = "rx_ag_cu",
                        title = "Silver Dendrite Displacement",
                        equation = "Cu(s) + 2AgNO₃(aq) → Cu(NO₃)₂(aq) + 2Ag(s)↓",
                        observation = "Sparkling metallic silver needles grow on copper as solution turns sky-blue.",
                        precipitateName = "Ag(s) Crystals",
                        precipitateColor = Color(0xFFDDE5ED),
                        solutionOverrideColor = Color(0xFF42A5F5)
                    )
                    precipitateColor = Color(0xFFDDE5ED)
                    precipitateLabel = "Ag(s) Crystals"
                    precipitateAmount = 0.6f
                    solutionOverride = Color(0xFF42A5F5)
                }
            }
        }

        // Barium Sulfate
        if (ids.contains("bacl2") && ids.any { it in sulfateIds }) {
            reactions += ReactionEvent(
                id = "rx_baso4",
                title = "Barium Sulfate Precipitation",
                equation = "Ba²⁺(aq) + SO₄²⁻(aq) → BaSO₄(s)↓",
                observation = "Heavy insoluble chalk-white Barium Sulfate settles immediately.",
                precipitateName = "BaSO₄",
                precipitateColor = Color(0xFFFFFFFF)
            )
            precipitateColor = precipitateColor ?: Color(0xFFFFFFFF)
            precipitateLabel = precipitateLabel ?: "BaSO₄"
            precipitateAmount = max(precipitateAmount, 0.8f)
        }

        // Chemical Chameleon: KMnO4 + Base + Glucose
        if (ids.contains("kmno4") && (ids.contains("naoh") || ids.contains("koh")) && ids.contains("glucose")) {
            val stageColor = if (isStirring) Color(0xFF00C853) else Color(0xFF4CAF50)
            reactions += ReactionEvent(
                id = "rx_chameleon",
                title = "Chemical Chameleon Redox",
                equation = "2MnO₄⁻(purple) + 2OH⁻ + e⁻ → 2MnO₄²⁻(green) → MnO₂(brown)",
                observation = "Permanganate Mn(VII) reduces through vivid emerald green Manganate Mn(VI)!",
                solutionOverrideColor = stageColor,
                precipitateName = "MnO₂ trace",
                precipitateColor = Color(0xFF795548)
            )
            solutionOverride = stageColor
        } else if (ids.contains("kmno4") && ids.contains("glycerol")) {
            reactions += ReactionEvent(
                id = "rx_kmno4_glycerol",
                title = "Permanganate + Glycerol Ignition",
                equation = "14KMnO₄ + 4C₃H₅(OH)₃ → 7K₂CO₃ + 7Mn₂O₃ + 5CO₂↑ + 16H₂O↑",
                observation = "Vigorous spontaneous redox exothermic oxidation emitting purple-white sparks and steam!",
                gasFormula = "CO₂↑",
                deltaTempC = 65.0,
                vaporColor = Color(0xFFE1BEE7),
                vaporLabel = "Exothermic Steam",
                sparkColor = Color(0xFFE040FB)
            )
            gasRate = max(gasRate, 0.85f)
            gasFormula = "CO₂"
            vaporColor = Color(0xFFE1BEE7)
            vaporLabel = "Hot Vapor"
            sparkColor = Color(0xFFE040FB)
            heatDelta += 65.0
        } else if (ids.contains("kmno4") && (ids.contains("h2o2") || ids.contains("na2so3")) && ids.any { it in allAcidIds }) {
            reactions += ReactionEvent(
                id = "rx_kmno4_decolorize",
                title = "Permanganate Acid Reduction",
                equation = "2MnO₄⁻ + 5H₂O₂ + 6H⁺ → 2Mn²⁺(colorless) + 5O₂↑ + 8H₂O",
                observation = "Deep purple permanganate instantly decolorizes to pale pink/clear while releasing O₂!",
                gasFormula = "O₂↑",
                solutionOverrideColor = Color(0xFFFCE4EC),
                deltaTempC = 14.0
            )
            solutionOverride = Color(0xFFF8E8EE)
            gasRate = max(gasRate, 0.75f)
            gasFormula = "O₂"
            heatDelta += 14.0
        }

        // Potassium Dichromate Redox
        if (ids.contains("k2cr2o7") && (ids.contains("ethanol") || ids.contains("na2so3")) && ids.any { it in allAcidIds }) {
            reactions += ReactionEvent(
                id = "rx_dichromate_green",
                title = "Dichromate Reduction (Breathalyzer)",
                equation = "Cr₂O₇²⁻(orange) + 3C₂H₅OH + 8H⁺ → 2Cr³⁺(green) + 3CH₃CHO + 7H₂O",
                observation = "Bright orange Cr(VI) reduces to rich emerald-green Cr(III) ions.",
                solutionOverrideColor = Color(0xFF00966C),
                deltaTempC = 12.0
            )
            solutionOverride = Color(0xFF00966C)
            heatDelta += 12.0
        }

        // Starch + Iodine (+ Thiosulfate)
        if (ids.contains("iodine") && ids.contains("starch")) {
            if (ids.contains("na2s2o3")) {
                reactions += ReactionEvent(
                    id = "rx_iodine_thio",
                    title = "Iodine-Thiosulfate Decolorization",
                    equation = "I₂(starch) + 2S₂O₃²⁻ → 2I⁻(colorless) + S₄O₆²⁻",
                    observation = "Sodium Thiosulfate reduces triiodide instantly, turning the blue-black solution crystal clear!",
                    solutionOverrideColor = Color(0xFFEAF6FA)
                )
                solutionOverride = Color(0xFFEAF6FA)
            } else {
                reactions += ReactionEvent(
                    id = "rx_starch_iodine",
                    title = "Starch-Triiodide Complex",
                    equation = "I₃⁻(aq) + Amylose(starch) → [Amylose·I₃⁻] (Blue-Black)",
                    observation = "Intense midnight blue-black helical amylose-iodine complex forms.",
                    solutionOverrideColor = Color(0xFF0D1440)
                )
                solutionOverride = Color(0xFF0D1440)
            }
        } else if (ids.contains("iodine") && ids.contains("na2s2o3")) {
            reactions += ReactionEvent(
                id = "rx_iodine_clear",
                title = "Triiodide Reduction",
                equation = "I₂(aq) + 2Na₂S₂O₃(aq) → 2NaI(aq) + Na₂S₄O₆(aq)",
                observation = "Amber iodine is reduced completely to colorless iodide ions.",
                solutionOverrideColor = Color(0xFFEAF6FA)
            )
            solutionOverride = Color(0xFFEAF6FA)
        }

        // Thiosulfate + Acid -> Colloidal Sulfur
        if (ids.contains("na2s2o3") && (ids.contains("hcl") || ids.contains("h2so4")) && !ids.contains("iodine")) {
            reactions += ReactionEvent(
                id = "rx_sulfur_clock",
                title = "Colloidal Sulfur Precipitation",
                equation = "S₂O₃²⁻(aq) + 2H⁺(aq) → S(s)↓ + SO₂(g)↑ + H₂O(l)",
                observation = "Fine pale-yellow colloidal Sulfur clouds the solution into an opaque milky suspension.",
                precipitateName = "S (Colloidal Sulfur)",
                precipitateColor = Color(0xFFE6EE6B),
                solutionOverrideColor = Color(0xFFEDEFA6)
            )
            precipitateColor = Color(0xFFE6EE6B)
            precipitateLabel = "Sulfur (Colloidal)"
            precipitateAmount = 0.65f
            solutionOverride = Color(0xFFEDEFA6)
        }

        // Sucrose + H2SO4 -> Carbon Snake
        if (ids.contains("sucrose") && ids.contains("h2so4")) {
            reactions += ReactionEvent(
                id = "rx_carbon_snake",
                title = "Sugar Acid Dehydration",
                equation = "C₁₂H₂₂O₁₁(s) + H₂SO₄ → 12C(s) + 11H₂O(g)↑ + SO₂↑",
                observation = "Sucrose dehydrates violently into a steaming porous black carbon column!",
                precipitateName = "C(s) Porous Carbon",
                precipitateColor = Color(0xFF141618),
                solutionOverrideColor = Color(0xFF282018),
                deltaTempC = 55.0,
                vaporColor = Color(0xFFD0D8DC),
                vaporLabel = "Steam & SO₂"
            )
            precipitateColor = Color(0xFF141618)
            precipitateLabel = "Carbon Foam C(s)"
            precipitateAmount = 0.95f
            solutionOverride = Color(0xFF282018)
            vaporColor = Color(0xFFD0D8DC)
            vaporLabel = "Hot Steam"
            heatDelta += 55.0
        }

        // Carbonate + Acid -> CO2 fizzing
        if ((ids.contains("nahco3") || ids.contains("na2co3")) && ids.any { it in allAcidIds }) {
            val isEndo = ids.contains("nahco3") && (ids.contains("ch3cooh") || ids.contains("citric_acid"))
            val dT = if (isEndo) -6.5 else 4.0
            reactions += ReactionEvent(
                id = "rx_carbonate_acid",
                title = "Acid-Carbonate Effervescence",
                equation = "HCO₃⁻(aq) + H⁺(aq) → H₂O(l) + CO₂(g)↑",
                observation = if (isEndo) {
                    "Vigorous CO₂ effervescence accompanied by noticeable endothermic cooling!"
                } else {
                    "Rapid carbon dioxide bubbles effervesce from the solution."
                },
                gasFormula = "CO₂↑",
                deltaTempC = dT
            )
            gasRate = max(gasRate, 0.92f)
            gasFormula = gasFormula ?: "CO₂"
            heatDelta += dT
        }

        // Limewater + Carbonate
        if (ids.contains("caoh2") && (ids.contains("nahco3") || ids.contains("na2co3"))) {
            reactions += ReactionEvent(
                id = "rx_limewater",
                title = "Limewater Carbonate Precipitation",
                equation = "Ca(OH)₂(aq) + CO₃²⁻(aq) → CaCO₃(s)↓ + 2OH⁻(aq)",
                observation = "Clear limewater turns milky white as insoluble Calcium Carbonate precipitates.",
                precipitateName = "CaCO₃ (Chalk)",
                precipitateColor = Color(0xFFFAFAFA)
            )
            precipitateColor = precipitateColor ?: Color(0xFFFAFAFA)
            precipitateLabel = precipitateLabel ?: "CaCO₃"
            precipitateAmount = max(precipitateAmount, 0.7f)
        }

        // Copper + HNO3 -> Brown NO2 gas
        if (ids.contains("cu_turnings") && ids.contains("hno3")) {
            reactions += ReactionEvent(
                id = "rx_cu_hno3",
                title = "Copper Oxidation in Nitric Acid",
                equation = "Cu(s) + 4HNO₃(aq) → Cu(NO₃)₂(aq) + 2NO₂(g)↑ + 2H₂O",
                observation = "Solution turns vibrant emerald-blue while dense reddish-brown NO₂ gas evolves!",
                gasFormula = "NO₂↑",
                solutionOverrideColor = Color(0xFF00A896),
                deltaTempC = 22.0,
                vaporColor = Color(0xFFB34700),
                vaporLabel = "Brown NO₂ Gas"
            )
            solutionOverride = Color(0xFF00A896)
            gasRate = max(gasRate, 0.85f)
            gasFormula = "NO₂"
            vaporColor = Color(0xFFB34700)
            vaporLabel = "NO₂ (Brown Gas)"
            heatDelta += 22.0
        }

        // Reactive metals (Mg, Zn, Fe, Al) + Strong Acid -> H2
        val acidReactiveMetals = listOf("mg_ribbon", "zn_granules", "fe_filings", "al_foil").filter { it in ids }
        if (acidReactiveMetals.isNotEmpty() && ids.any { it in strongAcidIds } && !ids.contains("cuso4")) {
            val metalSym = when (acidReactiveMetals.first()) {
                "mg_ribbon" -> "Mg"
                "zn_granules" -> "Zn"
                "fe_filings" -> "Fe"
                else -> "Al"
            }
            reactions += ReactionEvent(
                id = "rx_metal_acid",
                title = "Metal-Acid Hydrogen Evolution",
                equation = "$metalSym(s) + 2H⁺(aq) → ${metalSym}²⁺(aq) + H₂(g)↑",
                observation = "Brisk streams of Hydrogen bubbles rise off the $metalSym surface with exothermic warming.",
                gasFormula = "H₂↑",
                deltaTempC = 16.0
            )
            gasRate = max(gasRate, 0.8f)
            gasFormula = gasFormula ?: "H₂"
            heatDelta += 16.0
        }

        // Aluminum + Strong Base -> H2
        if (ids.contains("al_foil") && (ids.contains("naoh") || ids.contains("koh"))) {
            reactions += ReactionEvent(
                id = "rx_al_base",
                title = "Amphoteric Aluminum Dissolution",
                equation = "2Al(s) + 2NaOH + 6H₂O → 2Na[Al(OH)₄] + 3H₂(g)↑",
                observation = "Aluminum foil dissolves vigorously in strong alkali, releasing rapid H₂ gas!",
                gasFormula = "H₂↑",
                deltaTempC = 20.0
            )
            gasRate = max(gasRate, 0.85f)
            gasFormula = gasFormula ?: "H₂"
            heatDelta += 20.0
        }

        // Iron(III) + NaOH -> Rust brown Fe(OH)3
        if (ids.contains("fecl3") && (ids.contains("naoh") || ids.contains("koh") || ids.contains("nh3")) && !ids.contains("k4fe_cn6")) {
            reactions += ReactionEvent(
                id = "rx_feoh3",
                title = "Iron(III) Hydroxide Precipitation",
                equation = "Fe³⁺(aq) + 3OH⁻(aq) → Fe(OH)₃(s)↓",
                observation = "Gelatinous rust-brown Iron(III) Hydroxide precipitates out of solution.",
                precipitateName = "Fe(OH)₃ (Rust Brown)",
                precipitateColor = Color(0xFF9E3B16)
            )
            precipitateColor = precipitateColor ?: Color(0xFF9E3B16)
            precipitateLabel = precipitateLabel ?: "Fe(OH)₃"
            precipitateAmount = max(precipitateAmount, 0.7f)
        }

        // Cobalt(II) Chloride Thermochromism
        if (ids.contains("cocl2") && (currentTempC >= 60.0 || ids.contains("hcl"))) {
            reactions += ReactionEvent(
                id = "rx_cocl2_shift",
                title = "Cobalt(II) Chloride Complex Shift",
                equation = "[Co(H₂O)₆]²⁺(pink) + 4Cl⁻ + Heat ⇌ [CoCl₄]²⁻(blue) + 6H₂O",
                observation = "Hydrated pink cobalt shifts into deep cobalt-blue tetrahedral [CoCl₄]²⁻!",
                solutionOverrideColor = Color(0xFF1D4ED8)
            )
            solutionOverride = Color(0xFF1D4ED8)
        }

        // Endothermic / Exothermic salt dissolution
        if (ids.contains("nh4cl") && hasAqueousMedium) {
            reactions += ReactionEvent(
                id = "rx_nh4cl_endo",
                title = "Endothermic Salt Dissolution",
                equation = "NH₄Cl(s) + H₂O + Heat → NH₄⁺(aq) + Cl⁻(aq)",
                observation = "Ammonium Chloride absorbs lattice enthalpy from the water, cooling the vessel rapidly!",
                deltaTempC = -14.0
            )
            heatDelta -= 14.0
        }
        if (ids.contains("cacl2") && hasAqueousMedium) {
            reactions += ReactionEvent(
                id = "rx_cacl2_exo",
                title = "Exothermic Hydration",
                equation = "CaCl₂(s) + H₂O → Ca²⁺(aq) + 2Cl⁻(aq) + Heat",
                observation = "Calcium Chloride releases strong hydration energy, warming the solution.",
                deltaTempC = 18.0
            )
            heatDelta += 18.0
        }

        // Blue Bottle Methylene Blue
        if (ids.contains("methylene_blue") && (ids.contains("naoh") || ids.contains("koh")) && ids.contains("glucose")) {
            if (isStirring) {
                reactions += ReactionEvent(
                    id = "rx_blue_bottle_ox",
                    title = "Blue Bottle Re-oxidation",
                    equation = "Leucomethylene Blue + O₂(dissolved) → Methylene Blue (Blue)",
                    observation = "Stirring dissolves oxygen, re-oxidizing the colorless solution back to vivid cobalt blue!",
                    solutionOverrideColor = Color(0xFF0055FF)
                )
                solutionOverride = Color(0xFF0055FF)
            } else {
                reactions += ReactionEvent(
                    id = "rx_blue_bottle_red",
                    title = "Blue Bottle Reduction",
                    equation = "Methylene Blue + Glucose + OH⁻ → Leucomethylene Blue (Colorless)",
                    observation = "Alkaline glucose reduces Methylene Blue to colorless! Toggle Magnetic Stirrer to turn it blue again.",
                    solutionOverrideColor = Color(0xFFEAF4F8)
                )
                solutionOverride = Color(0xFFEAF4F8)
            }
        }

        // Acid-Base Neutralization
        if (ids.any { it in strongAcidIds } && ids.any { it in strongBaseIds } && reactions.isEmpty()) {
            reactions += ReactionEvent(
                id = "rx_neutralization",
                title = "Exothermic Neutralization",
                equation = "H⁺(aq) + OH⁻(aq) → H₂O(l)  (ΔH = -57.3 kJ/mol)",
                observation = "Acid and base neutralize cleanly with mild exothermic heat release.",
                deltaTempC = 12.0
            )
            heatDelta += 12.0
        }

        // DC Electrolysis
        if (isElectrolysisOn && hasAqueousMedium) {
            when {
                ids.contains("nacl") -> {
                    reactions += ReactionEvent(
                        id = "rx_electrolysis_brine",
                        title = "Chlor-Alkali Brine Electrolysis",
                        equation = "2NaCl(aq) + 2H₂O —[DC]→ H₂(g)↑ + Cl₂(g)↑ + 2NaOH(aq)",
                        observation = "Cathode evolves H₂ & alkaline OH⁻ (turns phenolphthalein pink); anode releases pale-green Cl₂ gas.",
                        gasFormula = "H₂ + Cl₂↑",
                        vaporColor = Color(0xFFC5E1A5),
                        vaporLabel = "Cl₂ Trace"
                    )
                    gasRate = max(gasRate, 0.75f)
                    gasFormula = "H₂/Cl₂"
                    vaporColor = Color(0xFFC5E1A5)
                    vaporLabel = "Cl₂ Gas"
                }
                ids.contains("cuso4") -> {
                    reactions += ReactionEvent(
                        id = "rx_electrolysis_cu",
                        title = "Copper(II) Electroplating",
                        equation = "2Cu²⁺ + 2H₂O —[DC]→ 2Cu(s)↓ + O₂(g)↑ + 4H⁺",
                        observation = "Metallic copper plates onto the cathode while oxygen bubbles rise from the anode.",
                        gasFormula = "O₂↑",
                        precipitateName = "Cu(s) Cathode Plate",
                        precipitateColor = Color(0xFFD2691E)
                    )
                    gasRate = max(gasRate, 0.55f)
                    gasFormula = "O₂"
                    precipitateColor = Color(0xFFD2691E)
                    precipitateLabel = "Cu Electroplate"
                    precipitateAmount = max(precipitateAmount, 0.4f)
                }
                else -> {
                    reactions += ReactionEvent(
                        id = "rx_electrolysis_water",
                        title = "Water Electrolysis",
                        equation = "2H₂O(l) —[9V DC]→ 2H₂(g)↑ + O₂(g)↑",
                        observation = "Hydrogen bubbles evolve at twice the volume of Oxygen at the electrodes.",
                        gasFormula = "H₂ + O₂↑"
                    )
                    gasRate = max(gasRate, 0.65f)
                    gasFormula = "H₂/O₂"
                }
            }
        }

        // --- 3. Boiling / Vapor from temperature ---
        val hasEthanol = ids.contains("ethanol")
        val hasAcetone = ids.contains("acetone")
        val boilingThreshold = when {
            hasAcetone -> 56.0
            hasEthanol -> 78.0
            else -> 98.0
        }
        if (totalLiquidMl > 1.0 && currentTempC >= boilingThreshold) {
            gasRate = max(gasRate, 0.85f)
            gasFormula = gasFormula ?: "Vapor"
            vaporColor = vaporColor ?: Color(0xFFE2F1F8)
            vaporLabel = vaporLabel ?: "Boiling Vapor"
        } else if (totalLiquidMl > 1.0 && currentTempC >= 65.0 && vaporColor == null) {
            vaporColor = Color(0xCCFFFFFF)
            vaporLabel = "Warm Vapor"
        }

        // --- 4. Compute Final Solution Color + Indicator Response ---
        var blendedColor = Color(0xFFBCEBFF)
        var blendedOpacity = 0.25f

        val liquidContents = contents.filter {
            it.chemical.state == MatterState.AQUEOUS || it.chemical.state == MatterState.LIQUID
        }
        if (liquidContents.isNotEmpty()) {
            val totalWeight = liquidContents.sumOf { it.amount }.coerceAtLeast(1.0)
            var r = 0f
            var g = 0f
            var b = 0f
            var op = 0f
            liquidContents.forEach { (chem, amt) ->
                val w = (amt / totalWeight).toFloat()
                r += chem.color.red * w
                g += chem.color.green * w
                b += chem.color.blue * w
                op += chem.opacity * w
            }
            blendedColor = Color(r, g, b)
            blendedOpacity = op.coerceIn(0.22f, 0.88f)
        } else if (unweightedSolidColor != null) {
            blendedColor = unweightedSolidColor!!
            blendedOpacity = 0.9f
        }

        if (solutionOverride != null) {
            blendedColor = solutionOverride
            blendedOpacity = 0.82f
        } else if (hasAqueousMedium) {
            // Apply active pH indicator colors
            val indicatorColor = resolveIndicatorColor(ids, computedPh)
            if (indicatorColor != null) {
                blendedColor = lerp(blendedColor, indicatorColor, 0.82f)
                blendedOpacity = 0.78f
            }
        }

        // --- 5. Flame Test Color ---
        val flameChem = contents.lastOrNull { it.chemical.flameColor != null }?.chemical
        val flameColor = flameChem?.flameColor
        val flameLabel = flameChem?.flameDescription

        // --- 6. Conductivity estimate ---
        val ionicStrength = contents.sumOf { (chem, amt) ->
            when (chem.category) {
                ChemicalCategory.ACIDS, ChemicalCategory.BASES, ChemicalCategory.SALTS -> amt * 240.0
                else -> 5.0
            }
        }.toInt().coerceIn(if (hasAqueousMedium) 12 else 0, 18500)

        return SimulationResult(
            computedPh = computedPh,
            solutionColor = blendedColor,
            solutionOpacity = blendedOpacity,
            totalLiquidMl = totalLiquidMl,
            totalSolidGrams = totalSolidGrams,
            precipitateColor = precipitateColor,
            precipitateLabel = precipitateLabel,
            precipitateAmount = precipitateAmount,
            gasBubbleRate = gasRate,
            gasFormula = gasFormula,
            vaporColor = vaporColor,
            vaporLabel = vaporLabel,
            sparkColor = sparkColor,
            activeReactions = reactions,
            flameTestColor = flameColor,
            flameTestLabel = flameLabel,
            conductivityUsCm = ionicStrength,
            heatDeltaC = heatDelta
        )
    }

    private fun resolveIndicatorColor(ids: Set<String>, ph: Double): Color? {
        if (ids.contains("universal_indicator")) {
            return when {
                ph < 2.5 -> Color(0xFFFF1744)
                ph < 4.5 -> Color(0xFFFF6D00)
                ph < 6.0 -> Color(0xFFFFD600)
                ph < 7.8 -> Color(0xFF00E676)
                ph < 9.5 -> Color(0xFF00B0FF)
                ph < 11.5 -> Color(0xFF2962FF)
                else -> Color(0xFF8E24AA)
            }
        }
        if (ids.contains("phenolphthalein")) {
            return when {
                ph >= 9.5 -> Color(0xFFE91E63)
                ph >= 8.2 -> Color(0xFFF48FB1)
                else -> null
            }
        }
        if (ids.contains("methyl_orange")) {
            return when {
                ph < 3.1 -> Color(0xFFFF1744)
                ph < 4.4 -> Color(0xFFFF9100)
                else -> Color(0xFFFFD600)
            }
        }
        if (ids.contains("bromothymol_blue")) {
            return when {
                ph < 6.0 -> Color(0xFFFFEA00)
                ph <= 7.6 -> Color(0xFF00C853)
                else -> Color(0xFF2979FF)
            }
        }
        if (ids.contains("litmus")) {
            return when {
                ph < 5.0 -> Color(0xFFFF3D57)
                ph <= 8.0 -> Color(0xFF8E24AA)
                else -> Color(0xFF2979FF)
            }
        }
        return null
    }
}
