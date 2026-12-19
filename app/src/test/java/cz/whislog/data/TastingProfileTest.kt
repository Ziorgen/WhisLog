package cz.whislog.data

import org.junit.Assert.assertEquals
import org.junit.Test

class TastingProfileTest {
    @Test
    fun keepsLegacyTagsWhenTheAromaSelectionWasNotEdited() {
        val tags = listOf("peat", "citrus")

        assertEquals(
            tags,
            persistedFlavorTags(
                existingTags = tags,
                originalProfile = emptyMap(),
                currentProfile = emptyMap(),
                aromaSelectionChanged = false
            )
        )
    }

    @Test
    fun removesDeselectedTagsFromProfileBackedEntries() {
        assertEquals(
            listOf("pear"),
            persistedFlavorTags(
                existingTags = listOf("pear", "peat"),
                originalProfile = mapOf(
                    "aroma.fruit" to listOf("pear"),
                    "aroma.smoke" to listOf("peat")
                ),
                currentProfile = mapOf("aroma.fruit" to listOf("pear")),
                aromaSelectionChanged = false
            )
        )
    }

    @Test
    fun clearsLegacyTagsWhenAllAromasWereExplicitlyRemoved() {
        assertEquals(
            emptyList<String>(),
            persistedFlavorTags(
                existingTags = listOf("peat"),
                originalProfile = emptyMap(),
                currentProfile = emptyMap(),
                aromaSelectionChanged = true
            )
        )
    }
}
