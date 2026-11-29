# cansi-kotlin

<div align="center">

[![Maven Central](https://img.shields.io/maven-central/v/io.github.kotlinmania/cansi-kotlin?color=blue&logo=apachemaven)](https://central.sonatype.com/artifact/io.github.kotlinmania/cansi-kotlin)
[![CI](https://img.shields.io/github/actions/workflow/status/KotlinMania/cansi-kotlin/ci.yml?branch=main&label=CI&logo=githubactions&logoColor=white)](https://github.com/KotlinMania/cansi-kotlin/actions)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF.svg?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Platform: KMP](https://img.shields.io/badge/Platform-Multiplatform-blue.svg?logo=kotlin&logoColor=white)](https://kotlinlang.org/docs/multiplatform.html)
[![Swift Export](https://img.shields.io/badge/Swift_Export-Ready-F05138.svg?logo=swift&logoColor=white)](https://github.com/KotlinMania/cansi-kotlin)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](https://opensource.org/licenses/MIT)
[![GitHub Release](https://img.shields.io/github/v/release/KotlinMania/cansi-kotlin?color=purple&logo=github)](https://github.com/KotlinMania/cansi-kotlin/releases)
[![Upstream Crate](https://img.shields.io/crates/v/cansi.svg?label=upstream%20cansi&color=orange&logo=rust)](https://crates.io/crates/cansi)

**C**ategorise **ANSI** — Fast ANSI escape sequence parser and categoriser for Kotlin Multiplatform.

*A faithful 1:1 transliteration of [Kurt Lawrence's](https://github.com/kurtlawrence) [`cansi`](https://github.com/kurtlawrence/cansi) Rust crate.*

</div>

---

## Overview

Terminal applications, build tools, test runners, and command-line interfaces emit ANSI escape sequences to format text with colors, font weights, and text styling. When consuming this output—such as rendering into terminal user interfaces (TUIs), logging to disk, or displaying in web interfaces—you often need to:

1. **Deconstruct** text into styled spans while preserving formatting metadata (both v2 default-populated `CategorisedSlice` and v3 optional `v3.CategorisedSlice`).
2. **Strip** escape sequences cleanly without regex overhead.
3. **Stream** lines while carrying terminal styling across newline boundaries.

`cansi-kotlin` provides fast, pure-KMP parsing of ANSI **CSI** (*Control Sequence Introducer*) sequences, focusing on **SGR** (*Select Graphic Rendition*) parameters, built on `io.github.kotlinmania:rust-lang-kotlin:0.3.0`.

---

## Installation

### Gradle (Kotlin DSL)

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("io.github.kotlinmania:cansi-kotlin:0.1.7")
        }
    }
}
```

### Maven

```xml
<dependency>
    <groupId>io.github.kotlinmania</groupId>
    <artifactId>cansi-kotlin</artifactId>
    <version>0.1.7</version>
</dependency>
```

---

## Code Examples

### 1. Basic Text Categorisation (v3 Optional Attributes)

```kotlin
import io.github.kotlinmania.cansi.categoriseTextV3

fun main() {
    val input = "\u001b[31;1mHello\u001b[0m, \u001b[32mWorld!\u001b[0m"
    val slices = categoriseTextV3(input)

    for (slice in slices) {
        println(
            "Text: \"${slice.text}\" | " +
                "Range: [${slice.start}, ${slice.end}) | " +
                "FG: ${slice.fg} | " +
                "Intensity: ${slice.intensity}",
        )
    }
}
```

### 2. Stripping Escape Codes to Clean Plaintext

```kotlin
import io.github.kotlinmania.cansi.categoriseText
import io.github.kotlinmania.cansi.constructTextNoCodes

fun main() {
    val styled = "\u001b[33mWarning:\u001b[0m Something \u001b[1mnotable\u001b[0m happened."
    val slices = categoriseText(styled)
    val plain = constructTextNoCodes(slices)

    println(plain)
    // Output: "Warning: Something notable happened."
}
```

### 3. Iterating Across Multi-Line Terminal Output

```kotlin
import io.github.kotlinmania.cansi.categoriseTextV3
import io.github.kotlinmania.cansi.v3.lineIter

fun main() {
    val logOutput = "\u001b[34m[INFO] Task started.\nProcessing step 1...\nProcessing step 2...\u001b[0m"

    for ((index, line) in lineIter(categoriseTextV3(logOutput)).withIndex()) {
        println("--- Line $index ---")
        for (slice in line) {
            println("  \"${slice.text}\" (Color: ${slice.fg})")
        }
    }
}
```

---

## Supported Targets

`cansi-kotlin` builds for all 17 retained KotlinMania multiplatform targets:

| Platform | Target Identifiers |
|---|---|
| **JVM** | `jvm` (Java 21 toolchain) |
| **Android** | `android` (AAR, API 24+), `androidNativeArm64`, `androidNativeX64` |
| **Apple** | `macosArm64`, `iosArm64`, `iosSimulatorArm64`, `tvosArm64`, `tvosSimulatorArm64`, `watchosDeviceArm64`, `watchosSimulatorArm64` |
| **Linux** | `linuxX64`, `linuxArm64` |
| **Windows** | `mingwX64` |
| **Web** | `js` (Browser & Node.js), `wasmJs` (Browser & Node.js), `wasmWasi` (WASI) |

---

## Acknowledgements & Attribution

`cansi-kotlin` is a direct transliteration of the [`cansi`](https://github.com/kurtlawrence/cansi) Rust crate by [Kurt Lawrence](https://github.com/kurtlawrence) and contributors, maintained as part of [KotlinMania](https://github.com/KotlinMania).

## License

Licensed under the [MIT License](LICENSE).
