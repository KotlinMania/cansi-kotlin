package io.github.kotlinmania.cansi

internal data class ColoredText(
    val input: String,
    val fgCode: String? = null,
    val bgCode: String? = null,
    val styleCodes: List<String> = emptyList(),
) {
    override fun toString(): String {
        val parts = ArrayList<String>(styleCodes.size + 2)
        parts.addAll(styleCodes)
        if (bgCode != null) {
            parts.add(bgCode)
        }
        if (fgCode != null) {
            parts.add(fgCode)
        }
        if (parts.isEmpty()) {
            return input
        }
        return "\u001b[${parts.joinToString(";")}m$input\u001b[0m"
    }
}

internal fun String.black(): ColoredText = ColoredText(this, fgCode = "30")
internal fun String.red(): ColoredText = ColoredText(this, fgCode = "31")
internal fun String.green(): ColoredText = ColoredText(this, fgCode = "32")
internal fun String.yellow(): ColoredText = ColoredText(this, fgCode = "33")
internal fun String.blue(): ColoredText = ColoredText(this, fgCode = "34")
internal fun String.magenta(): ColoredText = ColoredText(this, fgCode = "35")
internal fun String.purple(): ColoredText = ColoredText(this, fgCode = "35")
internal fun String.cyan(): ColoredText = ColoredText(this, fgCode = "36")
internal fun String.white(): ColoredText = ColoredText(this, fgCode = "37")

internal fun String.brightBlack(): ColoredText = ColoredText(this, fgCode = "90")
internal fun String.brightRed(): ColoredText = ColoredText(this, fgCode = "91")
internal fun String.brightGreen(): ColoredText = ColoredText(this, fgCode = "92")
internal fun String.brightYellow(): ColoredText = ColoredText(this, fgCode = "93")
internal fun String.brightBlue(): ColoredText = ColoredText(this, fgCode = "94")
internal fun String.brightMagenta(): ColoredText = ColoredText(this, fgCode = "95")
internal fun String.brightPurple(): ColoredText = ColoredText(this, fgCode = "95")
internal fun String.brightCyan(): ColoredText = ColoredText(this, fgCode = "96")
internal fun String.brightWhite(): ColoredText = ColoredText(this, fgCode = "97")

internal fun String.onBlack(): ColoredText = ColoredText(this, bgCode = "40")
internal fun String.onRed(): ColoredText = ColoredText(this, bgCode = "41")
internal fun String.onGreen(): ColoredText = ColoredText(this, bgCode = "42")
internal fun String.onYellow(): ColoredText = ColoredText(this, bgCode = "43")
internal fun String.onBlue(): ColoredText = ColoredText(this, bgCode = "44")
internal fun String.onMagenta(): ColoredText = ColoredText(this, bgCode = "45")
internal fun String.onPurple(): ColoredText = ColoredText(this, bgCode = "45")
internal fun String.onCyan(): ColoredText = ColoredText(this, bgCode = "46")
internal fun String.onWhite(): ColoredText = ColoredText(this, bgCode = "47")

internal fun String.onBrightBlack(): ColoredText = ColoredText(this, bgCode = "100")
internal fun String.onBrightRed(): ColoredText = ColoredText(this, bgCode = "101")
internal fun String.onBrightGreen(): ColoredText = ColoredText(this, bgCode = "102")
internal fun String.onBrightYellow(): ColoredText = ColoredText(this, bgCode = "103")
internal fun String.onBrightBlue(): ColoredText = ColoredText(this, bgCode = "104")
internal fun String.onBrightMagenta(): ColoredText = ColoredText(this, bgCode = "105")
internal fun String.onBrightPurple(): ColoredText = ColoredText(this, bgCode = "105")
internal fun String.onBrightCyan(): ColoredText = ColoredText(this, bgCode = "106")
internal fun String.onBrightWhite(): ColoredText = ColoredText(this, bgCode = "107")

internal fun String.clear(): ColoredText = ColoredText(this)
internal fun String.normal(): ColoredText = ColoredText(this)
internal fun String.bold(): ColoredText = ColoredText(this, styleCodes = listOf("1"))
internal fun String.dimmed(): ColoredText = ColoredText(this, styleCodes = listOf("2"))
internal fun String.italic(): ColoredText = ColoredText(this, styleCodes = listOf("3"))
internal fun String.underline(): ColoredText = ColoredText(this, styleCodes = listOf("4"))
internal fun String.blink(): ColoredText = ColoredText(this, styleCodes = listOf("5"))
internal fun String.reverse(): ColoredText = ColoredText(this, styleCodes = listOf("7"))
internal fun String.reversed(): ColoredText = ColoredText(this, styleCodes = listOf("7"))
internal fun String.hidden(): ColoredText = ColoredText(this, styleCodes = listOf("8"))
internal fun String.strikethrough(): ColoredText = ColoredText(this, styleCodes = listOf("9"))

internal fun ColoredText.onRed(): ColoredText = copy(bgCode = "41")
internal fun ColoredText.onGreen(): ColoredText = copy(bgCode = "42")
internal fun ColoredText.onYellow(): ColoredText = copy(bgCode = "43")
internal fun ColoredText.onWhite(): ColoredText = copy(bgCode = "47")
internal fun ColoredText.onBrightCyan(): ColoredText = copy(bgCode = "106")
internal fun ColoredText.onBrightYellow(): ColoredText = copy(bgCode = "103")
