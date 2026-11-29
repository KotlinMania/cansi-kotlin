package io.github.kotlinmania.cansi

import io.github.kotlinmania.rustlang.core.fmt.DebugStruct

/**
 * Type definition of the collection of v2 [CategorisedSlice] items.
 */
public typealias CategorisedSlices = List<CategorisedSlice>

/**
 * The item type yielded by [CategorisedLineIterator].
 */
public typealias CategorisedLine = List<CategorisedSlice>

/**
 * Data structure that holds information about colouring and styling of a text slice (v2 API with
 * populated default colours and flags).
 */
public data class CategorisedSlice(
    /** The text slice. */
    public val text: String,
    /** Inclusive starting UTF-8 byte position. */
    public val start: Int,
    /** Exclusive ending UTF-8 byte position. */
    public val end: Int,
    /** The foreground (or text) colour. */
    public val fgColour: Color,
    /** The background colour. */
    public val bgColour: Color,
    /** The emphasis state (bold, faint, normal). */
    public val intensity: Intensity,
    /** Italicised. */
    public val italic: Boolean,
    /** Underlined. */
    public val underline: Boolean,
    /** Slow blink text. */
    public val blink: Boolean,
    /** Inverted colours. */
    public val reversed: Boolean,
    /** Invisible text. */
    public val hidden: Boolean,
    /** Struck-through. */
    public val strikethrough: Boolean,
) {
    /**
     * Returns a copy of this slice retaining the same styling attributes over [text], [start], and [end].
     */
    public fun cloneStyle(text: String, start: Int, end: Int): CategorisedSlice =
        copy(text = text, start = start, end = end)

    /**
     * Converts this v2 slice into a v3 [io.github.kotlinmania.cansi.v3.CategorisedSlice].
     */
    public fun toV3(): io.github.kotlinmania.cansi.v3.CategorisedSlice =
        io.github.kotlinmania.cansi.v3.CategorisedSlice
            .from(this)

    /** Formats this slice using Rust's structured debug layout. */
    public fun fmtDebug(): String {
        val out = StringBuilder()
        DebugStruct(out, "CategorisedSlice")
            .field("text", text)
            .field("start", start)
            .field("end", end)
            .field("fgColour", fgColour)
            .field("bgColour", bgColour)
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
        /**
         * Creates a v2 [CategorisedSlice] populated with default terminal styling.
         */
        public fun defaultStyle(text: String, start: Int, end: Int): CategorisedSlice =
            from(
                io.github.kotlinmania.cansi.v3.CategorisedSlice
                    .withSgr(Sgr.default(), text, start, end),
            )

        /**
         * Populates a v2 [CategorisedSlice] with defaults from a v3 [io.github.kotlinmania.cansi.v3.CategorisedSlice].
         */
        public fun from(x: io.github.kotlinmania.cansi.v3.CategorisedSlice): CategorisedSlice =
            CategorisedSlice(
                text = x.text,
                start = x.start,
                end = x.end,
                fgColour = x.fg ?: Color.White,
                bgColour = x.bg ?: Color.Black,
                intensity = x.intensity ?: Intensity.Normal,
                italic = x.italic ?: false,
                underline = x.underline ?: false,
                blink = x.blink ?: false,
                reversed = x.reversed ?: false,
                hidden = x.hidden ?: false,
                strikethrough = x.strikethrough ?: false,
            )
    }
}

/**
 * Internal formatting components for Select Graphic Rendition (SGR) parameters.
 */
internal data class Sgr(
    var fg: Color? = null,
    var bg: Color? = null,
    var intensity: Intensity? = null,
    var italic: Boolean? = null,
    var underline: Boolean? = null,
    var blink: Boolean? = null,
    var reversed: Boolean? = null,
    var hidden: Boolean? = null,
    var strikethrough: Boolean? = null,
) {
    fun clone(): Sgr = copy()

    companion object {
        fun default(): Sgr = Sgr()
    }
}

/**
 * The emphasis (bold, faint) states.
 */
public enum class Intensity {
    /** Normal intensity (no emphasis). */
    Normal,

    /** Bold. */
    Bold,

    /** Faint. */
    Faint,
}

/**
 * The 16 standard ANSI terminal colours (8 standard + 8 bright).
 */
public enum class Color {
    Black,
    Red,
    Green,
    Yellow,
    Blue,
    Magenta,
    Cyan,
    White,
    BrightBlack,
    BrightRed,
    BrightGreen,
    BrightYellow,
    BrightBlue,
    BrightMagenta,
    BrightCyan,
    BrightWhite,
}
