#!/usr/bin/env python3
"""Read-only, redacted ADB inventory for Satyavan. Python 3.10+; no dependencies."""
from __future__ import annotations

import argparse
import datetime as dt
import json
import re
import shutil
import subprocess
import sys
from pathlib import Path

PROPERTIES = (
    "ro.product.model", "ro.product.device", "ro.product.name",
    "ro.build.version.release", "ro.build.version.sdk", "ro.build.version.security_patch",
    "ro.build.version.incremental", "ro.miui.ui.version.name", "ro.product.cpu.abi",
    "ro.product.cpu.abi2", "ro.product.cpu.abilist", "ro.dalvik.vm.native.bridge",
    "ro.boot.flash.locked", "ro.boot.verifiedbootstate",
)
PACKAGES = {
    "Google Play services": "com.google.android.gms",
    "Google Play Store": "com.android.vending",
    "Google Home": "com.google.android.apps.chromecast.app",
    "gCMOB (candidate ID)": "com.mm.android.direct.g_CMOB_XU",
    "Brave": "com.brave.browser",
    "YouTube Music": "com.google.android.apps.youtube.music",
    "VLC": "org.videolan.vlc",
}
ALLOWED_SHELL = {
    ("uname", "-m"), ("wm", "size"), ("wm", "density"),
    ("cat", "/proc/meminfo"), ("df", "/data"),
    ("dumpsys", "battery"), ("pm", "list", "packages"),
    *(("getprop", prop) for prop in PROPERTIES),
}


class AuditError(RuntimeError):
    pass


def run_adb(adb: str, args: list[str], timeout: int = 20) -> str:
    try:
        result = subprocess.run([adb, *args], capture_output=True, text=True,
                                errors="replace", timeout=timeout, check=False)
    except (OSError, subprocess.TimeoutExpired) as exc:
        raise AuditError("ADB unavailable or timed out; verify Platform-Tools and USB.") from exc
    if result.returncode:
        # Never publish raw stderr; it may contain serials or private paths.
        raise AuditError("ADB query failed; verify authorization, cable and firmware support.")
    return result.stdout.strip()


def select_device(output: str) -> str:
    rows = []
    for line in output.splitlines():
        if not line.strip() or line.startswith(("List of devices", "*")):
            continue
        fields = line.split()
        if len(fields) >= 2:
            rows.append((fields[0], fields[1]))
    if len(rows) != 1:
        raise AuditError("Connect exactly one device via USB; disconnect emulators/extra devices.")
    serial, state = rows[0]
    if state != "device":
        raise AuditError("Tablet not authorized/online. Unlock it and accept the RSA prompt; retry.")
    if serial.startswith("emulator-") or ":" in serial or "_adb-tls-" in serial:
        raise AuditError("Network ADB and emulator targets are not accepted. Connect through USB.")
    # Older Windows adb outputs may not show USB transport metadata. Never claim
    # the transport is verified solely from the serial; owner confirms the cable.
    return serial


