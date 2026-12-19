package cz.whislog.data

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.room.withTransaction
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class BackupImportMode {
    ADD_MISSING,
    REPLACE_ALL
}

data class BackupImportResult(
    val importedCount: Int,
    val skippedCount: Int,
    val photoCleanupWarnings: Int
)

class BackupArchiveException(message: String, cause: Throwable? = null) : IOException(message, cause)

internal object BackupArchiveLimits {
    const val MAX_MANIFEST_BYTES = 32L * 1024 * 1024
    const val MAX_PHOTO_BYTES = 25L * 1024 * 1024
    const val MAX_ARCHIVE_BYTES = 512L * 1024 * 1024
    const val MAX_ENTRY_COUNT = 10_000

    fun validateExport(entryCount: Int, manifestBytes: Long, photoSizes: List<Long>) {
        if (entryCount > MAX_ENTRY_COUNT) {
            throw BackupArchiveException("The backup contains too many tasting records.")
        }
        if (manifestBytes > MAX_MANIFEST_BYTES) {
            throw BackupArchiveException("The backup data exceeds the supported size limit.")
        }
        if (photoSizes.size > entryCount) {
            throw BackupArchiveException("The backup contains too many photos.")
        }
        var uncompressedBytes = manifestBytes
        photoSizes.forEach { photoSize ->
            if (photoSize < 0 || photoSize > MAX_PHOTO_BYTES ||
                uncompressedBytes > MAX_ARCHIVE_BYTES - photoSize
            ) {
                throw BackupArchiveException("The backup exceeds the supported size limit.")
            }
            uncompressedBytes += photoSize
        }
    }
}

object BackupArchive {
    private const val ARCHIVE_FORMAT = "whislog-backup"
    private const val ARCHIVE_VERSION = 1
    private const val MANIFEST_ENTRY = "backup.json"
    private const val PHOTO_KEY = "facts.photoPath"
    private const val MAX_MANIFEST_BYTES = BackupArchiveLimits.MAX_MANIFEST_BYTES
    private const val MAX_PHOTO_BYTES = BackupArchiveLimits.MAX_PHOTO_BYTES
    private const val MAX_ARCHIVE_BYTES = BackupArchiveLimits.MAX_ARCHIVE_BYTES
    private const val MAX_ENTRY_COUNT = BackupArchiveLimits.MAX_ENTRY_COUNT
    private const val MANIFEST_OVERHEAD_BYTES = 128L

    suspend fun export(context: Context, database: WhiskeyDatabase, destination: Uri) =
        withContext(Dispatchers.IO) {
            val entries = database.tastingDao().getAll()
            if (entries.size > MAX_ENTRY_COUNT) {
                throw BackupArchiveException("The backup contains too many tasting records.")
            }
            val tempArchive = File.createTempFile("whislog-backup-", ".zip", context.cacheDir)
            try {
                ZipOutputStream(FileOutputStream(tempArchive).buffered()).use { zip ->
                    val manifestEntries = JSONArray()
                    val photoFiles = mutableListOf<Pair<String, File>>()
                    var recordsSizeBytes = 0L

                    entries.forEach { entry ->
                        val profile = JSONObject(entry.profileJson.ifBlank { "{}" })
                        val photoPath = photoPath(profile)
                        val photo = if (photoPath == null) {
                            null
                        } else {
                            val photoFile = ownedPhotoFile(context, photoPath)
                            if (!photoFile.isFile) {
                                throw BackupArchiveException("A tasting photo is missing; the backup was not created.")
                            }
                            if (photoFile.length() > MAX_PHOTO_BYTES) {
                                throw BackupArchiveException("A tasting photo exceeds the backup size limit.")
                            }
                            photoFiles += "photos/${entry.syncId}.jpg" to photoFile
                            "photos/${entry.syncId}.jpg"
                        }
                        profile.put(PHOTO_KEY, JSONArray())
                        val record = entry.toJson(profile, photo)
                        recordsSizeBytes += record.toString().toByteArray(Charsets.UTF_8).size + 1L
                        if (recordsSizeBytes > MAX_MANIFEST_BYTES - MANIFEST_OVERHEAD_BYTES) {
                            throw BackupArchiveException("The backup data exceeds the supported size limit.")
                        }
                        manifestEntries.put(record)
                    }

                    val manifest = JSONObject()
                        .put("format", ARCHIVE_FORMAT)
                        .put("version", ARCHIVE_VERSION)
                        .put("entries", manifestEntries)
                    val manifestBytes = manifest.toString().toByteArray(Charsets.UTF_8)
                    BackupArchiveLimits.validateExport(
                        entryCount = entries.size,
                        manifestBytes = manifestBytes.size.toLong(),
                        photoSizes = photoFiles.map { (_, file) -> file.length() }
                    )

                    zip.putNextEntry(ZipEntry(MANIFEST_ENTRY))
                    zip.write(manifestBytes)
                    zip.closeEntry()

                    photoFiles.forEach { (entryName, file) ->
                        zip.putNextEntry(ZipEntry(entryName))
                        FileInputStream(file).use { it.copyTo(zip) }
                        zip.closeEntry()
                    }
                }

                val output = try {
                    context.contentResolver.openOutputStream(destination, "wt")
                        ?: throw IOException("Could not open the selected backup destination.")
                } catch (error: IOException) {
                    throw incompleteBackupException(context, destination, error)
                } catch (error: SecurityException) {
                    throw incompleteBackupException(context, destination, error)
                } catch (error: IllegalArgumentException) {
                    throw incompleteBackupException(context, destination, error)
                } catch (error: UnsupportedOperationException) {
                    throw incompleteBackupException(context, destination, error)
                }
                try {
                    output.use { FileInputStream(tempArchive).use { input -> input.copyTo(it) } }
                } catch (error: IOException) {
                    throw incompleteBackupException(context, destination, error)
                } catch (error: SecurityException) {
                    throw incompleteBackupException(context, destination, error)
                } catch (error: IllegalArgumentException) {
                    throw incompleteBackupException(context, destination, error)
                } catch (error: UnsupportedOperationException) {
                    throw incompleteBackupException(context, destination, error)
                }
            } finally {
                tempArchive.delete()
            }
        }

