# Phase N — Ship shape

Sequence lives in [`PLAN.md`](PLAN.md); the live worklist lives in [`DOD.md`](DOD.md). Screenshots, the
production-access application and **1.0**, all done: Kozica 1.0.0 is public on Play from 2026-12-08.

## 1. Screenshots

**The owner's choice of 2026-12-06, after a design review:** six portrait shots, captioned, one set
per listing language (English and Polish), five light and one dark. Each answers one question a
person scrolling the listing has, in the order they ask it: what the map looks like, what it plans,
whether it does bikes, what riding a Route is like, what it keeps of an outing, and what it does in an
emergency.

| # | File | Shows | Theme | Caption | Podpis |
| --- | --- | --- | --- | --- | --- |
| 1 | `1_trails` | Hiking, Tatry at Hala Gąsienicowa, zoom 12.8: all five Trail colours meet at Murowaniec, relief, contours, labels | light | Every trail in its signpost colour. Offline. | Każdy szlak w kolorze ze znaków. Bez internetu. |
| 2 | `2_route` | The Route Palenica Białczańska – Rysy via Morskie Oko, sheet open on the demanding-stretch warning, each point's walking time and the profile | light | Plan a route, with times to each point | Zaplanuj trasę z czasem do każdego punktu |
| 3 | `3_cycling` | Cycling, filter All, Szczyrk at zoom 13: Bike routes and MTB routes with their plates | light | Cycling: signed bike and MTB routes | Rowerem: znakowane szlaki rowerowe i MTB |
| 4 | `4_following` | Following the Cycling Route Buczkowice – Szczyrk on the Route, the Junction card "turn right onto the red MTB route", a ride recording | dark | The next junction, on screen and by voice | Następne skrzyżowanie, na ekranie i głosem |
| 5 | `5_hike` | The seeded Hike Kuźnice – Kasprowy Wierch: its figures, profile and three photos pinned on its Track | light | Record hikes and rides, with photos | Nagrywaj wycieczki piesze i rowerowe, ze zdjęciami |
| 6 | `6_safety` | Safety, Poland: 112, 985 and its fallback, the Ratunek app, the avalanche bulletins, IMGW | light | Mountain rescue numbers at hand | Numery ratunkowe w górach pod ręką |

