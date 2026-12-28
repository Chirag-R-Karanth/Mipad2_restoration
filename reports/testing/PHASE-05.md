# Check APK structure and baseline permissions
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
