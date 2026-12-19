# Handoff

- Last active AI: Codex
- Updated: 2026-12-19, Europe/Rome
- Branch: `work/codex/mac-004`; `desktop/macos` exists locally
- Last commit: `d12e0e3` locally; GitHub connector initial snapshot synchronized as `156a998`
- Milestone: environment, repository, engine integration, native bridge
- Completed: environment inspection and upstream source analysis
- Pending: native framework, IME controller, candidate UI, settings, dictionary, application tests, packaging
- Relevant requirements: FR-001–FR-010, NFR-001–002, SEC-001–002
- Build/test status: JVM tests passed; ARM64 Kotlin/Native framework and Swift bundle build; registration not visible; no system-wide typing test
- Blockers: shell Git HTTPS credentials unavailable; GitHub connector has write access. Input source absent from System Settings/TIS list despite accepted registration; login refresh not tested. Intel target deprecated by Kotlin 2.3.20
- Uncommitted changes: native build, IME, install scripts and updated docs pending next commit
- Dependencies: Xcode, Java 17, Gradle wrapper, Kotlin/Native toolchain
- Next task: checkpoint/push native app; package DMG; investigate registration; build settings
- First command: `git status --short --branch && cat AGENTS.md && cat TASKS.md && scripts/test.sh`
- Relevant files: `core/nepali-linguistics/`, `macos/`, `scripts/`
