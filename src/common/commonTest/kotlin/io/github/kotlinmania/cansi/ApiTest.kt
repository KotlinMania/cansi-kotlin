// port-lint: source tests/api.rs
package io.github.kotlinmania.cansi

import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.asBytes
import io.github.kotlinmania.rustlang.core.str.fromUtf8Lossy
import kotlin.test.Test
import kotlin.test.assertEquals

internal fun printBytes(bytes: List<UByte>): String {
    val out = StringBuilder()
    for (ch in fromUtf8Lossy(bytes)) {
        out.append(ch).append(' ')
    }
    out.append('\n')
    for (byte in bytes) {
        out.append(byte).append(' ')
    }
    out.append('\n')
    return out.toString()
}

class ApiTest {
    private fun roundTripLossy(text: String): String {
        val bytes = text.asBytes()
        printBytes(bytes)
        return fromUtf8Lossy(bytes)
    }

    @Test
    fun testReadmeCode() {
        val raw =
            buildString {
                append("Hello, ")
                append("w".white().onRed())
                append("o".cyan().onGreen())
                append("r".magenta().onYellow())
                append("l".blue().onWhite())
                append("d".yellow().onBrightCyan())
                append("!".brightRed().onBrightYellow())
            }

        val text = roundTripLossy(raw)
        val result = categoriseText(text)

        assertEquals(7, result.len())
        assertEquals("Hello, world!", constructTextNoCodes(result))

        assertEquals(
            CategorisedSlice(
                text = "Hello, ",
                start = 0,
                end = 7,
                fgColour = Color.White,
                bgColour = Color.Black,
                intensity = Intensity.Normal,
                italic = false,
                underline = false,
                blink = false,
                reversed = false,
                hidden = false,
                strikethrough = false,
            ),
            result[0],
        )
        assertEquals(
            CategorisedSlice(
                text = "w",
                start = 15,
                end = 16,
                fgColour = Color.White,
                bgColour = Color.Red,
                intensity = Intensity.Normal,
                italic = false,
                underline = false,
                blink = false,
                reversed = false,
                hidden = false,
                strikethrough = false,
            ),
            result[1],
        )
        assertEquals(
            CategorisedSlice(
                text = "o",
                start = 28,
                end = 29,
                fgColour = Color.Cyan,
                bgColour = Color.Green,
                intensity = Intensity.Normal,
                italic = false,
                underline = false,
                blink = false,
                reversed = false,
                hidden = false,
                strikethrough = false,
            ),
            result[2],
        )
        assertEquals(
            CategorisedSlice(
                text = "r",
                start = 41,
                end = 42,
                fgColour = Color.Magenta,
                bgColour = Color.Yellow,
                intensity = Intensity.Normal,
                italic = false,
                underline = false,
                blink = false,
                reversed = false,
                hidden = false,
                strikethrough = false,
            ),
            result[3],
        )
        assertEquals(
            CategorisedSlice(
                text = "l",
                start = 54,
                end = 55,
                fgColour = Color.Blue,
                bgColour = Color.White,
                intensity = Intensity.Normal,
                italic = false,
                underline = false,
                blink = false,
                reversed = false,
                hidden = false,
                strikethrough = false,
            ),
            result[4],
        )
        assertEquals(
            CategorisedSlice(
                text = "d",
                start = 68,
                end = 69,
                fgColour = Color.Yellow,
                bgColour = Color.BrightCyan,
                intensity = Intensity.Normal,
                italic = false,
                underline = false,
                blink = false,
                reversed = false,
                hidden = false,
                strikethrough = false,
            ),
            result[5],
        )
        assertEquals(
            CategorisedSlice(
                text = "!",
                start = 82,
                end = 83,
                fgColour = Color.BrightRed,
                bgColour = Color.BrightYellow,
                intensity = Intensity.Normal,
                italic = false,
                underline = false,
                blink = false,
                reversed = false,
                hidden = false,
                strikethrough = false,
            ),
            result[6],
        )
    }

