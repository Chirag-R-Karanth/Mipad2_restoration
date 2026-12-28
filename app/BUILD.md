# satyavan • local prototype

Combine core-launcher, zen-clock, today-dashboard, camera-integration,
music and smart-home changes against main. Use the integration PR diffs.
Never merge the independent snapshots. Add testing for artifact checks.

On Windows extract the official archives into one temporary directory,
preserving their top-level names. The default is %TEMP%\Satyavan-USB.

* Microsoft OpenJDK 17.0.21.1+2 (jdk-17.0.21.1+2)
* Google android-22_r02.zip (android-5.1.1)
* Google build-tools_r34-windows.zip (android-14)

Run ./app/build.ps1 -Tools <directory> from PowerShell. The script builds
in a fresh directory, prints the APK path and generates a disposable test
key outside Git. Never use this key for distribution. Preserve it locally
to test updates. Run python tests/check_apk.py <apk> <path-to-aapt.exe>.

No installation is automatic. After successful read-only inventory, backup,
battery inspection and explicit approval for an initial install, keep the
stock launcher selected and open Satyavan from the app list. Use Back on Zen
for Android settings. To roll back, preserve tasks manually first, restore
stock Home and uninstall Satyavan via Settings. Uninstall loses local tasks.
Do not sign in on this legacy build.
