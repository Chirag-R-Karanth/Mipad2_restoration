"""Run with the Lenovo APK and aapt executable as arguments."""
import re
import subprocess
import sys
import zipfile

apk, aapt = sys.argv[1:]
with zipfile.ZipFile(apk) as archive:
    if archive.testzip() or any(p.startswith("lib/") for p in archive.namelist()):
        sys.exit("Invalid archive or unexpected native dependency")
    if archive.read("classes.dex")[:8] != b"dex\n039\0":
        sys.exit("Expected DEX 039")
info = subprocess.check_output([aapt, "dump", "badging", apk], text=True)
for field in ("package: name='org.satyavan.bridge'", "sdkVersion:'29'", "targetSdkVersion:'33'",
              "versionName='satyavan'", "launchable-activity: name='org.satyavan.launcher.Lenovo'",
              "provides-component:'notification-listener'"):
    if field not in info:
        sys.exit("Missing " + field)
permissions = set(re.findall(r"uses-permission[^:]*: name='([^']+)'", info))
if permissions != {"android.permission.INTERNET", "android.permission.READ_CALENDAR"}:
    sys.exit("Unexpected manifest permission set")
print("PASS: Lenovo, API 29 to target 33, DEX 039, expected permissions only")
