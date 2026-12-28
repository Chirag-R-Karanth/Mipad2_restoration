# Schedule foreground minute and hour tones
Codex • 28 December 2026 IST • integration/zen-clock from main dd12629
Source paths: modules/zen/Zen.java. See the PR head for the exact revision.
Snapshot depends on the other launcher components listed in app/BUILD.md.

Windows host • ./app/build.ps1 • Microsoft JDK 17.0.21.1+2, Android 22,
Build Tools 34. Initial javac bootclasspath failed on lambda lookup.
Using --release 8 with the Android jar and D8 min API 22 succeeded.
apksigner verify reported v1/v2/v3. python tests/check_apk.py <apk> <aapt>
passed for the combined prototype (DEX 035, launcher, zero permissions).
Local SHA-256 636149345060957ecc53c17ca3b4d6659438e67a9145d6c5cfb1ba36a203b773.
Runtime not measured. Device and emulator Z01–03 NOT RUN. No ADB target,
no device writes or rollback. Check midnight, noon, mute, suspend and time changes. Uses Android system tones.

## Build 2 - 28 December 2026 IST
Draw the approved 5x7 matrix clock on Canvas. All ten masks matched preview/index.html at 7a4d26a. Chimes and midnight rollover need hardware checks.

Codex, Windows, reference 7a4d26a. Combined app/build.ps1 and
tests/check_apk.py passed with API 22, DEX 035 and v1/v2/v3 signatures.
SHA-256 7acead1c315507df02c7a6293364c0960c64d25faf5058cf747f5bb0a7bece44.
python -m unittest discover -s tests passed nine host checks in 0.007 s.
USB inventory confirmed latte API 22. Build 1 opened in 755 ms on the
tablet. Build 2 Z01?03 device validation and rollback NOT RUN at build time.
No firmware or global settings changes. See PR head for source revision.
