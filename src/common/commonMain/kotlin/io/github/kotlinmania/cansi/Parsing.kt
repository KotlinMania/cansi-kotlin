// port-lint: source src/parsing.rs
package io.github.kotlinmania.cansi

import io.github.kotlinmania.rustlang.core.char.fromU32Unchecked
import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.str.asBytes
import io.github.kotlinmania.rustlang.core.str.len

/**
 * A match representing an ANSI CSI escape sequence slice in text.
 */
public data class Match(
    /** First byte index (inclusive). */
    public val start: Int,
    /** Last byte index + 1 (exclusive). */
    public val end: Int,
    /** The matched escape sequence slice corresponding to byte range `[start, end)`. */
    public val text: String,
) {
    /** Formats this match using Rust's structured debug layout. */
    public fun fmtDebug(): String {
        val out = StringBuilder()
        DebugStruct(out, "Match")
            .field("start", start)
            .field("end", end)
            .field("text", text)
            .finish()
        return out.toString()
    }
}

// ESC is 0x1b
internal const val CSI: String = "\u001b["

/**
 * Checks whether [byte] is an ANSI CSI sequence terminating character (`0x40..0x7e`).
 */
public fun terminatedByte(byte: UByte): Boolean = (0x40u..0x7eu).contains(byte)

private fun nextUtf8ScalarByteLength(bytes: List<UByte>, index: Int): Int {
    val b0 = bytes[index].toUInt()
    val codePoint =
        when {
            b0 < 0x80u -> b0
            b0 < 0xE0u -> ((b0 and 0x1Fu) shl 6) or (bytes[index + 1].toUInt() and 0x3Fu)
            b0 < 0xF0u ->
                ((b0 and 0x0Fu) shl 12) or
                    ((bytes[index + 1].toUInt() and 0x3Fu) shl 6) or
                    (bytes[index + 2].toUInt() and 0x3Fu)
            else ->
                ((b0 and 0x07u) shl 18) or
                    ((bytes[index + 1].toUInt() and 0x3Fu) shl 12) or
                    ((bytes[index + 2].toUInt() and 0x3Fu) shl 6) or
                    (bytes[index + 3].toUInt() and 0x3Fu)
        }
    return fromU32Unchecked(codePoint).lenUtf8()
}

/**
 * Parses ANSI escape codes from the given [text], returning a list of [Match].
 *
 * Positions are UTF-8 byte offsets within [text].
 */
public fun parse(text: String): List<Match> {
    val v = ArrayList<Match>(8)
    val utf8 = text.encodeToByteArray()
    val bytes = text.asBytes()
    val textLen = text.len()
    val csiLen = CSI.len()

    var start = 0
    var end = start + csiLen

    while (end <= textLen) {
        if (bytes[start] == 0x1bu.toUByte() && bytes[start + 1] == 0x5bu.toUByte()) {
            // start of a CSI seq
            while (end < textLen && !terminatedByte(bytes[end])) {
                end += 1
            }

            val nextEnd = end + 1

            if (nextEnd > textLen) {
                break
            }

            v.add(
                Match(
                    start = start,
                    end = nextEnd,
                    text = utf8.decodeToString(startIndex = start, endIndex = nextEnd),
                ),
            )

            start = nextEnd
        } else {
            start += nextUtf8ScalarByteLength(bytes, start)
        }

        end = start + csiLen
    }

    return v
}
