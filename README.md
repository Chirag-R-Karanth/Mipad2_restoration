# Satyavan
A second life for a Xiaomi Mi Pad 2 — a personal, standalone home display.

Satyavan is named after Satyavān of the Mahābhārata, whose wife Sāvitrī regained his life from Yama. This is a passion project about restoration, not replacing old hardware unnecessarily.

**Repository:** https://github.com/Chirag-R-Karanth/Mipad2_restoration
**Integration branch:** `satyavan` — target name for the existing `main` branch. If GitHub still shows `main`, use the owner-authorized branch rename before integration, not a duplicate branch.
**This branch:** `scaffolding` — specifications, preview, initial host tools, tests and reports only.

## Start here

1. Open this repository locally in Codex on the Windows PC physically connected to the tablet. Read AGENTS.md and MASTER.md.
2. Confirm that the battery is not swollen or overheating; keep it safely charged. The screenshot showed 47%, not an adequate basis for any flash.
3. Install Google's Android SDK Platform-Tools from https://developer.android.com/tools/releases/platform-tools if necessary. Extract them and add the folder to PATH, or supply the full path to adb.exe. Install Python 3.10+ if needed.
4. On the unlocked tablet, accept the USB-debugging RSA prompt if it appears. Do not authorize unknown computers.
5. Run the read-only audit from the repository root in PowerShell:

```powershell
python installer/audit.py
# Or for an explicit ADB path:
python installer/audit.py --adb "$env:USERPROFILE\Downloads\platform-tools\adb.exe"
```

The redacted report is saved to `local-reports/device-audit.json` (gitignored). The script performs no install, reset, bootloader unlock, reboot or flash. It does not read photos, contacts or credentials. It refuses zero, multiple, unauthorized, emulator or network ADB targets.

6. Run the host tests: `python -m unittest discover -s tests -v`.
7. Open `preview/index.html` locally for the design baseline. All controls and data in the preview are demonstrative; it is not an Android app.
8. Give Codex the prompt in CODEX_START.md. Complete Phase 0 before any implementation or device write.

## Status
The stock firmware is Android 5.1 (API 22); Google Home's current native SDK requires Android 10+. No supported modern replacement ROM has been established. Stock-first does not mean exposing obsolete firmware to sensitive accounts by default. The honest first milestone is a local offline clock and reversible launcher installation, then feature-by-feature compatibility proof. No backend by default.
