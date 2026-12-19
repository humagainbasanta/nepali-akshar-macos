# Test report

## 2026-12-19, Apple Silicon macOS 27.2.1

- `./gradlew :core:nepali-linguistics:jvmTest`: PASS (upstream shared engine suite).
- `./gradlew :core:nepali-linguistics:linkReleaseFrameworkMacosArm64`: PASS.
- Native Swift smoke invocation of `MacEngineFacade`: PASS. Top candidates: `namaste`→`नमस्ते`, `nepal`→`नेपाल`, `mero`→`मेरो`, `hamro`→`हाम्रो`, `ghar`→`घर`, `tapai`→`तपाईं`, `kathmandu`→`काठमाडौं`, `dhanyabad`→`धन्यवाद`, `ma`→`म`, `bata`→`बाट`, `ho`→`हो`, `naam`→`नाम`, `basanta`→`बसन्त`. `www.example.com` and `user@example.com` returned verbatim when passed as whole tokens.
- `scripts/build.sh`: PASS; ARM64 input method `.app` emitted and `Info.plist` validated.
- User-level installation: PASS (`scripts/install.sh` copied the signed development bundle to `~/Library/Input Methods/`). `TISRegisterInputSource` returned `0`, and the background host launched. System Settings picker did **not** show Nepali Akshar on this login session; registration acceptance is therefore NOT VERIFIED. Direct typing: NOT TESTED.

Manual compatibility checklist: TextEdit ☐; Notes ☐; Safari ☐; Chrome ☐; Firefox ☐; Word ☐; Excel ☐; VS Code ☐. Unchecked means untested.