    @Test
    fun testColoredFunction() {
        val testString = "test"
        val base = CategorisedSlice.defaultStyle(testString, 5, 9)

        val fgCases =
            listOf(
                testString.black().toString() to Color.Black,
                testString.red().toString() to Color.Red,
                testString.green().toString() to Color.Green,
                testString.yellow().toString() to Color.Yellow,
                testString.blue().toString() to Color.Blue,
                testString.magenta().toString() to Color.Magenta,
                testString.purple().toString() to Color.Magenta,
                testString.cyan().toString() to Color.Cyan,
                testString.white().toString() to Color.White,
                testString.brightBlack().toString() to Color.BrightBlack,
                testString.brightRed().toString() to Color.BrightRed,
                testString.brightGreen().toString() to Color.BrightGreen,
                testString.brightYellow().toString() to Color.BrightYellow,
                testString.brightBlue().toString() to Color.BrightBlue,
                testString.brightMagenta().toString() to Color.BrightMagenta,
                testString.brightPurple().toString() to Color.BrightMagenta,
                testString.brightCyan().toString() to Color.BrightCyan,
                testString.brightWhite().toString() to Color.BrightWhite,
            )
        for ((encoded, expectedFg) in fgCases) {
            assertEquals(
                base.copy(fgColour = expectedFg),
                categoriseText(roundTripLossy(encoded))[0],
            )
        }

        val bgStandardCases =
            listOf(
                testString.onBlack().toString() to Color.Black,
                testString.onRed().toString() to Color.Red,
                testString.onGreen().toString() to Color.Green,
                testString.onYellow().toString() to Color.Yellow,
                testString.onBlue().toString() to Color.Blue,
                testString.onMagenta().toString() to Color.Magenta,
                testString.onPurple().toString() to Color.Magenta,
                testString.onCyan().toString() to Color.Cyan,
                testString.onWhite().toString() to Color.White,
            )
        for ((encoded, expectedBg) in bgStandardCases) {
            assertEquals(
                base.copy(bgColour = expectedBg),
                categoriseText(roundTripLossy(encoded))[0],
            )
        }

        val baseBrightBg = CategorisedSlice.defaultStyle(testString, 6, 10)
        val bgBrightCases =
            listOf(
                testString.onBrightBlack().toString() to Color.BrightBlack,
                testString.onBrightRed().toString() to Color.BrightRed,
                testString.onBrightGreen().toString() to Color.BrightGreen,
                testString.onBrightYellow().toString() to Color.BrightYellow,
                testString.onBrightBlue().toString() to Color.BrightBlue,
                testString.onBrightMagenta().toString() to Color.BrightMagenta,
                testString.onBrightPurple().toString() to Color.BrightMagenta,
                testString.onBrightCyan().toString() to Color.BrightCyan,
                testString.onBrightWhite().toString() to Color.BrightWhite,
            )
        for ((encoded, expectedBg) in bgBrightCases) {
            assertEquals(
                baseBrightBg.copy(bgColour = expectedBg),
                categoriseText(roundTripLossy(encoded))[0],
            )
        }

        val plainExpected = CategorisedSlice.defaultStyle(testString, 0, 4)
        assertEquals(plainExpected, categoriseText(roundTripLossy(testString.clear().toString()))[0])
        assertEquals(plainExpected, categoriseText(roundTripLossy(testString.normal().toString()))[0])

        val styleBase = CategorisedSlice.defaultStyle(testString, 4, 8)
        assertEquals(
            styleBase.copy(intensity = Intensity.Bold),
            categoriseText(roundTripLossy(testString.bold().toString()))[0],
        )
        assertEquals(
            styleBase.copy(intensity = Intensity.Faint),
            categoriseText(roundTripLossy(testString.dimmed().toString()))[0],
        )
        assertEquals(
            styleBase.copy(italic = true),
            categoriseText(roundTripLossy(testString.italic().toString()))[0],
        )
        assertEquals(
            styleBase.copy(underline = true),
            categoriseText(roundTripLossy(testString.underline().toString()))[0],
        )
        assertEquals(
            styleBase.copy(blink = true),
            categoriseText(roundTripLossy(testString.blink().toString()))[0],
        )
        assertEquals(
            styleBase.copy(reversed = true),
            categoriseText(roundTripLossy(testString.reverse().toString()))[0],
        )
        assertEquals(
            styleBase.copy(reversed = true),
            categoriseText(roundTripLossy(testString.reversed().toString()))[0],
        )
        assertEquals(
            styleBase.copy(hidden = true),
            categoriseText(roundTripLossy(testString.hidden().toString()))[0],
        )
        assertEquals(
            styleBase.copy(strikethrough = true),
            categoriseText(roundTripLossy(testString.strikethrough().toString()))[0],
        )
    }
}