The captions follow [`play-app-content.md`](play-app-content.md): nothing about fitness, health,
training or calories, no safety promise, and none of the words Play's preview-asset guidance
discourages (*Free*, *Best*, *#1*, calls to action). The Polish is translated from the English per
[`translator-brief.md`](translator-brief.md), in [`CONTEXT.md`](../CONTEXT.md)'s and the app's own
words: *trasa*, *szlak rowerowy*, *szlak MTB*, *Rowerem*, *skrzyżowanie*, *wycieczka piesza* and
*rowerowa*.

**A seventh shot, all nine Regions zoomed out, was dropped by the owner on 2026-12-06:** at a
phone's normal display size MapLibre drops three of the nine names, and the frame was mostly empty.

**The photos in shot 5** are three CC0 pictures from Wikimedia Commons, landscapes with no people:
*2022 szlak na Kasprowy Wierch, 1*, *Tatry (Kasprowy Wierch - Dolina Cicha Liptowska)* and *Tatry,
vrcholovka nad Kasprowym wierchom ke Swinica*. Their EXIF times were set inside the Hike, so the app
pinned them on its Track itself.

### Regenerating

Composition is one script, and the raw captures it reads are kept in
[`art/play-screenshots/raw/`](../art/play-screenshots/raw/):

```bash
python3 art/make-play-screenshots.py
```

It writes `art/play-screenshots/<n>_<slug>-<tag>.png`: 1242×2208, RGB, the caption in Noto Sans Bold
in the mark's ink on the feature graphic's ground, and the capture fitted whole below it. Upload them in
filename order.

A new capture is taken on `pixel-api37` started with `-gpu host` and a window, from the debug build with
every Region, the relief and the network hand-pushed, in the SystemUI demo status bar
(`scripts/edge-to-edge.py`'s `set_demo_status_bar`, plus a fixed clock and Wi-Fi). Settings is never
on screen. The scenes are set up as follows:

- **1 and 3**: the camera through `CameraReceiver`, location permission revoked so no position dot
  shows.
- **2**: planned in the app from search (Palenica Białczańska as Start, the lake Morskie Oko and Rysy as
  End) and saved under the name it offers. The Route along the Trail of the same name puts two extra
  "Morskie Oko" points in, which is why it was not used.
- **4**: planned the same way from Buczkowice to Szczyrk. Following and recording are both started in
  the app, and the position is moved along the Route with `adb emu geo fix`, not `PositionReceiver`.
  While a recording runs, the Route is followed from the recording's own fixes, so the override no
  longer moves it.
- **5**: the `hikes` seed, then *Add photos* with the three pictures in the system picker.
- **6**: the Safety button on the map, the screen showing its Poland section, with the real Ratunek
  app (`com.pagasolutions.emergencycall_pl`) installed so its row reads "Installed" rather than
  "Not installed". It was taken on `play-api36`, the emulator signed in to Play, with Ratunek
  installed from the Play Store; that emulator has `pixel-api37`'s 1080×2424 at 420 dpi. Its API 36
  SystemUI draws the demo status bar's icons grey and in another shape, so the top 130 px of the
  capture, the status bar on the screen's plain ground, were taken from the earlier `pixel-api37`
  capture to keep the set alike.

The emulator's host renderer crashed three times while these were taken, each time just after a
`force-stop` of the app. Relaunching by closing the app with Back instead of force-stopping it kept it
up.

## 1a. Feature graphic

**The owner's choice of 2026-12-06, after a design review:** the listing's own first sentence on two
lines in larger type, "Hiking and cycling map / of the Polish mountains" ("Mapa szlaków pieszych /
i rowerowych polskich gór"), over "Offline · No account · No ads" ("Bez internetu · Bez konta · Bez
reklam"), the mark larger and centred on the text. It replaces "Hiking trail map of the Polish
mountains" with "Free", which named no cycling and used a word Play's preview-asset guidance
discourages. `art/make-feature-graphic.py` renders both.

## 2. Production access

Granted on 2026-11-29, on the second application ([`play-app-content.md`](play-app-content.md) holds
both sets of answers). Before production the owner skipped every outdoor reading, each recorded in
[`DOD.md`](DOD.md) with its risk (2026-12-06).

## 3. 1.0

The owner chose 1.0.0 on 2026-12-08: the `Release-As: 1.0.0` footer rode in with that version's notes,
and release-please proposed it. versionCode 739 went to production at 100% through
`publish-play-production.yml` after a dry run Play validated, with `update_listing` off because the
screenshots and the feature graphic (§ 1, § 1a) were already live. Google passed the review the same
day: Kozica 1.0.0 is public on Play from 2026-12-08, in every country the Console offered by default, which the owner chose to keep on 2026-12-09.
The listing's short and full descriptions were still the October text, so they were replaced from
[`store-listing.md`](store-listing.md) on 2026-12-09.

**The English locale is `en-GB`.** It is the listing's default language. `play-metadata.py` and
`play-whatsnew.py` used `en-US`, so English release notes went up under a language the listing does
not have, and `update_listing` would have added an `en-US` translation beside it; both now use `en-GB`
(2026-12-09).

## Readings

`PLAN.md` rule 3: what an emulator cannot show is a phone's job, and an install from Play is one.

| # | What | Where | Result |
| --- | --- | --- | --- |
| R1 | 1.0.0 (versionCode 739) installed from Play opens, the Regions and the relief arrive as fast-follow packs, and the map draws | a phone, from the Play Store | **Pass in part**, 2026-12-09, read by the owner on a phone: 1.0.0 downloaded from the Play Store, opens and works, the map drawn. The relief was not checked on its own (the map draws without it, leaving out its shading and contours), and the reading was not watched over adb |
