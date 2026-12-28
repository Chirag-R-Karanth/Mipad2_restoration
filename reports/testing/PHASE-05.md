# Check APK structure and baseline permissions

**Primary device since 28 December 2026** | [Lenovo Tab M9 pivot and build 4 acceptance report](LENOVO-PIVOT.md). Earlier Mi Pad entries are historical.

Codex • 28 December 2026 IST • integration/testing from main dd12629
Source paths: tests/check_apk.py. See the PR head for the exact revision.
Snapshot depends on the other launcher components listed in app/BUILD.md.

Windows host • ./app/build.ps1 • Microsoft JDK 17.0.21.1+2, Android 22,
Build Tools 34. Initial javac bootclasspath failed on lambda lookup.
Using --release 8 with the Android jar and D8 min API 22 succeeded.
apksigner verify reported v1/v2/v3. python tests/check_apk.py <apk> <aapt>
passed for the combined prototype (DEX 035, launcher, zero permissions).
Local SHA-256 636149345060957ecc53c17ca3b4d6659438e67a9145d6c5cfb1ba36a203b773.
Runtime not measured. Device and emulator R01–03 NOT RUN. No ADB target,
no device writes or rollback. USB absent. Install, backup, reboot, thermal soak and rollback blocked. Phase 6 release pending physical acceptance.

## Build 2 - 28 December 2026 IST
Check matrix, appliance order and display policy. Three structural checks complement six mocked USB tests. Physical idle, wake, playback and thermal soak pending.

Codex, Windows, reference 7a4d26a. Combined app/build.ps1 and
tests/check_apk.py passed with API 22, DEX 035 and v1/v2/v3 signatures.
SHA-256 7acead1c315507df02c7a6293364c0960c64d25faf5058cf747f5bb0a7bece44.
python -m unittest discover -s tests passed nine host checks in 0.007 s.
USB inventory confirmed latte API 22. Build 1 opened in 755 ms on the
tablet. Build 2 R01?03 device validation and rollback NOT RUN at build time.
No firmware or global settings changes. See PR head for source revision.

## Build 2 tablet check - 28 December 2026 IST
Codex | integration/satyavan-build 0a1045f | Windows, ADB 37.0.3
Mi Pad 2, latte, Android 5.1 API 22, x86_64 ABI advertised, MIUI V9.6.2.0.
Owner confirmed an in-place update and UI checks. installer/audit.py passed
before install (100%, 30.5 C). Hash matched the build above. apksigner verify
and tests/check_apk.py passed. adb -d install -r satyavan.apk returned Success.
dumpsys package confirmed versionCode 2. am start -W -n org.satyavan.launcher/.Shell
reported Status ok and WaitTime 499 ms. No firmware, accounts, system settings
or default Home changes. No emulator. No private screen captures in Git.

U01 partial PASS. adb -d shell input swipe and focused screencap inspection
confirmed Music -> Zen -> Today -> Cameras -> Home. Matrix clock, single
month and four Home tiles rendered. H01 and C01 unavailable states visible.
No Google Home commands, streaming, camera viewing or account tests.
Weather unavailable. Music reported missing YouTube Music. Chimes, reverse
swipe, reboot, hour-long R02 soak and rollback NOT RUN. Keep stock launcher
available. Before uninstall, preserve tasks manually as uninstall deletes them.

Z03/R04 PASS for observed idle and restore cycle. Two initial checks stopped
on lost focus. Retry began on Today after the last interaction, so the exact
120 s default interval was not independently timed. About 102 s into monitoring
the dim matrix clock appeared without page dots. dumpsys power reported
Awake, display ON and brightness override 20/255. One adb shell input tap
restored Today and override -1 (system). Zen 51/255 and Cameras/Home 165/255
were observed during navigation. A small right-edge system handle remained.
Final dumpsys meminfo PSS 15973 KiB, battery 100%, 31.3 C. These are snapshots.

## Lenovo build 4 - 28 December 2026 IST
Codex | integration/testing | PR #8 | aggregate base c58fede
Validate Lenovo and legacy APKs and record tablet checks. R01-R04: physical launcher checks below. No reboot, rollback or one-hour soak. Use stock launcher and uninstall after preserving tasks.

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
