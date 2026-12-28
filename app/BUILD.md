# satyavan • local prototype

Combine core-launcher, zen-clock, today-dashboard, camera-integration,
music and smart-home changes against main. Use the integration PR diffs.
Never merge the independent snapshots. Add testing for artifact checks.

On Windows extract the official archives into one temporary directory,
preserving their top-level names. The default is %TEMP%\Satyavan-USB.

* Microsoft OpenJDK 17.0.21.1+2 (jdk-17.0.21.1+2)
* Google platform-33-ext5_r01.zip (android-33-ext5) for Lenovo
* Google android-22_r02.zip (android-5.1.1) for the legacy Mi Pad
* Google build-tools_r34-windows.zip (android-14)

Run ./app/build.ps1 -Tools <directory> from PowerShell. The script builds
in a fresh directory, prints the APK path and generates a disposable test
key outside Git. Never use this key for distribution. Preserve it locally
to test updates.

The default is the Lenovo Tab M9 application, org.satyavan.bridge. Its
package name preserves the intended OAuth identity. The launcher runs
directly on the Lenovo without a server. Keep private-backup/bridge/debug.keystore
private. Replacing this test key changes the signing fingerprint and
prevents in-place updates. Validate with
`python tests/check_lenovo.py <apk> <path-to-aapt.exe>`.
For the Mi Pad build use `./app/build.ps1 -Legacy` and
`python tests/check_apk.py <apk> <path-to-aapt.exe>`.

## Lenovo usage

* Swipe through Zen, Today, Cameras, Home and Music. Hold Zen to adjust
  brightness and idle time. Tap the dim clock once to return to the prior page.
* Today can show device calendar events with optional read-only access.
  Event titles appear on the display while Today is open. No events are
  stored by Satyavan. Local tasks remain separate from Google Tasks.
* Tap Weather to opt in to Open-Meteo with approximate coordinates.
  The default location is Bengaluru. Cached readings include observation time.
  The app checks on opening Today, with a 30 minute minimum between attempts.
* Start music in a compatible player. Optional notification access lets
  Satyavan display Android media session data and supported controls.
  This Android grant is broad. Leave it off if you prefer. No local file picker.
* The camera and Home pages launch the installed provider apps. Direct
  Google Home discovery still needs the signed-in Home SDK download and
  a consent flow. No appliance commands or embedded camera feeds are enabled.
* Revoke optional calendar and notification access from Android settings.
  Screen-on and brightness overrides apply only to the launcher window.

No installation is automatic. After successful read-only inventory, backup,
battery inspection and explicit approval for an initial install, keep the
stock launcher selected and open Satyavan from the app list. Use Back on Zen
for Android settings. To roll back, preserve tasks manually first, restore
stock Home and uninstall Satyavan via Settings. Uninstall loses local tasks.
Avoid account sign-in on the Android 5.1 legacy build.
