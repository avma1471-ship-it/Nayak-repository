package com.example.data

import com.example.model.LabMaterial
import com.example.model.MaterialCategory
import com.example.model.ToolAction
import com.example.model.VesselType

object MaterialsCatalog {

    val allMaterials: List<LabMaterial> = listOf(
        // --- GLASSWARE ---
        LabMaterial(
            id = "mat_beaker_250",
            name = "Borosilicate Beaker",
            category = MaterialCategory.GLASSWARE,
            materialSpec = "Borosilicate 3.3 Glass",
            capacityOrRange = "250 mL (±5%)",
            purpose = "General mixing, dissolving solids, heating liquids, and observing precipitates.",
            vesselType = VesselType.BEAKER_250
        ),
        LabMaterial(
            id = "mat_erlenmeyer_250",
            name = "Erlenmeyer Conical Flask",
            category = MaterialCategory.GLASSWARE,
            materialSpec = "Borosilicate 3.3 Glass",
            capacityOrRange = "250 mL",
            purpose = "Swirling solutions without splashing during titrations, redox, and gas-producing reactions.",
            vesselType = VesselType.ERLENMEYER_250
        ),
        LabMaterial(
            id = "mat_test_tube",
            name = "Pyrex Test Tube & Rack",
            category = MaterialCategory.GLASSWARE,
            materialSpec = "Heavy-Wall Borosilicate",
            capacityOrRange = "50 mL (25×150 mm)",
            purpose = "Small-scale qualitative tests, layering liquids, and direct Bunsen flame heating.",
            vesselType = VesselType.TEST_TUBE_50
        ),
        LabMaterial(
            id = "mat_round_bottom",
            name = "Round-Bottom Distillation Flask",
            category = MaterialCategory.GLASSWARE,
            materialSpec = "Borosilicate 3.3 Glass",
            capacityOrRange = "500 mL",
            purpose = "Even heat distribution for boiling, reflux, and thermal decomposition.",
            vesselType = VesselType.ROUND_BOTTOM_500
        ),
        LabMaterial(
            id = "mat_grad_cylinder",
            name = "Graduated Cylinder",
            category = MaterialCategory.GLASSWARE,
            materialSpec = "Class A Borosilicate",
            capacityOrRange = "100 mL (±0.5 mL)",
            purpose = "Accurate volumetric liquid measurement and foam column visualization.",
            vesselType = VesselType.GRADUATED_CYLINDER_100
        ),
        LabMaterial(
            id = "mat_volumetric_flask",
            name = "Volumetric Flask",
            category = MaterialCategory.GLASSWARE,
            materialSpec = "Class A Calibrated Glass",
            capacityOrRange = "250 mL (±0.12 mL)",
            purpose = "Preparing exact molarity standard solutions at 20°C.",
            vesselType = VesselType.VOLUMETRIC_FLASK_250
        ),
        LabMaterial(
            id = "mat_burette",
            name = "Titration Burette & Stopcock",
            category = MaterialCategory.GLASSWARE,
            materialSpec = "PTFE Stopcock Glass",
            capacityOrRange = "50.00 mL (±0.05 mL)",
            purpose = "Dropwise precision titration delivery of acids or bases into an Erlenmeyer flask."
        ),
        LabMaterial(
            id = "mat_watch_glass",
            name = "Watch Glass & Petri Dish",
            category = MaterialCategory.GLASSWARE,
            materialSpec = "Tempered Soda-Lime Glass",
            capacityOrRange = "100 mm Ø",
            purpose = "Covering beakers, holding solid samples, and evaporating small droplets."
        ),

        // --- PORCELAIN & HEAT ---
        LabMaterial(
            id = "mat_crucible",
            name = "Porcelain Crucible",
            category = MaterialCategory.PORCELAIN,
            materialSpec = "Glazed Alumina Porcelain",
            capacityOrRange = "50 mL (max 1150°C)",
            purpose = "High-temperature roasting, metal combustion, and ignition tests.",
            vesselType = VesselType.CRUCIBLE_50
        ),
        LabMaterial(
            id = "mat_evap_dish",
            name = "Evaporating Dish",
            category = MaterialCategory.PORCELAIN,
            materialSpec = "Glazed Chemical Porcelain",
            capacityOrRange = "100 mL",
            purpose = "Concentrating aqueous solutions and crystallizing dissolved salts.",
            vesselType = VesselType.EVAPORATING_DISH_100
        ),
        LabMaterial(
            id = "mat_mortar_pestle",
            name = "Agate Mortar & Pestle",
            category = MaterialCategory.PORCELAIN,
            materialSpec = "Unglazed Ceramic / Agate",
            capacityOrRange = "120 mL",
            purpose = "Grinding crystalline solids into fine powders to increase reaction surface area."
        ),

        // --- HEATING & COOLING ---
        LabMaterial(
            id = "mat_bunsen_burner",
            name = "Bunsen Burner",
            category = MaterialCategory.HEATING_COOLING,
            materialSpec = "Brass Barrel & Air Collar",
            capacityOrRange = "Up to 1,500°C Flame",
            purpose = "Direct open-flame heating, boiling, thermal decomposition, and atomic flame tests.",
            toolAction = ToolAction.TOGGLE_BURNER
        ),
        LabMaterial(
            id = "mat_mag_stirrer",
            name = "Magnetic Stirrer & PTFE Stir Bar",
            category = MaterialCategory.HEATING_COOLING,
            materialSpec = "PTFE Capsule + Ceramic Plate",
            capacityOrRange = "100 – 1,500 RPM",
            purpose = "Continuous vortex mixing to accelerate dissolution, neutralization, and redox kinetics.",
            toolAction = ToolAction.TOGGLE_STIRRER
        ),
        LabMaterial(
            id = "mat_ice_bath",
            name = "Ice-Water Cooling Bath",
            category = MaterialCategory.HEATING_COOLING,
            materialSpec = "Insulated Dewar Basin",
            capacityOrRange = "0°C – 4°C",
            purpose = "Chilling vessels to moderate exothermic reactions and recrystallize PbI₂ Golden Rain.",
            toolAction = ToolAction.TOGGLE_ICE_BATH
        ),
        LabMaterial(
            id = "mat_tripod_gauze",
            name = "Tripod Stand & Ceramic Gauze",
            category = MaterialCategory.HEATING_COOLING,
            materialSpec = "Steel Tripod + Nichrome Mesh",
            capacityOrRange = "Supports up to 2 kg",
            purpose = "Supports beakers and flasks safely above a Bunsen burner while diffusing heat."
        ),

        // --- ANALYTICAL & PROBES ---
        LabMaterial(
            id = "mat_ph_meter",
            name = "Digital pH Meter & Glass Electrode",
            category = MaterialCategory.MEASURING,
            materialSpec = "Ag/AgCl Reference Probe",
            capacityOrRange = "pH 0.00 – 14.00 (±0.01)",
            purpose = "Continuous real-time hydronium ion activity measurement on the workbench."
        ),
        LabMaterial(
            id = "mat_thermometer",
            name = "Digital Thermocouple Probe",
            category = MaterialCategory.MEASURING,
            materialSpec = "Stainless K-Type Probe",
            capacityOrRange = "-50°C to +400°C",
            purpose = "Tracks endothermic cooling and exothermic enthalpy spikes in real time."
        ),
        LabMaterial(
            id = "mat_ph_strips",
            name = "Universal pH Indicator Strips",
            category = MaterialCategory.MEASURING,
            materialSpec = "Cellulose Indicator Paper",
            capacityOrRange = "pH 1 – 14 Color Scale",
            purpose = "Dip into any mixture for instant visual litmus/universal color verification.",
            toolAction = ToolAction.DIP_PH_STRIP
        ),
        LabMaterial(
            id = "mat_electrolysis_cell",
            name = "DC Electrolysis Cell & Pt Electrodes",
            category = MaterialCategory.MEASURING,
            materialSpec = "Platinum-Graphite Pair (9V DC)",
            capacityOrRange = "0 – 12V DC / 2A",
            purpose = "Splits water into H₂/O₂, electrolyzes brine into Cl₂/NaOH, and electroplates copper.",
            toolAction = ToolAction.TOGGLE_ELECTROLYSIS
        ),
        LabMaterial(
            id = "mat_analytical_balance",
            name = "Analytical Balance",
            category = MaterialCategory.MEASURING,
            materialSpec = "Draft-Shielded Load Cell",
            capacityOrRange = "220 g (±0.001 g)",
            purpose = "Precision mass weighing of solid reagents, salts, and metal samples."
        ),

        // --- HANDLING & APPARATUS ---
        LabMaterial(
            id = "mat_flame_loop",
            name = "Nichrome Flame Test Wire Loop",
            category = MaterialCategory.TOOLS,
            materialSpec = "Nickel-Chromium Alloy + Glass Handle",
            capacityOrRange = "High-Temp Flame Probe",
            purpose = "Samples metal cations in solution and reveals emission spectra in the Bunsen flame.",
            toolAction = ToolAction.FLAME_TEST_LOOP
        ),
        LabMaterial(
            id = "mat_pipette",
            name = "Graduated Pasteur Pipette",
            category = MaterialCategory.TOOLS,
            materialSpec = "Borosilicate / Silicone Bulb",
            capacityOrRange = "1 mL / 5 mL / 25 mL steps",
            purpose = "Controlled reagent addition from dropwise titration to bulk solvent transfer."
        ),
        LabMaterial(
            id = "mat_stir_rod",
            name = "Borosilicate Glass Stirring Rod",
            category = MaterialCategory.TOOLS,
            materialSpec = "6 mm Solid Flint Glass",
            capacityOrRange = "200 mm Length",
            purpose = "Manual agitation and guiding decantation without scratching glassware."
        ),
        LabMaterial(
            id = "mat_tongs",
            name = "Stainless Crucible Tongs",
            category = MaterialCategory.TOOLS,
            materialSpec = "Serrated 304 Stainless Steel",
            capacityOrRange = "250 mm Reach",
            purpose = "Safe handling of hot crucibles, evaporating dishes, and burning magnesium ribbon."
        ),
        LabMaterial(
            id = "mat_funnel",
            name = "Buchner Filter Funnel & Paper",
            category = MaterialCategory.TOOLS,
            materialSpec = "Porcelain + Whatman No.1",
            capacityOrRange = "11 μm Pore Retention",
            purpose = "Separating solid precipitates (AgCl, BaSO₄, PbI₂) from supernatant liquid."
        ),
        LabMaterial(
            id = "mat_wash_bottle",
            name = "Distilled Water Wash Bottle",
            category = MaterialCategory.TOOLS,
            materialSpec = "LDPE Nozzle Bottle",
            capacityOrRange = "500 mL",
            purpose = "Rinses vessels clean between experiments so no residual ions contaminate tests.",
            toolAction = ToolAction.RINSE_VESSEL
        )
    )
}
