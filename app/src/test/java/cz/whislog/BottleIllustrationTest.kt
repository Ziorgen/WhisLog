package cz.whislog

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BottleIllustrationTest {
    @Test
    fun savesAndRestoresEveryCombinationWithoutChangingOtherProfileData() {
        val profile = mapOf("tasting.notes" to listOf("notes"))
        for (shape in BottleShape.entries) {
            for (color in BottleColor.entries) {
                for (labelShape in LabelShape.entries) {
                    for (labelColor in LabelColor.entries) {
                        val illustration = BottleIllustration(shape, color, labelShape, labelColor)
                        val updated = profileWithIllustration(profile, illustration)
                        assertEquals(illustration, illustrationFromProfile(updated))
                        assertEquals(listOf("notes"), updated["tasting.notes"])
                    }
                }
            }
        }
    }

    @Test
    fun removingIllustrationKeepsOtherProfileData() {
        val profile = mapOf("facts.photoPath" to listOf("photo.jpg"))
        val updated = profileWithIllustration(profile, BottleIllustration())

        assertEquals(profile, profileWithIllustration(updated, null))
        assertNull(illustrationFromProfile(profileWithIllustration(updated, null)))
    }

    @Test
    fun incompleteOrUnrecognizedIllustrationIsNotDisplayed() {
        val saved = profileWithIllustration(emptyMap(), BottleIllustration())

        assertNull(illustrationFromProfile(saved - "illustration.labelColor"))
        assertNull(illustrationFromProfile(saved + ("illustration.shape" to listOf("UNKNOWN"))))
        assertNull(illustrationFromProfile(emptyMap()))
    }
}
