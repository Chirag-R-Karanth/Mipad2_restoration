# Scaffolding preparation report — 2026-12-28
Scope: specification, design preview, read-only ADB audit and tests. No device write, physical device test, Android APK build, ROM flash or real service integration performed here. The owner supplied an About tablet screenshot and reports USB debugging enabled; device access must be confirmed locally. Screenshot details transcribed in docs/HARDWARE.md without private identifiers. The visual is mock/demo only.

Google Home SDK official prerequisites establish Android 10+; stock API22 is incompatible. Modern latte ROM availability is unverified. Existing stock firmware makes the offline launcher feasible subject to real build/device checks. All remote integrations require their own compatibility tests. See docs/TESTING.md for detailed acceptance criteria.

## Host evidence
Environment: Python 3.12.16, Linux preparation workspace, no ADB executable or USB tablet exposed. Test date 2026-12-28. Commands run:
- `python3 -m unittest discover -s tests -v` — **PASS**, 5 tests: single device selection; refusals of unauthorized/offline/multiple/emulator/network ADB; no probes on unauthorized target; numeric parsing, redaction and API gate; failed probe reporting. All ADB responses mocked; not real device evidence.
- `python3 installer/audit.py --adb /nonexistent` — **PASS**, expected exit 2 and actionable missing-ADB message.
- PowerShell wrapper — NOT RUN (PowerShell unavailable here).
- Android build, actual USB probes, APK installation, Google Home, music, CCTV, battery safety and rollback — NOT RUN (PC/tablet required).
- HTML preview: local mock assets only; not a verified device UI.

Next: owner opens repository in local Codex and runs Phase 0.

- `node --check` on inline preview JavaScript — PASS (syntax only; visual and touch behaviour not tested on tablet).


## Design refinement — monochrome industrial style
Owner requested Nothing OS-inspired polish with no red or chromatic accents. The original five pages, static 12-hour Zen, chime specification, native third-party integration, and 2×2 Home tiles remain unchanged. Refined local HTML prototype with original bitmap numerals, optional solid digits, strict grayscale, responsive typography, minute-boundary scheduling, and a coherent spacing/contrast system. Font options in specification are open-license candidates only; no proprietary/bundled font was added. Implementation and hardware changes: none.
- HTML parse, ten 5×7 glyph definitions, five page sections, neutral hex palette, minute scheduling and clock-style control assertions: PASS (static checks).
- Inline JavaScript `node --check`: PASS (syntax only).
- Local Chromium preview runtime/visual test: BLOCKED (browser executable missing in preparation workspace). Actual tablet native visuals and interaction tests: NOT RUN.
- Scope: scaffolding design/docs/preview/report only; no integration branch change or merge.


## Owner correction — full-screen matrix Zen and appliance mapping
Supersedes earlier optional solid-clock, alternate-theme and washer/TV layout decisions. Zen is only full-screen dot-matrix HH:mm and AM/PM, no date or visible toggles; Today owns calendar/date; Zen page indicators fade after inactivity. Permanent dark theme; use owner-configured dimmer Zen and brighter Cameras/Home window brightness where supported, no global brightness changes, no artificial camera darkening and no attempts to change native third-party app windows. Home is exactly Philips light, Atomberg fan, Samsung washer (status-only), LG TV. Washer has no command control and All off excludes it.

Verification (preparation workspace; no connected tablet):
- Python HTML parsing and static assertions for 5 pages, 10 matrix glyphs, no date/style/theme in Zen, neutral grayscale, appliance mapping, minute scheduling, idle nav — PASS.
- Node inline preview JavaScript syntax check (`node --check`) — PASS.
- Node VM mocked DOM: four tiles, Samsung washer title/status, no washer button, All off changes controllable simulated states only and leaves washer null — PASS. Not a real provider test.
- Browser visual/touch, real screen brightness changes, external gCMOB, native Android/physical tablet tests — NOT RUN; earlier Chromium runtime missing. No install or device mutation. All changes are limited to scaffolding.
