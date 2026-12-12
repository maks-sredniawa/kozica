#!/usr/bin/env python3
"""What OpenStreetMap has changed in the Regions since `scripts/osm-data.pin`, for the weekly check.

    python3 scripts/map-data-changes.py --out report.md
    python3 scripts/map-data-changes.py --out report.md --discard-extracts   # CI

Compares the pinned extracts with Geofabrik's newest, each cut into every Region as the map build
cuts them, over what Kozica draws and routes on: the hiking, bike and MTB route relations, their
member ways' shapes, and the named places a tap or a search can offer. It reports Trails and Bike
routes added, removed, renamed, re-marked or re-routed, and places added, removed, renamed, moved or
re-kinded. Writes `changed=true|false` to `$GITHUB_OUTPUT` when that is set.

The pinned side is kept in map-data/changes/, keyed by the pin and the polygons, so a week with the
same pin downloads only the newest extracts. Needs osmium-tool and pyosmium.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import math
import os
import runpy
import shutil
import urllib.request
from dataclasses import asdict, dataclass
from pathlib import Path
from typing import Mapping

build = runpy.run_path(str(Path(__file__).with_name("build-map-data.py")), run_name="map-data-changes")
WORK: Path = build["WORK"]
PIN: Path = build["PIN"]
REGIONS: Path = build["REGIONS"]
GEOFABRIK: str = build["GEOFABRIK"]
log = build["log"]
fail = build["fail"]
run = build["run"]

ROUTES = {"hiking": "Trail", "foot": "Trail", "bicycle": "Bike route", "mtb": "MTB route"}
MARKS = ("ref", "colour", "osmc:symbol", "network")
FILTER = (
    "r/route=hiking,foot,bicycle,mtb",
    "n/natural=peak,saddle,spring",
    "n/mountain_pass=yes",
    "n/tourism=alpine_hut,wilderness_hut,viewpoint",
    "n/amenity=shelter",
    "n/place=town,village,hamlet",
)
MOVED_METRES = 30.0
SHOWN = 25


@dataclass(frozen=True)
class Route:
    kind: str
    name: str
    marks: tuple[str, ...]
    members: tuple[int, ...]


@dataclass(frozen=True)
class Place:
    kind: str
    name: str
    lat: float
    lon: float


@dataclass
class Snapshot:
    moment: str
    routes: dict[int, Route]
    places: dict[int, Place]
    shapes: dict[int, str]


def place_kind(tags: Mapping[str, str]) -> str | None:
    if tags.get("tourism") == "alpine_hut":
        return "hut"
    if tags.get("tourism") == "wilderness_hut" or tags.get("amenity") == "shelter":
        return "shelter"
    if tags.get("natural") == "peak":
        return "peak"
    if tags.get("natural") == "saddle" or tags.get("mountain_pass") == "yes":
        return "pass"
    if tags.get("natural") == "spring":
        return "spring"
    if tags.get("tourism") == "viewpoint":
        return "viewpoint"
    return tags.get("place")


def read(paths: list[Path], moment: str) -> Snapshot:
    import osmium

    routes: dict[int, Route] = {}
    places: dict[int, Place] = {}
    shapes: dict[int, str] = {}
    for path in paths:
        for obj in osmium.FileProcessor(str(path)).with_locations():
            if obj.is_node():
                kind = place_kind(obj.tags)
                if kind and (name := obj.tags.get("name")):
                    places[obj.id] = Place(kind, name, round(obj.location.lat, 6), round(obj.location.lon, 6))
            elif obj.is_way():
                points = ",".join(f"{n.lat:.5f} {n.lon:.5f}" for n in obj.nodes if n.location.valid())
                shapes[obj.id] = hashlib.blake2b(points.encode(), digest_size=8).hexdigest()
            elif obj.is_relation() and obj.tags.get("route") in ROUTES:
                routes[obj.id] = Route(
                    obj.tags["route"],
                    obj.tags.get("name") or obj.tags.get("name:pl") or "",
                    tuple(obj.tags.get(key, "") for key in MARKS),
                    tuple(member.ref for member in obj.members if member.type == "w"),
                )
    return Snapshot(moment, routes, places, shapes)


def save(snapshot: Snapshot, path: Path) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps({
        "moment": snapshot.moment,
        "routes": {key: asdict(value) for key, value in snapshot.routes.items()},
        "places": {key: asdict(value) for key, value in snapshot.places.items()},
        "shapes": snapshot.shapes,
    }))


def load(path: Path) -> Snapshot:
    data = json.loads(path.read_text())
    return Snapshot(
        data["moment"],
        {int(k): Route(v["kind"], v["name"], tuple(v["marks"]), tuple(v["members"])) for k, v in data["routes"].items()},
        {int(k): Place(**v) for k, v in data["places"].items()},
        {int(k): v for k, v in data["shapes"].items()},
    )


def metres(a: Place, b: Place) -> float:
    lat = math.radians((a.lat + b.lat) / 2)
    return 6_371_000 * math.hypot(math.radians(b.lat - a.lat), math.radians(b.lon - a.lon) * math.cos(lat))


def route_label(id: int, route: Route) -> str:
    title = route.name or route.marks[0] or "no name"
    return f"{ROUTES[route.kind]} [{title}](https://www.openstreetmap.org/relation/{id})"


def place_label(id: int, place: Place) -> str:
    return f"{place.kind} [{place.name}](https://www.openstreetmap.org/node/{id})"


def compare(old: Snapshot, new: Snapshot) -> dict[str, list[str]]:
    """Each kind of change, as one line per object, in a stable order."""
    found: dict[str, list[str]] = {key: [] for key in (
        "Routes added", "Routes removed", "Routes renamed", "Routes re-marked", "Routes re-routed",
        "Places added", "Places removed", "Places renamed", "Places moved", "Places re-kinded",
    )}
    for id in sorted(new.routes.keys() - old.routes.keys()):
        found["Routes added"].append(route_label(id, new.routes[id]))
    for id in sorted(old.routes.keys() - new.routes.keys()):
        found["Routes removed"].append(route_label(id, old.routes[id]))
    for id in sorted(old.routes.keys() & new.routes.keys()):
        before, after = old.routes[id], new.routes[id]
        label = route_label(id, after)
        if before.name != after.name:
            found["Routes renamed"].append(f"{label}, was “{before.name or 'no name'}”")
        if before.marks != after.marks or before.kind != after.kind:
            changed = [key for key, a, b in zip(MARKS, before.marks, after.marks) if a != b]
            found["Routes re-marked"].append(f"{label}: {', '.join(changed or ['route kind'])}")
        redrawn = sum(1 for way in after.members if old.shapes.get(way) != new.shapes.get(way))
        if before.members != after.members or redrawn:
            found["Routes re-routed"].append(
                f"{label}: {redrawn} of {len(after.members)} ways changed" if before.members == after.members
                else f"{label}: its ways changed"
            )
    for id in sorted(new.places.keys() - old.places.keys()):
        found["Places added"].append(place_label(id, new.places[id]))
    for id in sorted(old.places.keys() - new.places.keys()):
        found["Places removed"].append(place_label(id, old.places[id]))
    for id in sorted(old.places.keys() & new.places.keys()):
        before, after = old.places[id], new.places[id]
        label = place_label(id, after)
        if before.name != after.name:
            found["Places renamed"].append(f"{label}, was “{before.name}”")
        if (away := metres(before, after)) >= MOVED_METRES:
            found["Places moved"].append(f"{label}, by {away:.0f} m")
        if before.kind != after.kind:
            found["Places re-kinded"].append(f"{label}, was a {before.kind}")
    return found


def report(old: Snapshot, new: Snapshot, found: dict[str, list[str]], latest_pin: str) -> str:
    total = sum(map(len, found.values()))
    lines = [
        f"OpenStreetMap as of **{new.moment}** against the pin's **{old.moment}**, over every Region: "
        f"{total} change{'s' if total != 1 else ''} to what Kozica draws, routes on or offers as a place.",
        "",
        "| Change | Count |",
        "| --- | --- |",
        *(f"| {kind} | {len(items)} |" for kind, items in found.items() if items),
    ]
    for kind, items in found.items():
        if not items:
            continue
        lines += ["", f"### {kind}", "", *(f"- {item}" for item in items[:SHOWN])]
        if len(items) > SHOWN:
            lines.append(f"- … and {len(items) - SHOWN} more")
    lines += ["", "### To refresh", "", latest_pin]
    return "\n".join(lines) + "\n"


def latest(country: str) -> Path:
    name = f"{country}-latest.osm.pbf"
    target = WORK / "latest" / name
    with urllib.request.urlopen(f"{GEOFABRIK}/{name}.md5", timeout=build["TIMEOUT"]) as response:
        expected = response.read().decode().split()[0]
    if not (target.exists() and build["digest"](target, "md5") == expected):
        build["download"](f"{GEOFABRIK}/{name}", target)
        if build["digest"](target, "md5") != expected:
            target.unlink()
            fail(f"{name} does not match Geofabrik's md5")
    return target


def filtered(cuts: list[Path], into: Path) -> list[Path]:
    into.mkdir(parents=True, exist_ok=True)
    out = []
    for cut in cuts:
        target = into / cut.name
        run("osmium", "tags-filter", "-O", "-o", target, cut, *FILTER)
        out.append(target)
    return out


def side(label: str, extracts: dict[str, Path], regions: list[str], discarding: bool) -> list[Path]:
    """Every Region's cut of every extract, filtered; the cuts go once filtered, the extracts once cut if asked."""
    parts = []
    for country, extract in extracts.items():
        cuts = build["cut"](country, extract, regions, WORK / "changes" / "cuts" / label / country)
        parts += filtered(list(cuts.values()), WORK / "changes" / "filtered" / label / country)
        shutil.rmtree(WORK / "changes" / "cuts" / label / country)
        if discarding:
            build["discard"](country)
            (WORK / "latest" / f"{country}-latest.osm.pbf").unlink(missing_ok=True)
    return parts


