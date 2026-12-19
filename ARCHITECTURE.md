# Architecture

`core/nepali-linguistics` is a pinned upstream-derived Kotlin Multiplatform source tree. Its common code owns transliteration, lexicon, Unicode composition, and ranking. A small Kotlin/Native facade exports Objective-C-callable APIs in a macOS ARM64 framework. The Swift InputMethodKit host owns events, marked text, candidate UI, and insertion into client apps. Settings and user dictionary are separate, local components. There is no global keyboard event tap, network path, or persistent learning in the IME by default. Intel builds need a future compatible Kotlin/Native target/toolchain.

InputMethodKit calls the controller for client events. The controller builds a Latin composition, asks the engine for up to five candidates, marks provisional text through `IMKTextInput`, and commits selected Unicode text. Native candidate selection uses `IMKCandidates`. Input source lifecycle is governed by macOS, so the settings window is not part of the typing process.

The build produces a user-level `.app` input method bundle. The framework is embedded under `Contents/Frameworks`; resources and `Info.plist` define the input source registration. See `DECISIONS.md` for trade-offs.
