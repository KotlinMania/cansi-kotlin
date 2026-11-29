package io.github.kotlinmania.cansi.v3

import io.github.kotlinmania.cansi.splitOnNewLine
import io.github.kotlinmania.cansi.utf8ByteSubstring
import io.github.kotlinmania.rustlang.core.slice.isEmpty
import io.github.kotlinmania.rustlang.core.slice.len

/**
 * Constructs an iterator over each new line (`\n` or `\r\n`) and returns the categorised v3 slices
 * within those. [CategorisedSlice] items that include a new line are split with the same style.
 */
public fun lineIter(categorisedSlices: CategorisedSlices): CategorisedLineIterator =
    CategorisedLineIterator(
        slices = categorisedSlices,
        idx = 0,
        prev = null,
    )

/**
 * An iterator structure for v3 [CategorisedSlices], iterating over each new line (`\n` or `\r\n`)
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
     * Advances the iterator and returns the next line of v3 slices, or `null` when iteration ends.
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

/**
 * Constructs a string of the categorised v3 text without the ANSI escape characters.
 */
public fun constructTextNoCodes(categorisedSlices: CategorisedSlices): String =
    buildString(categorisedSlices.sumOf { it.text.length }) {
        for (sl in categorisedSlices) {
            append(sl.text)
        }
    }