    suspend fun import(
        context: Context,
        database: WhiskeyDatabase,
        source: Uri,
        mode: BackupImportMode
    ): BackupImportResult = withContext(Dispatchers.IO) {
        val workDir = createImportDirectory(context)
        val createdPhotos = mutableListOf<File>()
        var committed = false
        try {
            val manifestBytes = ByteArrayOutputStream()
            val archivedPhotos = mutableMapOf<String, File>()
            var totalBytes = 0L
            var manifestFound = false
            val input = context.contentResolver.openInputStream(source)
                ?: throw IOException("Could not open the selected backup file.")

            input.use { stream ->
                ZipInputStream(stream).use { zip ->
                    while (true) {
                        val item = zip.nextEntry ?: break
                        if (item.isDirectory) {
                            throw BackupArchiveException("The selected file is not a valid WhisLog backup.")
                        }
                        when {
                            item.name == MANIFEST_ENTRY -> {
                                if (manifestFound) {
                                    throw BackupArchiveException("The backup contains duplicate data.")
                                }
                                totalBytes += readBounded(
                                    zip,
                                    manifestBytes,
                                    MAX_MANIFEST_BYTES,
                                    totalBytes
                                )
                                manifestFound = true
                            }
                            item.name.matches(Regex("photos/[0-9a-fA-F-]{36}\\.jpg")) -> {
                                if (archivedPhotos.size >= MAX_ENTRY_COUNT) {
                                    throw BackupArchiveException("The backup contains too many photos.")
                                }
                                if (archivedPhotos.containsKey(item.name)) {
                                    throw BackupArchiveException("The backup contains duplicate data.")
                                }
                                val photoFile = File.createTempFile("photo-", ".jpg", workDir)
                                try {
                                    totalBytes += copyBounded(
                                        zip,
                                        FileOutputStream(photoFile),
                                        MAX_PHOTO_BYTES,
                                        totalBytes
                                    )
                                    archivedPhotos[item.name] = photoFile
                                } catch (error: IOException) {
                                    photoFile.delete()
                                    throw error
                                }
                            }
                            else -> throw BackupArchiveException(
                                "The selected file contains unsupported backup data."
                            )
                        }
                        zip.closeEntry()
                    }
                }
            }

            if (!manifestFound) {
                throw BackupArchiveException("The selected file is not a WhisLog backup.")
            }

            val manifest = try {
                JSONObject(manifestBytes.toByteArray().toString(Charsets.UTF_8))
            } catch (error: JSONException) {
                throw BackupArchiveException("The backup file is damaged or incomplete.", error)
            }
            if (manifest.optString("format") != ARCHIVE_FORMAT ||
                manifest.optInt("version", -1) != ARCHIVE_VERSION
            ) {
                throw BackupArchiveException("This backup format is not supported by this version of WhisLog.")
            }

            val archivedEntries = manifest.optJSONArray("entries")
                ?: throw BackupArchiveException("The backup does not contain tasting data.")
            if (archivedEntries.length() > MAX_ENTRY_COUNT) {
                throw BackupArchiveException("The backup contains too many tasting records.")
            }

            val recordJsons = mutableListOf<JSONObject>()
            val seenIds = mutableSetOf<String>()
            for (index in 0 until archivedEntries.length()) {
                val item = archivedEntries.optJSONObject(index)
                    ?: throw BackupArchiveException("The backup contains an invalid tasting record.")
                val syncId = item.optString("syncId")
                validateSyncId(syncId)
                if (!seenIds.add(syncId)) {
                    throw BackupArchiveException("The backup contains duplicate tasting records.")
                }
                val photoEntry = item.optString("photoEntry").takeIf { it.isNotBlank() }
                if (photoEntry != null &&
                    (photoEntry != "photos/$syncId.jpg" || !archivedPhotos.containsKey(photoEntry))
                ) {
                    throw BackupArchiveException("A tasting photo in the backup is missing or invalid.")
                }
                recordJsons += item
            }

            val photoDirectory = File(context.filesDir, "bottle_photos")
            if (recordJsons.any { it.optString("photoEntry").isNotBlank() } &&
                !photoDirectory.exists() && !photoDirectory.mkdirs()
            ) {
                throw IOException("Could not prepare photo storage for the restored backup.")
            }

            val importedEntries = recordJsons.map { item ->
                try {
                    val syncId = item.getString("syncId")
                    val profile = JSONObject(item.optString("profileJson", "{}"))
                    val photoEntry = item.optString("photoEntry").takeIf { it.isNotBlank() }
                    if (photoEntry == null) {
                        profile.put(PHOTO_KEY, JSONArray())
                    } else {
                        val restoredPhoto = File.createTempFile("bottle_backup_", ".jpg", photoDirectory)
                        createdPhotos += restoredPhoto
                        FileInputStream(archivedPhotos.getValue(photoEntry)).use { photoInput ->
                            FileOutputStream(restoredPhoto).use { photoInput.copyTo(it) }
                        }
                        profile.put(PHOTO_KEY, JSONArray().put(restoredPhoto.absolutePath))
                    }
                    item.toTastingEntry(syncId, profile)
                } catch (error: JSONException) {
                    throw BackupArchiveException("The backup contains an invalid tasting record.", error)
                }
            }

            val dao = database.tastingDao()
            val originalEntries = dao.getAll()
            val originalPhotoPaths = originalEntries.mapNotNull { entry ->
                photoPath(JSONObject(entry.profileJson))
            }
            var importedCount = 0
            var skippedCount = 0
            var retainedPhotos = emptySet<String>()
            database.withTransaction {
                val existingIds = if (mode == BackupImportMode.ADD_MISSING) {
                    dao.getAll().mapTo(mutableSetOf()) { it.syncId }
                } else {
                    dao.deleteAll()
                    emptySet()
                }
                importedEntries.forEach { entry ->
                    if (entry.syncId in existingIds) {
                        skippedCount++
                    } else {
                        dao.insert(entry)
                        importedCount++
                    }
                }
                retainedPhotos = dao.getAll()
                    .mapNotNull { photoPath(JSONObject(it.profileJson)) }
                    .toSet()
            }
            committed = true

            val cleanupCandidates = buildList {
                addAll(createdPhotos.map { it.absolutePath })
                if (mode == BackupImportMode.REPLACE_ALL) {
                    addAll(originalPhotoPaths)
                }
            }.distinct()
            val cleanupWarnings = cleanupCandidates.count { path ->
                path !in retainedPhotos && !deleteOwnedPhoto(context, path)
            }

            BackupImportResult(importedCount, skippedCount, cleanupWarnings)
        } finally {
            if (!committed) createdPhotos.forEach { it.delete() }
            workDir.deleteRecursively()
        }
    }

