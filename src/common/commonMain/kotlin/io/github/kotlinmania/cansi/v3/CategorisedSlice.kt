package io.github.kotlinmania.cansi.v3

import io.github.kotlinmania.cansi.Color
import io.github.kotlinmania.cansi.Intensity
import io.github.kotlinmania.cansi.Sgr
import io.github.kotlinmania.rustlang.core.fmt.DebugStruct

/**
 * Data structure that holds information about colouring and styling of a text slice (v3 API with
 * nullable optional styling fields).
 */
public data class CategorisedSlice(
    /** The text slice. */
    public val text: String,
    /** Inclusive starting UTF-8 byte position. */
    public val start: Int,
    /** Exclusive ending UTF-8 byte position. */
    public val end: Int,
    /** The foreground (or text) colour, or `null` if not set. */
    public val fg: Color? = null,
    /** The background colour, or `null` if not set. */
    public val bg: Color? = null,
    /** The emphasis state (bold, faint, normal), or `null` if not set. */
    public val intensity: Intensity? = null,
    /** Italicised, or `null` if not set. */
    public val italic: Boolean? = null,
    /** Underlined, or `null` if not set. */
    public val underline: Boolean? = null,
    /** Slow blink text, or `null` if not set. */
    public val blink: Boolean? = null,
    /** Inverted colours, or `null` if not set. */
    public val reversed: Boolean? = null,
    /** Invisible text, or `null` if not set. */
    public val hidden: Boolean? = null,
    /** Struck-through, or `null` if not set. */
    public val strikethrough: Boolean? = null,
) {
    /**
     * Returns a copy of this slice retaining the same styling attributes over [text], [start], and [end].
     */
    public fun cloneStyle(text: String, start: Int, end: Int): CategorisedSlice =
        copy(text = text, start = start, end = end)

    /**
     * Converts this v3 slice into a v2 [io.github.kotlinmania.cansi.CategorisedSlice] populated with defaults.
     */
    public fun toV2(): io.github.kotlinmania.cansi.CategorisedSlice =
        io.github.kotlinmania.cansi.CategorisedSlice
            .from(this)

    /** Formats this slice using Rust's structured debug layout. */
    public fun fmtDebug(): String {
        val out = StringBuilder()
        DebugStruct(out, "CategorisedSlice")
            .field("text", text)
            .field("start", start)
            .field("end", end)
            .field("fg", fg)
            .field("bg", bg)
            .field("intensity", intensity)
            .field("italic", italic)
            .field("underline", underline)
            .field("blink", blink)
            .field("reversed", reversed)
            .field("hidden", hidden)
            .field("strikethrough", strikethrough)
            .finish()
        return out.toString()
    }

    public companion object {
        internal fun withSgr(sgr: Sgr, text: String, start: Int, end: Int): CategorisedSlice =
            CategorisedSlice(
                text = text,
                start = start,
                end = end,
                fg = sgr.fg,
                bg = sgr.bg,
                intensity = sgr.intensity,
                italic = sgr.italic,
                underline = sgr.underline,
                blink = sgr.blink,
                reversed = sgr.reversed,
                hidden = sgr.hidden,
                strikethrough = sgr.strikethrough,
            )

        /**
         * Creates a v3 [CategorisedSlice] with all style attributes unset (`null`).
         */
        public fun defaultStyle(text: String, start: Int, end: Int): CategorisedSlice =
            withSgr(Sgr.default(), text, start, end)

        /**
         * Creates a v3 [CategorisedSlice] with explicit optional SGR attributes.
         */
        public fun withStyle(
            fg: Color? = null,
            bg: Color? = null,
            intensity: Intensity? = null,
            italic: Boolean? = null,
            underline: Boolean? = null,
            blink: Boolean? = null,
            reversed: Boolean? = null,
            hidden: Boolean? = null,
            strikethrough: Boolean? = null,
            text: String,
            start: Int,
            end: Int,
        ): CategorisedSlice =
            CategorisedSlice(
                text = text,
                start = start,
                end = end,
                fg = fg,
                bg = bg,
                intensity = intensity,
                italic = italic,
                underline = underline,
                blink = blink,
                reversed = reversed,
                hidden = hidden,
                strikethrough = strikethrough,
            )

        /**
         * Converts a v2 [io.github.kotlinmania.cansi.CategorisedSlice] into a v3 [CategorisedSlice].
         */
        public fun from(x: io.github.kotlinmania.cansi.CategorisedSlice): CategorisedSlice =
            CategorisedSlice(
                text = x.text,
                start = x.start,
                end = x.end,
                fg = x.fgColour,
                bg = x.bgColour,
                intensity = x.intensity,
                italic = x.italic,
                underline = x.underline,
                blink = x.blink,
                reversed = x.reversed,
                hidden = x.hidden,
                strikethrough = x.strikethrough,
            )
    }
}

/**
 * Type definition of the collection of v3 [CategorisedSlice] items.
 */
public typealias CategorisedSlices = List<CategorisedSlice>

/**
 * The item type yielded by [CategorisedLineIterator].
 */
public typealias CategorisedLine = List<CategorisedSlice>
