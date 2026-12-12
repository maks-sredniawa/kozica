#!/usr/bin/env python3
import runpy
import tempfile
import unittest
from pathlib import Path

changes = runpy.run_path(str(Path(__file__).with_name("map-data-changes.py")), run_name="test")
Route, Place, Snapshot = changes["Route"], changes["Place"], changes["Snapshot"]
compare, save, load = changes["compare"], changes["save"], changes["load"]

RED = Route("hiking", "Szlak", ("", "red", "red:white:red_bar", "rwn"), (1, 2))
PEAK = Place("peak", "Kopa", 49.2, 20.0)


def snapshot(routes=None, places=None, shapes=None) -> Snapshot:
    return Snapshot("2026-12-01T20:21:00Z", routes or {}, places or {}, shapes or {1: "a", 2: "b"})


class CompareTest(unittest.TestCase):
    def test_nothing_changed_reports_nothing(self):
        same = snapshot({10: RED}, {20: PEAK})
        self.assertFalse(any(compare(same, same).values()))

    def test_a_route_added_and_one_removed(self):
        found = compare(snapshot({10: RED}), snapshot({11: RED}))
        self.assertEqual(1, len(found["Routes added"]))
        self.assertIn("relation/11", found["Routes added"][0])
        self.assertIn("relation/10", found["Routes removed"][0])

    def test_a_renamed_and_re_marked_route(self):
        changed = Route("hiking", "Nowy", ("", "blue", "blue:white:blue_bar", "rwn"), (1, 2))
        found = compare(snapshot({10: RED}), snapshot({10: changed}))
        self.assertIn("was “Szlak”", found["Routes renamed"][0])
        self.assertIn("colour, osmc:symbol", found["Routes re-marked"][0])
        self.assertEqual([], found["Routes re-routed"])

    def test_a_member_way_redrawn_or_swapped_re_routes_it(self):
        redrawn = compare(snapshot({10: RED}), snapshot({10: RED}, shapes={1: "a", 2: "c"}))
        self.assertIn("1 of 2 ways changed", redrawn["Routes re-routed"][0])
        swapped = Route(RED.kind, RED.name, RED.marks, (1, 3))
        rerouted = compare(snapshot({10: RED}), snapshot({10: swapped}, shapes={1: "a", 3: "d"}))
        self.assertIn("its ways changed", rerouted["Routes re-routed"][0])

    def test_places_renamed_moved_and_re_kinded(self):
        after = Place("pass", "Kopa Wielka", 49.2005, 20.0)
        found = compare(snapshot(places={20: PEAK}), snapshot(places={20: after}))
        self.assertIn("was “Kopa”", found["Places renamed"][0])
        self.assertIn("by 56 m", found["Places moved"][0])
        self.assertIn("was a peak", found["Places re-kinded"][0])

    def test_a_small_nudge_is_not_a_move(self):
        nudged = Place("peak", "Kopa", 49.2001, 20.0)
        self.assertEqual([], compare(snapshot(places={20: PEAK}), snapshot(places={20: nudged}))["Places moved"])

    def test_a_snapshot_survives_the_cache(self):
        before = snapshot({10: RED}, {20: PEAK})
        with tempfile.TemporaryDirectory() as folder:
            path = Path(folder) / "pin.json"
            save(before, path)
            self.assertEqual(before, load(path))


if __name__ == "__main__":
    unittest.main()
