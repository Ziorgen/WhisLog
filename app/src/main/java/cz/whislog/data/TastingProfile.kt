package cz.whislog.data

internal fun persistedFlavorTags(
    existingTags: List<String>,
    originalProfile: Map<String, List<String>>,
    currentProfile: Map<String, List<String>>,
    aromaSelectionChanged: Boolean
): List<String> {
    val hasProfileAromas = originalProfile.keys.any { it.startsWith("aroma.") }
    if (!hasProfileAromas && !aromaSelectionChanged) {
        return existingTags.distinct()
    }

    return currentProfile
        .filterKeys { it.startsWith("aroma.") }
        .values
        .flatten()
        .distinct()
}
