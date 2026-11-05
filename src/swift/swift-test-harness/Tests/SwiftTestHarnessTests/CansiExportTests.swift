import Testing
import Cansi

private typealias CansiPkg = ExportedKotlinPackages.ai.solace.tui.cansi

@Suite("Cansi Swift Export Tests")
struct CansiExportTests {
    @Test("Parses ANSI CSI escape sequences with UTF-8 byte offsets")
    func parseAnsiSequences() {
        let ansiText = "Hello, \u{001b}[31;4mworld\u{001b}[0m!"
        let matches = CansiPkg.parse(text: ansiText)

        #expect(matches.count == 2)
        #expect(matches[0].start == 7)
        #expect(matches[0].end == 14)
        #expect(matches[0].text == "\u{001b}[31;4m")

        #expect(matches[1].start == 19)
        #expect(matches[1].end == 23)
        #expect(matches[1].text == "\u{001b}[0m")

        let emojiText = "👋, \u{001b}[31;4m🌍\u{001b}[0m!"
        let emojiMatches = CansiPkg.parse(text: emojiText)
        #expect(emojiMatches.count == 2)
        #expect(emojiMatches[0].start == 6)
        #expect(emojiMatches[0].end == 13)
        #expect(emojiMatches[1].start == 17)
        #expect(emojiMatches[1].end == 21)

        #expect(CansiPkg.parse(text: "oops\u{001b}[\n").isEmpty)
    }

    @Test("Categorises SGR colors, emphasis, and flags and reconstructs plain text")
    func categoriseTextAndConstructTextNoCodes() {
        let text = "\u{001b}[31;1;4mHello\u{001b}[0m, \u{001b}[92;104;2;3mWorld!\u{001b}[0m"
        let slices = CansiPkg.categoriseText(text: text)

        #expect(slices.count == 3)
        #expect(slices[0].text == "Hello")
        #expect(slices[0].fg == .Red)
        #expect(slices[0].bg == nil)
        #expect(slices[0].intensity == .Bold)
        #expect(slices[0].underline == true)

        #expect(slices[1].text == ", ")
        #expect(slices[1].fg == nil)
        #expect(slices[1].intensity == nil)
        #expect(slices[1].underline == nil)

        #expect(slices[2].text == "World!")
        #expect(slices[2].fg == .BrightGreen)
        #expect(slices[2].bg == .BrightBlue)
        #expect(slices[2].intensity == .Faint)
        #expect(slices[2].italic == true)

        let plain = CansiPkg.constructTextNoCodes(slices: slices)
        #expect(plain == "Hello, World!")

        let v3Slices = CansiPkg.categoriseTextV3(text: text)
        #expect(v3Slices == slices)
    }

    @Test("Iterates across LF and CRLF lines while carrying active styles")
    func lineIteratorPreservesStylesAcrossNewlines() {
        let text = "\u{001b}[34mLine 1\r\nLine 2\nLine 3\u{001b}[0m"
        let slices = CansiPkg.categoriseText(text: text)
        let iter = CansiPkg.lineIter(slices: slices)

        #expect(iter.hasNext())
        let line1 = iter.next()
        #expect(line1.count == 1)
        #expect(line1[0].text == "Line 1")
        #expect(line1[0].fg == .Blue)

        #expect(iter.hasNext())
        let line2 = iter.next()
        #expect(line2.count == 1)
        #expect(line2[0].text == "Line 2")
        #expect(line2[0].fg == .Blue)

        #expect(iter.hasNext())
        let line3 = iter.next()
        #expect(line3.count == 1)
        #expect(line3[0].text == "Line 3")
        #expect(line3[0].fg == .Blue)

        #expect(!iter.hasNext())
    }

    @Test("Validates CSI terminating byte boundaries and CategorisedSlice factories")
    func terminatedByteAndSliceHelpers() {
        #expect(CansiPkg.terminatedByte(byte: 0x40))
        #expect(CansiPkg.terminatedByte(byte: 0x6D))
        #expect(CansiPkg.terminatedByte(byte: 0x7E))
        #expect(!CansiPkg.terminatedByte(byte: 0x3F))
        #expect(!CansiPkg.terminatedByte(byte: 0x7F))

        let base = CansiPkg.CategorisedSlice.Companion.shared.defaultStyle(text: "abc", start: 0, end: 3)
        #expect(base.fg == nil)
        let styled = CansiPkg.CategorisedSlice.Companion.shared.withSgr(
            fg: .Cyan,
            bg: .Black,
            intensity: .Normal,
            italic: false,
            underline: true,
            blink: false,
            reversed: true,
            hidden: false,
            strikethrough: true,
            text: "abc",
            start: 0,
            end: 3
        )
        let cloned = styled.cloneStyle(newText: "xyz", newStart: 3, newEnd: 6)
        #expect(cloned.text == "xyz")
        #expect(cloned.fg == .Cyan)
        #expect(cloned.bg == .Black)
        #expect(cloned.reversed == true)
        #expect(cloned.strikethrough == true)
    }
}
