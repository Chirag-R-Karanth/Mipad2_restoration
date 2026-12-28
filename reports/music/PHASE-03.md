# Open YouTube Music in browser only
Codex • 28 December 2026 IST • integration/music from main dd12629
Source paths: modules/music/Music.java. See the PR head for the exact revision.
Snapshot depends on the other launcher components listed in app/BUILD.md.

Windows host • ./app/build.ps1 • Microsoft JDK 17.0.21.1+2, Android 22,
Build Tools 34. Initial javac bootclasspath failed on lambda lookup.
Using --release 8 with the Android jar and D8 min API 22 succeeded.
apksigner verify reported v1/v2/v3. python tests/check_apk.py <apk> <aapt>
passed for the combined prototype (DEX 035, launcher, zero permissions).
Local SHA-256 636149345060957ecc53c17ca3b4d6659438e67a9145d6c5cfb1ba36a203b773.
Runtime not measured. Device and emulator M01–02 NOT RUN. No ADB target,
no device writes or rollback. Requires external handlers. MediaSession and artwork unavailable.

## Connectivity revision
Removed both local file selection and the generic music picker.
Rebuilt and verified using the commands above. SHA-256
459fb86015ea5309dc2939994086441b835e221e7c67c31c027a122985475970.
Physical tests still blocked. Windows lists the previous Mi Pad 2 ADB
interface as disconnected. No device changes.
