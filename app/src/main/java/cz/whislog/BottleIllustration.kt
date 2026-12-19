package cz.whislog

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

internal enum class BottleShape(val cs: String, val en: String) {
    CLASSIC("Klasická", "Classic"),
    SLOPED("Oblá", "Rounded"),
    TALL("Vysoká", "Tall"),
    SQUARE("Hranatá", "Square"),
    SQUAT("Nízká široká", "Short and wide"),
    TAPERED("Kónická", "Tapered"),
    BULBOUS("Baculatá", "Bulbous")
}

internal enum class BottleColor(val cs: String, val en: String, val color: Color) {
    CLEAR("Čirá", "Clear", Color(0xFFDCE4DB)),
    AMBER("Jantarová", "Amber", Color(0xFFBD793B)),
    GREEN("Zelená", "Green", Color(0xFF526D4B)),
    BROWN("Hnědá", "Brown", Color(0xFF72513E)),
    DARK("Tmavá", "Dark", Color(0xFF303A39))
}

internal enum class LabelShape(val cs: String, val en: String) {
    RECTANGLE("Obdélník", "Rectangle"),
    ROUNDED("Zaoblená", "Rounded"),
    OVAL("Oválná", "Oval"),
    DIAMOND("Kosočtverec", "Diamond")
}

internal enum class LabelColor(val cs: String, val en: String, val color: Color) {
    CREAM("Krémová", "Cream", Color(0xFFF0E1BF)),
    WHITE("Bílá", "White", Color(0xFFF7F5EF)),
    BLACK("Černá", "Black", Color(0xFF24262A)),
    RED("Červená", "Red", Color(0xFF9E4240)),
    BLUE("Modrá", "Blue", Color(0xFF405B78)),
    GREEN("Zelená", "Green", Color(0xFF506A4D)),
    GOLD("Zlatá", "Gold", Color(0xFFC9A447)),
    BROWN("Hnědá", "Brown", Color(0xFF76513F)),
    GRAY("Šedá", "Gray", Color(0xFF85878A)),
    PURPLE("Fialová", "Purple", Color(0xFF755276)),
    ORANGE("Oranžová", "Orange", Color(0xFFD6803F))
}

internal data class BottleIllustration(
    val shape: BottleShape = BottleShape.CLASSIC,
    val color: BottleColor = BottleColor.AMBER,
    val labelShape: LabelShape = LabelShape.RECTANGLE,
    val labelColor: LabelColor = LabelColor.CREAM
)

private val illustrationKeys = setOf(
    "illustration.shape", "illustration.color", "illustration.labelShape", "illustration.labelColor"
)

internal fun illustrationFromProfile(profile: Map<String, List<String>>): BottleIllustration? {
    fun value(key: String) = profile[key]?.singleOrNull()
    val shape = BottleShape.entries.find { it.name == value("illustration.shape") } ?: return null
    val color = BottleColor.entries.find { it.name == value("illustration.color") } ?: return null
    val labelShape = LabelShape.entries.find { it.name == value("illustration.labelShape") } ?: return null
    val labelColor = LabelColor.entries.find { it.name == value("illustration.labelColor") } ?: return null
    return BottleIllustration(shape, color, labelShape, labelColor)
}

internal fun profileWithIllustration(
    profile: Map<String, List<String>>,
    illustration: BottleIllustration?
): Map<String, List<String>> {
    val updated = profile - illustrationKeys
    return if (illustration == null) updated else updated + mapOf(
        "illustration.shape" to listOf(illustration.shape.name),
        "illustration.color" to listOf(illustration.color.name),
        "illustration.labelShape" to listOf(illustration.labelShape.name),
        "illustration.labelColor" to listOf(illustration.labelColor.name)
    )
}