    private fun TastingEntry.toJson(profile: JSONObject, photoEntry: String?) = JSONObject()
        .put("syncId", syncId)
        .put("name", name)
        .put("distillery", distillery)
        .put("origin", origin)
        .put("age", age)
        .put("aromaScore", aromaScore.toDouble())
        .put("palateScore", palateScore.toDouble())
        .put("finishScore", finishScore.toDouble())
        .put("overallScore", overallScore.toDouble())
        .put("aromaNotes", aromaNotes)
        .put("palateNotes", palateNotes)
        .put("finishNotes", finishNotes)
        .put("flavorTags", JSONArray(flavorTags))
        .put("profileJson", profile.toString())
        .put("tastingDate", tastingDate)
        .put("photoEntry", photoEntry ?: "")

    private fun JSONObject.toTastingEntry(syncId: String, profile: JSONObject): TastingEntry {
        val tags = optJSONArray("flavorTags") ?: JSONArray()
        return TastingEntry(
            id = 0,
            syncId = syncId,
            name = getString("name"),
            distillery = optString("distillery"),
            origin = optString("origin"),
            age = optString("age"),
            aromaScore = getScore("aromaScore"),
            palateScore = getScore("palateScore"),
            finishScore = getScore("finishScore"),
            overallScore = getScore("overallScore"),
            aromaNotes = optString("aromaNotes"),
            palateNotes = optString("palateNotes"),
            finishNotes = optString("finishNotes"),
            flavorTags = List(tags.length()) { tags.getString(it) },
            profileJson = profile.toString(),
            tastingDate = getLong("tastingDate")
        )
    }

