// port-lint: source src/tests.rs
package io.github.kotlinmania.cansi

import io.github.kotlinmania.rustlang.core.slice.len
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CansiTest {
    @Test
    fun coverOtherParameters() {
        // no escape sequences
        val text0 = "test"
        assertEquals(
            CategorisedSlice(
                text = "test",
                start = 0,
                end = 4,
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
            categoriseText(text0)[0],
        )

        // empty sequences
        val text1 = "\u001b[;mtest"
        assertEquals(
            CategorisedSlice(
                text = "test",
                start = 4,
                end = 8,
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
            categoriseText(text1)[0],
        )

        // empty text - does not add trailing empty slices
        val text2 = "\u001b[;mtest\u001b[;m\u001b[;m"
        assertEquals(1, categoriseText(text2).len())
        assertEquals(
            CategorisedSlice(
                text = "test",
                start = 4,
                end = 8,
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
            categoriseText(text2)[0],
        )

        // 22, 23, 24, 25, 27, 28, 29 reset codes
        val resetPairs = listOf("1;22", "3;23", "4;24", "5;25", "7;27", "8;28", "9;29")
        for (codes in resetPairs) {
            val text = "\u001b[${codes}mtest"
            assertEquals(
                CategorisedSlice(
                    text = "test",
                    start = 7,
                    end = 11,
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
                categoriseText(text)[0],
            )
        }
    }

    private fun fnAsStr(s: String): Pair<String, String?> {
        val split = splitOnNewLine(s)
        return utf8ByteSubstring(s, 0, split.first) to split.remainder?.let { utf8ByteSubstring(s, it) }
    }

    @Test
    fun splitOnNewLineTests() {
        val (first1, remainder1) = fnAsStr("Hello worlds")
        assertEquals("Hello worlds", first1)
        assertNull(remainder1)

        val (first2, remainder2) = fnAsStr("Hello worlds\n")
        assertEquals("Hello worlds", first2)
        assertEquals("", remainder2)

        val (first3, remainder3) = fnAsStr("Hello worlds\r\n")
        assertEquals("Hello worlds", first3)
        assertEquals("", remainder3)

        val (first4, remainder4) = fnAsStr("Hello worlds\none two three")
        assertEquals("Hello worlds", first4)
        assertEquals("one two three", remainder4)

        val (first5, remainder5) = fnAsStr("Hello worlds\r\none two three")
        assertEquals("Hello worlds", first5)
        assertEquals("one two three", remainder5)

        val (first6, remainder6) = fnAsStr("Hello worlds\r\none\ntwo\nthree\n")
        assertEquals("Hello worlds", first6)
        assertEquals("one\ntwo\nthree\n", remainder6)

        val (first7, remainder7) = fnAsStr("\r\nHello worlds\none two three")
        assertEquals("", first7)
        assertEquals("Hello worlds\none two three", remainder7)

        val (first8, remainder8) = fnAsStr("\nHello worlds\r\none two three")
        assertEquals("", first8)
        assertEquals("Hello worlds\r\none two three", remainder8)

        val (first9, remainder9) = fnAsStr("\r\n")
        assertEquals("", first9)
        assertEquals("", remainder9)
    }

    @Test
    fun cloneStyleTest() {
        val s = "hello".green().toString()
        val c = categoriseText(s)
        val d = c[0].cloneStyle("why", 0, 0)

        assertEquals("why", d.text)
        assertEquals(Color.Green, d.fgColour)

        val e = d.cloneStyle("hello", 5, 10)
        assertEquals(c[0], e)
    }

    @Test
    fun lineIterTest() {
        val green = CategorisedSlice.defaultStyle("", 0, 0).copy(fgColour = Color.Green)
        val red = CategorisedSlice.defaultStyle("", 0, 0).copy(fgColour = Color.Red)

        val cat1 = categoriseText("hello, world")
        val iter1 = lineIter(cat1)
        assertEquals(
            listOf(CategorisedSlice.defaultStyle("hello, world", 0, 12)),
            iter1.next(),
        )
        assertNull(iter1.next())

        val cat2 = categoriseText("hello, world\nhow are you")
        val iter2 = lineIter(cat2)
        assertEquals(
            listOf(CategorisedSlice.defaultStyle("hello, world", 0, 12)),
            iter2.next(),
        )
        assertEquals(
            listOf(CategorisedSlice.defaultStyle("how are you", 13, 24)),
            iter2.next(),
        )
        assertNull(iter2.next())

        val s3 = "${"hello, ".green()}${"world".red()}\nhow are you"
        val cat3 = categoriseText(s3)
        val iter3 = lineIter(cat3)
        assertEquals(
            listOf(
                green.cloneStyle("hello, ", 5, 12),
                red.cloneStyle("world", 21, 26),
            ),
            iter3.next(),
        )
        assertEquals(
            listOf(CategorisedSlice.defaultStyle("how are you", 31, 42)),
            iter3.next(),
        )
        assertEquals("hello, ", utf8ByteSubstring(s3, 5, 12))
        assertEquals("world", utf8ByteSubstring(s3, 21, 26))
        assertEquals("how are you", utf8ByteSubstring(s3, 31, 42))
        assertNull(iter3.next())

        val s4 = "${"hello, ".green()}${"world".red()}\nhow are you\r\ntoday"
        val cat4 = categoriseText(s4)
        val iter4 = lineIter(cat4)
        assertEquals(
            listOf(
                green.cloneStyle("hello, ", 5, 12),
                red.cloneStyle("world", 21, 26),
            ),
            iter4.next(),
        )
        assertEquals(
            listOf(CategorisedSlice.defaultStyle("how are you", 31, 42)),
            iter4.next(),
        )
        assertEquals(
            listOf(CategorisedSlice.defaultStyle("today", 44, 49)),
            iter4.next(),
        )
        assertNull(iter4.next())
        assertEquals("hello, ", utf8ByteSubstring(s4, 5, 12))
        assertEquals("world", utf8ByteSubstring(s4, 21, 26))
        assertEquals("how are you", utf8ByteSubstring(s4, 31, 42))
        assertEquals("today", utf8ByteSubstring(s4, 44, 49))

        val cat5 = categoriseText("\n\n\n\n")
        val iter5 = lineIter(cat5)
        assertEquals(listOf(CategorisedSlice.defaultStyle("", 0, 0)), iter5.next())
        assertEquals(listOf(CategorisedSlice.defaultStyle("", 1, 1)), iter5.next())
        assertEquals(listOf(CategorisedSlice.defaultStyle("", 2, 2)), iter5.next())
        assertEquals(listOf(CategorisedSlice.defaultStyle("", 3, 3)), iter5.next())
        assertEquals(listOf(CategorisedSlice.defaultStyle("", 4, 4)), iter5.next())
        assertNull(iter5.next())

        val cat6 = categoriseText("\r\n\r\n\r\n\r\n")
        val iter6 = lineIter(cat6)
        assertEquals(listOf(CategorisedSlice.defaultStyle("", 0, 0)), iter6.next())
        assertEquals(listOf(CategorisedSlice.defaultStyle("", 2, 2)), iter6.next())
        assertEquals(listOf(CategorisedSlice.defaultStyle("", 4, 4)), iter6.next())
        assertEquals(listOf(CategorisedSlice.defaultStyle("", 6, 6)), iter6.next())
        assertEquals(listOf(CategorisedSlice.defaultStyle("", 8, 8)), iter6.next())
        assertNull(iter6.next())
    }

    @Test
    fun lineIterNewlineStartsWithEsc() {
        val green = CategorisedSlice.defaultStyle("", 0, 0).copy(fgColour = Color.Green)
        val s = "hello\n${"world".green()}"
        val cat = categoriseText(s)
        val iter = lineIter(cat)

        assertEquals(listOf(CategorisedSlice.defaultStyle("hello", 0, 5)), iter.next())
        assertEquals(listOf(green.cloneStyle("world", 11, 16)), iter.next())
        assertEquals("world", utf8ByteSubstring(s, 11, 16))
    }

    @Test
    fun lineIterBugs() {
        val pad80 = " ".repeat(80)
        val bugStr =
            buildString {
                append("\u001b[36mpapyrus\u001b[0m=> 5+6\n")
                append("\u001b[36mpapyrus\u001b[0m \u001b[92m[out0]\u001b[0m: 11")
                append(" ".repeat(44))
                append("\n\u001b[36mpapyrus\u001b[0m=>\n")
                append(" ".repeat(30))
                append("\n$pad80\n$pad80\n\n")
                append(" ".repeat(21))
                append("\n$pad80\n$pad80\n\n")
                append(" ".repeat(12))
                append("\n$pad80\n$pad80\n\n")
                append("   \n$pad80\n$pad80\n$pad80\n")
                append(" ".repeat(77))
                append("\n$pad80\n$pad80\n")
                append(" ".repeat(68))
                append("\n$pad80\n$pad80\n")
                append(" ".repeat(59))
                append("\n$pad80\n$pad80\n")
            }

        val cat = categoriseText(bugStr)
        val iter = lineIter(cat)
        val cyan = CategorisedSlice.defaultStyle("", 0, 0).copy(fgColour = Color.Cyan)

        assertEquals(
            listOf(
                cyan.cloneStyle("papyrus", 5, 12),
                CategorisedSlice.defaultStyle("=> 5+6", 16, 22),
            ),
            iter.next(),
        )
        assertEquals("papyrus", utf8ByteSubstring(bugStr, 5, 12))
        assertEquals("=> 5+6", utf8ByteSubstring(bugStr, 16, 22))
    }

    @Test
    fun byteBug() {
        val s = "\uFEAE"
        val matches = parse(s)
        assertEquals(emptyList(), matches)

        val x = categoriseText(s)
        val c = constructTextNoCodes(x)
        assertEquals(s, c)
    }

    @Test
    fun colouringWithEmojis() {
        val t = "👋, \u001b[31;4m🌍\u001b[0m!"
        val c = categoriseText(t)
        assertEquals("👋, 🌍!", constructTextNoCodes(c))

        val iter = c.iterator()

        assertEquals(
            CategorisedSlice(
                text = "👋, ",
                start = 0,
                end = 6,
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
            iter.next(),
        )

        assertEquals(
            CategorisedSlice(
                text = "🌍",
                start = 13,
                end = 17,
                fgColour = Color.Red,
                bgColour = Color.Black,
                intensity = Intensity.Normal,
                italic = false,
                underline = true,
                blink = false,
                reversed = false,
                hidden = false,
                strikethrough = false,
            ),
            iter.next(),
        )

        assertEquals(
            CategorisedSlice(
                text = "!",
                start = 21,
                end = 22,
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
            iter.next(),
        )

        assertTrue(!iter.hasNext())
    }

    @Test
    fun v3LineIterAndConversionRoundTrip() {
        val s = "${"hello, ".green()}${"world".red()}\nhow are you\r\ntoday"
        val catV3 = categoriseTextV3(s)
        val iterV3 =
            io.github.kotlinmania.cansi.v3
                .lineIter(catV3)

        val first = iterV3.next()!!
        assertEquals("hello, ", first[0].text)
        assertEquals(Color.Green, first[0].fg)
        assertNull(first[0].bg)
        assertEquals("world", first[1].text)
        assertEquals(Color.Red, first[1].fg)

        assertEquals(
            "how are you",
            io.github.kotlinmania.cansi.v3
                .constructTextNoCodes(iterV3.next()!!),
        )
        assertEquals(
            "today",
            io.github.kotlinmania.cansi.v3
                .constructTextNoCodes(iterV3.next()!!),
        )
        assertNull(iterV3.next())

        val v2Slice = first[0].toV2()
        assertEquals(Color.Green, v2Slice.fgColour)
        assertEquals(Color.Black, v2Slice.bgColour)
        assertTrue(v2Slice.fmtDebug().startsWith("CategorisedSlice"))
        assertTrue(first[0].fmtDebug().startsWith("CategorisedSlice"))

        val utf8Lines =
            io.github.kotlinmania.cansi.v3
                .lineIter(categoriseTextV3("é\r\nx"))
                .toList()
        assertEquals(2, utf8Lines.len())
        assertEquals(0, utf8Lines[0][0].start)
        assertEquals(2, utf8Lines[0][0].end)
        assertEquals(4, utf8Lines[1][0].start)
        assertEquals(5, utf8Lines[1][0].end)
    }
}
