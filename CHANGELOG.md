# What's Changed

- `Json5Number.toLong()` now preserves the exact value of decimal and hexadecimal integer literals across the full `Long` range. Thanks to @ShiroKSH for [#5](https://github.com/lisonge/kotlin-json5/pull/5).
- `Json5Number` now converts common integer literals directly to `Int`, `Long`, `Byte` and `Short`, avoiding an intermediate `Double`.
- The library now uses `kotlinx-serialization-json` 1.13.0 and is built with Kotlin 2.5.0. The Kotlin language and API levels have moved from 2.0 to 2.3. The JVM target remains Java 11.
