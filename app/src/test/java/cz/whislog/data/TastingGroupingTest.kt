package cz.whislog.data

import cz.whislog.normalizedAbvKey
import cz.whislog.normalizedAgeStatementKey
import org.junit.Assert.assertEquals
import org.junit.Test

class TastingGroupingTest {
    @Test
    fun normalizesEquivalentNumericAgeStatements() {
        assertEquals("years:12", normalizedAgeStatementKey("12"))
        assertEquals("years:12", normalizedAgeStatementKey("12 years"))
        assertEquals("years:12", normalizedAgeStatementKey("12 YRS old"))
    }

    @Test
    fun keepsNasAndUnknownAgeInSeparateGroups() {
        assertEquals("label:nas", normalizedAgeStatementKey(" NAS "))
        assertEquals("unknown", normalizedAgeStatementKey(" "))
    }

    @Test
    fun normalizesAbvPercentagesAndDecimalSeparators() {
        assertEquals("percent:46", normalizedAbvKey("46% ABV"))
        assertEquals("percent:46", normalizedAbvKey("46,0 % vol."))
        assertEquals("percent:46.25", normalizedAbvKey("46.25%"))
    }

    @Test
    fun keepsUnknownAndNonNumericAbvInSeparateGroups() {
        assertEquals("unknown", normalizedAbvKey(""))
        assertEquals("label:cask strength", normalizedAbvKey(" Cask   Strength "))
    }
}
