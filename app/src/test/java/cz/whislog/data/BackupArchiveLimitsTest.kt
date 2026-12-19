package cz.whislog.data

import org.junit.Assert.assertThrows
import org.junit.Test

class BackupArchiveLimitsTest {
    @Test
    fun acceptsArchivesAtTheImportLimits() {
        BackupArchiveLimits.validateExport(
            entryCount = BackupArchiveLimits.MAX_ENTRY_COUNT,
            manifestBytes = BackupArchiveLimits.MAX_MANIFEST_BYTES,
            photoSizes = List(19) { BackupArchiveLimits.MAX_PHOTO_BYTES }
        )
    }

    @Test
    fun acceptsArchivesExactlyAtTheTotalUncompressedLimit() {
        BackupArchiveLimits.validateExport(
            entryCount = 20,
            manifestBytes = BackupArchiveLimits.MAX_ARCHIVE_BYTES -
                20 * BackupArchiveLimits.MAX_PHOTO_BYTES,
            photoSizes = List(20) { BackupArchiveLimits.MAX_PHOTO_BYTES }
        )
    }

    @Test
    fun rejectsTooManyRecords() {
        assertThrows(BackupArchiveException::class.java) {
            BackupArchiveLimits.validateExport(
                entryCount = BackupArchiveLimits.MAX_ENTRY_COUNT + 1,
                manifestBytes = 1,
                photoSizes = emptyList()
            )
        }
    }

    @Test
    fun rejectsOversizedManifest() {
        assertThrows(BackupArchiveException::class.java) {
            BackupArchiveLimits.validateExport(
                entryCount = 1,
                manifestBytes = BackupArchiveLimits.MAX_MANIFEST_BYTES + 1,
                photoSizes = emptyList()
            )
        }
    }

    @Test
    fun rejectsOversizedPhoto() {
        assertThrows(BackupArchiveException::class.java) {
            BackupArchiveLimits.validateExport(
                entryCount = 1,
                manifestBytes = 1,
                photoSizes = listOf(BackupArchiveLimits.MAX_PHOTO_BYTES + 1)
            )
        }
    }

    @Test
    fun rejectsArchivesOverTheTotalUncompressedLimit() {
        assertThrows(BackupArchiveException::class.java) {
            BackupArchiveLimits.validateExport(
                entryCount = 20,
                manifestBytes = BackupArchiveLimits.MAX_MANIFEST_BYTES,
                photoSizes = List(20) { BackupArchiveLimits.MAX_PHOTO_BYTES }
            )
        }
    }
}
