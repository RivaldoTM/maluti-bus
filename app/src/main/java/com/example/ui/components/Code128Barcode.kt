package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalMalutiTokens
import com.example.ui.theme.MalutiRadii

/**
 * Pure Kotlin ISO/IEC 15417 Code 128 (Code Set B) encoder producing optically scannable
 * bar/space modules with Mod-103 check character and Stop pattern.
 */
object Code128Encoder {

    private const val START_CODE_B = 104
    private const val STOP_CODE = 106

    // Official ISO/IEC 15417 symbol patterns (indices 0..106)
    internal val PATTERNS: Array<String> = arrayOf(
        "212222", "222122", "222221", "121223", "121322", "131222", "122213", "122312",
        "132212", "221213", "221312", "231212", "112232", "122132", "122231", "113222",
        "123122", "123221", "223211", "221132", "221231", "213212", "223112", "312131",
        "311222", "321122", "321221", "312212", "322112", "322211", "212123", "212321",
        "232121", "111323", "131123", "131321", "112313", "132113", "132311", "211313",
        "231113", "231311", "112133", "112331", "132131", "113123", "113321", "133121",
        "313121", "211331", "231131", "213113", "213311", "213131", "311123", "311321",
        "331121", "312113", "312311", "332111", "314111", "221411", "431111", "111224",
        "111422", "121124", "121421", "141122", "141221", "112214", "112412", "122114",
        "122411", "142112", "142211", "241211", "221114", "413111", "241112", "134111",
        "111242", "121142", "121241", "114212", "124112", "124211", "411212", "421112",
        "421211", "212141", "214121", "412121", "111143", "111341", "131141", "114113",
        "114311", "411113", "411311", "113141", "114131", "311141", "411131", "211412",
        "211214", "211232", "2331112"
    )

    fun encodeCode128B(rawText: String): BooleanArray {
        val sanitized = rawText.trim()
            .ifEmpty { "MLT 4829 7104 0000" }
            .map { ch -> if (ch.code in 32..126) ch else ' ' }
            .joinToString("")

        val symbols = ArrayList<Int>(sanitized.length + 3)
        symbols.add(START_CODE_B)

        var checksum = START_CODE_B
        sanitized.forEachIndexed { index, ch ->
            val codeValue = ch.code - 32
            symbols.add(codeValue)
            checksum += (index + 1) * codeValue
        }
        symbols.add(checksum % 103)
        symbols.add(STOP_CODE)

        val totalModules = symbols.sumOf { sym ->
            PATTERNS[sym].sumOf { it - '0' }
        }
        val modules = BooleanArray(totalModules)
        var cursor = 0
        for (sym in symbols) {
            val pattern = PATTERNS[sym]
            for (i in pattern.indices) {
                val runLength = pattern[i] - '0'
                val isBar = (i % 2 == 0)
                for (m in 0 until runLength) {
                    modules[cursor++] = isBar
                }
            }
        }
        return modules
    }
}

@Composable
fun Code128Barcode(
    value: String,
    displayLabel: String,
    isLocked: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMalutiTokens.current
    val modules = remember(value) { Code128Encoder.encodeCode128B(value) }
    val quietModules = 10

    Surface(
        shape = RoundedCornerShape(MalutiRadii.sm),
        color = Color.White,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(66.dp)
            .testTag("smart_card_barcode")
            .semantics {
                contentDescription = if (isLocked) {
                    "Transit pass barcode locked"
                } else {
                    "Scannable Code 128 transit pass barcode for $displayLabel"
                }
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = if (isLocked) 0.28f else 1f },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    val totalUnits = modules.size + (quietModules * 2)
                    if (totalUnits <= 0) return@Canvas
                    val unitWidth = size.width / totalUnits.toFloat()

                    // Merge contiguous true modules into crisp rectangles so there are no sub-pixel seams
                    var i = 0
                    while (i < modules.size) {
                        if (modules[i]) {
                            val start = i
                            while (i < modules.size && modules[i]) {
                                i++
                            }
                            val barStartX = (quietModules + start) * unitWidth
                            val barWidth = (i - start) * unitWidth
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(barStartX, 0f),
                                size = Size(barWidth, size.height)
                            )
                        } else {
                            i++
                        }
                    }
                }

                Text(
                    text = displayLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp
                    ),
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isLocked) {
                Box(
                    modifier = Modifier
                        .background(tokens.alertRedContainer, RoundedCornerShape(MalutiRadii.xs))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "BARCODE DISABLED — CARD LOCKED",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.alertRedText,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
