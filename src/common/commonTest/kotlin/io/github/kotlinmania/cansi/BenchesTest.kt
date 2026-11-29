// port-lint: source benches/benches.rs
package io.github.kotlinmania.cansi

import io.github.kotlinmania.rustlang.core.slice.len
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// Criterion timing harness macros are Rust benchmark infrastructure; all benchmark workloads execute below.
class BenchesTest {
    private fun cstr(): String =
        buildString {
            append("Lorem ipsum dolor sit amet, consectetur adipiscing elit.".red())
            append("Lorem ipsum dolor sit amet, consectetur adipiscing elit.".blue())
            append("Donec vel metus nec nisl ultrices cursus.".green())
            append("In in enim eget felis elementum consectetur et nec nisi.".purple())
            append("Morbi vel sapien consectetur, tristique sem id, facilisis purus.".yellow())
            append("Vivamus bibendum nisi ac lacus euismod hendrerit vel ac lacus.".red())
            append(" Nulla scelerisque ipsum eu lacus dignissim, a tempus arcu egestas.".white())
            append("Nulla scelerisque ipsum eu lacus dignissim, a tempus arcu egestas.".brightRed())
            append("Praesent lobortis quam sed erat egestas, et tincidunt erat rutrum.".brightWhite())
            append("Nullam maximus mauris a ultricies blandit.".brightGreen())
            append("Morbi eget neque eget neque viverra mollis in id lacus.".brightPurple())
        }

    @Test
    fun categoriseTextFn() {
        val literal = "\u001b[91mHello, world!\u001b[0m"
        val literalSlices = categoriseText(literal)
        assertEquals(1, literalSlices.len())
        assertEquals(Color.BrightRed, literalSlices[0].fgColour)

        val simple = "Hello, world!".brightRed().toString()
        val simpleSlices = categoriseText(simple)
        assertEquals("Hello, world!", constructTextNoCodes(simpleSlices))

        val complex = cstr()
        val plain = constructTextNoCodes(categoriseText(complex))
        val plainSlices = categoriseText(plain)
        assertEquals(1, plainSlices.len())
        assertEquals(plain, plainSlices[0].text)

        val complexSlices = categoriseText(complex)
        assertEquals(11, complexSlices.len())

        val quadComplex = "$complex$complex$complex$complex"
        val quadSlices = categoriseText(quadComplex)
        assertTrue(quadSlices.len() >= 44)
        assertEquals("$plain$plain$plain$plain", constructTextNoCodes(quadSlices))
    }

    @Test
    fun constructTextNoCodesFn() {
        val s = cstr()
        val cat = categoriseText(s)
        val plain = constructTextNoCodes(cat)
        assertTrue(plain.startsWith("Lorem ipsum"))
        assertTrue(!plain.contains("\u001b["))
    }
}
