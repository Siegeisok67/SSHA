package dev.ssha.hotm

import com.google.gson.GsonBuilder
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SessionStatsPersistenceTest {
    @Test
    fun `session stats survive a JSON round trip and restore into the trackers`() {
        val settings = AddonSettingsData(
            commissionsCompleted = 3L,
            commissionActiveMillis = 120_000L,
            commissionWork = 1.5,
            hotmXpObserved = 4_500L,
            hotmXpMeasuredMillis = 60_000L,
        )
        val gson = GsonBuilder().create()
        val restored = gson.fromJson(gson.toJson(settings), AddonSettingsData::class.java)

        val rate = CommissionRateTracker()
        rate.restore(restored.commissionsCompleted, restored.commissionActiveMillis, restored.commissionWork)
        assertEquals(3L, rate.completed)
        assertEquals(120_000L, rate.activeMillis)
        assertEquals(1.5, rate.observedWork, 0.0001)
        assertEquals(90.0, rate.perHour()!!, 0.0001)

        val xp = HotmXpRateTracker()
        xp.restore(restored.hotmXpObserved, restored.hotmXpMeasuredMillis)
        assertEquals(4_500L, xp.observedXp)
        assertEquals(60_000L, xp.measurementMillis)
        assertTrue(xp.hasObservedXp)
        assertEquals(270_000.0, xp.average(false)!!, 0.0001)
    }

    @Test
    fun `saved powder and grinding totals restore after a JSON round trip`() {
        val powder = MithrilPowderTracker()
        powder.gainPowder(1_000L, 0L, duringEvent = true)
        val settings = AddonSettingsData()
        settings.savedTrackers["Apple"] = powder.saved().toMutableMap()
        val gson = GsonBuilder().create()
        val restored = gson.fromJson(gson.toJson(settings), AddonSettingsData::class.java)

        val fresh = MithrilPowderTracker()
        fresh.restore(restored.savedTrackers.getValue("Apple"))
        assertEquals(1_000L, fresh.powder)
        assertEquals(1_000L, fresh.powderDuringEvents)

        val grinding = GrindingTracker(GrindingMaterial.GOLD)
        grinding.restore(5_120L, 60_000L)
        assertEquals(5_120L, grinding.totalRaw)
        assertEquals(60_000L, grinding.activeMillis)
    }

    @Test
    fun `powder drops mining drops and pending rewards survive a JSON round trip`() {
        val powder = MithrilPowderTracker()
        powder.inventory("PREHISTORIC_EGG", 2L, 0L, eventDrop = true)
        powder.inventory("ROUGH_RUBY_GEM", 5L, 0L, eventDrop = false)
        powder.eventDrop("CONTROL_SWITCH", 3L, 0L)
        val settings = AddonSettingsData()
        settings.savedTrackers["Apple"] = powder.saved().toMutableMap()
        val gson = GsonBuilder().create()
        val restored = gson.fromJson(gson.toJson(settings), AddonSettingsData::class.java)

        val fresh = MithrilPowderTracker()
        fresh.restore(restored.savedTrackers.getValue("Apple"))
        val valuation = fresh.valuation { id ->
            when (id) {
                "PREHISTORIC_EGG" -> 100.0
                "ROUGH_RUBY_GEM" -> 10.0
                "CONTROL_SWITCH" -> 1_000.0
                else -> null
            }
        }
        assertEquals(200.0 + 50.0 + 3_000.0, valuation.coins, 0.0001)
        assertTrue(valuation.missing.isEmpty())
    }

    @Test
    fun `hotm session resets only on an actual profile switch`() {
        assertFalse(GrindingIntegration.shouldResetHotmSession(null, "Apple"))
        assertFalse(GrindingIntegration.shouldResetHotmSession("Apple", "Apple"))
        assertTrue(GrindingIntegration.shouldResetHotmSession("Apple", "Banana"))
    }
}
