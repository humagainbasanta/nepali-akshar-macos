# Software requirements specification

## Introduction and problem
Nepali Akshar macOS is an independent, native Romanized Nepali input source. macOS users need direct Unicode typing in compatible applications without copying text from a converter. Owner: Basanta Humagain. Upstream language engine: Akshar, Apache-2.0.

## Objectives and scope
MVP: user-level installable InputMethodKit bundle; native switching; offline transliteration and candidate selection; direct typing in TextEdit/Notes and a browser. Settings, dictionary, and wider compatibility follow. A browser extension or standalone converter is out of scope. Stakeholders are Nepali typists, project maintainers, and downstream integrators.

## Requirements
Status values are `TODO`, `IN_PROGRESS`, `BLOCKED`, `REVIEW`, `COMPLETE`; all start at `TODO` unless live evidence updates them. Each row has priority, acceptance criterion, implementation task and test ID.

| ID | Priority | Description | Acceptance criterion | Status | Task | Test |
|---|---|---|---|---|---|---|
| FR-001 | P0 | Register native macOS input source | Input source is listed in System Settings | BLOCKED | MAC-006 | TEST-REG |
| FR-002 | P0 | System-wide Romanized Nepali insertion | TextEdit receives Nepali Unicode directly | TODO | MAC-005 | TEST-TEXTEDIT |
| FR-003 | P0 | Use native input-source switching | Control+Space switches when configured in macOS | TODO | MAC-006 | TEST-SWITCH |
| FR-004 | P0 | Generate offline candidates | Five ranked candidates from local engine | COMPLETE | MAC-004 | TEST-CAND |
| FR-005 | P0 | Navigate and select candidates | Arrows, Enter, Space, Escape and mouse behave correctly | TODO | MAC-008 | TEST-NAV |
| FR-006 | P0 | Use marked-text composition | Composition is visible and commits once | TODO | MAC-007 | TEST-COMP |
| FR-007 | P1 | Manage personal dictionary | Add, edit, delete, import, export and clear local entries | TODO | MAC-011 | TEST-DICT |
| FR-008 | P1 | Provide native settings UI | All required tabs and setup guidance exist | TODO | MAC-010 | TEST-SET |
| FR-009 | P0 | Cancel composition safely | Focus/source changes and Escape leave no leaked composition | TODO | MAC-007 | TEST-CANCEL |
| FR-010 | P0 | Support mixed language | URLs, emails and English words can remain Latin | TODO | MAC-007 | TEST-MIX |
| FR-011 | P1 | Support punctuation and whitespace | Spaces, punctuation and newlines are not lost or duplicated | TODO | MAC-007 | TEST-PUNCT |
| FR-012 | P1 | Support traditional layout when implemented | Feature has documented future status until tested | TODO | MAC-015 | TEST-TRAD |
| FR-013 | P1 | Provide installation scripts | User can build, install and uninstall from scripts | TODO | MAC-013 | TEST-INSTALL |
| NFR-001 | P0 | Operate offline | Typing invokes no network calls | TODO | MAC-012 | TEST-OFFLINE |
| NFR-002 | P1 | Responsive candidate generation | Typical <15 ms and p95 <30 ms when measured | TODO | MAC-014 | TEST-PERF |
| NFR-003 | P0 | Keep settings independent | IME works when settings is closed | TODO | MAC-010 | TEST-HEADLESS |
| NFR-004 | P1 | Build on Apple Silicon and Intel | Both targets compile or limitation documented | TODO | MAC-004 | TEST-ARCH |
| SEC-001 | P0 | Do not collect keystrokes | No tap, telemetry, account or typing log | TODO | MAC-012 | TEST-PRIV |
| SEC-002 | P0 | Protect secure contexts | No persistent learning; respect OS secure fields | TODO | MAC-012 | TEST-SECURE |
| SEC-003 | P0 | Keep personal data local and erasable | Dictionary cleared through UI and file removal | TODO | MAC-011 | TEST-ERASE |
| UI-001 | P1 | Show native candidate display | Popup near caret with highlight, five options and mouse | TODO | MAC-008 | TEST-POPUP |
| UI-002 | P1 | Support appearance | Light/dark and appropriate Nepali font rendering | TODO | MAC-010 | TEST-APPEAR |
| UI-003 | P1 | Provide onboarding | New user can follow setup steps | TODO | MAC-010 | TEST-ONBOARD |
| TEST-001 | P0 | Verify app compatibility | TextEdit, Notes, browser results recorded accurately | TODO | MAC-009 | TEST-APPS |
| TEST-002 | P0 | Verify transliteration examples | Ten requested examples compared with actual engine | TODO | MAC-004 | TEST-EXAMPLES |

## Native integration and compatibility
Use IMKServer, IMKInputController and IMKTextInput; prefer IMKCandidates for native UI. Respect secure fields and applications that disallow third-party input methods. Preserve Command shortcuts and normal number entry. Candidate display must handle screen edges and multiple displays. Compatibility is determined by manual evidence, not assumed.

## UI, performance, security and distribution
Settings should include General, Typing, Keyboard Shortcuts, Dictionary, Appearance, Privacy and About; the input method remains usable without the settings window. Use offline code and local dictionaries only, no analytics or global keyboard tap. Performance targets are engineering goals pending measurement. Development output is unsigned and installed at `~/Library/Input Methods/`; signed/notarized DMG or PKG is future work.

## Acceptance and future roadmap
MVP acceptance requires all twelve criteria in the user project brief, especially real registration and direct typing in TextEdit/Notes and a browser. Future work includes traditional layout, broader host compatibility, signed distribution, and possible Windows reuse of the portable engine. No untested item counts as accepted.
