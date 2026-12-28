# Navigate five native landscape pages
Codex • 28 December 2026 IST • integration/core-launcher from main dd12629
Source paths: app/AndroidManifest.xml app/Shell.java app/build.ps1 app/BUILD.md. See the PR head for the exact revision.
Snapshot depends on the other launcher components listed in app/BUILD.md.

Windows host • ./app/build.ps1 • Microsoft JDK 17.0.21.1+2, Android 22,
Build Tools 34. Initial javac bootclasspath failed on lambda lookup.
Using --release 8 with the Android jar and D8 min API 22 succeeded.
apksigner verify reported v1/v2/v3. python tests/check_apk.py <apk> <aapt>
passed for the combined prototype (DEX 035, launcher, zero permissions).
Local SHA-256 636149345060957ecc53c17ca3b4d6659438e67a9145d6c5cfb1ba36a203b773.
Runtime not measured. Device and emulator U01/R01 NOT RUN. No ADB target,
no device writes or rollback. Requires all five page modules. Long press Zen or use Back for settings.

## Connectivity revision
Back on Zen opens connectivity, sound, display and recovery settings. No radio permissions or URI grants.
Rebuilt and verified using the commands above. SHA-256
459fb86015ea5309dc2939994086441b835e221e7c67c31c027a122985475970.
Physical tests still blocked. Windows lists the previous Mi Pad 2 ADB
interface as disconnected. No device changes.

## Build 2 - 28 December 2026 IST
Keep Satyavan awake and return to a dim clock on idle. Default idle delay 120 seconds. Tap to return. Window brightness uses 20% Zen, 65% Cameras/Home and 8% idle. Other apps retain system policy. Long press Zen to configure.

Codex, Windows, reference 7a4d26a. Combined app/build.ps1 and
tests/check_apk.py passed with API 22, DEX 035 and v1/v2/v3 signatures.
SHA-256 7acead1c315507df02c7a6293364c0960c64d25faf5058cf747f5bb0a7bece44.
python -m unittest discover -s tests passed nine host checks in 0.007 s.
USB inventory confirmed latte API 22. Build 1 opened in 755 ms on the
tablet. Build 2 U01/R01 device validation and rollback NOT RUN at build time.
No firmware or global settings changes. See PR head for source revision.

## Build 3 - 28 December 2026 IST
Codex, Windows, same JDK and API 22 tools as build 2. app/build.ps1 and
tests/check_apk.py passed. SHA-256 eccf28638e9656951aa6f61e77301df4de14a34fee9e564e567e623c7700b008.
The previous exact label check could miss CP PLUS gCMOB. Resolve the
[Play package](https://play.google.com/store/apps/details?id=com.mm.android.direct.g_CMOB_XU).
C01 partial inventory only. No matching package on attached TB310XU.
Mi Pad absent from ADB. Build 3 install, launch, CCTV and rollback NOT RUN.
No device changes. See PR head for source revision.

## Lenovo build 4 - 28 December 2026 IST
Codex | integration/core-launcher | PR #2 | aggregate base c58fede
Target Lenovo Tab M9 by default and keep the Mi Pad build optional. U01: Android 13, both swipe directions and all five pages observed. No global settings or default launcher changes.

Windows, JDK 17.0.21.1+2, Platform Tools 37.0.3, Build Tools 34,
Android 33 ext5. Resolved ambiguous MediaController import. app/build.ps1
and -Legacy passed. tests/check_lenovo.py and tests/check_apk.py passed
on respective APKs. Nine host checks passed in 0.013 s. Lenovo SHA-256
6006808266a2119dab264e2c0414897da3d6fd9405dfb4c9478bce90a69f50aa.

Owner authorized a fresh removable install and UI checks on Lenovo TB310XU,
Android 13 arm64, 1340x800 landscape. adb install --no-streaming passed.
am start -W returned Status ok, cold start 1015 ms. Focused screen inspection
after adb shell input swipe verified all pages. dumpsys power showed
20% Zen, 65% Cameras/Home, system policy elsewhere. Display stayed awake
and dimmed to 8% after inactivity. One tap restored Home at 65%.
Observed PSS 35151 KiB and battery 32.5 C after test. No private screens
or identifiers committed. No account access, permission grants or OS changes.
No emulator, long soak, chime listening, live service checks or uninstall.
Rollback via Android Settings after saving tasks. No Mi Pad install.
