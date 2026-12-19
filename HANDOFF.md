# Handoff

- Last active AI: Codex
- Updated: 2026-12-19, Europe/Rome
- Branch: main during initial documentation; use `desktop/macos` for integration
- Last commit: none yet at initial checkpoint
- Milestone: environment, repository, engine integration, native bridge
- Completed: environment inspection and upstream source analysis
- Pending: native framework, IME controller, candidate UI, settings, dictionary, application tests, packaging
- Relevant requirements: FR-001–FR-010, NFR-001–002, SEC-001–002
- Build/test status: pending; no claims of system-wide operation
- Blockers: none identified yet
- Uncommitted changes: initial source and documentation
- Dependencies: Xcode, Java 17, Gradle wrapper, Kotlin/Native toolchain
- Next task: finish initial documentation, commit and push; build macOS Kotlin/Native framework
- First command: `git status --short --branch && cat AGENTS.md && cat TASKS.md`
- Relevant files: `core/nepali-linguistics/`, `macos/`, `scripts/`
