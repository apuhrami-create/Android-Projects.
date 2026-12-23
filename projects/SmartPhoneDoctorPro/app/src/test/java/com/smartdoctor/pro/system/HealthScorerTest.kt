package com.smartdoctor.pro.system

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthScorerTest {
    @Test fun perfectInputsGiveOneHundred() {
        assertEquals(100, HealthScorer.calculate(HealthInputs(80, true, 0)).score)
    }

    @Test fun deductionsAreApplied() {
        assertEquals(30, HealthScorer.calculate(HealthInputs(0, false, 1)).score)
    }

    @Test fun scoreNeverFallsBelowTen() {
        val result = HealthScorer.calculate(HealthInputs(0, false, 100))
        assertTrue(result.score >= 10)
    }
}
