# Project instructions

This repository builds **Nepali Akshar macOS**, an independent, offline InputMethodKit input source. Read `REQUIREMENTS.md`, `ARCHITECTURE.md`, `PROGRESS.md`, `TASKS.md`, `HANDOFF.md`, `DECISIONS.md`, `TEST_REPORT.md`, and `KNOWN_ISSUES.md` before editing. Inspect `git status`, recent commits, and remotes. Respect existing work.

Use `main` for stable releases, `desktop/macos` for integration, and `work/<agent>/<task-id>` for task work. Commit meaningful, verified units with Conventional Commits; push only to `origin` at `https://github.com/humagainbasanta/nepali-akshar-macos.git`. Never push to upstream, force push, or commit credentials, typed text, signing keys, or private data. Keep upstream-derived engine copyright headers and provenance intact.

Update `PROGRESS.md`, `TASKS.md`, `HANDOFF.md`, `TEST_REPORT.md`, and a dated agent log after significant work, builds, tests, and blockers. Do not mark a feature verified without actual evidence. Keep macOS integration in `macos/` and linguistic logic in `core/`. Avoid global event taps, telemetry, network calls in typing code, and untracked submodule changes. Sequential agents own the current task; use separate worktrees and `docs/collaboration/OWNERSHIP.md` for simultaneous work.
