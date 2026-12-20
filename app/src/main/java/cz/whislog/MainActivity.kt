package cz.whislog

import android.content.ActivityNotFoundException
import android.content.Context
import android.database.sqlite.SQLiteException
import android.net.Uri
import android.os.Bundle
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.core.content.FileProvider
import cz.whislog.data.TastingEntry
import cz.whislog.data.persistedFlavorTags
import cz.whislog.data.BackupArchive
import cz.whislog.data.BackupImportMode
import cz.whislog.data.OpenFoodFactsClient
import cz.whislog.data.OpenFoodFactsProduct
import cz.whislog.data.WhiskeyDatabase
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

private enum class AccentPalette(
    val id: String,
    val englishName: String,
    val czechName: String,
    val primary: Color,
    val container: Color,
    val onContainer: Color,
    val darkPrimary: Color,
    val darkContainer: Color,
    val onDarkContainer: Color
) {
    HONEY(
        "honey", "Honey", "Medová",
        Color(0xFF795A2A), Color(0xFFF3EBDD), Color(0xFF382A16),
        Color(0xFFE4BD78), Color(0xFF3A3023), Color(0xFFF3EBDD)
    ),
    SAGE(
        "sage", "Sage", "Šalvějová",
        Color(0xFF496B57), Color(0xFFE7EFE8), Color(0xFF1F3527),
        Color(0xFF9BC8A8), Color(0xFF29372D), Color(0xFFE7EFE8)
    ),
    BLUE(
        "blue", "Blue", "Modrá",
        Color(0xFF49677D), Color(0xFFE6EDF2), Color(0xFF203746),
        Color(0xFF9FC6DE), Color(0xFF293641), Color(0xFFE6EDF2)
    ),
    BERRY(
        "berry", "Berry", "Vínová",
        Color(0xFF79576B), Color(0xFFF0E8ED), Color(0xFF3B2633),
        Color(0xFFD8A9C0), Color(0xFF392A34), Color(0xFFF0E8ED)
    );

    companion object {
        fun fromId(id: String) = entries.firstOrNull { it.id == id } ?: HONEY
    }
}

private data class TastingChoice(val id: String, val czech: String, val english: String) {
    fun label(isEnglish: Boolean) = if (isEnglish) english else czech
}

private fun choice(czech: String, english: String = czech) = TastingChoice(czech, czech, english)

private val grainChoices = listOf(
    choice("Kukuřice", "Corn"),
    choice("Žito", "Rye"),
    choice("Slad", "Malt"),
    choice("Pšenice", "Wheat"),
    choice("Jiné", "Other")
)

private data class BackupUiStatus(
    val title: String,
    val message: String,
    val running: Boolean = false
)

private val additionalGrainChoices = listOf(
    choice("Ječmen", "Barley"),
    choice("Oves", "Oats"),
    choice("Rýže", "Rice")
)

private val additionalCaskChoices = listOf(
    choice("Bourbonový sud", "Bourbon cask"),
    choice("Sherryový sud", "Sherry cask"),
    choice("Portský sud", "Port cask"),
    choice("Rumový sud", "Rum cask"),
    choice("Sud po Madeiře", "Madeira cask")
)

private enum class TastingGrouping {
    DATE,
    COUNTRY,
    RATING,
    AGE_STATEMENT,
    ABV
}

private val defaultVisibleGroupingModes = setOf(
    TastingGrouping.DATE,
    TastingGrouping.COUNTRY,
    TastingGrouping.RATING
)

private const val defaultVisibleGroupingCodes = "DATE,COUNTRY,RATING"

private fun parseVisibleGroupingModes(codes: String): Set<TastingGrouping> {
    val modes = codes.split(',')
        .mapNotNull { code ->
            TastingGrouping.values().firstOrNull { it.name == code.trim() }
        }
        .toSet()
    return modes.ifEmpty { defaultVisibleGroupingModes }
}

private fun serializeVisibleGroupingModes(modes: Set<TastingGrouping>) =
    TastingGrouping.values()
        .filter { it in modes }
        .joinToString(",") { it.name }

private fun TastingGrouping.label(english: Boolean): String = when (this) {
    TastingGrouping.DATE -> tr(english, "Datum", "Date")
    TastingGrouping.COUNTRY -> tr(english, "Země", "Country")
    TastingGrouping.RATING -> tr(english, "Hodnocení", "Rating")
    TastingGrouping.AGE_STATEMENT -> tr(english, "Stáří", "Age statement")
    TastingGrouping.ABV -> "ABV"
}

private data class TastingGroup(val title: String, val entries: List<TastingEntry>)

private data class TastingLevel(
    val level: Int,
    val tastingsInLevel: Int,
    val tastingsRequired: Int,
    val countriesFound: Int,
    val countriesRequired: Int,
    val needsIslayWhiskey: Boolean,
    val hasIslayWhiskey: Boolean,
    val needsMatureWhiskey: Boolean,
    val hasMatureWhiskey: Boolean,
    val needsNasWhiskey: Boolean,
    val hasNasWhiskey: Boolean
) {
    val progress: Float
        get() {
            if (tastingsRequired == 0) return 0f
            val tastingProgress = tastingsInLevel.toFloat() / tastingsRequired
            val requirements = mutableListOf<Float>()
            if (countriesRequired > 0) {
                requirements += countriesFound.coerceAtMost(countriesRequired).toFloat() / countriesRequired
            }
            if (needsIslayWhiskey) requirements += if (hasIslayWhiskey) 1f else 0f
            if (needsMatureWhiskey) requirements += if (hasMatureWhiskey) 1f else 0f
            if (needsNasWhiskey) requirements += if (hasNasWhiskey) 1f else 0f
            if (requirements.isEmpty()) return tastingProgress
            if (tastingsInLevel < tastingsRequired) return tastingProgress * 0.85f
            val requirementProgress = requirements.average().toFloat()
            return 0.85f + (requirementProgress * 0.15f)
        }
}

private fun tastingThresholdForLevel(level: Int): Int = when (level) {
    0 -> 0
    1 -> 1
    2 -> 3
    3 -> 6
    4 -> 11
    5 -> 16
    else -> 21 + ((level - 6) * 5)
}

private fun calculateTastingLevel(entries: List<TastingEntry>): TastingLevel {
    val count = entries.size
    val countriesFound = entries
        .map { it.origin.trim().lowercase(Locale.ROOT) }
        .filter { it.isNotBlank() }
        .distinct()
        .size
    val hasMatureWhiskey = entries.any { entry ->
        Regex("""\d+""").find(entry.age)?.value?.toIntOrNull()?.let { it > 15 } == true
    }
    val hasIslayWhiskey = entries.any { entry ->
        parseProfile(entry.profileJson)["facts.region"]
            .orEmpty()
            .any { it.equals("Islay", ignoreCase = true) }
    }
    val hasNasWhiskey = entries.any { it.age.isBlank() }

    var level = 0
    if (count >= 1) level = 1
    if (level == 1 && count >= 3) level = 2
    if (level == 2 && count >= 6 && countriesFound >= 2) level = 3
    if (level == 3 && count >= 11 && hasIslayWhiskey) level = 4
    if (level == 4 && count >= 16 && hasMatureWhiskey) level = 5
    if (level == 5 && count >= 21 && countriesFound >= 3 && hasNasWhiskey) level = 6
    if (level >= 6) level = 6 + ((count - 21) / 5)

    val nextLevel = level + 1
    val nextThreshold = tastingThresholdForLevel(nextLevel)
    val currentThreshold = tastingThresholdForLevel(level)
    val countriesRequired = when (nextLevel) {
        3 -> 2
        6 -> 3
        else -> 0
    }
    val needsIslayWhiskey = nextLevel == 4
    val needsMatureWhiskey = nextLevel == 5
    val needsNasWhiskey = nextLevel == 6
    return TastingLevel(
        level = level,
        tastingsInLevel = (count - currentThreshold).coerceIn(0, nextThreshold - currentThreshold),
        tastingsRequired = nextThreshold - currentThreshold,
        countriesFound = countriesFound,
        countriesRequired = countriesRequired,
        needsIslayWhiskey = needsIslayWhiskey,
        hasIslayWhiskey = hasIslayWhiskey,
        needsMatureWhiskey = needsMatureWhiskey,
        hasMatureWhiskey = hasMatureWhiskey,
        needsNasWhiskey = needsNasWhiskey,
        hasNasWhiskey = hasNasWhiskey
    )
}

