package com.example.data

import com.example.model.ExperimentStep
import com.example.model.GuidedExperiment
import com.example.model.ToolAction
import com.example.model.VesselType

object ExperimentsCatalog {

    val allExperiments: List<GuidedExperiment> = listOf(
        GuidedExperiment(
            id = "exp_golden_rain",
            title = "Golden Rain Crystallization",
            category = "Precipitation & Solubility",
            difficulty = "Intermediate",
            recommendedVessel = VesselType.ERLENMEYER_250,
            summary = "Precipitate bright yellow Lead(II) Iodide, dissolve it by heating, then chill to watch shimmering golden crystals rain down.",
            equation = "Pb(NO₃)₂(aq) + 2KI(aq) → PbI₂(s)↓ + 2KNO₃(aq)",
            steps = listOf(
                ExperimentStep("Add Lead(II) Nitrate Pb(NO₃)₂ to the flask", requiredChemicalId = "pbno3_2"),
                ExperimentStep("Add Potassium Iodide KI to form bright yellow PbI₂", requiredChemicalId = "ki"),
                ExperimentStep("Turn on the Bunsen Burner to dissolve the precipitate (> 80°C)", requiredToolAction = ToolAction.TOGGLE_BURNER, minTempC = 75.0),
                ExperimentStep("Switch to the Ice Bath to recrystallize Golden Rain", requiredToolAction = ToolAction.TOGGLE_ICE_BATH)
            ),
            scienceNote = "PbI₂ has low solubility at 20°C (0.075 g/100 mL) but rises dramatically near 100°C, allowing slow cooling to grow hexagonal gold platelets."
        ),
        GuidedExperiment(
            id = "exp_elephants_toothpaste",
            title = "Catalytic Peroxide Decomposition",
            category = "Catalysis & Kinetics",
            difficulty = "Beginner",
            recommendedVessel = VesselType.GRADUATED_CYLINDER_100,
            summary = "Decompose concentrated Hydrogen Peroxide rapidly using Potassium Iodide or MnO₂ catalyst to unleash oxygen gas and heat.",
            equation = "2H₂O₂(aq) —[KI / MnO₂]→ 2H₂O(l) + O₂(g)↑ + Heat",
            steps = listOf(
                ExperimentStep("Pour Hydrogen Peroxide (30%) into the Graduated Cylinder", requiredChemicalId = "h2o2"),
                ExperimentStep("Add Potassium Iodide KI (or MnO₂) catalyst", requiredChemicalId = "ki"),
                ExperimentStep("Observe vigorous O₂ gas evolution and exothermic temperature rise")
            ),
            scienceNote = "Iodide ions (I⁻) lower the activation energy by forming an intermediate hypoiodite ion (IO⁻), speeding up O₂ release thousands of times."
        ),
        GuidedExperiment(
            id = "exp_titration",
            title = "Acid-Base Phenolphthalein Titration",
            category = "Acid-Base Chemistry",
            difficulty = "Beginner",
            recommendedVessel = VesselType.ERLENMEYER_250,
            summary = "Use Phenolphthalein indicator to track exact neutralization of Hydrochloric Acid with Sodium Hydroxide.",
            equation = "HCl(aq) + NaOH(aq) → NaCl(aq) + H₂O(l)  (ΔH = -57.3 kJ/mol)",
            steps = listOf(
                ExperimentStep("Add Hydrochloric Acid HCl to the flask", requiredChemicalId = "hcl"),
                ExperimentStep("Add Phenolphthalein indicator (remains colorless in acid)", requiredChemicalId = "phenolphthalein"),
                ExperimentStep("Add Sodium Hydroxide NaOH until pH > 8.2 turns fuchsia", requiredChemicalId = "naoh"),
                ExperimentStep("Dip a pH Indicator Strip to confirm alkaline endpoint", requiredToolAction = ToolAction.DIP_PH_STRIP)
            ),
            scienceNote = "Strong acid + strong base neutralization always releases 57.3 kJ per mole of water formed, shifting phenolphthalein from colorless to magenta above pH 8.2."
        ),
        GuidedExperiment(
            id = "exp_sodium_water",
            title = "Alkali Metal + Water Reaction",
            category = "Alkali Metals",
            difficulty = "Intermediate",
            recommendedVessel = VesselType.BEAKER_250,
            summary = "Drop reactive Sodium metal into distilled water with Phenolphthalein to observe hydrogen ignition and alkali formation.",
            equation = "2Na(s) + 2H₂O(l) → 2NaOH(aq) + H₂(g)↑ + Heat",
            steps = listOf(
                ExperimentStep("Fill the Beaker with Distilled Water H₂O", requiredChemicalId = "h2o"),
                ExperimentStep("Add Phenolphthalein indicator", requiredChemicalId = "phenolphthalein"),
                ExperimentStep("Drop Sodium Metal Na(s) into the water", requiredChemicalId = "na_metal")
            ),
            scienceNote = "Sodium's valence 3s¹ electron is lost rapidly to water, producing H₂ gas, enough heat to melt sodium, and OH⁻ ions that turn phenolphthalein bright pink."
        ),
        GuidedExperiment(
            id = "exp_prussian_blue",
            title = "Prussian Blue Pigment Synthesis",
            category = "Coordination Chemistry",
            difficulty = "Beginner",
            recommendedVessel = VesselType.BEAKER_250,
            summary = "Synthesize the iconic deep Prussian Blue coordination polymer from Iron(III) Chloride and Potassium Ferrocyanide.",
            equation = "4FeCl₃(aq) + 3K₄[Fe(CN)₆](aq) → Fe₄[Fe(CN)₆]₃(s)↓ + 12KCl(aq)",
            steps = listOf(
                ExperimentStep("Add amber Iron(III) Chloride FeCl₃", requiredChemicalId = "fecl3"),
                ExperimentStep("Add Potassium Ferrocyanide K₄[Fe(CN)₆]", requiredChemicalId = "k4fe_cn6"),
                ExperimentStep("Toggle Magnetic Stirrer to disperse the intense pigment", requiredToolAction = ToolAction.TOGGLE_STIRRER)
            ),
            scienceNote = "Discovered in 1706, Prussian Blue gets its intense color from intervalence charge transfer between Fe(II) and Fe(III) centers bridged by cyanide ligands."
        ),
        GuidedExperiment(
            id = "exp_blood_red",
            title = "Ferric Thiocyanate Blood-Red Complex",
            category = "Equilibrium & Complexes",
            difficulty = "Beginner",
            recommendedVessel = VesselType.TEST_TUBE_50,
            summary = "Form the dramatic deep crimson iron(III) thiocyanate coordination complex used in forensic and analytical chemistry.",
            equation = "[Fe(H₂O)₆]³⁺ + SCN⁻ ⇌ [Fe(SCN)(H₂O)₅]²⁺(aq) + H₂O",
            steps = listOf(
                ExperimentStep("Add Iron(III) Chloride FeCl₃ to the Test Tube", requiredChemicalId = "fecl3"),
                ExperimentStep("Add Potassium Thiocyanate KSCN", requiredChemicalId = "kscn")
            ),
            scienceNote = "Even trace amounts of Fe³⁺ form a vivid blood-red ligand-to-metal charge transfer complex with thiocyanate ions."
        ),
        GuidedExperiment(
            id = "exp_chameleon",
            title = "Chemical Chameleon Redox Cascade",
            category = "Redox & Oxidation States",
            difficulty = "Intermediate",
            recommendedVessel = VesselType.ERLENMEYER_250,
            summary = "Reduce purple Permanganate (Mn⁷⁺) in alkaline sugar solution through emerald green Manganate (Mn⁶⁺) to brown MnO₂.",
            equation = "2MnO₄⁻(purple) + 2OH⁻ + e⁻ → 2MnO₄²⁻(green) → MnO₂(brown)",
            steps = listOf(
                ExperimentStep("Add Sodium Hydroxide NaOH to make an alkaline medium", requiredChemicalId = "naoh"),
                ExperimentStep("Add D-Glucose reducing sugar", requiredChemicalId = "glucose"),
                ExperimentStep("Add Potassium Permanganate KMnO₄", requiredChemicalId = "kmno4"),
                ExperimentStep("Stir to observe the Mn(VII) → Mn(VI) → Mn(IV) color shift", requiredToolAction = ToolAction.TOGGLE_STIRRER)
            ),
            scienceNote = "Manganese displays vivid colors across its oxidation states: +7 violet (MnO₄⁻), +6 emerald green (MnO₄²⁻), and +4 yellow-brown (MnO₂)."
        ),
        GuidedExperiment(
            id = "exp_copper_ammonia",
            title = "Tetraamminecopper(II) Royal Complex",
            category = "Coordination Chemistry",
            difficulty = "Beginner",
            recommendedVessel = VesselType.BEAKER_250,
            summary = "Transform pale-blue copper sulfate into a deep sapphire-royal blue ammonia coordination complex.",
            equation = "[Cu(H₂O)₆]²⁺ + 4NH₃ → [Cu(NH₃)₄(H₂O)₂]²⁺(aq) + 4H₂O",
            steps = listOf(
                ExperimentStep("Pour Copper(II) Sulfate CuSO₄ into the Beaker", requiredChemicalId = "cuso4"),
                ExperimentStep("Add Ammonia Solution NH₃·H₂O", requiredChemicalId = "nh3"),
                ExperimentStep("Stir gently to complete ligand exchange", requiredToolAction = ToolAction.TOGGLE_STIRRER)
            ),
            scienceNote = "Strong-field NH₃ ligands replace weaker H₂O ligands around Cu²⁺, increasing d-orbital splitting and shifting absorption into deeper blue-violet."
        ),
        GuidedExperiment(
            id = "exp_flame_spectroscopy",
            title = "Atomic Emission Flame Spectroscopy",
            category = "Spectroscopy & Quantum",
            difficulty = "Beginner",
            recommendedVessel = VesselType.CRUCIBLE_50,
            summary = "Excite metal cations in a hot Bunsen flame using the Nichrome loop to reveal characteristic atomic emission colors.",
            equation = "M⁺ + Δ(heat) → M⁺* → M⁺ + hν (Characteristic λ)",
            steps = listOf(
                ExperimentStep("Add Strontium Chloride SrCl₂ (Scarlet), Copper Sulfate (Green), or Potassium Chloride/KI (Lilac)", requiredChemicalId = "srcl2"),
                ExperimentStep("Ignite the Bunsen Burner", requiredToolAction = ToolAction.TOGGLE_BURNER),
                ExperimentStep("Insert the Nichrome Flame Test Loop to inspect the spectrum", requiredToolAction = ToolAction.FLAME_TEST_LOOP)
            ),
            scienceNote = "Thermal energy promotes valence electrons to excited orbitals; when they fall back to ground state, photons of exact element-specific wavelengths emit."
        ),
        GuidedExperiment(
            id = "exp_electrolysis_brine",
            title = "Brine Electrolysis (Chlor-Alkali Cell)",
            category = "Electrochemistry",
            difficulty = "Advanced",
            recommendedVessel = VesselType.BEAKER_250,
            summary = "Pass DC electric current through concentrated NaCl brine with Phenolphthalein to generate H₂, Cl₂, and NaOH.",
            equation = "2NaCl(aq) + 2H₂O(l) —[DC]→ Cl₂(g)↑ + H₂(g)↑ + 2NaOH(aq)",
            steps = listOf(
                ExperimentStep("Pour Sodium Chloride Brine NaCl into the Beaker", requiredChemicalId = "nacl"),
                ExperimentStep("Add Phenolphthalein to detect cathode OH⁻ production", requiredChemicalId = "phenolphthalein"),
                ExperimentStep("Turn on DC Electrolysis Electrodes", requiredToolAction = ToolAction.TOGGLE_ELECTROLYSIS)
            ),
            scienceNote = "Water reduces to H₂ gas and OH⁻ ions at the cathode (turning phenolphthalein magenta), while chloride oxidizes to pale-green Cl₂ gas at the anode."
        ),
        GuidedExperiment(
            id = "exp_iodine_clock",
            title = "Starch-Iodine Redox Decolorization",
            category = "Analytical Redox",
            difficulty = "Beginner",
            recommendedVessel = VesselType.ERLENMEYER_250,
            summary = "Create an intense blue-black starch-triiodide complex, then instantly erase the color using Sodium Thiosulfate.",
            equation = "I₂(starch, blue-black) + 2S₂O₃²⁻ → 2I⁻(colorless) + S₄O₆²⁻",
            steps = listOf(
                ExperimentStep("Add Starch Indicator to the flask", requiredChemicalId = "starch"),
                ExperimentStep("Add Iodine Solution to form the midnight-blue complex", requiredChemicalId = "iodine"),
                ExperimentStep("Add Sodium Thiosulfate Na₂S₂O₃ to reduce I₂ back to colorless I⁻", requiredChemicalId = "na2s2o3")
            ),
            scienceNote = "Triiodide (I₃⁻) slips inside the helical amylose starch polymer; thiosulfate reduces it to iodide, breaking the charge-transfer complex."
        ),
        GuidedExperiment(
            id = "exp_carbon_snake",
            title = "Acid Sugar Dehydration (Carbon Snake)",
            category = "Thermochemistry",
            difficulty = "Intermediate",
            recommendedVessel = VesselType.BEAKER_250,
            summary = "Dehydrate crystalline sucrose using concentrated Sulfuric Acid into a steaming porous black carbon foam.",
            equation = "C₁₂H₂₂O₁₁(s) + H₂SO₄(l) → 12C(s) + 11H₂O(g)↑ + SO₂↑",
            steps = listOf(
                ExperimentStep("Add Sucrose crystals into the Beaker", requiredChemicalId = "sucrose"),
                ExperimentStep("Pour Sulfuric Acid H₂SO₄ onto the sugar", requiredChemicalId = "h2so4")
            ),
            scienceNote = "Sulfuric acid strips H and O from sucrose in a 2:1 water ratio, leaving elemental carbon inflated by hot steam and sulfur dioxide vapor."
        ),
        GuidedExperiment(
            id = "exp_silver_halide",
            title = "Silver Chloride Halide Precipitation",
            category = "Qualitative Analysis",
            difficulty = "Beginner",
            recommendedVessel = VesselType.TEST_TUBE_50,
            summary = "Test for aqueous chloride ions using Silver Nitrate to yield a classic curdy white AgCl precipitate.",
            equation = "Ag⁺(aq) + Cl⁻(aq) → AgCl(s)↓",
            steps = listOf(
                ExperimentStep("Add Sodium Chloride NaCl solution", requiredChemicalId = "nacl"),
                ExperimentStep("Add Silver Nitrate AgNO₃ to precipitate white AgCl", requiredChemicalId = "agno3")
            ),
            scienceNote = "Silver chloride has an extremely low Ksp (1.77 × 10⁻¹⁰), making AgNO₃ the gold-standard analytical test for halides."
        ),
        GuidedExperiment(
            id = "exp_vinegar_volcano",
            title = "Endothermic Acid-Bicarbonate Effervescence",
            category = "Acid-Base & Gases",
            difficulty = "Beginner",
            recommendedVessel = VesselType.ERLENMEYER_250,
            summary = "Combine Sodium Bicarbonate with Acetic Acid to generate rapid CO₂ fizzing while feeling the vessel temperature drop.",
            equation = "NaHCO₃(s) + CH₃COOH(aq) → CH₃COONa(aq) + H₂O(l) + CO₂(g)↑",
            steps = listOf(
                ExperimentStep("Add Sodium Bicarbonate NaHCO₃ powder", requiredChemicalId = "nahco3"),
                ExperimentStep("Pour Acetic Acid CH₃COOH to trigger CO₂ evolution", requiredChemicalId = "ch3cooh")
            ),
            scienceNote = "Unlike most neutralizations, reacting solid bicarbonate with acetic acid absorbs thermal energy from the water, dropping the solution temperature!"
        )
    )
}
