import Testing
import Cansi

private typealias CansiV3 = ExportedKotlinPackages.io.github.kotlinmania.cansi.v3

@Suite("Cansi Swift Export Tests")
struct CansiExportTests {
    @Test("Parses ANSI CSI escape sequences with UTF-8 byte offsets")
    func parseAnsiSequences() {
        let ansiText = "Hello, \u{001b}[31;4mworld\u{001b}[0m!"
        let matches = Cansi.parse(text: ansiText)

        #expect(matches.count == 2)
        #expect(matches[0].start == 7)
        #expect(matches[0].end == 14)
        #expect(matches[0].text == "\u{001b}[31;4m")

        #expect(matches[1].start == 19)
        #expect(matches[1].end == 23)
        #expect(matches[1].text == "\u{001b}[0m")

        let emojiText = "👋, \u{001b}[31;4m🌍\u{001b}[0m!"
        let emojiMatches = Cansi.parse(text: emojiText)
        #expect(emojiMatches.count == 2)
        #expect(emojiMatches[0].start == 6)
        #expect(emojiMatches[0].end == 13)
        #expect(emojiMatches[1].start == 17)
        #expect(emojiMatches[1].end == 21)

        #expect(Cansi.parse(text: "oops\u{001b}[\n").isEmpty)
    }

    @Test("Categorises SGR colors, emphasis, and flags across v2 and v3 APIs")
    func categoriseTextAndConstructTextNoCodes() {
        let text = "\u{001b}[31;1;4mHello\u{001b}[0m, \u{001b}[92;104;2;3mWorld!\u{001b}[0m"
        let v3Slices = Cansi.categoriseTextV3(text: text)

        #expect(v3Slices.count == 3)
        #expect(v3Slices[0].text == "Hello")
        #expect(v3Slices[0].fg == .Red)
        #expect(v3Slices[0].bg == nil)
        #expect(v3Slices[0].intensity == .Bold)
        #expect(v3Slices[0].underline == true)

        #expect(v3Slices[1].text == ", ")
        #expect(v3Slices[1].fg == nil)
        #expect(v3Slices[1].intensity == nil)
        #expect(v3Slices[1].underline == nil)

        #expect(v3Slices[2].text == "World!")
        #expect(v3Slices[2].fg == .BrightGreen)
        #expect(v3Slices[2].bg == .BrightBlue)
        #expect(v3Slices[2].intensity == .Faint)
        #expect(v3Slices[2].italic == true)

        let plainV3 = CansiV3.constructTextNoCodes(categorisedSlices: v3Slices)
        #expect(plainV3 == "Hello, World!")

        let v2Slices = Cansi.categoriseText(text: text)
        #expect(v2Slices.count == 3)
        #expect(v2Slices[0].fgColour == .Red)
        #expect(v2Slices[0].bgColour == .Black)
        #expect(v2Slices[1].fgColour == .White)
        #expect(v2Slices[1].bgColour == .Black)
        #expect(Cansi.constructTextNoCodes(categorisedSlices: v2Slices) == "Hello, World!")
    }

    @Test("Iterates across LF and CRLF lines while carrying active styles")
    func lineIteratorPreservesStylesAcrossNewlines() {
        let text = "\u{001b}[34mLine 1\r\nLine 2\nLine 3\u{001b}[0m"
        let slices = Cansi.categoriseTextV3(text: text)
        let iter = CansiV3.lineIter(categorisedSlices: slices)

        let line1 = iter.next()
        #expect(line1?.count == 1)
        #expect(line1?[0].text == "Line 1")
        #expect(line1?[0].fg == .Blue)

        let line2 = iter.next()
        #expect(line2?.count == 1)
        #expect(line2?[0].text == "Line 2")
        #expect(line2?[0].fg == .Blue)

        let line3 = iter.next()
        #expect(line3?.count == 1)
        #expect(line3?[0].text == "Line 3")
        #expect(line3?[0].fg == .Blue)

        #expect(iter.next() == nil)
    }

    @Test("Validates CSI terminating byte boundaries and CategorisedSlice factories")
    func terminatedByteAndSliceHelpers() {
        #expect(Cansi.terminatedByte(byte: 0x40))
        #expect(Cansi.terminatedByte(byte: 0x6D))
        #expect(Cansi.terminatedByte(byte: 0x7E))
        #expect(!Cansi.terminatedByte(byte: 0x3F))
        #expect(!Cansi.terminatedByte(byte: 0x7F))

        let base = CansiV3.CategorisedSlice.Companion.shared.defaultStyle(text: "abc", start: 0, end: 3)
        #expect(base.fg == nil)
        let styled = CansiV3.CategorisedSlice.Companion.shared.withStyle(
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
        let cloned = styled.cloneStyle(text: "xyz", start: 3, end: 6)
        #expect(cloned.text == "xyz")
        #expect(cloned.fg == .Cyan)
        #expect(cloned.bg == .Black)
        #expect(cloned.reversed == true)
        #expect(cloned.strikethrough == true)
    }
}