@Composable
internal fun BottleIllustrationImage(
    illustration: BottleIllustration,
    english: Boolean,
    modifier: Modifier = Modifier
) {
    val description = if (english) "Illustrative bottle" else "Ilustrativní lahev"
    Canvas(modifier = modifier.semantics { contentDescription = description }) {
        val w = size.width
        val h = size.height
        val left = when (illustration.shape) {
            BottleShape.TALL -> .30f
            BottleShape.SQUARE -> .13f
            BottleShape.SQUAT -> .12f
            BottleShape.TAPERED, BottleShape.BULBOUS -> .16f
            else -> .20f
        }
        val right = 1f - left
        val shoulder = when (illustration.shape) {
            BottleShape.SLOPED -> .36f
            BottleShape.SQUARE -> .24f
            BottleShape.SQUAT -> .43f
            else -> .30f
        }
        val outline = Path().apply {
            moveTo(.40f * w, .05f * h)
            lineTo(.60f * w, .05f * h)
            lineTo(.60f * w, .19f * h)
            when (illustration.shape) {
                BottleShape.SLOPED -> {
                    cubicTo(.61f * w, .26f * h, right * w, .27f * h, right * w, shoulder * h)
                }
                BottleShape.SQUARE -> {
                    lineTo(.60f * w, .22f * h)
                    lineTo(right * w, shoulder * h)
                }
                else -> {
                    lineTo(right * w, shoulder * h)
                }
            }
            when (illustration.shape) {
                BottleShape.TAPERED -> {
                    lineTo((right - .09f) * w, .92f * h)
                    quadraticTo((right - .10f) * w, .97f * h, (right - .15f) * w, .97f * h)
                    lineTo((left + .15f) * w, .97f * h)
                    quadraticTo((left + .10f) * w, .97f * h, (left + .09f) * w, .92f * h)
                    lineTo(left * w, shoulder * h)
                }
                BottleShape.BULBOUS -> {
                    cubicTo(right * w, .40f * h, .98f * w, .47f * h, .88f * w, .86f * h)
                    quadraticTo(.86f * w, .97f * h, .76f * w, .97f * h)
                    lineTo(.24f * w, .97f * h)
                    quadraticTo(.14f * w, .97f * h, .12f * w, .86f * h)
                    cubicTo(.02f * w, .47f * h, left * w, .40f * h, left * w, shoulder * h)
                }
                else -> {
                    lineTo(right * w, .92f * h)
                    quadraticTo(right * w, .97f * h, (right - .05f) * w, .97f * h)
                    lineTo((left + .05f) * w, .97f * h)
                    quadraticTo(left * w, .97f * h, left * w, .92f * h)
                    lineTo(left * w, shoulder * h)
                }
            }
            when (illustration.shape) {
                BottleShape.SLOPED -> cubicTo(left * w, .27f * h, .39f * w, .26f * h, .40f * w, .19f * h)
                BottleShape.SQUARE -> {
                    lineTo(.40f * w, .22f * h)
                    lineTo(.40f * w, .19f * h)
                }
                else -> lineTo(.40f * w, .19f * h)
            }
            close()
        }
        drawPath(outline, illustration.color.color)
        drawPath(outline, Color(0xFF3B3530), style = Stroke(width = w * .025f))
        drawRect(Color(0xFF4A3430), Offset(.39f * w, .03f * h), Size(.22f * w, .09f * h))

        val labelInset = if (illustration.shape == BottleShape.TAPERED) .10f else .06f
        val labelLeft = left + labelInset
        val labelRight = right - labelInset
        val labelTop = .48f * h
        val labelHeight = .26f * h
        val labelSize = Size((labelRight - labelLeft) * w, labelHeight)
        val labelOffset = Offset(labelLeft * w, labelTop)
        when (illustration.labelShape) {
            LabelShape.RECTANGLE -> drawRect(illustration.labelColor.color, labelOffset, labelSize)
            LabelShape.ROUNDED -> drawRoundRect(
                illustration.labelColor.color,
                labelOffset,
                labelSize,
                androidx.compose.ui.geometry.CornerRadius(w * .08f)
            )
            LabelShape.OVAL -> drawOval(illustration.labelColor.color, labelOffset, labelSize)
            LabelShape.DIAMOND -> drawPath(
                Path().apply {
                    moveTo(.5f * w, labelTop)
                    lineTo(labelRight * w, labelTop + labelHeight / 2)
                    lineTo(.5f * w, labelTop + labelHeight)
                    lineTo(labelLeft * w, labelTop + labelHeight / 2)
                    close()
                },
                illustration.labelColor.color
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BottleIllustrationEditor(
    illustration: BottleIllustration?,
    english: Boolean,
    onChange: (BottleIllustration?) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (english) "Show an illustrative bottle" else "Zobrazit ilustrativní lahev",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall
            )
            Switch(
                checked = illustration != null,
                onCheckedChange = { onChange(if (it) BottleIllustration() else null) }
            )
        }
        Text(
            if (english) "Shown on the home screen; does not replace your photo."
            else "Zobrazí se na úvodní obrazovce; nenahrazuje fotografii.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (illustration != null) {
            BottleIllustrationImage(
                illustration,
                english,
                Modifier.align(Alignment.CenterHorizontally).size(width = 90.dp, height = 150.dp)
                    .padding(vertical = 8.dp)
            )
            @Composable
            fun Heading(text: String) {
                Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            }
            Heading(if (english) "Bottle shape" else "Tvar lahve")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BottleShape.entries.forEach { option ->
                    FilterChip(
                        selected = illustration.shape == option,
                        onClick = { onChange(illustration.copy(shape = option)) },
                        label = { Text(if (english) option.en else option.cs) }
                    )
                }
            }
            Heading(if (english) "Bottle color" else "Barva lahve")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BottleColor.entries.forEach { option ->
                    FilterChip(
                        selected = illustration.color == option,
                        onClick = { onChange(illustration.copy(color = option)) },
                        label = { Text(if (english) option.en else option.cs) }
                    )
                }
            }
            Heading(if (english) "Label shape" else "Tvar etikety")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LabelShape.entries.forEach { option ->
                    FilterChip(
                        selected = illustration.labelShape == option,
                        onClick = { onChange(illustration.copy(labelShape = option)) },
                        label = { Text(if (english) option.en else option.cs) }
                    )
                }
            }
            Heading(if (english) "Label color" else "Barva etikety")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LabelColor.entries.forEach { option ->
                    FilterChip(
                        selected = illustration.labelColor == option,
                        onClick = { onChange(illustration.copy(labelColor = option)) },
                        label = { Text(if (english) option.en else option.cs) }
                    )
                }
            }
        }
    }
}