def collect(adb: str) -> dict:
    serial = select_device(run_adb(adb, ["devices", "-l"]))
    failures: list[str] = []

    def probe(*args: str) -> str | None:
        if args not in ALLOWED_SHELL:
            raise AssertionError("query not allowlisted")
        try:
            return run_adb(adb, ["-s", serial, "shell", *args])
        except AuditError:
            failures.append(" ".join(args))
            return None

    def clean(value: str | None) -> str | None:
        if not value:
            return None
        # Strict single-line, bounded output. Never include arbitrary diagnostics.
        if not re.fullmatch(r"[A-Za-z0-9 ._+,():/\-]{1,160}", value):
            return None
        return value

    properties = {p: clean(probe("getprop", p)) for p in PROPERTIES}
    def parse_int(text: str | None, pattern: str) -> int | None:
        match = re.search(pattern, text or "", re.MULTILINE)
        return int(match.group(1)) if match else None

    # Parse only whitelisted numeric values from multi-line diagnostics.
    mem = probe("cat", "/proc/meminfo")
    battery = probe("dumpsys", "battery")
    storage = probe("df", "/data")
    size = probe("wm", "size")
    density = probe("wm", "density")
    abi_machine = clean(probe("uname", "-m"))
    package_output = probe("pm", "list", "packages")
    package_lines = set((package_output or "").splitlines())
    presence = {name: (None if package_output is None else
                       f"package:{package}" in package_lines)
                for name, package in PACKAGES.items()}
    model = properties["ro.product.model"]
    product = properties["ro.product.device"]
    # Explicitly distinguish mismatch/unknown; no safe writes automatically follow.
    identity_match = bool(model and model.casefold().replace(" ", "") == "mipad2"
                          and product and product.casefold() == "latte")
    api = properties["ro.build.version.sdk"]
    api_numeric = int(api) if api and api.isdigit() else None
    match_size = re.search(r"Physical size:\s*(\d+x\d+)", size or "")
    temp = parse_int(battery, r"^\s*temperature:\s*(-?\d+)\s*$")
    disk = None
    for line in (storage or "").splitlines():
        # Android 5 df often emits Size/Used/Free and no numeric block counts.
        # Retain only size strings associated with /data; never device source.
        fields = line.split()
        if fields and fields[-1] == "/data":
            nums = [x for x in fields[1:-1]
                    if re.fullmatch(r"\d+(?:\.\d+)?[KMGTP]?", x, re.I)]
            disk = {"reported_size_fields": nums[:3]} if len(nums) >= 3 else None
            break
        if fields and fields[0] == "/data":
            nums = [x for x in fields[1:] if re.fullmatch(r"\d+(?:\.\d+)?[KMGTP]?", x, re.I)]
            disk = {"reported_size_fields": nums[:3]} if len(nums) >= 3 else None
            break
    return {
        "timestamp_utc": dt.datetime.now(dt.timezone.utc).isoformat(),
        "mode": "read-only; owner must confirm USB transport",
        "identity": "expected_match" if identity_match else "unverified_or_mismatch",
        "properties": properties,
        "api_level": api_numeric,
        "kernel_arch": abi_machine,
        "physical_display_px": match_size.group(1) if match_size else None,
        "physical_density_dpi": parse_int(density, r"Physical density:\s*(\d+)"),
        "memory_total_kib": parse_int(mem, r"^MemTotal:\s*(\d+)\s*kB"),
        "data_storage": disk,
        "battery": {
            "level_percent": parse_int(battery, r"^\s*level:\s*(\d+)\s*$"),
            "temperature_c": temp / 10 if temp is not None else None,
            "android_health_code": parse_int(battery, r"^\s*health:\s*(\d+)\s*$"),
            "note": "Reported sensor values do not establish battery safety/capacity.",
        },
        "installed_package_presence": presence,
        "google_home_sdk_os_gate": ("unknown" if api_numeric is None else
                                    "fails_android_10_minimum" if api_numeric < 29 else
                                    "os_minimum_met_not_runtime_verified"),
        "failed_probes": failures,
        "limitations": [
            "Does not establish app signatures, launchability, login, ARM translation, or actual capability.",
            "Bootloader properties may be absent or unreliable; no unlock/fastboot attempted.",
            "No backup performed; no firmware/launcher installation approved.",
        ],
    }


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--adb", default="adb", help="ADB executable path or command on PATH")
    p.add_argument("--output", type=Path, default=Path("local-reports/device-audit.json"))
    ns = p.parse_args()
    adb = shutil.which(ns.adb)
    if not adb:
        print("ADB not found. Install official Android SDK Platform-Tools or pass --adb <path>.", file=sys.stderr)
        return 2
    try:
        report = collect(adb)
        ns.output.parent.mkdir(parents=True, exist_ok=True)
        # No silent overwrite of previous evidence.
        with ns.output.open("x", encoding="utf-8") as f:
            json.dump(report, f, indent=2)
            f.write("\n")
    except AuditError as exc:
        print(str(exc), file=sys.stderr)
        return 2
    except FileExistsError:
        print("Report exists; use --output with a new path to preserve evidence.", file=sys.stderr)
        return 2
    except OSError:
        print("Could not save audit report.", file=sys.stderr)
        return 2
    print(f"Read-only report saved: {ns.output}")
    print(f"Identity: {report['identity']}; API: {report['api_level']}; Google Home gate: {report['google_home_sdk_os_gate']}")
    if report["failed_probes"]:
        print("Some queries failed; see report. Do not infer support.")
    return 0 if report["identity"] == "expected_match" and not report["failed_probes"] else 3


if __name__ == "__main__":
    sys.exit(main())
