// port-lint: tests src/categorise.rs
package io.github.kotlinmania.cansi

import io.github.kotlinmania.rustlang.core.slice.len
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CategoriseTest {
    @Test
    fun catAndMatchesLen() {
        val txt = "hello"
        val matches = parse(txt)
        val cat = categoriseText(txt)
        assertTrue(matches.len() + 1 >= cat.len())

        val txt1 = "hello".brightGreen().toString()
        val matches1 = parse(txt1)
        val cat1 = categoriseText(txt1)
        assertTrue(matches1.len() + 1 >= cat1.len())

        val txt2 = "${"hello".brightGreen()}${"world".red()}whatever"
        val matches2 = parse(txt2)
        val cat2 = categoriseText(txt2)
        assertTrue(matches2.len() + 1 >= cat2.len())
    }

    @Test
    fun malformedEscapes() {
        val x = categoriseTextV3("oops\u001b[\n")
        assertEquals(
            listOf(
                io.github.kotlinmania.cansi.v3.CategorisedSlice(
                    text = "oops\u001b[\n",
                    start = 0,
                    end = 7,
                    fg = null,
                    bg = null,
                    blink = null,
                    underline = null,
                    hidden = null,
                    intensity = null,
                    italic = null,
                    reversed = null,
                    strikethrough = null,
                ),
            ),
            x,
        )
    }
}
