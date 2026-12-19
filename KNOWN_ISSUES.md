# Known issues

- Native compilation succeeds on Apple Silicon. Installation, registration, and real application behavior remain unverified.
- Kotlin 2.3.20 deprecates the macOS X64 target; Intel build is pending a compatible toolchain decision.
- On this macOS 27.2.1 machine, `TISRegisterInputSource` returned success but the source did not appear in the Text Input Source API or System Settings picker without a new login. A logout/login refresh has not been attempted.
- Unsigned development builds may require local Gatekeeper handling; no signed/notarized distribution exists.
