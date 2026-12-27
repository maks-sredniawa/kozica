# Map layers: a calmer map for those who want one

The owner picked design 3 of three on 2026-12-27: a sheet with three presets and a switch for each
thing the map can leave out. The full map stays the default.

- **The control** is the layers button at the end of the Mode row, in the primary colour while anything
  is hidden. It goes with the row in full screen, while searching and while Following; the choice stays.
- **On a small screen** with a sheet open, the full-screen button moves beside the position button. Where
  even one row does not fit (360 × 640 dp at font scale 1.3), the map's buttons give way to the layers sheet,
  and the layers button gives way to any other sheet (`ControlsRoom.kt`).
- **What is stored** is the set of hidden `MapLayer`s, by name and for both Modes together, so a layer
  added later starts shown. A preset is marked while the set equals its own.

| Switch | Hides |
| --- | --- |
| Land colours | the `land` layer: forest, scrub, meadow, rock, glacier and built-up tints |
| Hill shading | `hillshade` |
| Contour lines | `contours` and `contour-labels` |
| Unmarked paths and tracks | `paths` and `tracks` |
| Bike routes / Hiking Trails | the other Mode's lines, casings, chevrons and symbols |
| Bike route plates | `bike-route-plates`; refs and one-way chevrons stay |
| Peaks and passes | those kinds of `pois` |
| Parking, stops and viewpoints | those kinds of `pois`, stations included |

**Calm** hides contour lines, unmarked ways, the other Mode, plates, and parking, stops and viewpoints.
**Plain** also hides land colours and hill shading.

**Never hidden:** the OpenStreetMap credit, Huts, Shelters and springs, towns and villages, water, roads
and borders, the selected Trail or Bike route, the planned Route, the recorded Track and the position.

A hidden place cannot be tapped. Search still finds it, and draws it while it is offered.

`gen_style.py`'s `HIDEABLE` marks the layers with `kozica:layer`, and `MapStyle.kt` reads them. A new
style layer needs an entry there, or a decision that it has none. Nothing here changes the map data.
