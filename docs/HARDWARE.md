# Hardware and firmware audit
| Field | Evidence |
|---|---|
| Model | MI PAD 2 (owner screenshot) |
| Android | 5.1 LMY47I (screenshot; API 22 expected) |
| MIUI | MIUI 9.6 Stable 9.6.2.0(LACCNFD) (screenshot) |
| Android patch | 2017-03-01 (screenshot) |
| CPU | Quad-core up to 2.25 GHz (screenshot) |
| Kernel | 3.14.37-x86_64-g172c52b (screenshot; verify via audit) |
| Memory | 2.00 GB screenshot |
| Storage | 64.00 GB total, 52.08 GB available screenshot (historical observation) |
| Battery | 47% screenshot; owner reports degradation; health unknown |
| Expected codename | latte; verify ro.product.device/name and exact build |
| Display | 2048×1536 typical; verify wm size/density |
| USB | Owner reports connected and USB debugging on; no direct physical USB access from this preparation environment |

## Audit checklist
Run installer/audit.py locally. It selects one authorized physical ADB candidate, then queries allowlisted read-only properties, memory, disk, display, battery and narrowly filtered package presence. Package presence != launch/auth/API compatibility. No serial in output. Local report is not safe proof of complete backup. ADB missing/unauthorized: stop, use data cable, official driver/tool, confirm RSA prompt, close conflicting sessions. Multiple devices: disconnect extras. Avoid wireless ADB.

## Firmware decision
1. Stock-first: target API22, reversible launcher install, local clock, cached tasks. Verify TLS with normal trust validation, calendar permissions, current browser/player/gCMOB compatibility.
2. Native Google Home requires Android 10+ test device plus compatible Google Play environment and user authorization. Existing account-linked appliances do not magically lift OS restrictions.
3. Research exact latte ROM device tree, boot architecture, recovery support, kernel, vendor blobs, ABI compatibility and documented hardware test outcomes. The known community device tree documents Android 6.x, not a proven 10+ ROM. Generic Android-x86 images or different Mi Pad models are not validated choices. No claim of viable modern ROM without evidence.
4. If no credible newer ROM: retain stock MVP; smart page honest unavailable or open a verified compatible provider app if possible. Offer owner optional supported external host / local device APIs only with separate approval, not a hidden server.
5. If credible ROM found: first write rollback/backup plan, exact checksums from trusted source, partition/recovery path, confirmed charging and touch/Wi-Fi/display/audio/USB/suspend/security tests. Get fresh explicit approval. Do not perform destructive tests automatically.

## Sources (checked 2026-12-28)
- Official Android platform tools: https://developer.android.com/tools/releases/platform-tools
- ADB overview: https://developer.android.com/tools/adb
- Official Google Home Android SDK prerequisites: https://developers.home.google.com/apis/android/sdk
- Community latte device tree (Android 6.x): https://github.com/latte-dev/android_device_xiaomi_latte
- Third-party index of Xiaomi stock ROM metadata (not a trust anchor): https://xmfirmwareupdater.com/miui/latte/stable/V9.6.2.0.LACCNFD/
