package io.github.kotlinmania.cansi

import io.github.kotlinmania.rustlang.core.num.saturatingSub
import io.github.kotlinmania.rustlang.core.slice.isEmpty
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

/**
 * Constructs a string of the categorised text without the ANSI escape characters.
 */
public fun constructTextNoCodes(categorisedSlices: CategorisedSlices): String {
    val x = categorisedSlices.map(io.github.kotlinmania.cansi.v3.CategorisedSlice::from)
    return io.github.kotlinmania.cansi.v3
        .constructTextNoCodes(x)
}

/**
 * Constructs an iterator over each new line (`\n` or `\r\n`) and returns the categorised slices
 * within those. [CategorisedSlice] items that include a new line are split with the same style.
 */
public fun lineIter(categorisedSlices: CategorisedSlices): CategorisedLineIterator =
    CategorisedLineIterator(
        slices = categorisedSlices,
        idx = 0,
        prev = null,
    )

/**
 * An iterator structure for [CategorisedSlices], iterating over each new line (`\n` or `\r\n`)
 * and returning the categorised slices within each line while preserving active styling.
 */
public class CategorisedLineIterator internal constructor(
    internal val slices: CategorisedSlices,
    internal var idx: Int,
    internal var prev: CategorisedSlice?,
) : Iterable<CategorisedLine> {
    override fun iterator(): Iterator<CategorisedLine> =
        object : AbstractIterator<CategorisedLine>() {
            override fun computeNext() {
                when (val line = this@CategorisedLineIterator.next()) {
                    null -> done()
                    else -> setNext(line)
                }
            }
        }

    /**
     * Advances the iterator and returns the next line of slices, or `null` when iteration ends.
     */
    public fun next(): CategorisedLine? {
        val v = ArrayList<CategorisedSlice>()

        val prevSlice = this.prev
        if (prevSlice != null) {
            // need to test splitting this, might be more new lines in remainder
            val split = splitOnNewLine(prevSlice.text)

            // push first slice on -- only if not empty
            // if first == 0 it is because there is a sequence of new lines
            v.add(
                prevSlice.cloneStyle(
                    utf8ByteSubstring(prevSlice.text, 0, split.first),
                    prevSlice.start,
                    prevSlice.start + split.first,
                ),
            )

            val remainder = split.remainder
            if (remainder != null) {
                // there is a remainder, which means that a new line was hit
                this.prev =
                    prevSlice.cloneStyle(
                        utf8ByteSubstring(prevSlice.text, remainder),
                        prevSlice.start + remainder,
                        prevSlice.end,
                    )
                return v
            }

            this.prev = null
        }

        while (this.idx < this.slices.len()) {
            val slice = this.slices[this.idx]
            this.idx += 1

            val split = splitOnNewLine(slice.text)

            // push first slice on -- only if not empty
            if (split.first > 0 || v.isEmpty()) {
                v.add(
                    slice.cloneStyle(
                        utf8ByteSubstring(slice.text, 0, split.first),
                        slice.start,
                        slice.start + split.first,
                    ),
                )
            }

            val remainder = split.remainder
            if (remainder != null) {
                // there is a remainder, which means that a new line was hit
                val remainderSlice = utf8ByteSubstring(slice.text, remainder)
                if (remainderSlice.isNotEmpty()) {
                    // not just a trailing new line
                    this.prev =
                        slice.cloneStyle(
                            remainderSlice,
                            slice.start + remainder,
                            slice.end,
                        )
                }
                break
            }
        }

        return if (v.isEmpty() && this.idx >= this.slices.len()) {
            null
        } else {
            v
        }
    }
}

internal data class NewLineSplit(
    val first: Int,
    val remainder: Int?,
)

/**
 * Splits [txt] on the first instance of `\r\n` or `\n` UTF-8 bytes.
 * Returns the exclusive byte end of the first component, and the inclusive byte start of the
 * remaining items if there is a split.
 */
internal fun splitOnNewLine(txt: String): NewLineSplit {
    val utf8 = txt.encodeToByteArray()
    val cr = utf8.indexOf('\r'.code.toByte()).takeIf { it >= 0 }
    val nl = utf8.indexOf('\n'.code.toByte()).takeIf { it >= 0 }

    return when {
        cr == null && nl == null -> NewLineSplit(txt.len(), null)
        cr != null && nl == null -> NewLineSplit(txt.len(), null)
        cr == null && nl != null -> NewLineSplit(nl, nl + 1)
        cr != null && nl != null -> {
            if (nl.saturatingSub(1) == cr) {
                NewLineSplit(cr, nl + 1)
            } else {
                NewLineSplit(nl, nl + 1)
            }
        }
        else -> NewLineSplit(txt.len(), null)
    }
}

internal fun utf8ByteSubstring(txt: String, startByte: Int, endByte: Int = txt.len()): String =
    txt.encodeToByteArray().decodeToString(startIndex = startByte, endIndex = endByte)
