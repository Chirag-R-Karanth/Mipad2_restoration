# Satyavan | Pivot to the Lenovo Tab M9

**Decision recorded 28 December 2026, 20:44 IST | Codex | Prototype build 4**

The owner selected the **Lenovo Tab M9 (TB310XU)** as the primary display
and application host. Satyavan now runs directly on the Lenovo. The Xiaomi
Mi Pad 2 remains a legacy build. The proposed two-tablet bridge and Home
Assistant server are outside the current deployment.

## Why the target changed

The owner reported that the Mi Pad no longer holds a charge. We did not
measure battery capacity or diagnose the cause. An always-on appliance
needs a reliable power source, and replacing the battery alone would leave
the Mi Pad on Android 5.1. The Lenovo runs Android 13 and meets the Android
version requirement for [Google Home API testing](https://developers.home.google.com/apis/android/sdk).
That makes it possible to pursue native integration on the display itself.
It does not establish that any appliance has granted access.

The Lenovo trades screen resolution for a newer platform and removes the
need to keep a second tablet online. The existing five-page design and
matrix clock carry over to a wider landscape layout.

| Deployment | Lenovo Tab M9 | Xiaomi Mi Pad 2 |
| --- | --- | --- |
| Role | Primary, build 4 installed | Legacy, last installed build 2 |
| OS and processor | Android 13, API 33, arm64 | Android 5.1, API 22, x86_64 |
| Landscape pixels | 1340 x 800 | 2048 x 1536 |
| Build command | `./app/build.ps1` | `./app/build.ps1 -Legacy` |
| Application ID | `org.satyavan.bridge` | `org.satyavan.launcher` |

The Lenovo package retains its original bridge name to preserve the intended
OAuth configuration. The launcher runs locally. Its signing fingerprint
matched the prepared test certificate. Google account authorization remains
unverified. No accounts, settings or tasks were migrated between tablets.
The Mi Pad build 3 APK passed host checks and was never installed.

## What the Lenovo test established

The owner approved a removable install and foreground UI checks. The
default launcher, firmware and account settings were left unchanged.
No calendar or notification access was granted during testing.

| Area | Observed on the Lenovo | Still open |
| --- | --- | --- |
| Launch and navigation | Cold launch took 1,015 ms. All five pages rendered. Swipes worked in both directions. | Default Home selection and reboot recovery |
| Zen and idle | The display stayed awake. Zen requested 20% brightness. After inactivity the clock dimmed to 8%. One tap restored Home at 65%. | Audible chimes, mute behavior and extended thermal testing |
| Today | Single-month calendar, local task controls and opt-in actions rendered. | Task persistence, read-only calendar events and Open-Meteo refresh and cache behavior. Google Tasks sync is absent. |
| Cameras | Satyavan detected Play-installed CP PLUS gCMOB 3.5.3 and offered to open it. | No viewer launch, login or feed test. There is no embedded camera stream. |
| Home | Four tiles rendered for Philips light, Atomberg fan, Samsung washer and LG TV. Status remained unavailable. The washer has no commands. | Google Home has an external launch button. Native discovery, consent and device control remain blocked. |
| Music | Brave fallback, Bluetooth shortcut and optional media access were visible. | Streaming, artwork and transport controls require a compatible active player and further tests. |

The configured idle delay is two minutes. Monitoring began after the last
interaction, so the test verified the transition without timing the entire
delay. The keep-awake flag applies only while Satyavan is visible.
After the test, Android reported 35,151 KiB PSS and 32.5 °C battery
temperature. Those single readings cannot establish all-day reliability.

## Evidence and release decision

The combined local source revision was `91c081a` on
`integration/satyavan-build`. The Lenovo target was introduced in
`83267a4`. The [testing PR](https://github.com/Chirag-R-Karanth/Mipad2_restoration/pull/8)
targets `main` alongside the component PRs. Scaffolding remains unmerged.
See [Phase 5 evidence](PHASE-05.md) for the toolchain, APK checksum and
device checks. Both APK checks passed. The report-time rerun of
`python -m unittest discover -s tests` passed nine host checks in 0.005 s.

**Keep build 4 as a prototype.** The Google Home Android SDK archive was
unavailable at build time. The next milestone is to obtain it from the
official SDK page, verify the Android OAuth client and ask the owner to
select devices through Google consent. Confirm read-only discovery first.
Test supported commands under supervision and keep the washer status-only.

Before release, exercise the live integrations, run the one-hour idle and
thermal test, and verify rollback. To remove the prototype, preserve local
tasks manually, confirm the stock launcher is selected and uninstall
Satyavan in Android settings. Uninstalling deletes its local data.
