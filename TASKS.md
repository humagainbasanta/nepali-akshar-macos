# Tasks

Statuses: TODO, IN_PROGRESS, BLOCKED, REVIEW, COMPLETE. Completion requires acceptance evidence.

| Task | Priority | Status | Owner | Dependencies | Requirements | Acceptance evidence |
|---|---|---|---|---|---|---|
| MAC-001 | P0 | COMPLETE | Codex | none | environment | sw_vers, swift, Java recorded |
| MAC-002 | P0 | COMPLETE | Codex | MAC-001 | FR-004 | source/APIs inspected |
| MAC-003 | P0 | COMPLETE | Codex | MAC-001 | all | documentation and first connector push passed 2026-12-19 |
| MAC-004 | P0 | COMPLETE | Codex | MAC-002 | FR-004,NFR-004,TEST-002 | ARM64 framework build and JVM tests passed 2026-12-19 |
| MAC-005 | P0 | IN_PROGRESS | Codex | MAC-004 | FR-002 | IME host build |
| MAC-006 | P0 | BLOCKED | Codex | MAC-005 | FR-001,FR-003 | System Settings registration |
| MAC-007 | P0 | TODO | Codex | MAC-005 | FR-006,FR-009,FR-010,FR-011 | composition tests |
| MAC-008 | P0 | TODO | Codex | MAC-007 | FR-005,UI-001 | candidate selection test |
| MAC-009 | P0 | TODO | Codex | MAC-006,MAC-008 | TEST-001 | TextEdit/Notes/browser manual evidence |
| MAC-010 | P1 | TODO | unassigned | MAC-006 | FR-008,UI-002,UI-003 | settings build and review |
| MAC-011 | P1 | TODO | unassigned | MAC-010 | FR-007,SEC-003 | dictionary persistence tests |
| MAC-012 | P0 | TODO | Codex | MAC-005 | SEC-001,SEC-002,NFR-001 | privacy audit |
| MAC-013 | P0 | IN_PROGRESS | Codex | MAC-005 | FR-013 | install/uninstall scripts |
| MAC-014 | P0 | TODO | Codex | MAC-009,MAC-012,MAC-013 | all | MVP checklist |
| MAC-015 | P2 | TODO | unassigned | MAC-014 | FR-012 | traditional layout |
