import json
import unittest
from unittest.mock import patch
from installer import audit


class DeviceTests(unittest.TestCase):
    def test_single(self):
        self.assertEqual(audit.select_device("List of devices attached\nabc device product:latte"), "abc")

    def test_refuses_invalid(self):
        for listing in ("", "abc unauthorized", "abc offline", "a device\nb device",
                        "emulator-5554 device", "192.168.1.2:5555 device",
                        "adb-foo._adb-tls-connect._tcp device"):
            with self.subTest(listing=listing), self.assertRaises(audit.AuditError):
                audit.select_device(listing)

    def test_invalid_device_never_probed(self):
        with patch.object(audit, "run_adb", return_value="PRIVATE_SERIAL unauthorized") as runner:
            with self.assertRaises(audit.AuditError):
                audit.collect("adb")
            runner.assert_called_once_with("adb", ["devices", "-l"])

    def test_collect_redaction_and_gates(self):
        calls = []
        def fake(adb, args):
            calls.append(args)
            if args == ["devices", "-l"]:
                return "List of devices attached\nPRIVATE_SERIAL device product:latte"
            self.assertEqual(args[:3], ["-s", "PRIVATE_SERIAL", "shell"])
            command = tuple(args[3:])
            self.assertIn(command, audit.ALLOWED_SHELL)
            values = {
                ("getprop", "ro.product.model"): "MI PAD 2",
                ("getprop", "ro.product.device"): "latte",
                ("getprop", "ro.build.version.sdk"): "22",
                ("dumpsys", "battery"): "level: 47\n temperature: 302\n health: 2",
                ("cat", "/proc/meminfo"): "MemTotal: 2000000 kB",
                ("wm", "size"): "Physical size: 2048x1536",
                ("wm", "density"): "Physical density: 320",
                ("pm", "list", "packages"): "package:com.google.android.gms\npackage:private.example",
                ("df", "/data"): "Filesystem Size Used Free\n/dev/block/device 52G 1G 51G /data",
            }
            return values.get(command, "")
        with patch.object(audit, "run_adb", side_effect=fake):
            result = audit.collect("adb")
        self.assertEqual(result["identity"], "expected_match")
        self.assertEqual(result["api_level"], 22)
        self.assertEqual(result["google_home_sdk_os_gate"], "fails_android_10_minimum")
        self.assertEqual(result["battery"]["temperature_c"], 30.2)
        self.assertEqual(result["physical_display_px"], "2048x1536")
        self.assertEqual(result["data_storage"]["reported_size_fields"], ["52G", "1G", "51G"])
        self.assertTrue(result["installed_package_presence"]["Google Play services"])
        serialized = json.dumps(result)
        self.assertNotIn("PRIVATE_SERIAL", serialized)
        self.assertNotIn("private.example", serialized)
        self.assertNotIn("/dev/block/device", serialized)
        self.assertEqual(result["failed_probes"], [])

    def test_probe_failure_and_unknown(self):
        def fake(adb, args):
            if args == ["devices", "-l"]:
                return "abc device"
            raise audit.AuditError("failed")
        with patch.object(audit, "run_adb", side_effect=fake):
            result = audit.collect("adb")
        self.assertEqual(result["identity"], "unverified_or_mismatch")
        self.assertTrue(result["failed_probes"])
        self.assertIsNone(result["installed_package_presence"]["Google Play services"])
        self.assertEqual(result["google_home_sdk_os_gate"], "unknown")


if __name__ == "__main__":
    unittest.main()
