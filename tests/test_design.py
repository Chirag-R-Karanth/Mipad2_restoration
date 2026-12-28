"""Cross-module regression checks for the approved landscape design."""
import re
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


class Design(unittest.TestCase):
    def test_matrix(self):
        source = (ROOT / "modules/zen/Zen.java").read_text(encoding="utf8")
        rows = re.findall(r"\{(\d+(?:, \d+){6})\}", source)
        self.assertEqual(len(rows), 10)
        self.assertEqual(len(set(rows)), 10)
        self.assertTrue(all(0 <= int(mask) <= 31 for row in rows for mask in row.split(", ")))
        self.assertIn('"hh mm a"', source)
        self.assertNotIn("EEEE", source)

    def test_home(self):
        source = (ROOT / "modules/home/Home.java").read_text(encoding="utf8")
        self.assertIn('{"Philips", "Atomberg", "Samsung", "LG"}', source)
        self.assertIn('{"LIGHT", "FAN", "WASHER  /  STATUS ONLY", "TV"}', source)
        self.assertNotIn("setPower(", source)

    def test_display_scope(self):
        source = (ROOT / "app/Shell.java").read_text(encoding="utf8")
        self.assertIn("FLAG_KEEP_SCREEN_ON", source)
        self.assertIn("brightness(-1)", source)
        self.assertNotIn("Settings.System.put", source)
        self.assertNotIn("night", source)
        self.assertIn("show(previous)", source)
