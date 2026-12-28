# USB inventory • 28 December 2026 IST
Codex | integration/installer-audit | main dd12629 | reference 9523277
Windows 10.0.26300, Python 3.14.11, Platform Tools 37.0.3.

The local installer copy adds a strict model, latte and API 22 check before
collecting inventory. Unknown package output remains unknown. Use a fresh
--output path for each run. Raw reports stay local.

A01–05 partial coverage. python -m unittest discover -s tests ran six
mock tests in 0.005s, all passed. python installer/audit.py --adb <adb.exe>
returned exit 2. The sandbox could not query ADB. On the host, adb devices -l
listed zero targets despite a Windows portable device. Check USB mode,
driver and RSA authorization, then repeat. No tablet writes or rollback.
Actual firmware, ABI, memory, storage, display, battery and apps unverified.

The screenshot baseline is API 22. [Google Home](https://developers.home.google.com/apis/android/sdk)
requires Android 10 or later for testing. The [stock index](https://xmfirmwareupdater.com/miui/latte/stable/V9.6.2.0.LACCNFD/)
lists the expected version. Neither that listing nor the [community tree](https://github.com/latte-dev/android_device_xiaomi_latte)
establishes a tested recovery path or compatible modern image. Retain stock.
Do not install until USB identity, battery inspection, backup and separate
install consent are recorded. No emulator or physical acceptance tests run.