    private fun JSONObject.getScore(key: String): Float {
        val value = optDouble(key, Double.NaN).toFloat()
        if (!value.isFinite() || value !in 0f..100f) {
            throw BackupArchiveException("The backup contains an invalid score.")
        }
        return value
    }

    private fun photoPath(profile: JSONObject): String? =
        profile.optJSONArray(PHOTO_KEY)?.optString(0)?.takeIf { it.isNotBlank() }

    private fun ownedPhotoFile(context: Context, path: String): File {
        val directory = File(context.filesDir, "bottle_photos").canonicalFile
        val photo = File(path).canonicalFile
        if (photo.parentFile != directory || !photo.name.startsWith("bottle_")) {
            throw BackupArchiveException("A tasting photo is outside WhisLog photo storage.")
        }
        return photo
    }

    private fun deleteOwnedPhoto(context: Context, path: String): Boolean = try {
        val photo = ownedPhotoFile(context, path)
        !photo.exists() || photo.delete()
    } catch (_: IOException) {
        false
    } catch (_: SecurityException) {
        false
    }

    private fun deletePartialDocument(context: Context, uri: Uri, cause: Throwable) {
        try {
            DocumentsContract.deleteDocument(context.contentResolver, uri)
        } catch (error: IOException) {
            cause.addSuppressed(error)
        } catch (error: SecurityException) {
            cause.addSuppressed(error)
        } catch (error: IllegalArgumentException) {
            cause.addSuppressed(error)
        } catch (error: UnsupportedOperationException) {
            cause.addSuppressed(error)
        }
    }

    private fun incompleteBackupException(context: Context, uri: Uri, cause: Throwable) =
        BackupArchiveException(
            "The backup could not be fully written; any incomplete file was removed if possible.",
            cause
        ).also { deletePartialDocument(context, uri, it) }

    private fun validateSyncId(syncId: String) {
        val parsed = try {
            UUID.fromString(syncId)
        } catch (error: IllegalArgumentException) {
            throw BackupArchiveException("The backup contains an invalid tasting identifier.", error)
        }
        if (parsed.toString() != syncId.lowercase()) {
            throw BackupArchiveException("The backup contains an invalid tasting identifier.")
        }
    }

    private fun createImportDirectory(context: Context): File {
        val directory = File.createTempFile("whislog-import-", "", context.cacheDir)
        if (!directory.delete() || !directory.mkdir()) {
            throw IOException("Could not prepare temporary storage for the backup.")
        }
        return directory
    }

    private fun readBounded(
        input: ZipInputStream,
        output: ByteArrayOutputStream,
        entryLimit: Long,
        priorTotal: Long
    ): Long {
        val buffer = ByteArray(8192)
        var entryBytes = 0L
        var totalBytes = priorTotal
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            entryBytes += count
            totalBytes += count
            if (entryBytes > entryLimit || totalBytes > MAX_ARCHIVE_BYTES) {
                throw BackupArchiveException("The backup file is too large.")
            }
            output.write(buffer, 0, count)
        }
        return entryBytes
    }

    private fun copyBounded(
        input: ZipInputStream,
        output: FileOutputStream,
        entryLimit: Long,
        priorTotal: Long
    ): Long {
        var entryBytes = 0L
        var totalBytes = priorTotal
        output.use { fileOutput ->
            val buffer = ByteArray(8192)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                entryBytes += count
                totalBytes += count
                if (entryBytes > entryLimit || totalBytes > MAX_ARCHIVE_BYTES) {
                    throw BackupArchiveException("The backup file is too large.")
                }
                fileOutput.write(buffer, 0, count)
            }
        }
        return entryBytes
    }
}
