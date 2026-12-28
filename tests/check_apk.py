"""Usage: python tests/check_apk.py APK AAPT"""
import subprocess
import sys
import zipfile

apk, aapt = sys.argv[1:]
with zipfile.ZipFile(apk) as archive:
    if archive.testzip() or any(p.startswith("lib/") for p in archive.namelist()):
        sys.exit("Corrupt archive or unexpected native library")
    if archive.read("classes.dex")[:8] != b"dex\n035\0":
        sys.exit("Expected legacy DEX 035")
info = subprocess.check_output([aapt, "dump", "badging", apk], text=True)
for field in ("sdkVersion:'22'", "targetSdkVersion:'22'", "versionName='satyavan'",
              "launchable-activity: name='org.satyavan.launcher.Shell'"):
    if field not in info:
        sys.exit("Missing " + field)
if "uses-permission" in info:
    sys.exit("Unexpected permission")
print("PASS: API 22, launcher, DEX 035, no native libraries or permissions")