@Composable
private fun LevelProgressCard(
    english: Boolean,
    level: TastingLevel,
    onShowDetails: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    tr(english, "Úroveň ${level.level}", "Level ${level.level}"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "${level.tastingsInLevel}/${level.tastingsRequired} " +
                        tr(english, "ochutnávek", "tastings"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(
                    progress = { level.progress.coerceIn(0f, 1f) },
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onShowDetails,
                    modifier = Modifier.semantics {
                        contentDescription = tr(english, "Podrobnosti postupu úrovní", "Level progress details")
                    }
                ) {
                    Text(
                        "i",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }
            if (level.countriesRequired > 0) {
                Text(
                    tr(
                        english,
                        "Země původu: ${level.countriesFound.coerceAtMost(level.countriesRequired)}/${level.countriesRequired}",
                        "Countries of origin: ${level.countriesFound.coerceAtMost(level.countriesRequired)}/${level.countriesRequired}"
                    ),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (level.needsIslayWhiskey) {
                Text(
                    if (level.hasIslayWhiskey) {
                        tr(english, "Whiskey z Islay: splněno", "Islay whisky: complete")
                    } else {
                        tr(english, "Zbývá ochutnávka z Islay", "Add a whisky from Islay")
                    },
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (level.needsMatureWhiskey) {
                Text(
                    if (level.hasMatureWhiskey) {
                        tr(english, "Whiskey starší než 15 let: splněno", "Whiskey older than 15 years: complete")
                    } else {
                        tr(english, "Zbývá přidat whiskey starší než 15 let", "Add a whiskey older than 15 years")
                    },
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (level.needsNasWhiskey) {
                Text(
                    if (level.hasNasWhiskey) {
                        tr(english, "Whiskey bez uvedeného stáří (NAS): splněno", "NAS whisky: complete")
                    } else {
                        tr(english, "Zbývá NAS whiskey (věk ponechaný prázdný)", "Add an NAS whisky (leave age blank)")
                    },
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                tr(english, "Další cíl: Úroveň ${level.level + 1}", "Next goal: Level ${level.level + 1}"),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun LevelUpCelebrationDialog(
    english: Boolean,
    level: Int,
    onDismiss: () -> Unit
) {
    val clinkProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        repeat(2) {
            clinkProgress.animateTo(1f, tween(durationMillis = 380))
            delay(100)
            clinkProgress.animateTo(0f, tween(durationMillis = 380))
            delay(100)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlencairnIcon(
                        english = english,
                        modifier = Modifier
                            .size(116.dp)
                            .offset(x = (-22f + 22f * clinkProgress.value).dp)
                            .rotate(12f - 12f * clinkProgress.value)
                    )
                    GlencairnIcon(
                        english = english,
                        modifier = Modifier
                            .size(116.dp)
                            .offset(x = (22f - 22f * clinkProgress.value).dp)
                            .rotate(-12f + 12f * clinkProgress.value)
                    )
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    tr(english, "Nová úroveň!", "Level up!"),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    tr(english, "Dosáhl/a jsi Úrovně $level", "You reached Level $level"),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(16.dp))
                TextButton(onClick = onDismiss) {
                    Text(tr(english, "Pokračovat", "Continue"))
                }
            }
        }
    }
}

private fun levelRequirementsDescription(english: Boolean, level: Int): String = when (level) {
    0 -> tr(english, "Začátek — 0 ochutnávek", "Starting point — 0 tastings")
    1 -> tr(english, "První ochutnávka", "First tasting")
    2 -> tr(english, "3 ochutnávky celkem (+2)", "3 tastings total (+2)")
    3 -> tr(
        english,
        "6 ochutnávek celkem (+3) a alespoň 2 země původu ze všech ochutnávek",
        "6 tastings total (+3) and at least 2 countries of origin across all tastings"
    )
    4 -> tr(
        english,
        "11 ochutnávek celkem (+5) a alespoň jedna whiskey z Islay",
        "11 tastings total (+5) and at least one whisky from Islay"
    )
    5 -> tr(
        english,
        "16 ochutnávek celkem (+5) a alespoň jedna whiskey starší než 15 let",
        "16 tastings total (+5) and at least one whiskey older than 15 years"
    )
    6 -> tr(
        english,
        "21 ochutnávek celkem (+5), alespoň 3 země původu a jedna NAS whiskey (věk ponechaný prázdný)",
        "21 tastings total (+5), at least 3 countries of origin, and one NAS whisky (leave age blank)"
    )
    else -> tr(
        english,
        "${tastingThresholdForLevel(level)} ochutnávek celkem (+5)",
        "${tastingThresholdForLevel(level)} tastings total (+5)"
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LevelProgressDetailsDialog(
    english: Boolean,
    entries: List<TastingEntry>,
    progress: TastingLevel,
    onDismiss: () -> Unit
) {
    val lastLevelToShow = maxOf(7, progress.level + 1)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                TopAppBar(
                    title = { Text(tr(english, "Postup úrovní", "Level progression")) },
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.semantics {
                                contentDescription = tr(english, "Zpět", "Back")
                            }
                        ) {
                            Text("←", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 16.dp,
                        vertical = 12.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    tr(
                                        english,
                                        "Aktuální úroveň: ${progress.level}",
                                        "Current level: ${progress.level}"
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    tr(
                                        english,
                                        "${progress.tastingsInLevel}/${progress.tastingsRequired} ochutnávek k úrovni ${progress.level + 1}",
                                        "${progress.tastingsInLevel}/${progress.tastingsRequired} tastings toward Level ${progress.level + 1}"
                                    ),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    tr(
                                        english,
                                        "Uloženo ochutnávek: ${entries.size}",
                                        "Tastings saved: ${entries.size}"
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                LinearProgressIndicator(
                                    progress = { progress.progress.coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (progress.countriesRequired > 0) {
                                    Text(
                                        tr(
                                            english,
                                            "Země původu: ${progress.countriesFound.coerceAtMost(progress.countriesRequired)}/${progress.countriesRequired}",
                                            "Countries of origin: ${progress.countriesFound.coerceAtMost(progress.countriesRequired)}/${progress.countriesRequired}"
                                        ),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                if (progress.needsIslayWhiskey) {
                                    Text(
                                        if (progress.hasIslayWhiskey) {
                                            tr(english, "Whiskey z Islay: splněno", "Islay whisky: complete")
                                        } else {
                                            tr(english, "Zbývá ochutnávka z Islay", "Add a whisky from Islay")
                                        },
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                if (progress.needsMatureWhiskey) {
                                    Text(
                                        if (progress.hasMatureWhiskey) {
                                            tr(
                                                english,
                                                "Whiskey starší než 15 let: splněno",
                                                "Whiskey older than 15 years: complete"
                                            )
                                        } else {
                                            tr(
                                                english,
                                                "Zbývá whiskey starší než 15 let",
                                                "Still need a whiskey older than 15 years"
                                            )
                                        },
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                if (progress.needsNasWhiskey) {
                                    Text(
                                        if (progress.hasNasWhiskey) {
                                            tr(
                                                english,
                                                "Whiskey bez uvedeného stáří (NAS): splněno",
                                                "NAS whisky: complete"
                                            )
                                        } else {
                                            tr(
                                                english,
                                                "Zbývá NAS whiskey (věk ponechaný prázdný)",
                                                "Add an NAS whisky (leave age blank)"
                                            )
                                        },
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            tr(english, "Všechny úrovně", "All levels"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    items((0..lastLevelToShow).toList(), key = { it }) { level ->
                        val status = when {
                            level < progress.level -> tr(english, "Dosaženo", "Reached")
                            level == progress.level -> tr(english, "Aktuální", "Current")
                            level == progress.level + 1 -> tr(english, "Další", "Next")
                            else -> tr(english, "Později", "Later")
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = if (level <= progress.level) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        tr(english, "Úroveň $level", "Level $level"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        status,
                                        color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                                Text(
                                    levelRequirementsDescription(english, level),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                    item {
                        Text(
                            tr(
                                english,
                                "Od Úrovně 7 vyžaduje každá další úroveň dalších 5 ochutnávek bez nových zvláštních podmínek.",
                                "From Level 7 onward, each level requires 5 more tastings and has no additional special requirements."
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun formatTastingDate(timestamp: Long, english: Boolean): String {
    val locale = if (english) Locale.ENGLISH else Locale("cs", "CZ")
    return Instant.ofEpochMilli(timestamp)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("d MMM", locale))
}

private fun countryOfOrigin(entry: TastingEntry) = entry.origin.trim()

internal fun normalizedAgeStatementKey(value: String): String {
    val normalized = value.trim().replace(Regex("""\s+"""), " ")
    if (normalized.isBlank()) return "unknown"
    val years = Regex("""(?i)^(\d{1,2})\s*(?:years?|yrs?)?\s*(?:old)?$""")
        .matchEntire(normalized)
        ?.groupValues
        ?.get(1)
        ?.toIntOrNull()
    return years?.let { "years:$it" } ?: "label:${normalized.lowercase(Locale.ROOT)}"
}

private fun ageStatementGroupTitle(
    key: String,
    entries: List<TastingEntry>,
    english: Boolean
): String = when {
    key.startsWith("years:") -> {
        val years = key.substringAfter("years:").toInt()
        val unit = if (english) {
            "years"
        } else {
            when (years) {
                1 -> "rok"
                in 2..4 -> "roky"
                else -> "let"
            }
        }
        "$years $unit"
    }
    key.startsWith("label:") -> entries.first().age.trim()
    else -> tr(english, "Neznámé stáří", "Unknown age statement")
}

internal fun normalizedAbvKey(value: String): String {
    val normalized = value.trim().replace(Regex("""\s+"""), " ")
    if (normalized.isBlank()) return "unknown"
    val percentage = Regex(
        """^(\d{1,3}(?:[.,]\d+)?)\s*(?:%|percent)?\s*(?:(?:abv)|(?:(?:alc(?:ohol)?\s*/?\s*)?vol\.?))?$""",
        RegexOption.IGNORE_CASE
    ).matchEntire(normalized)
        ?.groupValues
        ?.get(1)
        ?.replace(',', '.')
        ?.toBigDecimalOrNull()
        ?.stripTrailingZeros()
        ?.toPlainString()
    return percentage?.let { "percent:$it" }
        ?: "label:${normalized.lowercase(Locale.ROOT)}"
}

private fun abvGroupTitle(
    key: String,
    entries: List<TastingEntry>,
    english: Boolean
): String = when {
    key.startsWith("percent:") -> {
        val percentage = key.substringAfter("percent:")
        val localizedPercentage = if (english) percentage else percentage.replace('.', ',')
        "$localizedPercentage% ABV"
    }
    key.startsWith("label:") ->
        parseProfile(entries.first().profileJson)["facts.abv"]?.firstOrNull().orEmpty()
    else -> tr(english, "Neznámé ABV", "Unknown ABV")
}

private fun bottlePhotoPath(entry: TastingEntry?) =
    entry?.let { parseProfile(it.profileJson)["facts.photoPath"]?.firstOrNull() }

private fun deleteBottlePhoto(context: Context, path: String?) {
    if (path.isNullOrBlank()) return
    val photoDirectory = File(context.filesDir, "bottle_photos").absoluteFile
    val photoFile = File(path).absoluteFile
    if (photoFile.parentFile == photoDirectory && photoFile.name.startsWith("bottle_")) {
        photoFile.delete()
    }
}

private fun actualBottleName(entry: TastingEntry) =
    parseProfile(entry.profileJson)["facts.name"]?.firstOrNull().orEmpty()

private fun groupTastings(
    entries: List<TastingEntry>,
    grouping: TastingGrouping,
    english: Boolean
): List<TastingGroup> {
    val locale = if (english) Locale.ENGLISH else Locale("cs", "CZ")
    return when (grouping) {
        TastingGrouping.DATE -> entries
            .groupBy {
                YearMonth.from(
                    Instant.ofEpochMilli(it.tastingDate).atZone(ZoneId.systemDefault())
                )
            }
            .entries
            .sortedByDescending { it.key }
            .map { (month, monthEntries) ->
                val title = month.atDay(1)
                    .format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
                    .uppercase(locale)
                TastingGroup(title, monthEntries.sortedByDescending { it.tastingDate })
            }

        TastingGrouping.COUNTRY -> {
            val unknownCountry = tr(english, "Neznámá země", "Unknown country")
            entries
                .groupBy {
                    countryOfOrigin(it).ifBlank { unknownCountry }.lowercase(locale)
                }
                .entries
                .sortedWith(
                    compareBy<Map.Entry<String, List<TastingEntry>>> {
                        it.key == unknownCountry.lowercase(locale)
                    }.thenBy { it.key }
                )
                .map { (_, countryEntries) ->
                    TastingGroup(
                        countryOfOrigin(countryEntries.first())
                            .ifBlank { unknownCountry },
                        countryEntries.sortedByDescending { it.tastingDate }
                    )
                }
        }

        TastingGrouping.RATING -> listOf(
            TastingGroup(
                title = "",
                entries = entries.sortedWith(
                    compareBy<TastingEntry> { if (it.overallScore > 0f) 0 else 1 }
                        .thenByDescending { it.overallScore }
                        .thenByDescending { it.tastingDate }
                )
            )
        )

        TastingGrouping.AGE_STATEMENT -> {
            val entriesByAgeStatement = entries.groupBy { normalizedAgeStatementKey(it.age) }
            entriesByAgeStatement.entries
                .sortedWith(
                    compareBy<Map.Entry<String, List<TastingEntry>>> {
                        when {
                            it.key.startsWith("years:") -> 0
                            it.key.startsWith("label:") -> 1
                            else -> 2
                        }
                    }.thenBy {
                        it.key.removePrefix("years:").toIntOrNull() ?: Int.MAX_VALUE
                    }.thenBy { it.key }
                )
                .map { (key, ageEntries) ->
                    TastingGroup(
                        ageStatementGroupTitle(key, ageEntries, english),
                        ageEntries.sortedByDescending { it.tastingDate }
                    )
                }
        }

        TastingGrouping.ABV -> {
            val entriesByAbv = entries.groupBy { entry ->
                val abv = parseProfile(entry.profileJson)["facts.abv"]?.firstOrNull().orEmpty()
                normalizedAbvKey(abv)
            }
            entriesByAbv.entries
                .sortedWith(
                    compareBy<Map.Entry<String, List<TastingEntry>>> {
                        when {
                            it.key.startsWith("percent:") -> 0
                            it.key.startsWith("label:") -> 1
                            else -> 2
                        }
                    }.thenBy {
                        it.key.removePrefix("percent:").toBigDecimalOrNull()
                            ?: java.math.BigDecimal.valueOf(Double.MAX_VALUE)
                    }.thenBy { it.key }
                )
                .map { (key, abvEntries) ->
                    TastingGroup(
                        abvGroupTitle(key, abvEntries, english),
                        abvEntries.sortedByDescending { it.tastingDate }
                    )
                }
        }
    }
}

private data class AromaGroup(
    val key: String,
    val czechTitle: String,
    val englishTitle: String,
    val choices: List<TastingChoice>,
    val moreChoices: List<TastingChoice>
)

private val aromaGroups = listOf(
    AromaGroup(
        "aroma.fruit", "Ovocné", "Fruit",
        listOf(
            choice("Jablko a hruška", "Apple and pear"), choice("Citrusy", "Citrus"),
            choice("Peckoviny", "Stone fruit"), choice("Bobulové ovoce", "Berries"),
            choice("Tropické ovoce", "Tropical fruit"), choice("Sušené ovoce", "Dried fruit")
        ),
        listOf(
            choice("Jablko", "Apple"), choice("Hruška", "Pear"), choice("Citron", "Lemon"),
            choice("Pomeranč", "Orange"), choice("Třešeň", "Cherry"), choice("Meruňka", "Apricot"),
            choice("Broskev", "Peach"), choice("Černý rybíz", "Blackcurrant"), choice("Banán", "Banana"),
            choice("Ananas", "Pineapple"), choice("Fíky", "Fig")
        )
    ),
    AromaGroup(
        "aroma.sweet", "Sladké a pečené", "Sweet",
        listOf(
            choice("Vanilka", "Vanilla"), choice("Med", "Honey"), choice("Karamel", "Caramel"),
            choice("Čokoláda", "Chocolate"), choice("Pečivo", "Baked goods"), choice("Sirup", "Syrup")
        ),
        listOf(
            choice("Kokos", "Coconut"), choice("Javorový sirup", "Maple syrup"),
            choice("Máslový karamel", "Butterscotch"), choice("Cukrová vata", "Cotton candy"),
            choice("Sladové obilí", "Malted cereal"), choice("Lékořice", "Liquorice")
        )
    ),
    AromaGroup(
        "aroma.wood", "Koření a dřevo", "Spice and oak",
        listOf(
            choice("Pepř", "Black pepper"), choice("Hřejivé koření", "Baking spice"),
            choice("Dub", "Oak"), choice("Cedr", "Cedar"), choice("Tabák", "Tobacco"),
            choice("Kakao", "Cocoa")
        ),
        listOf(
            choice("Hřebíček", "Clove"), choice("Skořice", "Cinnamon"), choice("Anýz", "Anise"),
            choice("Máta", "Mint"), choice("Eukalyptus", "Eucalyptus"), choice("Muškátový oříšek", "Nutmeg"),
            choice("Zázvor", "Ginger"), choice("Kůže", "Leather")
        )
    ),
    AromaGroup(
        "aroma.green", "Zelené a květinové", "Floral and herbal",
        listOf(
            choice("Květiny", "Floral"), choice("Bylinky", "Herbal"), choice("Máta", "Mint"),
            choice("Tráva", "Grass"), choice("Jehličí", "Pine"), choice("Čaj", "Tea")
        ),
        listOf(
            choice("Růže", "Rose"), choice("Zimolez", "Honeysuckle"), choice("Pelargonie", "Geranium"),
            choice("Levandule", "Lavender"), choice("Rozmarýn", "Rosemary"), choice("Šalvěj", "Sage"),
            choice("Bazalka", "Basil"), choice("Eukalyptus", "Eucalyptus")
        )
    ),
    AromaGroup(
        "aroma.roasted", "Pražené a kouřové", "Roasted and smoky",
        listOf(
            choice("Káva", "Coffee"), choice("Toust", "Toast"), choice("Ořechy", "Nuts"),
            choice("Kouř", "Smoke"), choice("Popel", "Ash"), choice("Rašelina", "Peat")
        ),
        listOf(
            choice("Táborák", "Campfire"), choice("Uzené maso", "Smoked meat"),
            choice("Pečené ořechy", "Roasted nuts"), choice("Hořká čokoláda", "Dark chocolate"),
            choice("Pražený ječmen", "Roasted barley"), choice("Lékárenský kouř", "Medicinal smoke")
        )
    ),
    AromaGroup(
        "aroma.wine", "Vinné a fermentované", "Wine and dried fruit",
        listOf(
            choice("Sušené hrozny", "Raisins"), choice("Sušené švestky", "Dried plum"),
            choice("Vinná stopa", "Wine influence"), choice("Fermentované ovoce", "Fermented fruit")
        ),
        listOf(
            choice("Sherry"), choice("Portské", "Port"), choice("Madeira"), choice("Červené víno", "Red wine"),
            choice("Brandy"), choice("Sušené fíky", "Dried fig"), choice("Rozinky", "Raisin")
        )
    ),
    AromaGroup(
        "aroma.savoury", "Zemité a slané", "Earth and savoury",
        listOf(
            choice("Zemina", "Earth"), choice("Kůže", "Leather"), choice("Minerály", "Mineral"),
            choice("Slaný vzduch", "Brine"), choice("Sušené byliny", "Dried herbs")
        ),
        listOf(
            choice("Seno", "Hay"), choice("Mech", "Moss"), choice("Sušené listí", "Dried leaves"),
            choice("Mulč", "Mulch"), choice("Lesní půda", "Forest floor"), choice("Dřevo", "Wood"),
            choice("Mořské řasy", "Seaweed"), choice("Tabák", "Tobacco")
        )
    ),
    AromaGroup(
        "aroma.unusual", "Neobvyklé a výrazné", "Unusual and pungent",
        listOf(
            choice("Léčivý nádech", "Medicinal"), choice("Guma", "Rubber"),
            choice("Zápalky", "Matchstick"), choice("Jód", "Iodine"), choice("Dehet", "Tar")
        ),
        listOf(
            choice("Zelí", "Cabbage"), choice("Vejce", "Egg"), choice("Rozpouštědlo", "Solvent"),
            choice("Asfalt", "Tarmac"), choice("Dezinfekce", "Disinfectant"), choice("Spálená guma", "Burnt rubber")
        )
    )
)

private data class PalateFlavorGroup(
    val key: String,
    val czechTitle: String,
    val englishTitle: String,
    val choices: List<TastingChoice>,
    val moreChoices: List<TastingChoice>
)

private val palateFlavorGroups = listOf(
    PalateFlavorGroup(
        "palate.flavor.sweet", "Sladké", "Sweet",
        listOf(
            choice("Med", "Honey"), choice("Vanilka", "Vanilla"),
            choice("Karamel", "Caramel"), choice("Čokoláda", "Chocolate")
        ),
        listOf(
            choice("Toffee"), choice("Máslový karamel", "Butterscotch"),
            choice("Hnědý cukr", "Brown sugar"), choice("Javorový sirup", "Maple syrup"),
            choice("Pečivo", "Baked goods"), choice("Melasa", "Molasses")
        )
    ),
    PalateFlavorGroup(
        "palate.flavor.fruity", "Ovocné", "Fruity",
        listOf(
            choice("Jablko", "Apple"), choice("Hruška", "Pear"),
            choice("Citrusy", "Citrus"), choice("Bobulové ovoce", "Berries")
        ),
        listOf(
            choice("Citron", "Lemon"), choice("Pomeranč", "Orange"),
            choice("Třešeň", "Cherry"), choice("Švestka", "Plum"),
            choice("Broskev", "Peach"), choice("Banán", "Banana"),
            choice("Rozinky", "Raisin"), choice("Fík", "Fig"),
            choice("Tropické ovoce", "Tropical fruit")
        )
    ),
    PalateFlavorGroup(
        "palate.flavor.floral", "Květinové", "Floral",
        listOf(
            choice("Růže", "Rose"), choice("Levandule", "Lavender"),
            choice("Jasmín", "Jasmine"), choice("Fialka", "Violet")
        ),
        listOf(
            choice("Pomerančový květ", "Orange blossom"),
            choice("Zimolez", "Honeysuckle"), choice("Heřmánek", "Chamomile"),
            choice("Parfémový dojem", "Perfumed")
        )
    ),
    PalateFlavorGroup(
        "palate.flavor.spice", "Kořeněné", "Spiced",
        listOf(
            choice("Skořice", "Cinnamon"), choice("Černý pepř", "Black pepper"),
            choice("Hřebíček", "Clove"), choice("Zázvor", "Ginger")
        ),
        listOf(
            choice("Muškátový oříšek", "Nutmeg"), choice("Nové koření", "Allspice"),
            choice("Anýz", "Anise"), choice("Lékořice", "Liquorice"),
            choice("Kořenící směs", "Baking spice"), choice("Chilli", "Chili")
        )
    ),
    PalateFlavorGroup(
        "palate.flavor.grain", "Obilné", "Grain",
        listOf(
            choice("Slad", "Malt"), choice("Obilí", "Cereal"),
            choice("Toust", "Toast"), choice("Sušenky", "Biscuit")
        ),
        listOf(
            choice("Ječmen", "Barley"), choice("Žito", "Rye"),
            choice("Kukuřice", "Corn"), choice("Chléb", "Bread"),
            choice("Ovesná kaše", "Oatmeal"), choice("Pražené obilí", "Roasted grain")
        )
    ),
    PalateFlavorGroup(
        "palate.flavor.nutty", "Ořechové", "Nutty",
        listOf(
            choice("Mandle", "Almond"), choice("Lískový oříšek", "Hazelnut"),
            choice("Vlašský ořech", "Walnut"), choice("Pekanový ořech", "Pecan")
        ),
        listOf(
            choice("Arašíd", "Peanut"), choice("Pistácie", "Pistachio"),
            choice("Marcipán", "Marzipan"), choice("Pražené ořechy", "Roasted nuts")
        )
    ),
    PalateFlavorGroup(
        "palate.flavor.earthy", "Zemité a dřevité", "Earthy and woody",
        listOf(
            choice("Dub", "Oak"), choice("Opálený dub", "Toasted oak"),
            choice("Cedr", "Cedar"), choice("Kůže", "Leather")
        ),
        listOf(
            choice("Tráva", "Grass"), choice("Seno", "Hay"),
            choice("Borovice", "Pine"), choice("Tabák", "Tobacco"),
            choice("Mech", "Moss"), choice("Rašelina", "Peat"),
            choice("Dřevěný kouř", "Wood smoke")
        )
    )
)

private data class TastingGuide(val czech: String, val english: String)

private val tastingGuides = mapOf(
    "appearance" to TastingGuide(
        "Prohlédni vzorek před přidáním vody v neutrálním světle. Zapisuj pozorování, ne úsudek o kvalitě.",
        "Observe the pour in neutral light before adding water. Record what you see, not a quality judgment."
    ),
    "look.shade" to TastingGuide(
        "Popiš odstín proti bílému pozadí. Barva může pocházet ze sudu i z následného dobarvení, sama neurčuje stáří ani kvalitu.",
        "Describe the hue against a white background. Color can come from the cask or added coloring; it does not prove age or quality."
    ),
    "look.clarity" to TastingGuide(
        "Podívej se skrz sklenku proti světlu. Zákal může souviset například s chlazenou filtrací nebo teplotou, ne automaticky s vadou.",
        "Look through the glass against the light. Haze can relate to chill filtration or temperature and is not automatically a flaw."
    ),
    "look.sediment" to TastingGuide(
        "Zkontroluj dno a stěny sklenky. Drobné částice si poznamenej věcně; samy o sobě neznamenají špatnou whiskey.",
        "Check the bottom and sides of the glass. Note particles neutrally; their presence alone does not mean the whiskey is faulty."
    ),
    "look.viscosity" to TastingGuide(
        "Sklenkou pomalu zakruž a sleduj, jak tekutina stéká. Jde o orientační vizuální dojem, ne spolehlivý test obsahu alkoholu či stáří.",
        "Swirl gently and watch how the liquid runs down the glass. This is a visual impression, not a reliable test of ABV or age."
    ),
    "nose" to TastingGuide(
        "Nech whiskey chvíli odpočinout, přivoň krátce a opakovaně. Nejdřív zachyť celkový dojem, potom konkrétní vůně.",
        "Let the whiskey rest, then nose it gently in short passes. Notice the overall impression first, then identify specific aromas."
    ),
    "nose.intensity" to TastingGuide(
        "Ohodnoť, jak snadno a silně se vůně projeví při běžném přivonění. Přibližuj nos postupně; alkohol může intenzitu zkreslit.",
        "Rate how readily and strongly the aroma appears with a normal nosing. Approach gradually; alcohol vapour can distort intensity."
    ),
    "nose.maturity" to TastingGuide(
        "Zapiš dojem z vyzrálosti vůně, nikoli odhad přesného počtu let. Vyšší stáří nemusí automaticky znamenat lepší výsledek.",
        "Record the impression of maturity, not an exact age estimate. Older does not automatically mean better."
    ),
    "nose.cask" to TastingGuide(
        "Zaznamenej všechny tóny, které vnímáš. Dřevo, vanilka, koření či víno mohou ukazovat na více vlivů sudu.",
        "Select all cask-related notes you detect. Wood, vanilla, spice or wine can point to more than one cask influence."
    ),
    "nose.grain" to TastingGuide(
        "Zaznamenej všechny obilné a sladové tóny. Vůně sama o sobě nemusí spolehlivě odhalit přesnou recepturu.",
        "Select all grain and malt notes you detect. Aroma alone may not reliably reveal the exact mash bill."
    ),
    "nose.smoke" to TastingGuide(
        "Hodnoť kouřový dojem odděleně od jeho příčin: může připomínat oheň, pražení nebo rašelinu.",
        "Rate the smoky impression separately from its possible source; it may suggest fire, roasting or peat."
    ),
    "aroma.fruit" to TastingGuide(
        "Rozlišuj čerstvé, zralé a sušené ovoce; všímej si také citrusové kůry a peckovin.",
        "Distinguish fresh, ripe and dried fruit, and notice whether the impression suggests citrus peel or stone fruit."
    ),
    "aroma.sweet" to TastingGuide(
        "Zaznamenej sladké dojmy jako vůni, i když whiskey sama nemusí obsahovat cukr. Rozlišuj dezertní, medové a obilné tóny.",
        "Record sweetness as an aroma impression; the whiskey need not contain sugar. Separate dessert-like, honeyed and cereal notes."
    ),
    "aroma.wood" to TastingGuide(
        "Odděl hřejivé koření od štiplavého alkoholového pálení. Dřevité tóny mohou působit suchým, sladkým i kořeněným dojmem.",
        "Separate warming spice from sharp alcohol burn. Oak can come across as dry, sweet or spicy."
    ),
    "aroma.green" to TastingGuide(
        "Všímej si květin, bylin, trávy a jehličí. Zapiš, zda působí čerstvě, suše nebo parfémově.",
        "Notice floral, herbal, grassy and pine-like aromas. Record whether they seem fresh, dry or perfumed."
    ),
    "aroma.roasted" to TastingGuide(
        "Rozliš pražené obilí, kávu, dřevěný kouř a rašelinný kouř. Zapiš konkrétní podobu i sílu dojmu.",
        "Distinguish roasted grain, coffee, wood smoke and peat smoke. Note both the character and its intensity."
    ),
    "aroma.wine" to TastingGuide(
        "Hledej vinné či sušeně ovocné dojmy a popiš jejich intenzitu. Samotná rozinka nebo švestka neurčuje konkrétní typ sudu.",
        "Look for wine-like or dried-fruit impressions and describe their strength. Raisin or plum notes alone do not identify a cask."
    ),
    "aroma.savoury" to TastingGuide(
        "Zemité, slané a bylinné tóny zapisuj jen tehdy, když je skutečně vnímáš; pomůže přirovnání k přírodnímu prostředí.",
        "Record earthy, saline or herbal notes only when you actually perceive them; comparisons to natural settings can help."
    ),
    "aroma.unusual" to TastingGuide(
        "Neobvyklé tóny popiš co nejkonkrétněji a bez hodnocení. Pokud jsou nepříjemné, poznamenej jejich intenzitu a vývoj.",
        "Describe unusual notes as specifically and neutrally as possible. If unpleasant, note their intensity and how they develop."
    ),
    "nose.custom" to TastingGuide(
        "Přidej vlastní konkrétní přirovnání. Použij slova, která ti pomohou stejnou vůni rozpoznat i při další degustaci.",
        "Add your own specific association. Choose wording that will help you recognize the aroma in a future tasting."
    ),
    "nose.notes" to TastingGuide(
        "Zapisuj pořadí a změny vůní v čase, případně jak se změnily po přidání kapky vody.",
        "Note the order and evolution of aromas over time, including any change after adding a drop of water."
    ),
    "palate" to TastingGuide(
        "Ochutnej malé množství, nech ho rozprostřít po ústech a všímej si prvního dojmu i toho, co se objeví později.",
        "Take a small sip, let it coat your mouth and notice both the first impression and what develops afterward."
    ),
    "palate.tastes" to TastingGuide(
        "Vyber základní chuťové vjemy, které opravdu rozpoznáš. Vůně ovoce či kouře může ovlivnit dojem, ale není totéž co základní chuť.",
        "Select the basic tastes you can actually identify. Fruit or smoke aromas may shape perception but are not the same as basic tastes."
    ),
    "palate.flavors" to TastingGuide(
        "Vyber konkrétní chuťové tóny, které při doušku opravdu rozpoznáš. Jde o přirovnání vjemů, ne o přísady whiskey.",
        "Select the specific flavour notes you can actually detect on the sip. These are sensory associations, not ingredients in the whiskey."
    ),
    "palate.flavor.sweet" to TastingGuide(
        "Rozlišuj sladké chuťové asociace, například med, karamel či pečivo; nemusí znamenat přítomnost cukru.",
        "Distinguish sweet flavour associations such as honey, caramel or baked goods; they do not imply added sugar."
    ),
    "palate.flavor.fruity" to TastingGuide(
        "Všímej si rozdílu mezi čerstvým, citrusovým, bobulovým a sušeným ovocem.",
        "Notice whether the fruit impression is fresh, citrus-like, berry-like or dried."
    ),
    "palate.flavor.floral" to TastingGuide(
        "Květinové tóny mohou připomínat květy, byliny nebo parfém; vyber jen ty, které skutečně vnímáš.",
        "Floral notes may suggest blossoms, herbs or perfume; select only those you can actually perceive."
    ),
    "palate.flavor.spice" to TastingGuide(
        "Zaznamenej konkrétní koření a odliš je od samotného pálivého pocitu alkoholu.",
        "Record the specific spices and distinguish them from the alcohol's prickling sensation."
    ),
    "palate.flavor.grain" to TastingGuide(
        "Hledej sladové, obilné či pečivové tóny; samy o sobě neurčují přesné složení rmutu.",
        "Look for malty, cereal or bread-like notes; they do not identify the exact mash bill by themselves."
    ),
    "palate.flavor.nutty" to TastingGuide(
        "Zkus rozlišit jednotlivé druhy ořechů, případně pražený nebo marcipánový dojem.",
        "Try to distinguish individual nuts, or a roasted or marzipan-like impression."
    ),
    "palate.flavor.earthy" to TastingGuide(
        "Zaznamenej dřevité a přírodní tóny jako dub, kůže, tráva či rašelina.",
        "Record woody and natural notes such as oak, leather, grass or peat."
    ),
    "palate.alcohol" to TastingGuide(
        "Sleduj hřejivost a štiplavost při doušku. Je to vjem síly alkoholu, nikoli přesné měření procent.",
        "Notice warmth and prickle on the sip. This is a sensory impression of alcohol strength, not an ABV measurement."
    ),
    "palate.body" to TastingGuide(
        "Ohodnoť, jakou má tekutina v ústech váhu a plnost. Všímej si, zda působí lehce, nebo pokrývá patro.",
        "Rate the liquid's weight and fullness in your mouth. Notice whether it feels light or coats the palate."
    ),
    "palate.texture" to TastingGuide(
        "Popisuj hmatový pocit na jazyku a patře, například krémovost, suchost či svíravost; neplést s chutí.",
        "Describe the tactile feel on the tongue and palate, such as creaminess, dryness or astringency; keep it separate from taste."
    ),
    "palate.balance" to TastingGuide(
        "Zvaž, zda některá složka nepřebíjí ostatní a zda spolu chutě působí soudržně. Pokud něco dominuje, pojmenuj to.",
        "Consider whether one element overwhelms the others and whether the flavours feel integrated. Name anything that dominates."
    ),
    "palate.notes" to TastingGuide(
        "Poznamenej pořadí chutí během doušku a jejich proměnu po polknutí. Voda může některé tóny zvýraznit.",
        "Record the order of flavours on the sip and how they change after swallowing. Water may reveal additional notes."
    ),
    "finish" to TastingGuide(
        "Po polknutí chvíli počkej a sleduj, jak dlouho a jakým způsobem vjemy doznívají.",
        "After swallowing, wait and notice how long the sensations last and how they evolve."
    ),
    "finish.length" to TastingGuide(
        "Délku měř podle toho, jak dlouho zůstává chuť zřetelně vnímatelná, ne podle samotného hřejivého pocitu.",
        "Judge length by how long the flavour remains clearly perceptible, not by warmth alone."
    ),
    "finish.complexity" to TastingGuide(
        "Všímej si, zda dozvuk zůstává stejný, nebo se postupně objevují nové vrstvy. Více tónů samo o sobě neznamená lepší whiskey.",
        "Notice whether the finish stays constant or reveals new layers. More notes alone do not make a whiskey better."
    ),
    "finish.notes" to TastingGuide(
        "Zapiš hlavní doznívající tóny, jejich délku a případnou změnu od prvního doušku.",
        "Record the main lingering notes, their duration and any change from the initial sip."
    ),
    "assessment" to TastingGuide(
        "Toto je osobní odhad. Pokud znáš údaje z etikety, odliš je od vlastního tipu.",
        "This is your personal estimate. If you know the label details, distinguish them from your own guess."
    ),
    "assessment.grain" to TastingGuide(
        "Odhadni všechny obiloviny, které mohou být ve směsi. Ber je jako hypotézu, kterou může potvrdit etiketa nebo výrobce.",
        "Select every grain you think may be in the mash bill. Treat the choices as a guess to compare with the label or producer details."
    ),
    "assessment.barrel" to TastingGuide(
        "Může jít o směs whiskey z více typů sudů. Vyber všechny možnosti, které považuješ za pravděpodobné.",
        "A whiskey may combine spirits from different cask types. Select all options you consider plausible."
    ),
    "assessment.age" to TastingGuide(
        "Odhad věku je subjektivní a může se od skutečné doby zrání lišit. Nezaměňuj vyzrálý charakter za vysoký věk.",
        "Age is a subjective estimate and may differ from actual maturation time. Do not equate mature character with high age."
    ),
    "assessment.distillery" to TastingGuide(
        "Zapiš vlastní odhad palírny ještě před odhalením etikety. Nejistotu můžeš později porovnat se skutečným údajem.",
        "Record your distillery guess before revealing the label. Compare your impression with the confirmed detail afterward."
    ),
    "assessment.country" to TastingGuide(
        "Země původu je tip podle stylu a poznámek. Pokud ji znáš z etikety, zapiš skutečný údaj.",
        "Country of origin is a style-based guess. If you know it from the label, record the confirmed detail."
    ),
    "facts.country" to TastingGuide(
        "Zapiš zemi původu uvedenou na lahvi. Tento údaj se používá pro seskupování ochutnávek na úvodní obrazovce.",
        "Enter the country shown on the bottle. This confirmed value is used to group tastings on the home screen."
    ),
    "tasting.notes" to TastingGuide(
        "Zachyť cokoli dalšího, co chceš uchovat: kontext degustace, srovnání nebo poznámky po odhalení lahve.",
        "Capture anything else worth keeping, such as tasting context, comparisons or notes after revealing the bottle."
    ),
    "assessment.guess" to TastingGuide(
        "Zapiš vlastní odhad stylu nebo konkrétní whiskey. Později ho můžeš porovnat s etiketou.",
        "Write your guess at the style or identity. You can compare it with the label later."
    ),
    "scores" to TastingGuide(
        "Používej škálu konzistentně a hodnoť jednotlivé části nezávisle. Skóre vyjadřuje tvou preferenci, ne objektivní kvalitu.",
        "Use the scale consistently and rate each part independently. The score reflects your preference, not objective quality."
    )
)

private val guideKeysByLabel = mapOf(
    "Vzhled ve sklenici" to "appearance", "Appearance" to "appearance",
    "Vůně" to "nose", "Nose" to "nose", "Chuť" to "palate", "Palate" to "palate",
    "Dozvuk" to "finish", "Finish" to "finish",
    "Závěrečné zařazení" to "assessment", "Final Assessment" to "assessment",
    "Osobní skóre" to "scores", "Personal scores" to "scores",
    "Barva" to "look.shade", "Color" to "look.shade",
    "Čirost (opacity)" to "look.clarity", "Clarity (Opacity)" to "look.clarity",
    "Usazeniny" to "look.sediment", "Sediments" to "look.sediment",
    "Viskozita (stopy po skle)" to "look.viscosity", "Viscosity (Legs)" to "look.viscosity",
    "Intenzita" to "nose.intensity", "Intensity" to "nose.intensity",
    "Zralost" to "nose.maturity", "Age" to "nose.maturity",
    "Sud" to "nose.cask", "Barrel" to "nose.cask",
    "Obilí" to "nose.grain", "Grain" to "nose.grain",
    "Kouř" to "nose.smoke", "Smoke" to "nose.smoke",
    "Jiné aroma" to "nose.custom", "Other aroma" to "nose.custom",
    "Volné poznámky k vůni" to "nose.notes", "Free notes on the nose" to "nose.notes",
    "Chuťové vjemy" to "palate.tastes", "Flavor" to "palate.tastes",
    "Chuťové tóny" to "palate.flavors", "Flavor notes" to "palate.flavors",
    "Síla alkoholu" to "palate.alcohol", "Proof" to "palate.alcohol",
    "Plnost" to "palate.body", "Body" to "palate.body",
    "Textura" to "palate.texture", "Texture" to "palate.texture",
    "Vyniká některá složka? Která?" to "palate.balance",
    "Does any element dominate? If yes, what?" to "palate.balance",
    "Poznámky k chuti" to "palate.notes", "Palate notes" to "palate.notes",
    "Délka" to "finish.length", "Length" to "finish.length",
    "Komplexita" to "finish.complexity", "Complexity" to "finish.complexity",
    "Poznámky k dozvuku" to "finish.notes", "Finish notes" to "finish.notes",
    "Odhadované stáří (roky)" to "assessment.age", "Age Range (years)" to "assessment.age",
    "Age (guess)" to "assessment.age", "Estimated age (years)" to "assessment.age",
    "Odhad palírny" to "assessment.distillery", "Distillery (guess)" to "assessment.distillery",
    "Odhad země původu" to "assessment.country", "Country of Origin (guess)" to "assessment.country",
    "Země původu" to "assessment.country", "Country of Origin" to "assessment.country",
    "Odhad obilí" to "assessment.grain", "Grain (guess)" to "assessment.grain",
    "Odhad sudu" to "assessment.barrel", "Cask (guess)" to "assessment.barrel",
    "Země z etikety" to "facts.country", "Country on label" to "facts.country",
    "Závěrečné poznámky" to "tasting.notes", "Final notes" to "tasting.notes",
    "Odhad whiskey" to "assessment.guess", "Whiskey / expression guess" to "assessment.guess",
    "Jaký druh whiskey to podle tebe je?" to "assessment.guess",
    "What do you think this whiskey is?" to "assessment.guess"
)

private fun guideKeyForLabel(label: String) = guideKeysByLabel[label]

private fun localizedTerm(term: String, english: Boolean): String {
    if (!english) return term
    return aromaGroups.asSequence()
        .flatMap { it.choices.asSequence() }
        .firstOrNull { it.id == term }
        ?.english
        ?: mapOf(
            "Ovoce" to "Fruit", "Citrusy" to "Citrus", "Květiny" to "Floral",
            "Sladké" to "Sweet", "Dřevo" to "Oak", "Koření" to "Spice",
            "Karamel" to "Caramel", "Ořechy" to "Nuts", "Uzené" to "Smoky",
            "Rašelinové" to "Peaty", "Kožené" to "Leathery", "Čokoláda" to "Chocolate",
            "Vanilka" to "Vanilla"
        )[term]
        ?: term
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = WhiskeyDatabase.get(this)
        val preferences = getSharedPreferences("whislog_preferences", MODE_PRIVATE)
        setContent {
            val tastingEntriesFlow: Flow<List<TastingEntry>?> = remember(database) {
                database.tastingDao().observeAll().map { it }
            }
            val tastingEntriesState by tastingEntriesFlow.collectAsStateWithLifecycle(
                initialValue = null
            )
            val tastingEntries = tastingEntriesState.orEmpty()
            var showStartupSplash by rememberSaveable { mutableStateOf(true) }
            LaunchedEffect(Unit) {
                delay(1200)
                showStartupSplash = false
            }
            var english by rememberSaveable {
                mutableStateOf(preferences.getBoolean("english", true))
            }
            var accentId by rememberSaveable {
                mutableStateOf(preferences.getString("accent", AccentPalette.HONEY.id) ?: AccentPalette.HONEY.id)
            }
            var darkMode by rememberSaveable {
                mutableStateOf(preferences.getBoolean("dark_mode", true))
            }
            var showTastingLabel by rememberSaveable {
                mutableStateOf(preferences.getBoolean("show_tasting_label", true))
            }
            var showLevelProgress by rememberSaveable {
                mutableStateOf(preferences.getBoolean("show_level_progress", true))
            }
            var visibleGroupingCodes by rememberSaveable {
                mutableStateOf(
                    preferences.getString(
                        "visible_grouping_modes",
                        defaultVisibleGroupingCodes
                    ) ?: defaultVisibleGroupingCodes
                )
            }
            val visibleGroupingModes = remember(visibleGroupingCodes) {
                parseVisibleGroupingModes(visibleGroupingCodes)
            }
            var customOptionsJson by rememberSaveable {
                mutableStateOf(preferences.getString("custom_options", "{}") ?: "{}")
            }
            val globalCustomOptions = remember(customOptionsJson) { parseProfile(customOptionsJson) }
            WhiskeyTheme(AccentPalette.fromId(accentId), darkMode) {
                if (showStartupSplash) {
                    StartupSplash(english, tastingEntries, showLevelProgress)
                } else {
                    TastingApp(
                        database = database,
                        entriesState = tastingEntriesState,
                        english = english,
                        accentId = accentId,
                        darkMode = darkMode,
                        showTastingLabel = showTastingLabel,
                        showLevelProgress = showLevelProgress,
                        visibleGroupingModes = visibleGroupingModes,
                        globalCustomOptions = globalCustomOptions,
                        onLanguageChange = {
                            english = it
                            preferences.edit().putBoolean("english", it).apply()
                        },
                        onAccentChange = {
                            accentId = it
                            preferences.edit().putString("accent", it).apply()
                        },
                        onDarkModeChange = {
                            darkMode = it
                            preferences.edit().putBoolean("dark_mode", it).apply()
                        },
                        onShowTastingLabelChange = {
                            showTastingLabel = it
                            preferences.edit().putBoolean("show_tasting_label", it).apply()
                        },
                        onShowLevelProgressChange = {
                            showLevelProgress = it
                            preferences.edit().putBoolean("show_level_progress", it).apply()
                        },
                        onVisibleGroupingModesChange = {
                            visibleGroupingCodes = serializeVisibleGroupingModes(it)
                            preferences.edit()
                                .putString("visible_grouping_modes", visibleGroupingCodes)
                                .apply()
                        },
                        onAddGlobalCustomOption = { key, value ->
                            val existing = globalCustomOptions[key].orEmpty()
                            if (existing.none { it.equals(value, ignoreCase = true) }) {
                                customOptionsJson = serializeProfile(globalCustomOptions + (key to (existing + value)))
                                preferences.edit().putString("custom_options", customOptionsJson).apply()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StartupSplash(
    english: Boolean,
    tastingEntries: List<TastingEntry>,
    showLevelProgress: Boolean
) {
    val background = Color(0xFF2A1710)
    val foreground = Color(0xFFF2E5D2)
    val level = calculateTastingLevel(tastingEntries)
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = background
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            StartupSplashLogo(
                modifier = Modifier.size(width = 240.dp, height = 160.dp),
                foreground = foreground,
                english = english,
                progress = if (showLevelProgress) level.progress else 0f
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = "WhisLog",
                color = foreground,
                fontSize = 32.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.2.sp
            )
            if (showLevelProgress) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = buildString {
                        if (level.level == 0) {
                            append(tr(english, "Úroveň 0", "Level 0"))
                        } else {
                            append(tr(english, "Úroveň ${level.level}", "Level ${level.level}"))
                        }
                        append(" · ${level.tastingsInLevel}/${level.tastingsRequired} ")
                        append(tr(english, "ochutnávek", "tastings"))
                        if (level.countriesRequired > 0) {
                            append(" · ${level.countriesFound.coerceAtMost(level.countriesRequired)}/${level.countriesRequired} ")
                            append(tr(english, "země", "countries"))
                        }
                        if (level.needsIslayWhiskey && !level.hasIslayWhiskey) {
                            append(" · ")
                            append(tr(english, "chybí whiskey z Islay", "Islay whisky still needed"))
                        }
                        if (level.needsMatureWhiskey && !level.hasMatureWhiskey) {
                            append(" · ")
                            append(tr(english, "chybí whiskey starší než 15 let", "whiskey older than 15 years still needed"))
                        }
                        if (level.needsNasWhiskey && !level.hasNasWhiskey) {
                            append(" · ")
                            append(tr(english, "chybí NAS whiskey", "NAS whisky still needed"))
                        }
                        append(tr(english, " do další úrovně", " to next level"))
                    },
                    color = foreground.copy(alpha = 0.82f),
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun StartupSplashLogo(
    modifier: Modifier = Modifier,
    foreground: Color,
    english: Boolean,
    progress: Float
) {
    val outlineColor = Color(0xFFF2E5D2)
    val whiskeyColor = Color(0xFFD98B2B)
    val parchmentColor = Color(0xFFD8BD83)
    val quillColor = Color(0xFFB88A4D)
    Canvas(
        modifier = modifier.semantics {
            contentDescription = tr(
                english,
                "Sklenka Glencairn, pergamen a opeřené pero",
                "Glencairn glass, parchment and feather quill"
            )
        }
    ) {
        val w = size.width
        val h = size.height
        fun x(fraction: Float) = w * fraction
        fun y(fraction: Float) = h * fraction

        val glass = Path().apply {
            moveTo(x(0.13f), y(0.10f))
            cubicTo(x(0.14f), y(0.32f), x(0.09f), y(0.49f), x(0.07f), y(0.62f))
            cubicTo(x(0.05f), y(0.73f), x(0.16f), y(0.77f), x(0.26f), y(0.79f))
            lineTo(x(0.26f), y(0.87f))
            cubicTo(x(0.18f), y(0.89f), x(0.16f), y(0.92f), x(0.16f), y(0.94f))
            cubicTo(x(0.16f), y(0.97f), x(0.26f), y(0.98f), x(0.30f), y(0.98f))
            cubicTo(x(0.37f), y(0.98f), x(0.44f), y(0.97f), x(0.44f), y(0.94f))
            cubicTo(x(0.44f), y(0.92f), x(0.42f), y(0.89f), x(0.34f), y(0.87f))
            lineTo(x(0.34f), y(0.79f))
            cubicTo(x(0.44f), y(0.77f), x(0.55f), y(0.73f), x(0.53f), y(0.62f))
            cubicTo(x(0.51f), y(0.49f), x(0.46f), y(0.32f), x(0.47f), y(0.10f))
            close()
        }
        val bowl = Path().apply {
            moveTo(x(0.13f), y(0.10f))
            cubicTo(x(0.14f), y(0.32f), x(0.09f), y(0.49f), x(0.07f), y(0.62f))
            cubicTo(x(0.05f), y(0.73f), x(0.16f), y(0.77f), x(0.26f), y(0.79f))
            lineTo(x(0.34f), y(0.79f))
            cubicTo(x(0.44f), y(0.77f), x(0.55f), y(0.73f), x(0.53f), y(0.62f))
            cubicTo(x(0.51f), y(0.49f), x(0.46f), y(0.32f), x(0.47f), y(0.10f))
            close()
        }
        val parchment = Path().apply {
            moveTo(x(0.59f), y(0.43f))
            cubicTo(x(0.69f), y(0.39f), x(0.81f), y(0.40f), x(0.91f), y(0.44f))
            lineTo(x(0.90f), y(0.86f))
            cubicTo(x(0.80f), y(0.82f), x(0.69f), y(0.84f), x(0.59f), y(0.88f))
            close()
        }
        val feather = Path().apply {
            moveTo(x(0.67f), y(0.64f))
            cubicTo(x(0.65f), y(0.44f), x(0.76f), y(0.25f), x(0.91f), y(0.17f))
            cubicTo(x(0.95f), y(0.37f), x(0.86f), y(0.55f), x(0.67f), y(0.64f))
            close()
        }
        val quillDetails = Path().apply {
            moveTo(x(0.62f), y(0.82f))
            lineTo(x(0.91f), y(0.18f))
            moveTo(x(0.70f), y(0.64f))
            lineTo(x(0.66f), y(0.54f))
            moveTo(x(0.75f), y(0.53f))
            lineTo(x(0.72f), y(0.43f))
            moveTo(x(0.80f), y(0.42f))
            lineTo(x(0.78f), y(0.33f))
        }
        val strokeWidth = 2.dp.toPx()
        val liquidProgress = progress.coerceIn(0f, 1f)
        if (liquidProgress > 0f) {
            clipPath(bowl) {
                val bowlBottom = y(0.79f)
                val liquidTop = bowlBottom - ((bowlBottom - y(0.10f)) * liquidProgress)
                val filledHeight = bowlBottom - liquidTop
                drawRect(
                    color = whiskeyColor,
                    topLeft = Offset(0f, liquidTop),
                    size = androidx.compose.ui.geometry.Size(w, filledHeight)
                )
            }
        }
        drawPath(parchment, parchmentColor)
        drawPath(parchment, outlineColor.copy(alpha = 0.85f), style = Stroke(width = 1.5.dp.toPx()))
        drawPath(feather, quillColor)
        drawPath(feather, outlineColor, style = Stroke(width = 1.5.dp.toPx()))
        drawPath(quillDetails, outlineColor, style = Stroke(width = 1.5.dp.toPx()))
        drawPath(glass, outlineColor, style = Stroke(width = strokeWidth))
        drawLine(
            outlineColor,
            start = Offset(x(0.13f), y(0.10f)),
            end = Offset(x(0.47f), y(0.10f)),
            strokeWidth = strokeWidth
        )
        drawLine(
            foreground.copy(alpha = 0.7f),
            start = Offset(x(0.08f), y(0.62f)),
            end = Offset(x(0.52f), y(0.62f)),
            strokeWidth = 1.dp.toPx()
        )
    }
}

@Composable
private fun WhiskeyTheme(palette: AccentPalette, darkMode: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkMode) {
            androidx.compose.material3.darkColorScheme(
                primary = palette.darkPrimary,
                onPrimary = Color(0xFF171717),
                primaryContainer = palette.darkContainer,
                onPrimaryContainer = palette.onDarkContainer,
                secondary = palette.darkPrimary,
                background = Color(0xFF121212),
                surface = Color(0xFF121212),
                surfaceVariant = Color(0xFF242424)
            )
        } else {
            androidx.compose.material3.lightColorScheme(
                primary = palette.primary,
                onPrimary = Color.White,
                primaryContainer = palette.container,
                onPrimaryContainer = palette.onContainer,
                secondary = palette.primary,
                background = Color.White,
                surface = Color.White
            )
        },
        content = content
    )
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun TastingApp(
    database: WhiskeyDatabase,
    entriesState: List<TastingEntry>?,
    english: Boolean,
    accentId: String,
    darkMode: Boolean,
    showTastingLabel: Boolean,
    showLevelProgress: Boolean,
    visibleGroupingModes: Set<TastingGrouping>,
    globalCustomOptions: Map<String, List<String>>,
    onLanguageChange: (Boolean) -> Unit,
    onAccentChange: (String) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onShowTastingLabelChange: (Boolean) -> Unit,
    onShowLevelProgressChange: (Boolean) -> Unit,
    onVisibleGroupingModesChange: (Set<TastingGrouping>) -> Unit,
    onAddGlobalCustomOption: (String, String) -> Unit
) {
    val entries = entriesState.orEmpty()
    val entriesLoaded = entriesState != null
    val tastingLevel = remember(entries) { calculateTastingLevel(entries) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var showEditor by rememberSaveable { mutableStateOf(false) }
    var showSummary by rememberSaveable { mutableStateOf(false) }
    var showComparison by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showLevelProgressDetails by rememberSaveable { mutableStateOf(false) }
    var editingEntryId by rememberSaveable { mutableStateOf<Long?>(null) }
    var viewingEntryId by rememberSaveable { mutableStateOf<Long?>(null) }
    val editingEntry = entries.firstOrNull { it.id == editingEntryId }
    val viewingEntry = entries.firstOrNull { it.id == viewingEntryId }
    var missingTasting by rememberSaveable { mutableStateOf(false) }
    var pendingDeletion by remember { mutableStateOf<TastingEntry?>(null) }
    var levelUpTarget by remember { mutableStateOf<Int?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var grouping by rememberSaveable { mutableStateOf(TastingGrouping.DATE) }
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
    var backupStatus by remember { mutableStateOf<BackupUiStatus?>(null) }
    var isWritingTasting by remember { mutableStateOf(false) }
    var showTastingStorageError by remember { mutableStateOf(false) }
    var catalogSettingsStatus by rememberSaveable { mutableStateOf("") }
    var isLoadingCatalogSettings by remember { mutableStateOf(false) }
    var isUpdatingCatalog by remember { mutableStateOf(false) }
    var hasDownloadedCatalog by remember { mutableStateOf(false) }

    LaunchedEffect(visibleGroupingModes) {
        if (grouping !in visibleGroupingModes) {
            grouping = TastingGrouping.values().first { it in visibleGroupingModes }
        }
    }

    LaunchedEffect(showSettings, english) {
        if (!showSettings) return@LaunchedEffect
        isLoadingCatalogSettings = true
        catalogSettingsStatus = tr(
            english,
            "Načítám stav katalogu…",
            "Checking catalog status…"
        )
        try {
            hasDownloadedCatalog = withContext(Dispatchers.IO) {
                isBottleCatalogDownloaded(context)
            }
            val catalog = withContext(Dispatchers.IO) { readBottleCatalog(context) }
            catalogSettingsStatus = tr(
                english,
                "Aktivní katalog: ${catalog.entries.size} lahví (vydání ${catalog.release}). " +
                    if (hasDownloadedCatalog) "Používá se stažená aktualizace." else "Používá se verze v aplikaci.",
                "Active catalog: ${catalog.entries.size} bottles (release ${catalog.release}). " +
                    if (hasDownloadedCatalog) "The downloaded update is in use." else "The bundled version is in use."
            )
        } catch (_: IOException) {
            catalogSettingsStatus = tr(
                english,
                "Katalog se nepodařilo načíst.",
                "Could not read the bottle catalog."
            )
        } catch (_: JSONException) {
            catalogSettingsStatus = tr(
                english,
                "Katalog má neplatný formát.",
                "The bottle catalog has an invalid format."
            )
        } finally {
            isLoadingCatalogSettings = false
        }
    }

    fun updateBottleCatalogFromSettings() {
        if (isUpdatingCatalog || isLoadingCatalogSettings) return
        isUpdatingCatalog = true
        catalogSettingsStatus = tr(
            english,
            "Stahuji katalog lahví…",
            "Downloading bottle catalog…"
        )
        scope.launch {
            try {
                val catalog = withContext(Dispatchers.IO) {
                    downloadBottleCatalog(context)
                }
                hasDownloadedCatalog = true
                catalogSettingsStatus = tr(
                    english,
                    "Katalog aktualizován: ${catalog.entries.size} lahví (vydání ${catalog.release}).",
                    "Catalog updated: ${catalog.entries.size} bottles (release ${catalog.release})."
                )
            } catch (error: IOException) {
                catalogSettingsStatus = tr(
                    english,
                    "Aktualizace katalogu selhala: ${error.message ?: "neznámá chyba"}",
                    "Catalog update failed: ${error.message ?: "unknown error"}"
                )
            } catch (_: JSONException) {
                catalogSettingsStatus = tr(
                    english,
                    "Stažený katalog má neplatný formát.",
                    "The downloaded catalog has an invalid format."
                )
            } finally {
                isUpdatingCatalog = false
            }
        }
    }

    fun restoreBundledBottleCatalog() {
        if (isUpdatingCatalog || isLoadingCatalogSettings) return
        isUpdatingCatalog = true
        scope.launch {
            try {
                val catalog = withContext(Dispatchers.IO) {
                    val catalogFile = bottleCatalogFile(context)
                    if (catalogFile.exists() && !catalogFile.delete()) {
                        throw IOException("Could not remove the downloaded catalog.")
                    }
                    readBottleCatalog(context)
                }
                hasDownloadedCatalog = false
                catalogSettingsStatus = tr(
                    english,
                    "Stažená aktualizace byla odebrána. Používá se katalog aplikace (${catalog.entries.size} lahví, vydání ${catalog.release}).",
                    "The downloaded update was removed. The bundled catalog is now in use (${catalog.entries.size} bottles, release ${catalog.release})."
                )
            } catch (_: IOException) {
                hasDownloadedCatalog = withContext(Dispatchers.IO) {
                    isBottleCatalogDownloaded(context)
                }
                catalogSettingsStatus = tr(
                    english,
                    "Staženou aktualizaci se nepodařilo odebrat nebo načíst základní katalog.",
                    "Could not remove the downloaded update or read the bundled catalog."
                )
            } catch (_: JSONException) {
                hasDownloadedCatalog = withContext(Dispatchers.IO) {
                    isBottleCatalogDownloaded(context)
                }
                catalogSettingsStatus = tr(
                    english,
                    "Základní katalog aplikace má neplatný formát.",
                    "The bundled catalog has an invalid format."
                )
            } finally {
                isUpdatingCatalog = false
            }
        }
    }

    LaunchedEffect(entriesState, editingEntryId, viewingEntryId, showEditor, showSummary) {
        if (!entriesLoaded) return@LaunchedEffect
        if (showEditor && editingEntryId != null && editingEntry == null) {
            showEditor = false
            editingEntryId = null
            missingTasting = true
        }
        if (showSummary && viewingEntryId != null && viewingEntry == null) {
            showSummary = false
            viewingEntryId = null
            missingTasting = true
        }
    }

    fun showBackupError(error: Throwable) {
        backupStatus = BackupUiStatus(
            title = tr(english, "Záloha se nezdařila", "Backup failed"),
            message = backupErrorMessage(english, error)
        )
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { destination ->
        if (destination != null) {
            scope.launch {
                backupStatus = BackupUiStatus(
                    tr(english, "Vytvářím zálohu", "Creating backup"),
                    tr(english, "Čekejte prosím…", "Please wait…"),
                    running = true
                )
                try {
                    BackupArchive.export(context, database, destination)
                    backupStatus = BackupUiStatus(
                        tr(english, "Záloha vytvořena", "Backup created"),
                        tr(
                            english,
                            "Ochutnávky a fotografie lahví byly uloženy.",
                            "Your tastings and bottle photos have been saved."
                        )
                    )
                } catch (error: IOException) {
                    showBackupError(error)
                } catch (error: JSONException) {
                    showBackupError(error)
                } catch (error: SQLiteException) {
                    showBackupError(error)
                } catch (error: SecurityException) {
                    showBackupError(error)
                } catch (error: IllegalArgumentException) {
                    showBackupError(error)
                }
            }
        }
    }
    val importBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { source ->
        pendingImportUri = source
    }

    fun importBackup(uri: Uri, mode: BackupImportMode) {
        scope.launch {
            backupStatus = BackupUiStatus(
                tr(english, "Obnovuji zálohu", "Restoring backup"),
                tr(english, "Čekejte prosím…", "Please wait…"),
                running = true
            )
            try {
                val result = BackupArchive.import(context, database, uri, mode)
                val description = when (mode) {
                    BackupImportMode.ADD_MISSING -> tr(
                        english,
                        "Přidáno ochutnávek: ${result.importedCount}; již existujících přeskočeno: ${result.skippedCount}.",
                        "${result.importedCount} tastings added; ${result.skippedCount} existing tastings skipped."
                    )
                    BackupImportMode.REPLACE_ALL -> tr(
                        english,
                        "Obnoveno ochutnávek: ${result.importedCount}.",
                        "${result.importedCount} tastings restored."
                    )
                }
                backupStatus = BackupUiStatus(
                    tr(english, "Záloha obnovena", "Backup restored"),
                    if (result.photoCleanupWarnings > 0) {
                        description + tr(
                            english,
                            " Některé staré soubory fotografií se nepodařilo odstranit.",
                            " Some old photo files could not be removed."
                        )
                    } else {
                        description
                    }
                )
            } catch (error: IOException) {
                showBackupError(error)
            } catch (error: JSONException) {
                showBackupError(error)
            } catch (error: SQLiteException) {
                showBackupError(error)
            } catch (error: SecurityException) {
                showBackupError(error)
            } catch (error: IllegalArgumentException) {
                showBackupError(error)
            }
        }
    }

    LaunchedEffect(levelUpTarget) {
        if (levelUpTarget != null) {
            delay(2600)
            levelUpTarget = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlencairnIcon(english, Modifier.size(26.dp))
                        Text("Whiskey Notes")
                        if (tastingLevel.level > 0) {
                            Text(
                                text = " · ${tr(english, "Úroveň", "Level")} ${tastingLevel.level}",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                },
                actions = {
                    TextButton(onClick = { showSettings = true }) {
                        Text(if (english) "Settings" else "Nastavení")
                    }
                }
            )
        },
        floatingActionButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FloatingActionButton(
                    onClick = { showComparison = true },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Text(
                        "VS",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                FloatingActionButton(
                    onClick = {
                        editingEntryId = null
                        viewingEntryId = null
                        showSummary = false
                        showEditor = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Text("+")
                }
            }
        }
    ) { padding ->
        val matchingEntries = remember(entries, searchQuery, english) {
            val query = searchQuery.trim()
            entries.filter { entry ->
                query.isBlank() ||
                    listOf(
                        entry.name,
                        entry.distillery,
                        countryOfOrigin(entry),
                        actualBottleName(entry)
                    )
                        .any { it.contains(query, ignoreCase = true) } ||
                    entry.flavorTags.any { it.contains(query, ignoreCase = true) }
            }
        }
        val groups = remember(matchingEntries, grouping, english) {
            groupTastings(matchingEntries, grouping, english)
        }

        if (entries.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                if (showLevelProgress) {
                    LevelProgressCard(english, tastingLevel) {
                        showLevelProgressDetails = true
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(8.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        if (english) "No tastings yet" else "Zatím žádná ochutnávka",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        if (english) "Add your first whiskey with +."
                        else "Přidejte první whiskey tlačítkem +."
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
            ) {
                if (showLevelProgress) {
                    LevelProgressCard(english, tastingLevel) {
                        showLevelProgressDetails = true
                    }
                }
                Text(
                    "${matchingEntries.size} ${tr(english, "ochutnávek", "tastings")}",
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(tr(english, "Hledat whiskey", "Search whiskies"))
                    },
                    leadingIcon = { SearchIcon(english) },
                    singleLine = true
                )
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TastingGrouping.values()
                        .filter { it in visibleGroupingModes }
                        .forEach { mode ->
                            FilterChip(
                                selected = grouping == mode,
                                onClick = { grouping = mode },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                label = { Text(mode.label(english)) }
                            )
                        }
                }

                if (matchingEntries.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            tr(english, "Nic nenalezeno", "No tastings found"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            bottom = 80.dp
                        )
                    ) {
                        groups.forEach { group ->
                            if (group.title.isNotBlank()) {
                                item(key = "group-${group.title}") {
                                    Text(
                                        group.title,
                                        modifier = Modifier.padding(top = 12.dp, bottom = 2.dp),
                                        color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.sp
                                    )
                                }
                            }
                            itemsIndexed(group.entries, key = { _, entry -> entry.id }) { index, entry ->
                                TastingCard(
                                    entry = entry,
                                    english = english,
                                    showTastingLabel = showTastingLabel,
                                    onOpen = {
                                        viewingEntryId = entry.id
                                        showSummary = true
                                    },
                                    onEdit = {
                                        editingEntryId = entry.id
                                        viewingEntryId = null
                                        showEditor = true
                                    },
                                    onDelete = { pendingDeletion = entry }
                                )
                                if (index < group.entries.lastIndex) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showComparison) {
        TastingComparisonDialog(
            english = english,
            isSaving = isWritingTasting,
            globalCustomOptions = globalCustomOptions,
            onAddGlobalCustomOption = onAddGlobalCustomOption,
            onDismiss = { showComparison = false },
            onSave = { comparisonEntries ->
                if (!isWritingTasting) {
                    isWritingTasting = true
                    scope.launch {
                        try {
                            comparisonEntries.forEach { entry ->
                                database.tastingDao().insert(entry)
                            }
                            showComparison = false
                        } catch (_: SQLiteException) {
                            showTastingStorageError = true
                        } finally {
                            isWritingTasting = false
                        }
                    }
                }
            }
        )
    }

    if (showSummary) {
        viewingEntry?.let { entry ->
            TastingSummaryDialog(
                entry = entry,
                english = english,
                onDismiss = {
                    showSummary = false
                    viewingEntryId = null
                },
                onEdit = {
                    editingEntryId = entry.id
                    showSummary = false
                    showEditor = true
                },
                onDelete = { pendingDeletion = entry }
            )
        }
    }

    if (showLevelProgressDetails) {
        LevelProgressDetailsDialog(
            english = english,
            entries = entries,
            progress = tastingLevel,
            onDismiss = { showLevelProgressDetails = false }
        )
    }

    if (showEditor && (editingEntryId == null || editingEntry != null)) {
        TastingEditor(
            entry = editingEntry,
            english = english,
            globalCustomOptions = globalCustomOptions,
            onAddGlobalCustomOption = onAddGlobalCustomOption,
            isSaving = isWritingTasting,
            onDismiss = {
                showEditor = false
                showSummary = viewingEntryId != null
                editingEntryId = null
            },
            onSave = { entry ->
                if (!isWritingTasting) {
                    val oldPhotoPath = bottlePhotoPath(editingEntry)
                    val newPhotoPath = bottlePhotoPath(entry)
                    val previousLevel = tastingLevel.level
                    val updatedEntries = if (entry.id == 0L) {
                        entries + entry
                    } else {
                        entries.map { existing ->
                            if (existing.id == entry.id) entry else existing
                        }
                    }
                    val reachedLevel = calculateTastingLevel(updatedEntries).level
                    isWritingTasting = true
                    scope.launch {
                        try {
                            if (entry.id == 0L) database.tastingDao().insert(entry)
                            else database.tastingDao().update(entry)
                            if (reachedLevel > previousLevel) levelUpTarget = reachedLevel
                            if (oldPhotoPath != newPhotoPath) {
                                deleteBottlePhoto(context, oldPhotoPath)
                            }
                            showEditor = false
                            editingEntryId = null
                        } catch (_: SQLiteException) {
                            showTastingStorageError = true
                        } finally {
                            isWritingTasting = false
                        }
                    }
                }
            },
            onDelete = if (editingEntry != null) {
                { entry, discardUnsavedPhoto ->
                    if (!isWritingTasting) {
                        val photoPath = bottlePhotoPath(entry)
                        isWritingTasting = true
                        scope.launch {
                            try {
                                database.tastingDao().delete(entry)
                                deleteBottlePhoto(context, photoPath)
                                discardUnsavedPhoto()
                                showEditor = false
                                showSummary = false
                                editingEntryId = null
                                viewingEntryId = null
                            } catch (_: SQLiteException) {
                                showTastingStorageError = true
                            } finally {
                                isWritingTasting = false
                            }
                        }
                    }
                }
            } else null
        )
    }

    levelUpTarget?.let { level ->
        LevelUpCelebrationDialog(
            english = english,
            level = level,
            onDismiss = { levelUpTarget = null }
        )
    }

    pendingDeletion?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingDeletion = null },
            title = { Text(tr(english, "Smazat ochutnávku?", "Delete tasting?")) },
            text = {
                Text(
                    tr(
                        english,
                        "Tuto ochutnávku nelze po smazání obnovit.",
                        "This tasting cannot be recovered after deletion."
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (!isWritingTasting) {
                            val photoPath = bottlePhotoPath(entry)
                            isWritingTasting = true
                            scope.launch {
                                try {
                                    database.tastingDao().delete(entry)
                                    pendingDeletion = null
                                    deleteBottlePhoto(context, photoPath)
                                    showSummary = false
                                    viewingEntryId = null
                                } catch (_: SQLiteException) {
                                    showTastingStorageError = true
                                } finally {
                                    isWritingTasting = false
                                }
                            }
                        }
                    },
                    enabled = !isWritingTasting,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(tr(english, "Smazat", "Delete"))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeletion = null }) {
                    Text(tr(english, "Zrušit", "Cancel"))
                }
            }
        )
    }

    if (missingTasting) {
        AlertDialog(
            onDismissRequest = { missingTasting = false },
            title = { Text(tr(english, "Ochutnávka nenalezena", "Tasting not found")) },
            text = {
                Text(
                    tr(
                        english,
                        "Vybraný záznam už není v databázi.",
                        "The selected tasting is no longer in the database."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = { missingTasting = false }) {
                    Text(tr(english, "Hotovo", "Done"))
                }
            }
        )
    }

    if (showSettings) {
        SettingsDialog(
            english = english,
            accentId = accentId,
            darkMode = darkMode,
            showTastingLabel = showTastingLabel,
            showLevelProgress = showLevelProgress,
            visibleGroupingModes = visibleGroupingModes,
            catalogSettingsStatus = catalogSettingsStatus,
            isLoadingCatalog = isLoadingCatalogSettings,
            isUpdatingCatalog = isUpdatingCatalog,
            hasDownloadedCatalog = hasDownloadedCatalog,
            onLanguageChange = onLanguageChange,
            onAccentChange = onAccentChange,
            onDarkModeChange = onDarkModeChange,
            onShowTastingLabelChange = onShowTastingLabelChange,
            onShowLevelProgressChange = onShowLevelProgressChange,
            onVisibleGroupingModesChange = { modes ->
                onVisibleGroupingModesChange(modes)
                if (grouping !in modes) {
                    grouping = TastingGrouping.values().first { it in modes }
                }
            },
            onUpdateBottleCatalog = ::updateBottleCatalogFromSettings,
            onRestoreBundledBottleCatalog = ::restoreBundledBottleCatalog,
            onExportBackup = {
                showSettings = false
                val date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                exportBackupLauncher.launch("WhisLog-backup-$date.zip")
            },
            onImportBackup = {
                showSettings = false
                importBackupLauncher.launch(arrayOf("application/zip", "application/octet-stream"))
            },
            onDismiss = { showSettings = false }
        )
    }

    pendingImportUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingImportUri = null },
            title = { Text(tr(english, "Obnovit zálohu", "Restore backup")) },
            text = {
                Text(
                    tr(
                        english,
                        "Přidat jen chybějící ochutnávky, nebo nahradit všechny současné záznamy? Nahrazení smaže aktuální ochutnávky.",
                        "Add only missing tastings, or replace all current records? Replacing will delete current tastings."
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingImportUri = null
                        importBackup(uri, BackupImportMode.ADD_MISSING)
                    }
                ) {
                    Text(tr(english, "Přidat chybějící", "Add missing"))
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            pendingImportUri = null
                            importBackup(uri, BackupImportMode.REPLACE_ALL)
                        },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text(tr(english, "Nahradit vše", "Replace all"))
                    }
                    TextButton(onClick = { pendingImportUri = null }) {
                        Text(tr(english, "Zrušit", "Cancel"))
                    }
                }
            }
        )
    }

    backupStatus?.let { status ->
        AlertDialog(
            onDismissRequest = { if (!status.running) backupStatus = null },
            properties = DialogProperties(
                dismissOnBackPress = !status.running,
                dismissOnClickOutside = !status.running
            ),
            title = { Text(status.title) },
            text = { Text(status.message) },
            confirmButton = {
                if (!status.running) {
                    TextButton(onClick = { backupStatus = null }) {
                        Text(tr(english, "Hotovo", "Done"))
                    }
                }
            }
        )
    }

    if (showTastingStorageError) {
        AlertDialog(
            onDismissRequest = { showTastingStorageError = false },
            title = {
                Text(tr(english, "Databázi se nepodařilo aktualizovat", "Could not update the database"))
            },
            text = {
                Text(
                    tr(
                        english,
                        "Změna nebyla uložena. Záznam zůstal otevřený; zkontroluj volné místo a zkus akci znovu.",
                        "The change was not saved. The record remains open; check available storage and try again."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = { showTastingStorageError = false }) {
                    Text(tr(english, "Rozumím", "Got it"))
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TastingCard(
    entry: TastingEntry,
    english: Boolean,
    showTastingLabel: Boolean,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember(entry.id) { mutableStateOf(false) }
    val bottleName = actualBottleName(entry).trim()
    val displayName = bottleName.ifBlank {
        entry.name.ifBlank { tr(english, "Ochutnávka bez názvu", "Untitled tasting") }
    }
    val displayTastingLabel =
        showTastingLabel && bottleName.isNotBlank() && !bottleName.equals(entry.name, ignoreCase = true)
    val metadata = listOf(
        entry.distillery,
        formatTastingDate(entry.tastingDate, english),
        countryOfOrigin(entry)
    ).filter { it.isNotBlank() }.joinToString(" · ")
    val flavorTags = entry.flavorTags
        .take(3)
        .map { localizedTerm(it, english) }
        .joinToString(" · ")

    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onOpen,
                    onLongClick = { menuExpanded = true }
                ),
            color = Color.Transparent
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 13.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val illustration = remember(entry.profileJson) {
                    illustrationFromProfile(parseProfile(entry.profileJson))
                }
                if (illustration != null) {
                    BottleIllustrationImage(
                        illustration = illustration,
                        english = english,
                        modifier = Modifier.size(width = 38.dp, height = 60.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        displayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (displayTastingLabel) {
                        Text(
                            entry.name,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (metadata.isNotBlank()) {
                        Text(
                            metadata,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (flavorTags.isNotBlank()) {
                        Text(
                            flavorTags,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (entry.overallScore > 0f) entry.overallScore.toInt().toString() else "—",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.labelMedium
                        )
                        if (entry.overallScore > 0f) {
                            Text(
                                " / 100",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(tr(english, "Upravit", "Edit")) },
                onClick = {
                    menuExpanded = false
                    onEdit()
                }
            )
            DropdownMenuItem(
                text = { Text(tr(english, "Smazat", "Delete")) },
                onClick = {
                    menuExpanded = false
                    onDelete()
                }
            )
        }
    }
}

private data class TastingSummaryField(val label: String, val value: String)

private data class TastingSummarySection(
    val title: String,
    val fields: List<TastingSummaryField>
)

private fun buildTastingSummary(
    entry: TastingEntry,
    english: Boolean
): List<TastingSummarySection> {
    val profile = parseProfile(entry.profileJson)

    fun field(czechLabel: String, englishLabel: String, value: String) =
        value.trim().takeIf { it.isNotBlank() }?.let {
            TastingSummaryField(tr(english, czechLabel, englishLabel), it)
        }

    fun selectedField(key: String, czechLabel: String, englishLabel: String) =
        field(
            czechLabel,
            englishLabel,
            profile[key].orEmpty()
                .filter { it.isNotBlank() }
                .joinToString(" · ") { localizeSummaryValue(it, english) }
        )

    fun noteField(czechLabel: String, englishLabel: String, value: String) =
        field(czechLabel, englishLabel, value)

    fun section(
        czechTitle: String,
        englishTitle: String,
        fields: List<TastingSummaryField?>
    ) = TastingSummarySection(
        title = tr(english, czechTitle, englishTitle),
        fields = fields.filterNotNull()
    )

    val noseFields = mutableListOf<TastingSummaryField?>(
        selectedField("nose.intensity", "Intenzita", "Intensity"),
        selectedField("nose.maturity", "Zralost", "Maturity"),
        selectedField("nose.cask", "Sud", "Cask"),
        selectedField("nose.grain", "Obilí", "Grain"),
        selectedField("nose.smoke", "Kouř", "Smoke")
    )
    val selectedAromas = aromaGroups.mapNotNull { group ->
        selectedField(group.key, group.czechTitle, group.englishTitle)
    }
    noseFields += selectedAromas
    if (selectedAromas.isEmpty() && entry.flavorTags.isNotEmpty()) {
        noseFields += field(
            "Aromata",
            "Aromas",
            entry.flavorTags.joinToString(" · ") { localizeSummaryValue(it, english) }
        )
    }
    noseFields += selectedField("nose.custom", "Jiné aroma", "Other aroma")
    noseFields += selectedField("nose.notes", "Poznámky k vůni", "Nose notes")
    noseFields += noteField("Volné poznámky k vůni", "Free nose notes", entry.aromaNotes)

    val palateFields = mutableListOf<TastingSummaryField?>(
        selectedField("palate.tastes", "Chuťové vjemy", "Flavors"),
        selectedField("palate.alcohol", "Síla alkoholu", "Alcohol strength"),
        selectedField("palate.body", "Plnost", "Body"),
        selectedField("palate.texture", "Textura", "Texture"),
        selectedField("palate.balance", "Vynikající složka", "Dominant element"),
        noteField("Poznámky k chuti", "Palate notes", entry.palateNotes)
    )
    palateFields += palateFlavorGroups.mapNotNull { group ->
        selectedField(group.key, group.czechTitle, group.englishTitle)
    }

    val scoreFields = listOfNotNull(
        entry.aromaScore.takeIf { it > 0f }?.let {
            field("Aroma", "Nose", "${it.toInt()} / 100")
        },
        entry.palateScore.takeIf { it > 0f }?.let {
            field("Chuť", "Palate", "${it.toInt()} / 100")
        },
        entry.finishScore.takeIf { it > 0f }?.let {
            field("Dozvuk", "Finish", "${it.toInt()} / 100")
        },
        entry.overallScore.takeIf { it > 0f }?.let {
            field("Celkově", "Overall", "${it.toInt()} / 100")
        }
    )

    return listOf(
        section(
            "Vzhled ve sklenici",
            "Appearance",
            listOf(
                selectedField("look.shade", "Barva", "Color"),
                selectedField("look.clarity", "Čirost", "Clarity"),
                selectedField("look.sediment", "Usazeniny", "Sediments"),
                selectedField("look.viscosity", "Viskozita", "Viscosity")
            )
        ),
        section("Vůně", "Nose", noseFields),
        section(
            "Chuť",
            "Palate",
            palateFields
        ),
        section(
            "Dozvuk",
            "Finish",
            listOf(
                selectedField("finish.length", "Délka", "Length"),
                selectedField("finish.complexity", "Komplexita", "Complexity"),
                noteField("Poznámky k dozvuku", "Finish notes", entry.finishNotes)
            )
        ),
        section("Osobní skóre", "Personal scores", scoreFields),
        section(
            "Tvůj odhad",
            "Your guess",
            listOf(
                selectedField("assessment.guess", "Odhad whiskey", "Whiskey guess"),
                selectedField("assessment.distillery", "Odhad palírny", "Distillery guess"),
                selectedField("assessment.age", "Odhadované stáří", "Age guess"),
                selectedField("assessment.country", "Odhad země původu", "Country guess"),
                selectedField("assessment.grain", "Odhad obilí", "Grain guess"),
                selectedField("assessment.barrel", "Odhad sudu", "Cask guess")
            )
        ),
        section(
            "Skutečné údaje z lahve",
            "Bottle facts",
            listOf(
                selectedField("facts.name", "Název lahve", "Bottle name"),
                noteField("Palírna", "Distillery", entry.distillery),
                noteField("Země původu", "Country of origin", entry.origin),
                selectedField("facts.region", "Region / ostrov", "Region / island"),
                noteField("Stáří z etikety", "Age statement", entry.age),
                selectedField("facts.abv", "Obsah alkoholu (ABV)", "Alcohol by volume (ABV)"),
                selectedField("facts.brand", "Značka", "Brand"),
                selectedField("facts.quantity", "Objem balení", "Package size"),
                selectedField("facts.barcode", "Čárový kód", "Barcode"),
                selectedField("facts.country", "Země z etikety", "Country on label"),
                field(
                    "Fotografie lahve",
                    "Bottle photo",
                    tr(english, "Přiložena", "Attached").takeIf {
                        profile["facts.photoPath"].orEmpty().any { path -> path.isNotBlank() }
                    }.orEmpty()
                )
            )
        ),
        section(
            "Poznámky na závěr",
            "Final notes",
            listOf(selectedField("tasting.notes", "Závěrečné poznámky", "Final notes"))
        )
    ).filter { it.fields.isNotEmpty() }
}

private fun localizeSummaryValue(value: String, english: Boolean): String {
    if (!english) return value
    return summaryEnglishChoices[value]
        ?: summaryEnglishValues[value]
        ?: localizedTerm(value, english = true)
}

private val summaryEnglishChoices =
    (grainChoices + additionalGrainChoices + additionalCaskChoices +
        aromaGroups.flatMap { it.choices + it.moreChoices } +
        palateFlavorGroups.flatMap { it.choices + it.moreChoices })
        .associate { it.id to it.english }

private val summaryEnglishValues = mapOf(
    "Čirý" to "Clear",
    "Slámový" to "Pale straw",
    "Zlatavý" to "Gold",
    "Jantarový" to "Amber",
    "Měděný" to "Deep copper",
    "Tmavý" to "Mahogany",
    "Jiskrná" to "Clear",
    "Lehce matná" to "Haze",
    "Výrazně zakalená" to "Cloudy",
    "Žádné" to "None",
    "Žádný" to "None",
    "Lehké" to "Light",
    "Střední" to "Moderate",
    "Výrazné" to "Heavy",
    "Lehká" to "Light",
    "Výrazná" to "Heavy",
    "Jemná" to "Delicate",
    "Intenzivní" to "Powerful",
    "Mladistvý" to "Youthful",
    "Zakulatěný" to "Moderate",
    "Vyspělý" to "Mature",
    "Svěží dřevo" to "New oak",
    "Jemný dub" to "Used oak",
    "Výrazný dub" to "Oak-forward",
    "Vinný sud" to "Wine cask",
    "Silný" to "Heavy",
    "Sladkost" to "Sweet",
    "Slanost" to "Salty",
    "Kyselost" to "Sour",
    "Hořkost" to "Bitter",
    "Pikantnost" to "Spiciness",
    "Ovocnost" to "Fruitiness",
    "Zemitost" to "Earthiness",
    "Kouřovost" to "Smokiness",
    "Trpkost" to "Tartness",
    "Svíravost" to "Astringency",
    "Hedvábný" to "Silky",
    "Krémový" to "Creamy",
    "Suchý" to "Dry",
    "Hřejivý" to "Warm",
    "Svíravý" to "Astringent",
    "Pepřový" to "Peppery",
    "Olejovitý" to "Oily",
    "Voskový" to "Waxy",
    "Sirupový" to "Syrupy",
    "Vodnatý" to "Watery",
    "Tříslovinový" to "Tannic",
    "Jemný" to "Delicate",
    "Těžký" to "Heavy",
    "Bohatý" to "Rich",
    "Krátký" to "Short",
    "Dlouhý" to "Long",
    "Velmi dlouhý" to "Very long",
    "Nízká" to "Low",
    "Vysoká" to "High",
    "Do 5 let" to "Up to 5 years",
    "6–9 let" to "6–10 years",
    "10–14 let" to "11–15 years",
    "15–19 let" to "16–20 years",
    "20 a více let" to "20+ years",
    "Skotsko" to "Scotland",
    "Irsko" to "Ireland",
    "Kanada" to "Canada",
    "Japonsko" to "Japan",
    "Indie" to "India",
    "Tchaj-wan" to "Taiwan",
    "Jiná" to "Other"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TastingSummaryDialog(
    entry: TastingEntry,
    english: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val bottleName = actualBottleName(entry).trim()
    val title = bottleName.ifBlank {
        entry.name.ifBlank { tr(english, "Ochutnávka bez názvu", "Untitled tasting") }
    }
    val showTastingLabel =
        entry.name.isNotBlank() && !entry.name.equals(title, ignoreCase = true)
    val sections = remember(entry, english) { buildTastingSummary(entry, english) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(0.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                TopAppBar(
                    title = { Text(title, maxLines = 1) },
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.semantics {
                                contentDescription = tr(english, "Zpět", "Back")
                            }
                        ) {
                            Text("←", style = MaterialTheme.typography.titleLarge)
                        }
                    },
                    actions = {
                        TextButton(onClick = onDelete) {
                            Text(tr(english, "Smazat", "Delete"))
                        }
                        TextButton(onClick = onEdit) {
                            Text(tr(english, "Upravit", "Edit"))
                        }
                    }
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (showTastingLabel) {
                        Text(
                            entry.name,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Text(
                        formatTastingDate(entry.tastingDate, english),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (sections.isEmpty()) {
                        Text(
                            tr(
                                english,
                                "Zatím nejsou vyplněné žádné údaje.",
                                "No tasting details have been filled in yet."
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        sections.forEach { section ->
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    section.title,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                section.fields.forEach { field ->
                                    Column(
                                        modifier = Modifier.padding(start = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(1.dp)
                                    ) {
                                        Text(
                                            field.label,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                        Text(
                                            field.value,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlencairnIcon(english: Boolean, modifier: Modifier = Modifier) {
    val outlineColor = MaterialTheme.colorScheme.primary
    Canvas(
        modifier = modifier.semantics {
            contentDescription = tr(english, "Sklenka Glencairn", "Glencairn glass")
        }
    ) {
        val outline = Path().apply {
            moveTo(size.width * 0.28f, size.height * 0.11f)
            cubicTo(
                size.width * 0.26f, size.height * 0.34f,
                size.width * 0.2f, size.height * 0.52f,
                size.width * 0.17f, size.height * 0.63f
            )
            cubicTo(
                size.width * 0.14f, size.height * 0.75f,
                size.width * 0.32f, size.height * 0.78f,
                size.width * 0.43f, size.height * 0.81f
            )
            lineTo(size.width * 0.43f, size.height * 0.88f)
            cubicTo(
                size.width * 0.43f, size.height * 0.9f,
                size.width * 0.34f, size.height * 0.91f,
                size.width * 0.31f, size.height * 0.95f
            )
            cubicTo(
                size.width * 0.28f, size.height * 0.98f,
                size.width * 0.33f, size.height * 0.99f,
                size.width * 0.5f, size.height * 0.99f
            )
            cubicTo(
                size.width * 0.67f, size.height * 0.99f,
                size.width * 0.72f, size.height * 0.98f,
                size.width * 0.69f, size.height * 0.95f
            )
            cubicTo(
                size.width * 0.66f, size.height * 0.91f,
                size.width * 0.57f, size.height * 0.9f,
                size.width * 0.57f, size.height * 0.88f
            )
            lineTo(size.width * 0.57f, size.height * 0.81f)
            cubicTo(
                size.width * 0.68f, size.height * 0.78f,
                size.width * 0.86f, size.height * 0.75f,
                size.width * 0.83f, size.height * 0.63f
            )
            cubicTo(
                size.width * 0.8f, size.height * 0.52f,
                size.width * 0.74f, size.height * 0.34f,
                size.width * 0.72f, size.height * 0.11f
            )
        }
        val whiskeyFill = Path().apply {
            moveTo(size.width * 0.18f, size.height * 0.63f)
            cubicTo(
                size.width * 0.3f, size.height * 0.67f,
                size.width * 0.7f, size.height * 0.67f,
                size.width * 0.82f, size.height * 0.63f
            )
            lineTo(size.width * 0.81f, size.height * 0.68f)
            cubicTo(
                size.width * 0.8f, size.height * 0.74f,
                size.width * 0.67f, size.height * 0.77f,
                size.width * 0.57f, size.height * 0.79f
            )
            lineTo(size.width * 0.43f, size.height * 0.79f)
            cubicTo(
                size.width * 0.33f, size.height * 0.77f,
                size.width * 0.2f, size.height * 0.74f,
                size.width * 0.19f, size.height * 0.68f
            )
            close()
        }
        val strokeWidth = 1.6.dp.toPx()
        drawPath(whiskeyFill, Color(0xFFD98B2B))
        drawPath(outline, outlineColor, style = Stroke(width = strokeWidth))
        drawLine(
            outlineColor,
            start = Offset(size.width * 0.28f, size.height * 0.11f),
            end = Offset(size.width * 0.72f, size.height * 0.11f),
            strokeWidth = strokeWidth
        )
        drawLine(
            Color(0xFFB36B1C),
            start = Offset(size.width * 0.22f, size.height * 0.63f),
            end = Offset(size.width * 0.78f, size.height * 0.63f),
            strokeWidth = 0.8.dp.toPx()
        )
    }
}

@Composable
private fun SearchIcon(english: Boolean) {
    val iconColor = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(
        modifier = Modifier
            .size(18.dp)
            .semantics {
                contentDescription = tr(english, "Hledat", "Search")
            }
    ) {
        val strokeWidth = 1.6.dp.toPx()
        drawCircle(
            color = iconColor,
            radius = size.minDimension * 0.31f,
            center = Offset(size.width * 0.42f, size.height * 0.42f),
            style = Stroke(width = strokeWidth)
        )
        drawLine(
            color = iconColor,
            start = Offset(size.width * 0.65f, size.height * 0.65f),
            end = Offset(size.width * 0.91f, size.height * 0.91f),
            strokeWidth = strokeWidth
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TastingComparisonDialog(
    english: Boolean,
    isSaving: Boolean,
    globalCustomOptions: Map<String, List<String>>,
    onAddGlobalCustomOption: (String, String) -> Unit,
    onDismiss: () -> Unit,
    onSave: (List<TastingEntry>) -> Unit
) {
    var entries by remember {
        mutableStateOf(
            listOf(
                TastingEntry(name = "A", tastingDate = System.currentTimeMillis()),
                TastingEntry(name = "B", tastingDate = System.currentTimeMillis())
            )
        )
    }
    var activeIndex by rememberSaveable { mutableStateOf(0) }
    var showEditor by rememberSaveable { mutableStateOf(false) }

    if (showEditor) {
        TastingEditor(
            entry = entries[activeIndex],
            editorKey = "comparison:$activeIndex",
            english = english,
            globalCustomOptions = globalCustomOptions,
            onAddGlobalCustomOption = onAddGlobalCustomOption,
            isSaving = isSaving,
            comparisonLabels = entries.mapIndexed { index, entry ->
                val fallback = "${('A' + index)}"
                entry.name.trim().ifBlank { fallback }
            },
            activeComparisonIndex = activeIndex,
            onComparisonIndexChange = { activeIndex = it },
            onDismiss = onDismiss,
            onSave = { updatedEntry ->
                entries = entries.mapIndexed { index, entry ->
                    if (index == activeIndex) updatedEntry else entry
                }
            },
            onFinishComparison = { updatedEntry ->
                onSave(entries.mapIndexed { index, entry ->
                    if (index == activeIndex) updatedEntry else entry
                })
            },
            onDelete = null
        )
    } else {
        Dialog(
            onDismissRequest = { if (!isSaving) onDismiss() },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                shape = RoundedCornerShape(0.dp),
                color = MaterialTheme.colorScheme.background
            ) {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text(tr(english, "Porovnání whisky", "Whisky comparison")) },
                            actions = {
                                TextButton(
                                    enabled = !isSaving && entries.count { it.name.trim().isNotEmpty() } >= 2,
                                    onClick = { showEditor = true }
                                ) {
                                    Text(tr(english, "Pokračovat", "Continue"))
                                }
                            }
                        )
                    }
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .padding(padding)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        entries.forEachIndexed { index, entry ->
                            OutlinedTextField(
                                value = entry.name,
                                onValueChange = { value ->
                                    entries = entries.mapIndexed { i, item ->
                                        if (i == index) item.copy(name = value) else item
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                label = {
                                    Text(
                                        tr(
                                            english,
                                            "Označení skleničky ${('A' + index)}",
                                            "Glass label ${('A' + index)}"
                                        )
                                    )
                                }
                            )
                        }
                        if (entries.size < 3) {
                            TextButton(
                                onClick = {
                                    entries = entries + TastingEntry(
                                        name = "C",
                                        tastingDate = System.currentTimeMillis()
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(tr(english, "+ Přidat třetí skleničku", "+ Add third glass"))
                            }
                        }
                        if (entries.size > 2) {
                            TextButton(
                                onClick = {
                                    entries = entries.take(2)
                                    activeIndex = 0
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(tr(english, "Použít pouze dvě skleničky", "Use only two glasses"))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(
    ExperimentalLayoutApi::class,
    ExperimentalFoundationApi::class,
    ExperimentalMaterial3Api::class
)
@Composable
fun TastingEditor(
    entry: TastingEntry?,
    editorKey: String = entry?.id?.toString().orEmpty(),
    english: Boolean,
    globalCustomOptions: Map<String, List<String>>,
    onAddGlobalCustomOption: (String, String) -> Unit,
    isSaving: Boolean,
    comparisonLabels: List<String>? = null,
    activeComparisonIndex: Int = 0,
    onComparisonIndexChange: ((Int) -> Unit)? = null,
    onFinishComparison: ((TastingEntry) -> Unit)? = null,
    onDismiss: () -> Unit,
    onSave: (TastingEntry) -> Unit,
    onDelete: ((TastingEntry, () -> Unit) -> Unit)?
) {
    var showDeleteConfirmation by rememberSaveable(editorKey) { mutableStateOf(false) }
    var name by rememberSaveable(editorKey) { mutableStateOf(entry?.name.orEmpty()) }
    var distillery by rememberSaveable(editorKey) { mutableStateOf(entry?.distillery.orEmpty()) }
    var origin by rememberSaveable(editorKey) { mutableStateOf(entry?.origin.orEmpty()) }
    var age by rememberSaveable(editorKey) { mutableStateOf(entry?.age.orEmpty()) }
    var aromaScore by rememberSaveable(editorKey) {
        mutableFloatStateOf(entry?.aromaScore ?: 0f)
    }
    var palateScore by rememberSaveable(editorKey) {
        mutableFloatStateOf(entry?.palateScore ?: 0f)
    }
    var finishScore by rememberSaveable(editorKey) {
        mutableFloatStateOf(entry?.finishScore ?: 0f)
    }
    var overallScore by rememberSaveable(editorKey) {
        mutableFloatStateOf(entry?.overallScore ?: 0f)
    }
    var aromaNotes by rememberSaveable(editorKey) { mutableStateOf(entry?.aromaNotes.orEmpty()) }
    var palateNotes by rememberSaveable(editorKey) { mutableStateOf(entry?.palateNotes.orEmpty()) }
    var finishNotes by rememberSaveable(editorKey) { mutableStateOf(entry?.finishNotes.orEmpty()) }
    val originalProfile = remember(editorKey, entry?.profileJson) {
        parseProfile(entry?.profileJson.orEmpty())
    }
    val originalBottlePhotoPath = originalProfile["facts.photoPath"]?.firstOrNull().orEmpty()
    var profile by rememberSaveable(
        editorKey,
        entry?.profileJson,
        stateSaver = profileStateSaver
    ) {
        mutableStateOf(originalProfile)
    }
    var bottlePhotoPath by rememberSaveable(editorKey, entry?.profileJson) {
        mutableStateOf(originalBottlePhotoPath)
    }
    var aromaSelectionWasEdited by rememberSaveable(editorKey) { mutableStateOf(false) }
    var pendingPhotoPath by rememberSaveable(editorKey) { mutableStateOf("") }
    var isRecognizingLabel by remember(editorKey) { mutableStateOf(false) }
    var recognizedLabelText by rememberSaveable(editorKey) { mutableStateOf("") }
    var bottlePhotoMessage by rememberSaveable(editorKey) { mutableStateOf("") }
    val tastingScrollState = rememberScrollState()
    val sectionRequesters = remember { List(4) { BringIntoViewRequester() } }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var bottleCatalog by remember { mutableStateOf<BottleCatalog?>(null) }
    var catalogLoadError by rememberSaveable(editorKey) { mutableStateOf("") }
    var isLookingUpBarcode by remember(editorKey) { mutableStateOf(false) }
    var barcodeLookupMessage by rememberSaveable(editorKey) { mutableStateOf("") }
    var isManualBarcodeDialogVisible by rememberSaveable(editorKey) { mutableStateOf(false) }
    var manualBarcodeInput by rememberSaveable(editorKey) { mutableStateOf("") }
    var pendingBarcodeProduct by remember(editorKey) {
        mutableStateOf<OpenFoodFactsProduct?>(null)
    }
    var isBottleNameMenuExpanded by rememberSaveable(editorKey) { mutableStateOf(false) }
    val barcodeScannerOptions = remember {
        GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E
            )
            .enableAutoZoom()
            .build()
    }
    val barcodeScanner = remember(context, barcodeScannerOptions) {
        GmsBarcodeScanning.getClient(context, barcodeScannerOptions)
    }
    val textRecognizer = remember {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    LaunchedEffect(context.filesDir) {
        try {
            bottleCatalog = withContext(Dispatchers.IO) { readBottleCatalog(context) }
            catalogLoadError = ""
        } catch (_: IOException) {
            catalogLoadError = tr(
                english,
                "Katalog se nepodařilo načíst. Můžeš ho zkusit obnovit v Nastavení.",
                "Could not read the catalog. You can try restoring it in Settings."
            )
        } catch (_: JSONException) {
            catalogLoadError = tr(
                english,
                "Katalog má neplatný formát. Zkus ho obnovit v Nastavení.",
                "The catalog has an invalid format. Try restoring it in Settings."
            )
        }
    }

    DisposableEffect(textRecognizer) {
        onDispose { textRecognizer.close() }
    }

    fun selected(key: String) = profile[key]?.firstOrNull().orEmpty()
    fun choose(key: String, value: String) {
        profile = profile.toMutableMap().apply {
            if (value.isBlank()) remove(key) else put(key, listOf(value))
        }
    }
    fun toggle(key: String, value: String) {
        val values = profile[key].orEmpty().toMutableSet()
        if (!values.add(value)) values.remove(value)
        profile = profile.toMutableMap().apply {
            if (values.isEmpty()) remove(key) else put(key, values.toList())
        }
    }
    fun addCustomOption(key: String, rawValue: String) {
        val value = rawValue.trim()
        if (value.isBlank()) return
        val optionsKey = "customOptions:$key"
        val savedValue = profile[optionsKey].orEmpty()
            .firstOrNull { it.equals(value, ignoreCase = true) } ?: value
        profile = profile.toMutableMap().apply {
            if (profile[optionsKey].orEmpty().none { it.equals(value, ignoreCase = true) }) {
                put(optionsKey, profile[optionsKey].orEmpty() + value)
            }
            val selectedValues = profile[key].orEmpty()
            if (selectedValues.none { it.equals(savedValue, ignoreCase = true) }) {
                put(key, selectedValues + savedValue)
            }
        }
        onAddGlobalCustomOption(key, savedValue)
    }
    fun text(key: String) = profile[key]?.firstOrNull().orEmpty()
    val bottleNameQuery = text("facts.name")

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { captured ->
        val capturedPath = pendingPhotoPath
        pendingPhotoPath = ""
        if (!captured || capturedPath.isBlank()) {
            if (capturedPath.isNotBlank()) File(capturedPath).delete()
            bottlePhotoMessage = tr(
                english,
                "Pořízení fotografie bylo zrušeno.",
                "Photo capture was cancelled."
            )
        } else {
            if (bottlePhotoPath.isNotBlank() && bottlePhotoPath != originalBottlePhotoPath) {
                File(bottlePhotoPath).delete()
            }
            bottlePhotoPath = capturedPath
            choose("facts.photoPath", capturedPath)
            recognizedLabelText = ""
            isRecognizingLabel = true
            bottlePhotoMessage = tr(
                english,
                "Fotografie uložena v telefonu. Čtu text etikety…",
                "Photo saved on this device. Reading the label…"
            )
            val image = try {
                InputImage.fromFilePath(context, Uri.fromFile(File(capturedPath)))
            } catch (_: IOException) {
                isRecognizingLabel = false
                bottlePhotoMessage = tr(
                    english,
                    "Fotografii se nepodařilo načíst. Zkus ji pořídit znovu.",
                    "Could not read the photo. Please take it again."
                )
                null
            }
            if (image != null) {
                textRecognizer.process(image)
                    .addOnSuccessListener { result ->
                        recognizedLabelText = result.text
                        isRecognizingLabel = false
                        bottlePhotoMessage = if (result.text.isBlank()) {
                            tr(
                                english,
                                "Na etiketě se nepodařilo rozpoznat text. Zkus ji vyfotit znovu zblízka a ostře.",
                                "No text was detected. Try taking a sharper, closer photo of the label."
                            )
                        } else {
                            tr(
                                english,
                                "Zkontroluj rozpoznaný text a navržené údaje před uložením.",
                                "Review the recognized text and suggested details before saving."
                            )
                        }
                    }
                    .addOnFailureListener {
                        isRecognizingLabel = false
                        bottlePhotoMessage = tr(
                            english,
                            "Text etikety se nepodařilo rozpoznat. Zkus pořídit ostřejší fotografii.",
                            "Could not recognize the label text. Try taking a sharper photo."
                        )
                    }
            }
        }
    }

    fun takeBottlePhoto() {
        try {
            val photoDirectory = File(context.filesDir, "bottle_photos")
            if (!photoDirectory.exists() && !photoDirectory.mkdirs()) {
                bottlePhotoMessage = tr(
                    english,
                    "Nepodařilo se připravit úložiště fotografie.",
                    "Could not prepare photo storage."
                )
                return
            }
            val photoFile = File.createTempFile("bottle_", ".jpg", photoDirectory)
            pendingPhotoPath = photoFile.absolutePath
            cameraLauncher.launch(
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    photoFile
                )
            )
        } catch (_: IOException) {
            pendingPhotoPath.takeIf { it.isNotBlank() }?.let { File(it).delete() }
            pendingPhotoPath = ""
            bottlePhotoMessage = tr(
                english,
                "Fotografii se nepodařilo připravit.",
                "Could not prepare the photo."
            )
        } catch (_: ActivityNotFoundException) {
            pendingPhotoPath.takeIf { it.isNotBlank() }?.let { File(it).delete() }
            pendingPhotoPath = ""
            bottlePhotoMessage = tr(
                english,
                "V zařízení není dostupná aplikace fotoaparátu.",
                "No camera app is available on this device."
            )
        } catch (_: SecurityException) {
            pendingPhotoPath.takeIf { it.isNotBlank() }?.let { File(it).delete() }
            pendingPhotoPath = ""
            bottlePhotoMessage = tr(
                english,
                "Fotoaparát nemá přístup k souboru fotografie.",
                "The camera could not access the photo file."
            )
        } catch (_: IllegalArgumentException) {
            pendingPhotoPath.takeIf { it.isNotBlank() }?.let { File(it).delete() }
            pendingPhotoPath = ""
            bottlePhotoMessage = tr(
                english,
                "Fotografii se nepodařilo předat fotoaparátu.",
                "Could not share the photo with the camera."
            )
        }
    }

    fun lookupScannedBarcode(barcode: String) {
        isLookingUpBarcode = true
        scope.launch {
            try {
                val product = OpenFoodFactsClient.findProduct(
                    barcode,
                    if (english) "en" else "cs"
                )
                if (product == null) {
                    barcodeLookupMessage = tr(
                        english,
                        "Pro tento čárový kód se v Open Food Facts nenašel produkt.",
                        "No product was found for this barcode in Open Food Facts."
                    )
                } else {
                    pendingBarcodeProduct = product
                    barcodeLookupMessage = ""
                }
            } catch (error: IOException) {
                barcodeLookupMessage = tr(
                    english,
                    "Vyhledání selhalo: ${error.message ?: "neznámá chyba"}",
                    "Lookup failed: ${error.message ?: "unknown error"}"
                )
            } catch (_: IllegalArgumentException) {
                barcodeLookupMessage = tr(
                    english,
                    "Naskenovaný čárový kód nemá podporovaný formát.",
                    "The scanned barcode has an unsupported format."
                )
            } finally {
                isLookingUpBarcode = false
            }
        }
    }

    fun startBarcodeScan() {
        barcodeLookupMessage = ""
        isLookingUpBarcode = true
        try {
            barcodeScanner.startScan()
                .addOnSuccessListener { result ->
                    val barcode = result.rawValue.orEmpty()
                    if (barcode.matches(Regex("[0-9]{8,14}"))) {
                        lookupScannedBarcode(barcode)
                    } else {
                        isLookingUpBarcode = false
                        barcodeLookupMessage = tr(
                            english,
                            "Naskenovaný kód není podporovaný čárový kód EAN/UPC.",
                            "The scanned code is not a supported EAN/UPC barcode."
                        )
                    }
                }
                .addOnCanceledListener {
                    isLookingUpBarcode = false
                }
                .addOnFailureListener {
                    isLookingUpBarcode = false
                    barcodeLookupMessage = tr(
                        english,
                        "Skener se nepodařilo spustit. Zkontroluj Google Play services a připojení k internetu.",
                        "Could not start the scanner. Check Google Play services and your internet connection."
                    )
                }
        } catch (_: IllegalStateException) {
            isLookingUpBarcode = false
            barcodeLookupMessage = tr(
                english,
                "Skener se nepodařilo spustit. Zkontroluj Google Play services a připojení k internetu.",
                "Could not start the scanner. Check Google Play services and your internet connection."
            )
        } catch (_: SecurityException) {
            isLookingUpBarcode = false
            barcodeLookupMessage = tr(
                english,
                "Skener nemá potřebný přístup. Zkontroluj nastavení zařízení.",
                "The scanner could not access the camera. Check device settings."
            )
        }
    }

    fun applyBarcodeProduct(product: OpenFoodFactsProduct) {
        if (selected("facts.name").isBlank() && product.name.isNotBlank()) {
            choose("facts.name", product.name)
        }
        if (selected("facts.brand").isBlank() && product.brand.isNotBlank()) {
            choose("facts.brand", product.brand)
        }
        if (selected("facts.quantity").isBlank() && product.quantity.isNotBlank()) {
            choose("facts.quantity", product.quantity)
        }
        if (selected("facts.barcode").isBlank()) {
            choose("facts.barcode", product.barcode)
        }
        pendingBarcodeProduct = null
        barcodeLookupMessage = tr(
            english,
            "Zkontroluj údaje doplněné z Open Food Facts před uložením.",
            "Review the details added from Open Food Facts before saving."
        )
    }

    fun discardUnsavedBottlePhoto() {
        if (bottlePhotoPath.isNotBlank() && bottlePhotoPath != originalBottlePhotoPath) {
            File(bottlePhotoPath).delete()
        }
        if (pendingPhotoPath.isNotBlank()) File(pendingPhotoPath).delete()
    }

    fun dismissEditor() {
        if (isSaving) return
        discardUnsavedBottlePhoto()
        onDismiss()
    }

    val labelSuggestions = remember(recognizedLabelText) {
        parseBottleLabel(recognizedLabelText)
    }
    var catalogMatches by remember { mutableStateOf(emptyList<BottleCatalogEntry>()) }
    var bottleNameMatches by remember { mutableStateOf(emptyList<BottleCatalogEntry>()) }
    LaunchedEffect(recognizedLabelText, bottleCatalog) {
        catalogMatches = withContext(Dispatchers.Default) {
            bottleCatalog?.let { findBottleMatches(recognizedLabelText, it.entries) }.orEmpty()
        }
    }
    LaunchedEffect(bottleNameQuery, bottleCatalog) {
        delay(180)
        bottleNameMatches = withContext(Dispatchers.Default) {
            bottleCatalog?.let { findBottleNameMatches(bottleNameQuery, it.entries) }.orEmpty()
        }
    }
    fun applyCatalogMatch(candidate: BottleCatalogEntry) {
        choose("facts.name", candidate.name)
        if (candidate.distilleryName.isNotBlank()) distillery = candidate.distilleryName
        candidate.country?.let { origin = it }
        candidate.region?.let { choose("facts.region", it) }
        candidate.ageYears?.let { age = "$it years" }
        candidate.abvPercent?.let { choose("facts.abv", "$it% ABV") }
        bottlePhotoMessage = tr(
            english,
            "Údaje z katalogu byly doplněny. Zkontroluj je a případně uprav.",
            "Catalog details were filled in. Review and edit them if needed."
        )
    }
    fun applyLabelSuggestions() {
        if (text("facts.name").isBlank()) labelSuggestions.name?.let { choose("facts.name", it) }
        if (distillery.isBlank()) labelSuggestions.distillery?.let { distillery = it }
        if (origin.isBlank()) labelSuggestions.country?.let { origin = it }
        if (age.isBlank()) labelSuggestions.age?.let { age = it }
        if (text("facts.abv").isBlank()) labelSuggestions.abv?.let { choose("facts.abv", it) }
        bottlePhotoMessage = tr(
            english,
            "Návrhy byly vloženy do prázdných polí. Před uložením je zkontroluj.",
            "Suggestions were added to empty fields. Review them before saving."
        )
    }

    fun buildTastingEntry(): TastingEntry {
        return TastingEntry(
                id = entry?.id ?: 0,
                syncId = entry?.syncId ?: UUID.randomUUID().toString(),
                name = name.trim(),
                distillery = distillery.trim(),
                origin = origin.trim(),
                age = age.trim(),
                aromaScore = aromaScore,
                palateScore = palateScore,
                finishScore = finishScore,
                overallScore = overallScore,
                aromaNotes = aromaNotes.trim(),
                palateNotes = palateNotes.trim(),
                finishNotes = finishNotes.trim(),
                flavorTags = persistedFlavorTags(
                    existingTags = entry?.flavorTags.orEmpty(),
                    originalProfile = originalProfile,
                    currentProfile = profile,
                    aromaSelectionChanged = aromaSelectionWasEdited
                ),
                profileJson = serializeProfile(profile),
                tastingDate = entry?.tastingDate ?: System.currentTimeMillis()
            )
    }

    fun saveTasting() {
        val updatedEntry = buildTastingEntry()
        if (onFinishComparison != null) {
            onFinishComparison.invoke(updatedEntry)
        } else {
            onSave(updatedEntry)
        }
    }

    Dialog(
        onDismissRequest = ::dismissEditor,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(0.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing
                    )
            ) {
                TopAppBar(
                    title = {
                        Text(
                            tr(
                                english,
                                if (entry == null) "Nová ochutnávka" else "Upravit ochutnávku",
                                if (entry == null) "New tasting" else "Edit tasting"
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = ::dismissEditor,
                            enabled = !isSaving,
                            modifier = Modifier.semantics {
                                contentDescription = tr(english, "Zpět", "Back")
                            }
                        ) {
                            Text("←", style = MaterialTheme.typography.titleLarge)
                        }
                    },
                    actions = {
                        TextButton(
                            enabled = !isRecognizingLabel && !isSaving,
                            onClick = ::saveTasting
                        ) {
                            Text(
                                tr(
                                    english,
                                    if (isSaving) "Ukládám…" else "Uložit",
                                    if (isSaving) "Saving…" else "Save"
                                )
                            )
                        }
                    }
                )
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (!comparisonLabels.isNullOrEmpty()) {
                        Column(
                            modifier = Modifier
                                .width(72.dp)
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            comparisonLabels.forEachIndexed { index, label ->
                                val selected = index == activeComparisonIndex
                                Surface(
                                    modifier = Modifier
                                        .size(56.dp, 64.dp)
                                        .clickable {
                                            onSave(buildTastingEntry())
                                            onComparisonIndexChange?.invoke(index)
                                        },
                                    shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            label,
                                            maxLines = 2,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        TastingProgress(
                            english = english,
                            onStepClick = { step ->
                                scope.launch { sectionRequesters[step].bringIntoView() }
                            },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(tastingScrollState)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                OutlinedTextField(
                    name,
                    { name = it },
                    label = { Text(tr(english, "Označení ochutnávky", "Tasting label")) },
                    modifier = Modifier.fillMaxWidth()
                )

                ProfileSection(
                    tr(english, "Vzhled ve sklenici", "Appearance"),
                    english,
                    Modifier.bringIntoViewRequester(sectionRequesters[0])
                )
                ChoiceField(tr(english, "Barva", "Color"), listOf(
                    choice("Čirý", "Clear"), choice("Slámový", "Pale Straw"), choice("Zlatavý", "Gold"),
                    choice("Jantarový", "Amber"), choice("Měděný", "Deep Copper"), choice("Tmavý", "Mahogany")
                ), selected("look.shade"), english) { choose("look.shade", it) }
                ChoiceField(tr(english, "Čirost (opacity)", "Clarity (Opacity)"), listOf(
                    choice("Jiskrná", "Clear"), choice("Lehce matná", "Haze"), choice("Výrazně zakalená", "Cloudy")
                ), selected("look.clarity"), english) { choose("look.clarity", it) }
                ChoiceField(tr(english, "Usazeniny", "Sediments"), listOf(
                    choice("Žádné", "No"), choice("Lehké", "Light"), choice("Střední", "Moderate"), choice("Výrazné", "Heavy")
                ), selected("look.sediment"), english) { choose("look.sediment", it) }
                ChoiceField(tr(english, "Viskozita (stopy po skle)", "Viscosity (Legs)"), listOf(
                    choice("Lehká", "Light"), choice("2"), choice("Střední", "3"), choice("4"), choice("Výrazná", "Heavy")
                ), selected("look.viscosity"), english) { choose("look.viscosity", it) }

                ProfileSection(
                    tr(english, "Vůně", "Nose"),
                    english,
                    Modifier.bringIntoViewRequester(sectionRequesters[1])
                )
                ChoiceField(tr(english, "Intenzita", "Intensity"), listOf(
                    choice("Jemná", "Delicate"), choice("Lehká", "2"), choice("Střední", "3"),
                    choice("Výrazná", "4"), choice("Intenzivní", "Powerful")
                ), selected("nose.intensity"), english) { choose("nose.intensity", it) }
                ChoiceField(tr(english, "Zralost", "Age"), listOf(
                    choice("Mladistvý", "Youthful"), choice("Zakulatěný", "Moderate"), choice("Vyspělý", "Mature")
                ), selected("nose.maturity"), english) { choose("nose.maturity", it) }
                MultiChoiceField(
                    key = "nose.cask",
                    label = tr(english, "Sud", "Barrel"),
                    options = listOf(
                        choice("Svěží dřevo", "New Oak"),
                        choice("Jemný dub", "Used Oak"),
                        choice("Výrazný dub", "Oak-forward"),
                        choice("Vinný sud", "Wine cask")
                    ),
                    moreOptions = additionalCaskChoices,
                    selected = profile["nose.cask"].orEmpty(),
                    customOptions = (
                        globalCustomOptions["nose.cask"].orEmpty() +
                            profile["customOptions:nose.cask"].orEmpty()
                        ).distinct(),
                    english = english,
                    onToggle = { toggle("nose.cask", it) },
                    onAddCustom = { addCustomOption("nose.cask", it) }
                )
                MultiChoiceField(
                    key = "nose.grain",
                    label = tr(english, "Obilí", "Grain"),
                    options = grainChoices,
                    moreOptions = additionalGrainChoices,
                    selected = profile["nose.grain"].orEmpty(),
                    customOptions = (
                        globalCustomOptions["nose.grain"].orEmpty() +
                            profile["customOptions:nose.grain"].orEmpty()
                        ).distinct(),
                    english = english,
                    onToggle = { toggle("nose.grain", it) },
                    onAddCustom = { addCustomOption("nose.grain", it) }
                )
                ChoiceField(tr(english, "Kouř", "Smoke"), listOf(
                    choice("Žádný", "None"), choice("Lehký", "Light"), choice("2"), choice("Střední", "3"),
                    choice("Výrazný", "4"), choice("Silný", "Heavy")
                ), selected("nose.smoke"), english) { choose("nose.smoke", it) }
                aromaGroups.forEach { group ->
                    MultiChoiceField(
                        key = group.key,
                        label = if (english) group.englishTitle else group.czechTitle,
                        options = group.choices,
                        moreOptions = group.moreChoices,
                        selected = profile[group.key].orEmpty(),
                        customOptions = (
                            globalCustomOptions[group.key].orEmpty() +
                                profile["customOptions:${group.key}"].orEmpty()
                            ).distinct(),
                        english = english,
                        onToggle = {
                            aromaSelectionWasEdited = true
                            toggle(group.key, it)
                        },
                        onAddCustom = {
                            aromaSelectionWasEdited = true
                            addCustomOption(group.key, it)
                        }
                    )
                }
                ProfileTextField(tr(english, "Jiné aroma", "Other aroma"), text("nose.custom"), english) { choose("nose.custom", it) }
                ProfileTextField(
                    tr(english, "Volné poznámky k vůni", "Free notes on the nose"),
                    aromaNotes,
                    english,
                    singleLine = false
                ) { aromaNotes = it }

                ProfileSection(
                    tr(english, "Chuť", "Palate"),
                    english,
                    Modifier.bringIntoViewRequester(sectionRequesters[2])
                )
                MultiChoiceField(
                    key = "palate.tastes",
                    label = tr(english, "Chuťové vjemy", "Flavor"),
                    options = listOf(
                        choice("Sladkost", "Sweet"), choice("Slanost", "Salty"), choice("Kyselost", "Sour"),
                        choice("Hořkost", "Bitter"), choice("Umami")
                    ),
                    moreOptions = listOf(
                        choice("Pikantnost", "Spiciness"), choice("Ovocnost", "Fruitiness"),
                        choice("Zemitost", "Earthiness"), choice("Kouřovost", "Smokiness"),
                        choice("Trpkost", "Tartness"), choice("Svíravost", "Astringency")
                    ),
                    selected = profile["palate.tastes"].orEmpty(),
                    customOptions = (
                        globalCustomOptions["palate.tastes"].orEmpty() +
                            profile["customOptions:palate.tastes"].orEmpty()
                        ).distinct(),
                    english = english,
                    onToggle = { toggle("palate.tastes", it) },
                    onAddCustom = { addCustomOption("palate.tastes", it) }
                )
                ProfileSection(
                    tr(english, "Chuťové tóny", "Flavor notes"),
                    english
                )
                palateFlavorGroups.forEach { group ->
                    MultiChoiceField(
                        key = group.key,
                        label = tr(english, group.czechTitle, group.englishTitle),
                        options = group.choices,
                        moreOptions = group.moreChoices,
                        selected = profile[group.key].orEmpty(),
                        customOptions = (
                            globalCustomOptions[group.key].orEmpty() +
                                profile["customOptions:${group.key}"].orEmpty()
                            ).distinct(),
                        english = english,
                        onToggle = { toggle(group.key, it) },
                        onAddCustom = { addCustomOption(group.key, it) }
                    )
                }
                ChoiceField(tr(english, "Síla alkoholu", "Proof"), listOf(
                    choice("Jemná", "Low"), choice("Lehká", "2"), choice("Střední", "3"),
                    choice("Výrazná", "4"), choice("Silná", "High")
                ), selected("palate.alcohol"), english) { choose("palate.alcohol", it) }
                ChoiceField(tr(english, "Plnost", "Body"), listOf(
                    choice("Lehká", "Light"), choice("2"), choice("Střední", "3"),
                    choice("Plná", "4"), choice("Velmi plná", "Full")
                ), selected("palate.body"), english) { choose("palate.body", it) }
                MultiChoiceField(
                    key = "palate.texture",
                    label = tr(english, "Textura", "Texture"),
                    options = listOf(
                        choice("Hedvábný", "Silky"), choice("Krémový", "Creamy"), choice("Suchý", "Dry"),
                        choice("Hřejivý", "Warm"), choice("Svíravý", "Astringent"), choice("Pepřový", "Peppery")
                    ),
                    moreOptions = listOf(
                        choice("Olejovitý", "Oily"), choice("Voskový", "Waxy"), choice("Sirupový", "Syrupy"),
                        choice("Vodnatý", "Watery"), choice("Tříslovinový", "Tannic"), choice("Jemný", "Delicate"),
                        choice("Těžký", "Heavy"), choice("Bohatý", "Rich")
                    ),
                    selected = profile["palate.texture"].orEmpty(),
                    customOptions = (
                        globalCustomOptions["palate.texture"].orEmpty() +
                            profile["customOptions:palate.texture"].orEmpty()
                        ).distinct(),
                    english = english,
                    onToggle = { toggle("palate.texture", it) },
                    onAddCustom = { addCustomOption("palate.texture", it) }
                )
                ProfileTextField(tr(english, "Vyniká některá složka? Která?", "Does any element dominate? If yes, what?"), text("palate.balance"), english) { choose("palate.balance", it) }
                ProfileTextField(
                    tr(english, "Poznámky k chuti", "Palate notes"),
                    palateNotes,
                    english,
                    singleLine = false
                ) { palateNotes = it }

                ProfileSection(
                    tr(english, "Dozvuk", "Finish"),
                    english,
                    Modifier.bringIntoViewRequester(sectionRequesters[3])
                )
                ChoiceField(tr(english, "Délka", "Length"), listOf(
                    choice("Krátký", "Short"), choice("2"), choice("Střední", "3"),
                    choice("Dlouhý", "4"), choice("Velmi dlouhý", "Long")
                ), selected("finish.length"), english) { choose("finish.length", it) }
                ChoiceField(tr(english, "Komplexita", "Complexity"), listOf(
                    choice("Nízká", "Low"), choice("2"), choice("Střední", "3"),
                    choice("Výrazná", "4"), choice("Vysoká", "High")
                ), selected("finish.complexity"), english) { choose("finish.complexity", it) }
                ProfileTextField(
                    tr(english, "Poznámky k dozvuku", "Finish notes"),
                    finishNotes,
                    english,
                    singleLine = false
                ) { finishNotes = it }

                ProfileSection(tr(english, "Osobní skóre", "Personal scores"), english)
                ScoreSlider(tr(english, "Aroma", "Nose"), aromaScore, english) { aromaScore = it }
                ScoreSlider(tr(english, "Chuť", "Palate"), palateScore, english) { palateScore = it }
                ScoreSlider(tr(english, "Dozvuk", "Finish"), finishScore, english) { finishScore = it }
                ScoreSlider(tr(english, "Celkově", "Overall"), overallScore, english) { overallScore = it }

                ProfileSection(tr(english, "Tvůj odhad", "Your Guess"), english)
                ProfileTextField(
                    tr(english, "Odhad whiskey", "Whiskey / expression guess"),
                    text("assessment.guess"),
                    english
                ) { choose("assessment.guess", it) }
                ProfileTextField(
                    tr(english, "Odhad palírny", "Distillery (guess)"),
                    text("assessment.distillery"),
                    english
                ) { choose("assessment.distillery", it) }
                ChoiceField(tr(english, "Odhadované stáří (roky)", "Age (guess)"), listOf(
                    choice("Do 5 let", "1–5"), choice("6–9 let", "6–10"), choice("10–14 let", "11–15"),
                    choice("15–19 let", "16–20"), choice("20 a více let", "20+")
                ), selected("assessment.age"), english) { choose("assessment.age", it) }
                ChoiceField(tr(english, "Odhad země původu", "Country of Origin (guess)"), listOf(
                    choice("Skotsko", "Scotland"), choice("Irsko", "Ireland"), choice("USA"),
                    choice("Kanada", "Canada"), choice("Japonsko", "Japan"), choice("Indie", "India"),
                    choice("Tchaj-wan", "Taiwan"), choice("Jiná", "Other")
                ), selected("assessment.country"), english) { choose("assessment.country", it) }
                MultiChoiceField(
                    key = "assessment.grain",
                    label = tr(english, "Odhad obilí", "Grain (guess)"),
                    options = grainChoices,
                    moreOptions = additionalGrainChoices,
                    selected = profile["assessment.grain"].orEmpty(),
                    customOptions = (
                        globalCustomOptions["assessment.grain"].orEmpty() +
                            profile["customOptions:assessment.grain"].orEmpty()
                        ).distinct(),
                    english = english,
                    onToggle = { toggle("assessment.grain", it) },
                    onAddCustom = { addCustomOption("assessment.grain", it) }
                )
                MultiChoiceField(
                    key = "assessment.barrel",
                    label = tr(english, "Odhad sudu", "Cask (guess)"),
                    options = listOf(
                        choice("Nový", "New"),
                        choice("Použitý", "Previously Used")
                    ),
                    moreOptions = additionalCaskChoices,
                    selected = profile["assessment.barrel"].orEmpty(),
                    customOptions = (
                        globalCustomOptions["assessment.barrel"].orEmpty() +
                            profile["customOptions:assessment.barrel"].orEmpty()
                        ).distinct(),
                    english = english,
                    onToggle = { toggle("assessment.barrel", it) },
                    onAddCustom = { addCustomOption("assessment.barrel", it) }
                )

                ProfileSection(tr(english, "Skutečné údaje z lahve", "Bottle Facts"), english)
                TextButton(
                    onClick = ::takeBottlePhoto,
                    enabled = !isRecognizingLabel
                ) {
                    Text(tr(english, "Vyfotit etiketu lahve", "Take a bottle label photo"))
                }
                if (catalogLoadError.isNotBlank()) {
                    Text(
                        catalogLoadError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (recognizedLabelText.isNotBlank() && bottleCatalog != null) {
                    Text(
                        tr(english, "Možné shody v katalogu", "Possible catalog matches"),
                        style = MaterialTheme.typography.titleSmall
                    )
                    if (catalogMatches.isEmpty()) {
                        Text(
                            tr(
                                english,
                                "Podle rozpoznaného textu se nenašla shoda.",
                                "No catalog matches were found for the recognized text."
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        catalogMatches.take(5).forEach { candidate ->
                            TextButton(onClick = { applyCatalogMatch(candidate) }) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(candidate.name)
                                    val details = listOfNotNull(
                                        candidate.distilleryName.takeIf { it.isNotBlank() },
                                        candidate.country,
                                        candidate.region,
                                        candidate.ageYears?.let { "$it years" },
                                        candidate.abvPercent?.let { "$it% ABV" }
                                    ).joinToString(" · ")
                                    if (details.isNotBlank()) {
                                        Text(
                                            details,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                if (bottlePhotoPath.isNotBlank()) {
                    Text(
                        tr(english, "Fotografie lahve je přiložena.", "Bottle photo attached."),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                if (bottlePhotoMessage.isNotBlank()) {
                    Text(
                        bottlePhotoMessage,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (recognizedLabelText.isNotBlank()) {
                    OutlinedTextField(
                        value = recognizedLabelText,
                        onValueChange = { recognizedLabelText = it },
                        label = {
                            Text(tr(english, "Rozpoznaný text etikety", "Recognized label text"))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5
                    )
                    TextButton(
                        onClick = ::applyLabelSuggestions,
                        enabled = labelSuggestions.hasAny
                    ) {
                        Text(
                            tr(
                                english,
                                "Použít rozpoznané údaje",
                                "Use detected details"
                            )
                        )
                    }
                }
                TextButton(
                    onClick = ::startBarcodeScan,
                    enabled = !isLookingUpBarcode
                ) {
                    Text(
                        tr(
                            english,
                            if (isLookingUpBarcode) "Skenuji / vyhledávám…" else "Naskenovat čárový kód",
                            if (isLookingUpBarcode) "Scanning / looking up…" else "Scan barcode"
                        )
                    )
                }
                TextButton(
                    onClick = { isManualBarcodeDialogVisible = true },
                    enabled = !isLookingUpBarcode
                ) {
                    Text(
                        tr(
                            english,
                            "Zadat čárový kód ručně",
                            "Enter barcode manually"
                        )
                    )
                }
                if (barcodeLookupMessage.isNotBlank()) {
                    Text(
                        barcodeLookupMessage,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                ExposedDropdownMenuBox(
                    expanded = isBottleNameMenuExpanded && bottleNameMatches.isNotEmpty(),
                    onExpandedChange = { isBottleNameMenuExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = bottleNameQuery,
                        onValueChange = {
                            choose("facts.name", it)
                            isBottleNameMenuExpanded = it.isNotBlank()
                        },
                        label = {
                            Text(tr(english, "Název lahve", "Bottle / expression name"))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryEditable),
                        singleLine = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = isBottleNameMenuExpanded && bottleNameMatches.isNotEmpty()
                            )
                        }
                    )
                    ExposedDropdownMenu(
                        expanded = isBottleNameMenuExpanded && bottleNameMatches.isNotEmpty(),
                        onDismissRequest = { isBottleNameMenuExpanded = false }
                    ) {
                        bottleNameMatches.take(6).forEach { candidate ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(candidate.name)
                                        val details = listOfNotNull(
                                            candidate.distilleryName.takeIf { it.isNotBlank() },
                                            candidate.country,
                                            candidate.region,
                                            candidate.ageYears?.let { "$it years" },
                                            candidate.abvPercent?.let { "$it% ABV" }
                                        ).joinToString(" · ")
                                        if (details.isNotBlank()) {
                                            Text(
                                                details,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    applyCatalogMatch(candidate)
                                    isBottleNameMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                ProfileTextField(
                    tr(english, "Palírna", "Distillery"),
                    distillery,
                    english
                ) { distillery = it }
                ProfileTextField(
                    tr(english, "Země původu", "Country of origin"),
                    origin,
                    english
                ) { origin = it }
                ProfileTextField(
                    tr(english, "Region / ostrov", "Region / island of origin"),
                    text("facts.region"),
                    english
                ) { choose("facts.region", it) }
                ProfileTextField(
                    tr(english, "Stáří z etikety", "Age statement"),
                    age,
                    english
                ) { age = it }
                ProfileTextField(
                    tr(english, "Obsah alkoholu (ABV)", "Alcohol by volume (ABV)"),
                    text("facts.abv"),
                    english
                ) { choose("facts.abv", it) }

                ProfileSection(tr(english, "Poznámky na závěr", "Final Notes"), english)
                ProfileTextField(
                    tr(english, "Závěrečné poznámky", "Final notes"),
                    text("tasting.notes"),
                    english,
                    singleLine = false
                ) { choose("tasting.notes", it) }
                ProfileSection(tr(english, "Ilustrace lahve", "Bottle illustration"), english)
                BottleIllustrationEditor(
                    illustration = illustrationFromProfile(profile),
                    english = english,
                    onChange = { profile = profileWithIllustration(profile, it) }
                )
            }
                    }
                }
            HorizontalDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (entry != null && onDelete != null) {
                    TextButton(
                        onClick = { showDeleteConfirmation = true },
                        enabled = !isSaving
                    ) {
                        Text(tr(english, "Smazat", "Delete"))
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                TextButton(onClick = ::dismissEditor, enabled = !isSaving) {
                    Text(tr(english, "Zrušit", "Cancel"))
                }
                TextButton(
                    enabled = !isRecognizingLabel && !isSaving,
                    onClick = { saveTasting() }
                ) {
                    Text(
                        tr(
                            english,
                            if (isSaving) "Ukládám…" else "Uložit",
                            if (isSaving) "Saving…" else "Save"
                        )
                    )
                }
            }
        }
        if (showDeleteConfirmation && entry != null && onDelete != null) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirmation = false },
                title = { Text(tr(english, "Smazat ochutnávku?", "Delete tasting?")) },
                text = {
                    Text(
                        tr(
                            english,
                            "Tuto ochutnávku nelze po smazání obnovit.",
                            "This tasting cannot be recovered after deletion."
                        )
                    )
                },
                confirmButton = {
                    TextButton(
                        enabled = !isSaving,
                        onClick = {
                            showDeleteConfirmation = false
                            onDelete(entry, ::discardUnsavedBottlePhoto)
                        },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text(tr(english, "Smazat", "Delete"))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirmation = false }) {
                        Text(tr(english, "Zrušit", "Cancel"))
                    }
                }
            )
        }
        if (isManualBarcodeDialogVisible) {
            AlertDialog(
                onDismissRequest = { isManualBarcodeDialogVisible = false },
                title = { Text(tr(english, "Zadat čárový kód", "Enter barcode")) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            tr(
                                english,
                                "Zadej 8 až 14 číslic z čárového kódu. Vyhledání produktu vyžaduje internet.",
                                "Enter the 8 to 14 digits from the barcode. Product lookup requires internet access."
                            )
                        )
                        OutlinedTextField(
                            value = manualBarcodeInput,
                            onValueChange = { value ->
                                manualBarcodeInput = value.filter(Char::isDigit).take(14)
                            },
                            label = { Text(tr(english, "EAN / UPC", "EAN / UPC")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = manualBarcodeInput.matches(Regex("[0-9]{8,14}")),
                        onClick = {
                            isManualBarcodeDialogVisible = false
                            lookupScannedBarcode(manualBarcodeInput)
                        }
                    ) {
                        Text(tr(english, "Vyhledat", "Look up"))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { isManualBarcodeDialogVisible = false }) {
                        Text(tr(english, "Zrušit", "Cancel"))
                    }
                }
            )
        }
        pendingBarcodeProduct?.let { product ->
            val productDetails = listOfNotNull(
                product.brand.takeIf { it.isNotBlank() }?.let {
                    tr(english, "Značka: $it", "Brand: $it")
                },
                product.quantity.takeIf { it.isNotBlank() }?.let {
                    tr(english, "Objem: $it", "Size: $it")
                },
                tr(english, "Čárový kód: ${product.barcode}", "Barcode: ${product.barcode}")
            ).joinToString("\n")
            AlertDialog(
                onDismissRequest = { pendingBarcodeProduct = null },
                title = {
                    Text(
                        product.name.ifBlank {
                            tr(english, "Produkt nalezen", "Product found")
                        }
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            tr(
                                english,
                                "Údaje z Open Food Facts se doplní pouze do prázdných polí. Stávající hodnoty zůstanou beze změny.",
                                "Open Food Facts data will only fill empty fields. Existing values will be left unchanged."
                            )
                        )
                        Text(productDetails)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { applyBarcodeProduct(product) }) {
                        Text(tr(english, "Doplnit prázdná pole", "Fill empty fields"))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingBarcodeProduct = null }) {
                        Text(tr(english, "Zrušit", "Cancel"))
                    }
                }
            )
        }
    }
}
}

@Composable
private fun TastingProgress(
    english: Boolean,
    onStepClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val steps = if (english) {
        listOf("Appearance", "Nose", "Palate", "Finish")
    } else {
        listOf("Vzhled", "Vůně", "Chuť", "Dozvuk")
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = if (english) {
                    "Tasting flow: ${steps.joinToString(", ")}"
                } else {
                    "Postup ochutnávky: ${steps.joinToString(", ")}"
                }
            }
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            steps.forEachIndexed { index, step ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .clickable { onStepClick(index) }
                        .semantics {
                            role = Role.Button
                            contentDescription = tr(
                                english,
                                "Přejít na $step",
                                "Go to $step"
                            )
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    ) {
                        if (index > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .fillMaxWidth(0.5f)
                                    .height(1.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                            )
                        }
                        if (index < steps.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .fillMaxWidth(0.5f)
                                    .height(1.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(8.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {}
                    }
                    Text(
                        text = step,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileSection(
    title: String,
    english: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            guideKeyForLabel(title)?.let { InfoButton(it, title, english) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChoiceField(
    label: String,
    options: List<TastingChoice>,
    selected: String,
    english: Boolean,
    onSelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            guideKeyForLabel(label)?.let { InfoButton(it, label, english) }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { option ->
                FilterChip(
                    selected = selected == option.id,
                    onClick = { onSelected(if (selected == option.id) "" else option.id) },
                    label = { Text(option.label(english)) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MultiChoiceField(
    key: String,
    label: String,
    options: List<TastingChoice>,
    moreOptions: List<TastingChoice>,
    selected: List<String>,
    customOptions: List<String>,
    english: Boolean,
    onToggle: (String) -> Unit,
    onAddCustom: (String) -> Unit
) {
    var expanded by rememberSaveable(key) { mutableStateOf(false) }
    var customValue by rememberSaveable(key) { mutableStateOf("") }
    val knownIds = (options + moreOptions).map { it.id }
    val customChoices = customOptions
        .filterNot { custom -> knownIds.any { it.equals(custom, ignoreCase = true) } }
        .map { TastingChoice(it, it, it) }
    val extraChoices = moreOptions + customChoices
    val selectedExtraChoices = extraChoices.filter { it.id in selected }
    val choicesToShow = if (expanded) extraChoices else selectedExtraChoices

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            InfoButton(key, label, english)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { option ->
                FilterChip(
                    selected = option.id in selected,
                    onClick = { onToggle(option.id) },
                    label = { Text(option.label(english)) }
                )
            }
        }
        if (extraChoices.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (expanded) Arrangement.End else Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (expanded) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clickable { expanded = false }
                            .semantics {
                                role = Role.Button
                                contentDescription = tr(
                                    english,
                                    "Skrýt další možnosti",
                                    "Hide extra options"
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        ChevronUpIcon()
                    }
                } else {
                    TextButton(
                        onClick = { expanded = true },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text(
                            tr(
                                english,
                                "Více možností (${extraChoices.size})",
                                "More options (${extraChoices.size})"
                            )
                        )
                    }
                }
            }
        }
        if (choicesToShow.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                choicesToShow.forEach { option ->
                    FilterChip(
                        selected = option.id in selected,
                        onClick = { onToggle(option.id) },
                        label = { Text(option.label(english)) }
                    )
                }
            }
        }
        if (expanded) {
            OutlinedTextField(
                value = customValue,
                onValueChange = { customValue = it },
                label = { Text(tr(english, "Vlastní možnost", "Your own option")) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    enabled = customValue.isNotBlank(),
                    onClick = {
                        val value = customValue.trim()
                        val existing = (options + extraChoices).firstOrNull {
                            it.label(english).equals(value, ignoreCase = true) ||
                                it.id.equals(value, ignoreCase = true)
                        }
                        if (existing != null) {
                            if (existing.id !in selected) onToggle(existing.id)
                        } else {
                            onAddCustom(value)
                        }
                        customValue = ""
                        expanded = true
                    }
                ) {
                    Text(tr(english, "Přidat", "Add"))
                }
            }
        }
    }
}

@Composable
private fun ChevronUpIcon() {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(modifier = Modifier.size(14.dp)) {
        val strokeWidth = 1.7.dp.toPx()
        drawLine(
            color,
            start = Offset(size.width * 0.2f, size.height * 0.68f),
            end = Offset(size.width * 0.5f, size.height * 0.36f),
            strokeWidth = strokeWidth
        )
        drawLine(
            color,
            start = Offset(size.width * 0.5f, size.height * 0.36f),
            end = Offset(size.width * 0.8f, size.height * 0.68f),
            strokeWidth = strokeWidth
        )
    }
}

@Composable
private fun ProfileTextField(
    label: String,
    value: String,
    english: Boolean,
    singleLine: Boolean = true,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = singleLine,
        trailingIcon = {
            guideKeyForLabel(label)?.let { InfoButton(it, label, english) }
        }
    )
}

@Composable
private fun InfoButton(guideKey: String, label: String, english: Boolean) {
    var showGuide by rememberSaveable(guideKey) { mutableStateOf(false) }
    val guide = tastingGuides.getValue(guideKey)

    IconButton(
        onClick = { showGuide = true },
        modifier = Modifier
            .size(40.dp)
            .semantics {
                contentDescription = tr(
                    english,
                    "Informace k $label",
                    "Guidance for $label"
                )
            }
    ) {
        Text(
            "i",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )
    }

    if (showGuide) {
        AlertDialog(
            onDismissRequest = { showGuide = false },
            title = {
                Text(
                    tr(english, "Jak hodnotit: $label", "How to assess: $label")
                )
            },
            text = { Text(if (english) guide.english else guide.czech) },
            confirmButton = {
                TextButton(onClick = { showGuide = false }) {
                    Text(tr(english, "Rozumím", "Got it"))
                }
            }
        )
    }
}

private fun parseProfile(value: String): Map<String, List<String>> {
    if (value.isBlank()) return emptyMap()
    val json = JSONObject(value)
    return json.keys().asSequence().associateWith { key ->
        val values = json.optJSONArray(key) ?: JSONArray()
        List(values.length()) { index -> values.optString(index) }
    }
}

private data class BottleLabelSuggestions(
    val name: String?,
    val distillery: String?,
    val country: String?,
    val age: String?,
    val abv: String?
) {
    val hasAny: Boolean
        get() = listOf(name, distillery, country, age, abv).any { it != null }
}

private fun parseBottleLabel(text: String): BottleLabelSuggestions {
    val lines = text.lineSequence()
        .map { it.trim().replace(Regex("\\s+"), " ") }
        .filter { it.length >= 3 }
        .toList()
    val normalizedText = lines.joinToString(" ")
    val age = Regex("""(?i)\b(\d{1,2})\s*(?:years?|yrs?)\s*(?:old)?\b""")
        .find(normalizedText)
        ?.groupValues
        ?.getOrNull(1)
        ?.let { "$it years" }
    val abv = Regex("""(?i)\b(\d{1,2}(?:[.,]\d{1,2})?)\s*%""")
        .find(normalizedText)
        ?.groupValues
        ?.getOrNull(1)
        ?.let { "$it% ABV" }
    val distilleryPattern = Regex(
        """(?i)\b(?:distillery|distilled at|bottled by|produced by)\s*[:\-]?\s*([A-Za-z0-9&'’ .-]{3,48})"""
    )
    val distillery = lines.firstNotNullOfOrNull { line ->
        distilleryPattern.find(line)?.groupValues?.getOrNull(1)?.trim()?.trimEnd('.', ':', '-')
    }?.takeIf { it.isNotBlank() }
    val countryPatterns = listOf(
        "Scotland" to Regex("""(?i)\b(?:scotland|scotch)\b"""),
        "Ireland" to Regex("""(?i)\b(?:ireland|irish)\b"""),
        "United States" to Regex("""(?i)\b(?:united states|u\.?s\.?a?\.?|bourbon|kentucky|tennessee|american)\b"""),
        "Canada" to Regex("""(?i)\b(?:canada|canadian)\b"""),
        "Japan" to Regex("""(?i)\b(?:japan|japanese)\b"""),
        "India" to Regex("""(?i)\b(?:india|indian)\b"""),
        "Taiwan" to Regex("""(?i)\b(?:taiwan|taiwanese)\b""")
    )
    val country = countryPatterns.firstOrNull { (_, pattern) ->
        pattern.containsMatchIn(normalizedText)
    }?.first
    val genericLabelLine = Regex(
        """(?i)\b(?:single\s+malt|blended|scotch|whisky|whiskey|alcohol|volume|aged|years?\s+old|years?|distillery|distilled|bottled|proof|vol\.?|abv|%|product of|made in)\b"""
    )
    val name = lines.firstOrNull { line ->
        line.length in 3..48 &&
            line.any(Char::isLetter) &&
            !genericLabelLine.containsMatchIn(line) &&
            !Regex("""(?i)\b\d+(?:[.,]\d+)?\s*(?:ml|cl|l)\b""").containsMatchIn(line)
    }

    return BottleLabelSuggestions(
        name = name,
        distillery = distillery,
        country = country,
        age = age,
        abv = abv
    )
}

private data class BottleCatalogEntry(
    val name: String,
    val distilleryName: String,
    val country: String?,
    val region: String?,
    val ageYears: Int?,
    val abvPercent: Double?
)

private data class BottleCatalog(
    val release: String,
    val entries: List<BottleCatalogEntry>
)

private const val BOTTLE_CATALOG_URL = "https://uisgebeatha.co.uk/data/open-bottles.json"
private const val MAX_BOTTLE_CATALOG_BYTES = 10 * 1024 * 1024
private const val BUNDLED_BOTTLE_CATALOG_ASSET = "open-bottles.json"

private fun bottleCatalogFile(context: Context) =
    File(context.filesDir, "bottle_catalog/open-bottles.json")

private fun isBottleCatalogDownloaded(context: Context) =
    bottleCatalogFile(context).exists()

private fun readBottleCatalog(context: Context): BottleCatalog {
    val catalogFile = bottleCatalogFile(context)
    if (catalogFile.exists()) {
        if (catalogFile.length() > MAX_BOTTLE_CATALOG_BYTES) {
            throw IOException("Catalog file exceeds the size limit.")
        }
        return parseBottleCatalog(catalogFile.readText())
    }
    return context.assets.open(BUNDLED_BOTTLE_CATALOG_ASSET)
        .bufferedReader(Charsets.UTF_8)
        .use { parseBottleCatalog(it.readText()) }
}

private fun downloadBottleCatalog(context: Context): BottleCatalog {
    val directory = File(context.filesDir, "bottle_catalog")
    if (!directory.exists() && !directory.mkdirs()) {
        throw IOException("Could not create the catalog directory.")
    }
    val temporaryFile = File(directory, "open-bottles.json.tmp")
    val catalogFile = File(directory, "open-bottles.json")
    val connection = URL(BOTTLE_CATALOG_URL).openConnection() as HttpURLConnection
    connection.connectTimeout = 15_000
    connection.readTimeout = 30_000
    connection.requestMethod = "GET"
    connection.setRequestProperty("Accept", "application/json")
    connection.setRequestProperty(
        "User-Agent",
        "WhisLog/${BuildConfig.VERSION_NAME} (Android)"
    )

    try {
        val responseCode = connection.responseCode
        if (responseCode !in 200..299) {
            throw IOException("HTTP $responseCode")
        }
        val contentLength = connection.contentLength
        if (contentLength > MAX_BOTTLE_CATALOG_BYTES) {
            throw IOException("Catalog file exceeds the size limit.")
        }
        connection.inputStream.use { input ->
            temporaryFile.outputStream().use { output ->
                val buffer = ByteArray(8_192)
                var totalBytes = 0
                while (true) {
                    val bytesRead = input.read(buffer)
                    if (bytesRead < 0) break
                    totalBytes += bytesRead
                    if (totalBytes > MAX_BOTTLE_CATALOG_BYTES) {
                        throw IOException("Catalog file exceeds the size limit.")
                    }
                    output.write(buffer, 0, bytesRead)
                }
            }
        }
        val catalog = parseBottleCatalog(temporaryFile.readText())
        try {
            Files.move(
                temporaryFile.toPath(),
                catalogFile.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE
            )
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(
                temporaryFile.toPath(),
                catalogFile.toPath(),
                StandardCopyOption.REPLACE_EXISTING
            )
        }
        return catalog
    } finally {
        connection.disconnect()
        if (temporaryFile.exists()) temporaryFile.delete()
    }
}

private fun parseBottleCatalog(jsonText: String): BottleCatalog {
    val root = JSONObject(jsonText)
    if (root.optString("schema_version") != "uisge-open-datasets/v1") {
        throw IOException("Unsupported catalog schema.")
    }
    val license = root.optJSONObject("licence")
    if (license?.optString("short") != "CC BY 4.0") {
        throw IOException("Unexpected catalog license.")
    }
    val rows = root.optJSONArray("rows") ?: throw IOException("Catalog rows are missing.")
    val entries = (0 until rows.length()).mapNotNull { index ->
        val row = rows.optJSONObject(index) ?: return@mapNotNull null
        val name = row.optString("name").trim()
        if (name.isBlank()) return@mapNotNull null
        val countryTags = row.optJSONArray("country")
        val country = countryTags?.optString(0)
            ?.takeIf { it.isNotBlank() && it != "null" }
            ?.split('-')
            ?.joinToString(" ") { part ->
                part.replaceFirstChar { character -> character.uppercase() }
            }
        val regionTags = row.optJSONArray("region")
        val region = regionTags?.optString(0)
            ?.takeIf { it.isNotBlank() && it != "null" }
            ?.split('-')
            ?.joinToString(" ") { part ->
                part.replaceFirstChar { character -> character.uppercase() }
            }
        BottleCatalogEntry(
            name = name,
            distilleryName = row.optString("distillery_name").trim(),
            country = country,
            region = region,
            ageYears = if (row.isNull("age_years")) null else row.optInt("age_years"),
            abvPercent = if (row.isNull("abv_percent")) null else row.optDouble("abv_percent")
        )
    }
    if (entries.isEmpty()) throw IOException("Catalog contains no bottle entries.")
    return BottleCatalog(
        release = root.optString("release", "unknown"),
        entries = entries
    )
}

private val bottleVolumePattern =
    Regex("""(?i)(?<![a-z0-9])\d+(?:[.,]\d+)?\s*(?:ml|cl|l)(?![a-z0-9])""")

private fun bottleNameWithoutVolume(name: String): String =
    bottleVolumePattern.replace(name, " ")
        .replace(Regex("""\s+"""), " ")
        .trim(' ', '-', '–', '—', ',', ';')

private fun bottleCatalogIdentity(entry: BottleCatalogEntry): String = listOf(
    normalizeBottleText(bottleNameWithoutVolume(entry.name)),
    normalizeBottleText(entry.distilleryName),
    normalizeBottleText(entry.country.orEmpty()),
    normalizeBottleText(entry.region.orEmpty()),
    entry.ageYears?.toString().orEmpty(),
    entry.abvPercent?.toString().orEmpty()
).joinToString("|")

private fun rankedDistinctBottleSuggestions(
    scoredEntries: List<Pair<Double, BottleCatalogEntry>>,
    limit: Int
): List<BottleCatalogEntry> =
    scoredEntries
        .sortedWith(
            compareByDescending<Pair<Double, BottleCatalogEntry>> { it.first }
                .thenBy { it.second.name.lowercase(Locale.ROOT) }
        )
        .distinctBy { bottleCatalogIdentity(it.second) }
        .take(limit)
        .map { (_, entry) ->
            entry.copy(name = bottleNameWithoutVolume(entry.name).ifBlank { entry.name })
        }

private fun findBottleMatches(
    recognizedText: String,
    entries: List<BottleCatalogEntry>
): List<BottleCatalogEntry> {
    val query = normalizeBottleText(recognizedText)
    val queryTokens = query.split(' ').filter { it.length >= 3 && it !in bottleSearchNoise }.toSet()
    if (queryTokens.isEmpty()) return emptyList()
    val ageHint = parseBottleLabel(recognizedText).age
        ?.substringBefore(' ')
        ?.toIntOrNull()
    val abvHint = parseBottleLabel(recognizedText).abv
        ?.substringBefore('%')
        ?.replace(',', '.')
        ?.toDoubleOrNull()

    return entries.mapNotNull { entry ->
        val name = normalizeBottleText(entry.name)
        val candidateTokens = normalizeBottleText("${entry.name} ${entry.distilleryName}")
            .split(' ')
            .filter { it.length >= 3 && it !in bottleSearchNoise }
            .toSet()
        val matches = candidateTokens.count { it in queryTokens }
        val exactNameMatch = name.isNotBlank() && query.contains(name)
        if (matches == 0 && !exactNameMatch) return@mapNotNull null
        val score = matches.toDouble() / candidateTokens.size.coerceAtLeast(1) +
            (if (exactNameMatch) 1.0 else 0.0) +
            (if (ageHint != null && ageHint == entry.ageYears) 0.35 else 0.0) +
            (if (
                    abvHint != null && entry.abvPercent != null &&
                        kotlin.math.abs(abvHint - entry.abvPercent) < 0.2
                ) 0.2 else 0.0)
        score to entry
    }
        .let { rankedDistinctBottleSuggestions(it, 5) }
}

private fun findBottleNameMatches(
    queryText: String,
    entries: List<BottleCatalogEntry>
): List<BottleCatalogEntry> {
    val query = normalizeBottleText(queryText)
    if (query.length < 2) return emptyList()
    val queryTokens = query.split(' ').filter { it.length >= 2 }

    return entries.mapNotNull { entry ->
        val name = normalizeBottleText(entry.name)
        val distillery = normalizeBottleText(entry.distilleryName)
        val nameTokens = name.split(' ')
        val matchingNameTokens = queryTokens.count { queryToken ->
            nameTokens.any { it.startsWith(queryToken) }
        }
        val nameStartsWithQuery = name.startsWith(query)
        val nameContainsQuery = name.contains(query)
        val distilleryMatches = distillery.startsWith(query) || distillery.contains(query)
        if (
            !nameStartsWithQuery && !nameContainsQuery &&
            matchingNameTokens == 0 && !distilleryMatches
        ) {
            return@mapNotNull null
        }

        val score = when {
            name == query -> 5.0
            nameStartsWithQuery -> 4.0
            nameContainsQuery -> 3.0
            queryTokens.isNotEmpty() && matchingNameTokens == queryTokens.size -> 2.0
            matchingNameTokens > 0 -> 1.0 + matchingNameTokens.toDouble() / queryTokens.size
            distilleryMatches -> 0.5
            else -> 0.0
        }
        score to entry
    }
        .let { rankedDistinctBottleSuggestions(it, 6) }
}

private val bottleSearchNoise = setOf(
    "whisky", "whiskey", "scotch", "single", "malt", "the", "years", "year", "old",
    "aged", "alcohol", "volume", "proof", "vol", "abv", "bottled", "distillery",
    "limited", "edition"
)

private fun normalizeBottleText(value: String): String =
    java.text.Normalizer.normalize(value.lowercase(Locale.ROOT), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .replace(Regex("[^a-z0-9]+"), " ")
        .trim()

private fun serializeProfile(profile: Map<String, List<String>>): String =
    JSONObject().apply {
        profile.forEach { (key, values) -> put(key, JSONArray(values)) }
    }.toString()

private val profileStateSaver = Saver<Map<String, List<String>>, String>(
    save = { serializeProfile(it) },
    restore = { parseProfile(it) }
)

@Composable
private fun ScoreSlider(label: String, value: Float, english: Boolean, onValueChange: (Float) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label)
            Text("${value.toInt()} ${if (english) "/ 100" else "/ 100"}")
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..100f,
            steps = 19
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsDialog(
    english: Boolean,
    accentId: String,
    darkMode: Boolean,
    showTastingLabel: Boolean,
    showLevelProgress: Boolean,
    visibleGroupingModes: Set<TastingGrouping>,
    catalogSettingsStatus: String,
    isLoadingCatalog: Boolean,
    isUpdatingCatalog: Boolean,
    hasDownloadedCatalog: Boolean,
    onLanguageChange: (Boolean) -> Unit,
    onAccentChange: (String) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onShowTastingLabelChange: (Boolean) -> Unit,
    onShowLevelProgressChange: (Boolean) -> Unit,
    onVisibleGroupingModesChange: (Set<TastingGrouping>) -> Unit,
    onUpdateBottleCatalog: () -> Unit,
    onRestoreBundledBottleCatalog: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(english, "Nastavení", "Settings")) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 500.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(tr(english, "Jazyk", "Language"), style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !english,
                        onClick = { onLanguageChange(false) },
                        label = { Text("Čeština") }
                    )
                    FilterChip(
                        selected = english,
                        onClick = { onLanguageChange(true) },
                        label = { Text("English") }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        tr(english, "Tmavý režim", "Dark mode"),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Switch(checked = darkMode, onCheckedChange = onDarkModeChange)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        tr(
                            english,
                            "Zobrazovat označení ochutnávky",
                            "Show tasting label on home screen"
                        ),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Switch(
                        checked = showTastingLabel,
                        onCheckedChange = onShowTastingLabelChange
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        tr(english, "Zobrazovat postup úrovně", "Show level progress"),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Switch(
                        checked = showLevelProgress,
                        onCheckedChange = onShowLevelProgressChange
                    )
                }
                Text(
                    tr(english, "Filtry úvodní obrazovky", "Home screen filters"),
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    tr(
                        english,
                        "Vyber, které možnosti řazení se zobrazí. Alespoň jedna musí zůstat zapnutá.",
                        "Choose which grouping options to show. Keep at least one enabled."
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                TastingGrouping.values().forEach { mode ->
                    val selected = mode in visibleGroupingModes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            mode.label(english),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Switch(
                            checked = selected,
                            enabled = !selected || visibleGroupingModes.size > 1,
                            onCheckedChange = { enabled ->
                                val updatedModes = if (enabled) {
                                    visibleGroupingModes + mode
                                } else {
                                    visibleGroupingModes - mode
                                }
                                if (updatedModes.isNotEmpty()) {
                                    onVisibleGroupingModesChange(updatedModes)
                                }
                            }
                        )
                    }
                }
                Text(tr(english, "Akcentová barva", "Accent color"), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AccentPalette.entries.forEach { palette ->
                        FilterChip(
                            selected = palette.id == accentId,
                            onClick = { onAccentChange(palette.id) },
                            leadingIcon = {
                                Surface(
                                    modifier = Modifier.size(14.dp),
                                    color = palette.primary,
                                    shape = CircleShape
                                ) {}
                            },
                            label = {
                                Text(if (english) palette.englishName else palette.czechName)
                            }
                        )
                    }
                }
                Text(
                    tr(english, "Záloha a obnovení", "Backup and restore"),
                    style = MaterialTheme.typography.titleSmall
                )
                TextButton(onClick = onExportBackup) {
                    Text(tr(english, "Vytvořit zálohu", "Create backup"))
                }
                TextButton(onClick = onImportBackup) {
                    Text(tr(english, "Obnovit ze zálohy", "Restore from backup"))
                }
                Text(
                    tr(english, "Katalog lahví a zdroje", "Bottle catalog and sources"),
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    tr(
                        english,
                        "Katalog Uisge Beatha funguje offline. Zdroj: uisgebeatha.co.uk, licence CC BY 4.0. Aktualizace se uloží do telefonu.",
                        "The Uisge Beatha catalog works offline. Source: uisgebeatha.co.uk, CC BY 4.0. Updates are stored on this device."
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                TextButton(
                    onClick = onUpdateBottleCatalog,
                    enabled = !isLoadingCatalog && !isUpdatingCatalog
                ) {
                    Text(
                        tr(
                            english,
                            if (isUpdatingCatalog) "Aktualizuji katalog…" else "Aktualizovat katalog lahví",
                            if (isUpdatingCatalog) "Updating catalog…" else "Update bottle catalog"
                        )
                    )
                }
                if (hasDownloadedCatalog) {
                    TextButton(
                        onClick = onRestoreBundledBottleCatalog,
                        enabled = !isLoadingCatalog && !isUpdatingCatalog
                    ) {
                        Text(
                            tr(
                                english,
                                "Použít katalog dodaný s aplikací",
                                "Use the catalog bundled with the app"
                            )
                        )
                    }
                }
                Text(
                    tr(
                        english,
                        "Čárové kódy se dohledávají online v Open Food Facts (ODbL). Odesílá se pouze kód; fotografie etikety i rozpoznávání textu zůstávají v zařízení.",
                        "Barcode lookups use Open Food Facts (ODbL) online. Only the code is sent; label photos and text recognition stay on this device."
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                if (catalogSettingsStatus.isNotBlank()) {
                    Text(
                        catalogSettingsStatus,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(tr(english, "Hotovo", "Done")) }
        }
    )
}

private fun backupErrorMessage(english: Boolean, error: Throwable): String = when (error) {
    is SQLiteException -> tr(
        english,
        "Databázi se nepodařilo aktualizovat. Vaše stávající záznamy nebyly záměrně smazány.",
        "The database could not be updated. Your existing records were not intentionally deleted."
    )
    is SecurityException -> tr(
        english,
        "Aplikace nemá přístup k vybranému souboru. Vyberte jej znovu.",
        "The app cannot access the selected file. Please select it again."
    )
    else -> error.message ?: tr(
        english,
        "Operaci zálohy se nepodařilo dokončit.",
        "The backup operation could not be completed."
    )
}

private fun tr(english: Boolean, czech: String, englishText: String) =
    if (english) englishText else czech
