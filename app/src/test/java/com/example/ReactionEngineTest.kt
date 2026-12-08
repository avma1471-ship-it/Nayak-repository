package com.example

import com.example.data.ChemicalCatalog
import com.example.engine.ReactionEngine
import com.example.model.VesselContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReactionEngineTest {

    @Test
    fun goldenRainPrecipitatesAtRoomTempAndDissolvesWhenHot() {
        val pb = ChemicalCatalog.findById("pbno3_2")!!
        val ki = ChemicalCatalog.findById("ki")!!
        val contents = listOf(VesselContent(pb, 15.0), VesselContent(ki, 15.0))

        val coldResult = ReactionEngine.simulate(contents, 22.0, false, false, false)
        assertTrue(coldResult.activeReactions.any { it.id == "rx_golden_rain" })
        assertNotNull(coldResult.precipitateColor)

        val hotResult = ReactionEngine.simulate(contents, 85.0, false, false, true)
        assertTrue(hotResult.activeReactions.any { it.id == "rx_golden_rain_dissolve" })
        assertNull(hotResult.precipitateColor)
    }

    @Test
    fun acidBaseNeutralizationAndPhenolphthaleinShift() {
        val hcl = ChemicalCatalog.findById("hcl")!!
        val naoh = ChemicalCatalog.findById("naoh")!!
        val phen = ChemicalCatalog.findById("phenolphthalein")!!

        val acidState = ReactionEngine.simulate(
            listOf(VesselContent(hcl, 15.0), VesselContent(phen, 2.0)),
            22.0, false, false, false
        )
        assertTrue(acidState.computedPh < 2.0)

        val alkalineState = ReactionEngine.simulate(
            listOf(VesselContent(hcl, 10.0), VesselContent(naoh, 25.0), VesselContent(phen, 2.0)),
            22.0, false, false, false
        )
        assertTrue(alkalineState.computedPh > 10.0)
        assertTrue(alkalineState.solutionColor.red > 0.75f)
        assertTrue(alkalineState.solutionColor.blue > 0.35f)
    }

    @Test
    fun brineElectrolysisRaisesPhAndProducesGas() {
        val nacl = ChemicalCatalog.findById("nacl")!!
        val result = ReactionEngine.simulate(
            listOf(VesselContent(nacl, 25.0)),
            22.0, false, isElectrolysisOn = true, isBurnerOn = false
        )
        assertTrue(result.activeReactions.any { it.id == "rx_electrolysis_brine" })
        assertTrue(result.gasBubbleRate > 0.5f)
        assertTrue(result.computedPh > 10.0)
    }
}
