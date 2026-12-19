# Nepali Akshar macOS

Independent macOS Nepali Romanized input method based on the open-source [Akshar](https://github.com/Rajsitaula/akshar) linguistic engine. Project owner: Basanta Humagain. Development is in progress; check `TEST_REPORT.md` and `KNOWN_ISSUES.md` for verified behavior.

## Build and install

Run `scripts/build.sh` to produce an unsigned `.app` bundle in `dist/`. Run `scripts/test.sh` for automated checks. Run `scripts/install.sh` to copy the bundle to `~/Library/Input Methods/`, then enable it in System Settings → Keyboard → Text Input → Edit. `scripts/uninstall.sh` removes the user-level bundle. See `docs/installation/README.md`.

The engine and input method operate offline. This repository does not include Google Input Tools code or data. It is not affiliated with or endorsed by Akshar's maintainers. See `LICENSE`, `NOTICE`, and `DECISIONS.md`.