def pin_key(regions: list[str]) -> str:
    text = PIN.read_text() + "".join(build["polygon"](region).read_text() for region in regions)
    text += "".join(FILTER) + str(MOVED_METRES)
    return hashlib.sha256(text.encode()).hexdigest()[:16]


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--out", type=Path, required=True, help="where to write the Markdown report")
    parser.add_argument("--discard-extracts", action="store_true", help="delete each extract once cut")
    args = parser.parse_args()

    build["require"]("osmium", "pyosmium-up-to-date")
    regions = sorted(path.stem for path in REGIONS.glob("*.poly"))
    pin = build["read_pin"](PIN)

    cached = WORK / "changes" / f"pin-{pin_key(regions)}.json"
    if cached.exists():
        old = load(cached)
        log(f"the pin's side from {cached}")
    else:
        moment = build["moment"](pin)
        extracts = {}
        for country, sequence in pin.items():
            extracts[country] = build["extract_at"](country, sequence)
        old = read(side("pin", extracts, regions, args.discard_extracts), moment)
        save(old, cached)

    newest = {country: latest(country) for country in pin}
    sequences = {country: int(build["header_sequence"](path)) for country, path in newest.items()}
    stamps = {country: build["header"](path, build["TIMESTAMP"]) for country, path in newest.items()}
    new = read(side("latest", newest, regions, args.discard_extracts), max(stamps.values()))
    shutil.rmtree(WORK / "changes" / "filtered", ignore_errors=True)

    if len(set(stamps.values())) == 1:
        refresh = (
            "Geofabrik's newest extracts share one moment, so this is a pin the build accepts "
            "(`scripts/osm-data.pin`, then rebuild as `docs/RELEASING.md` describes):\n\n```\n"
            + "".join(f"{country} {sequence}\n" for country, sequence in sequences.items()) + "```"
        )
    else:
        refresh = (
            "Geofabrik's newest extracts are at different moments ("
            + ", ".join(f"{country} {sequence} at {stamps[country]}" for country, sequence in sequences.items())
            + "), so a new pin needs the three sequences of one moment, as `docs/phase-2b.md` § 3 says."
        )

    found = compare(old, new)
    changed = any(found.values())
    args.out.write_text(report(old, new, found, refresh))
    log(f"{sum(map(len, found.values()))} changes; report in {args.out}")
    if output := os.environ.get("GITHUB_OUTPUT"):
        with open(output, "a") as file:
            file.write(f"changed={'true' if changed else 'false'}\n")


if __name__ == "__main__":
    main()
