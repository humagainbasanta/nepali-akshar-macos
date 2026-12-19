# Architecture decisions

## ADR-001 — Native InputMethodKit host
Date: 2026-12-19. Context: typing must work in compatible applications. Alternatives: event tap, web converter, InputMethodKit. Selected: Swift/AppKit InputMethodKit server and controller. Reason: supported system input-source mechanism. Trade-off: host application behavior and secure fields vary. Related: FR-001, FR-002, SEC-001.

## ADR-002 — Upstream-derived engine source
Date: 2026-12-19. Context: reuse Akshar without importing Android UI. Alternatives: entire repository, submodule, source snapshot. Selected: checked-in `core/nepali-linguistics/src` from Akshar commit `984e7a4dceac0716abe70e8c60c21e9da07fea07`. Reason: reproducible build with no untracked submodule state and small source footprint. Trade-off: updates require an explicit sync and review. Original headers remain. Changes to upstream-derived files must be listed here and in the commit; initially none. Upstream Apache-2.0 license is `LICENSE`, original notice is `docs/architecture/UPSTREAM_NOTICE.txt`. Related: FR-002, NFR-001.

## ADR-003 — Kotlin/Native bridge
Date: 2026-12-19. Context: Swift must call the common Kotlin engine. Alternatives: rewrite in Swift, JVM process, Kotlin/Native framework. Selected: macOS ARM64 Kotlin/Native framework exposing a narrow facade. Reason: shared language behavior and in-process offline calls. Trade-off: compiler download and framework size; Kotlin 2.3.20 deprecates the macOS X64 target, so Intel support is deferred. Related: FR-004, NFR-002.

Upstream-derived changes: `MacEngineFacade.kt` is a new, locally authored file in the common source set; existing upstream files remain unchanged. The standalone Gradle build files are local integration files, not copied from upstream.

## ADR-004 — No automatic learning
Date: 2026-12-19. Context: IME cannot reliably identify all sensitive contexts. Alternatives: implicit learning, opt-in manual dictionary, no storage. Selected: no typing-history persistence in the IME; manual dictionary planned separately. Reason: avoid retaining sensitive text. Related: SEC-001, SEC-002.

## ADR-005 — Git branches
Date: 2026-12-19. Context: three assistants may work sequentially. Selected: stable `main`, integration `desktop/macos`, task branches, documented handoff. Trade-off: cherry-pick or merge overhead. Related: collaboration.
