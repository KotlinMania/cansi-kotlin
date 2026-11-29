// port-lint: source src/categorise.rs
package io.github.kotlinmania.cansi

import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

private const val SEPARATOR: Char = ';'

/**
 * Parses [text] and returns each formatted v2 [CategorisedSlice] in order.
 * The ANSI escape codes are not included in the text slices.
 *
 * Each different text slice is returned in order such that the text without the escape characters
 * can be reconstructed via [constructTextNoCodes].
 */
public fun categoriseText(text: String): CategorisedSlices =
    categoriseTextV3(text).map(CategorisedSlice::from)

/**
 * Parses [text] and returns each formatted v3 slice in order with nullable optional attributes.
 * The ANSI escape codes are not included in the text slices.
 *
 * Each different text slice is returned in order such that the text without the escape characters
 * can be reconstructed via [io.github.kotlinmania.cansi.v3.constructTextNoCodes].
 */
public fun categoriseTextV3(text: String): io.github.kotlinmania.cansi.v3.CategorisedSlices {
    val matches = parse(text)
    val utf8 = text.encodeToByteArray()
    val textLen = text.len()

    var sgr = Sgr.default()
    var lo = 0

    // will always be less than or equal to matches + 1 in length, see tests
    val slices = ArrayList<io.github.kotlinmania.cansi.v3.CategorisedSlice>(matches.len() + 1)

    for (m in matches) {
        // add in the text before CSI with the previous SGR format
        if (m.start != lo) {
            slices.add(
                io.github.kotlinmania.cansi.v3.CategorisedSlice.withSgr(
                    sgr,
                    utf8.decodeToString(startIndex = lo, endIndex = m.start),
                    lo,
                    m.start,
                ),
            )
        }

        sgr = handleSeq(m)

        lo = m.end
    }

    if (lo != textLen) {
        slices.add(
            io.github.kotlinmania.cansi.v3.CategorisedSlice.withSgr(
                sgr,
                utf8.decodeToString(startIndex = lo, endIndex = textLen),
                lo,
                textLen,
            ),
        )
    }

    return slices
}

/**
 * Produces an [Sgr] from a styling sequence [Match].
 *
 * Requires [Match] as we can assume skipping of the leading two CSI bytes and trailing terminator byte.
 */
internal fun handleSeq(m: Match): Sgr {
    val utf8 = m.text.encodeToByteArray()
    val slice = utf8.decodeToString(startIndex = 2, endIndex = m.text.len() - 1)
    return slice.split(SEPARATOR).fold(Sgr.default(), ::adjustSgr)
}

/**
 * Applies a single SGR parameter code [seq] onto a copy of [sgr] according to ECMA-48 SGR rules.
 */
internal fun adjustSgr(sgr: Sgr, seq: String): Sgr {
    val next = sgr.clone()
    when (seq) {
        "0" -> return Sgr.default()
        "1" -> next.intensity = Intensity.Bold
        "2" -> next.intensity = Intensity.Faint
        "3" -> next.italic = true
        "4" -> next.underline = true
        "5" -> next.blink = true
        "7" -> next.reversed = true
        "8" -> next.hidden = true
        "9" -> next.strikethrough = true
        "22" -> next.intensity = Intensity.Normal
        "23" -> next.italic = false
        "24" -> next.underline = false
        "25" -> next.blink = false
        "27" -> next.reversed = false
        "28" -> next.hidden = false
        "29" -> next.strikethrough = false
        "30" -> next.fg = Color.Black
        "31" -> next.fg = Color.Red
        "32" -> next.fg = Color.Green
        "33" -> next.fg = Color.Yellow
        "34" -> next.fg = Color.Blue
        "35" -> next.fg = Color.Magenta
        "36" -> next.fg = Color.Cyan
        "37" -> next.fg = Color.White
        "40" -> next.bg = Color.Black
        "41" -> next.bg = Color.Red
        "42" -> next.bg = Color.Green
        "43" -> next.bg = Color.Yellow
        "44" -> next.bg = Color.Blue
        "45" -> next.bg = Color.Magenta
        "46" -> next.bg = Color.Cyan
        "47" -> next.bg = Color.White
        "90" -> next.fg = Color.BrightBlack
        "91" -> next.fg = Color.BrightRed
        "92" -> next.fg = Color.BrightGreen
        "93" -> next.fg = Color.BrightYellow
        "94" -> next.fg = Color.BrightBlue
        "95" -> next.fg = Color.BrightMagenta
        "96" -> next.fg = Color.BrightCyan
        "97" -> next.fg = Color.BrightWhite
        "100" -> next.bg = Color.BrightBlack
        "101" -> next.bg = Color.BrightRed
        "102" -> next.bg = Color.BrightGreen
        "103" -> next.bg = Color.BrightYellow
        "104" -> next.bg = Color.BrightBlue
        "105" -> next.bg = Color.BrightMagenta
        "106" -> next.bg = Color.BrightCyan
        "107" -> next.bg = Color.BrightWhite
        else -> Unit
    }
    return next
}
