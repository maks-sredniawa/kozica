# Definition of done — what is still open

The **live checklist**. Keep it short: when an item closes, tick it, write the *result* into whatever
long-form record you keep, and delete the detail from here. A session should be able to pick up the
work by reading this file alone.

## The standing schema gate — never ticked, checked at every bump

**An update must migrate an existing install without losing anything** (ADR-0001). This item does not
close. Whenever `APP_SCHEMA_VERSION` changes, all five hold before the release goes out:

1. `MIGRATION_x_y` written **and registered in** `APP_MIGRATIONS` for every step. A migration Room
   never runs is not a migration, and nothing about the build complains.
2. The exported `app/schemas/*/N.json` committed — every later migration is transcribed from it,
   never from the entity classes.
3. `SchemaGateTest` extended, so the **launch gate** is proven to let the upgrade through. Every
   migration test opens the database directly and walks past that gate; this assertion is the only
   thing standing in front of it.
4. A migration test proving the **rows survive** — read values back, do not merely assert nothing
   threw. `runMigrationsAndValidate` compares *shapes* and is blind to a table emptied by a cascading
   `DROP`.
5. **An actual upgrade watched on a device**: install the previous build, put real data in it, install
   the new one over the top, confirm the app opens and the data is there.
   `./gradlew assembleDebug -PreleaseShapedDebug` is how to do this without touching a Play install —
   it is minified *and* `BuildConfig.DEBUG == false`, so migrations are registered rather than the
   destructive fallback. ⚠️ **Both halves are load-bearing**: a plain debug build takes the fallback
   and proves the opposite of what you wanted.

`scripts/schema-gate.py` enforces 1–3 mechanically in CI. Items 4 and 5 are yours.

## Before the first upload

- [x] **Delete what the app does not need.** Phase 0 deleted the reminders with their WorkManager jobs, and
      the placeholder domain ([`optional-modules.md`](optional-modules.md)). Room, photos and backup
      stay on purpose: Room for phase 5's planned routes ([`phase-0.md`](phase-0.md) § *Not in*),
      photos and backup for phase 6's hike log ([`PLAN.md`](PLAN.md) § *Phase 0*). That is decided
      before the door because a tester's install keeps them: from phase 5 on, deleting one loses a
      tester's data ([`phase-3.md`](phase-3.md) § *The door to closed testing*).
- [x] **Decide `minSdk` deliberately.** Kept at 26 ([`phase-0.md`](phase-0.md) § 0).
- [x] **Replace the placeholder mark.** The chamois on its crag, drawn as anchor points in
      `art/draw-mark.py`, no image traced; provenance in `art/README.md`.
- [x] **Drop the dormant `items` table.** Phase 5's `MIGRATION_1_2` replaced it with saved Routes
      ([`phase-5.md`](phase-5.md) § 5).
- [x] **Rewrite `scripts/edge-to-edge.py`'s SCENES** against your screens. Home and Settings; each
      new screen brings its own scenes.
- [x] **Run the artifact gates before the first tag.** Overtaken: all four never ran locally before a
      tag. Phase 0's R1 ran `aab-permissions.py` on a local `bundleRelease` (versionCode 13,
      2026-10-18), and v0.2.0, the first tag, passed all four in `publish-play.yml` run 39339727698
      on its first try: versionCode 88 matching, 3 permissions all accounted for and none of the 8
      forbidden, all 47 `pl` strings present, 3 reflection classes intact. The failure this item
      guarded against, a stale table found after the tag with the version spent, never happened.
      Every release since runs all four before Play sees the bundle, `publish-play-closed.yml`
      promotes those same bytes, and the standing *every release* check below keeps it.
- [x] **Choose the palette.** Chamois ochre, rock, slate and stone in `scripts/gen_scheme.py`; every
      contrast pair passes. Phase 2's R9 read it against the Trail colours on the map: no seed moved.
- [x] **Choose a dedicated support address.** `kozica.support@maksforge.com` since 2026-10-20, on
      the owner's own domain: Cloudflare Email Routing forwards it to the developer's Gmail, which
      sends as it. `ui/support/SupportConfig.kt` compiles it in, and the Play listing's contact
      field and the privacy policy's *Contact* give it too. The item once ruled out an alias on
      personal mail, and this is one (replies still carry the Gmail in `Return-Path`); it was relaxed
      because what a build freezes is the address, not the mailbox. Moving the mailbox is now only a
      change to the Cloudflare route; all three change only if the address does. v0.2.0 and v0.3.0
      compile in the Gmail itself, so that inbox stays read for as long as either build survives.
- [x] **Write the listing.** `docs/store-listing.md`, since phase P; phase 3 adds the Safety screen
      to it.
- [x] **Write the privacy policy** and confirm GitHub Pages is serving `docs/`. Play requires a
      *hosted* URL, and an offline app has no server of its own. First served at
      `https://srednimax.github.io/kozica/privacy-policy.html` on 2026-10-20; that URL was retired
      on 2026-11-07 and now returns 404, and the policy is at
      <https://maksforge.com/kozica/privacy-policy>.
- [x] **Answer the Console's App content pages and write [`play-app-content.md`](play-app-content.md)
      in the same sitting.** All ten answered 2026-10-20.
- [x] **`LICENSE` and `README.md`.** All rights reserved, source-available as the owner's other
      apps are, the map data under ODbL apart from it; *Contributing* says pull requests are not
      accepted.
- [x] **Create the upload keystore, outside the repo.** Recorded in [`RELEASING.md`](RELEASING.md)
      § *The upload key*.
- [x] **Set up the GitHub repository.** The `main: require CI` ruleset, rebase merges, Pages and
      `RELEASE_PLEASE_TOKEN`. Pages was turned off on 2026-11-07.
- [x] **Set the five Play secrets and create the service account.** All in place; 0.2.0 reached
      internal testing by itself on 2026-10-20.
- [x] **Plan the closed test.** A new personal developer account reaches production only after a
      closed test — at the time of writing 12 testers opted in for 14 continuous days, then an access
      application. Recruit the testers before the build is ready, not after; `publish-play-closed.yml`
      moves each build to them.
      Done: the closed test ran from 0.13.0 on, production access was granted on 2026-11-29 and 1.0.0
      went live on 2026-12-08.
- [x] **Decide the `applicationId` deliberately.** `io.github.srednimax.kozica`, fixed by the Play
      entry.
- [x] **Take checkpoint E, phase 2b's since phase 2 split.** Passed with 0.3.0 (R4, R7, R8, R9);
      the Console asked no foreground-service declaration for `dataSync` (2026-10-27,
      [`play-app-content.md`](play-app-content.md)). The one-pin update was read twice on 2026-11-01
      ([`phase-2b.md`](phase-2b.md) R10, R11); the owner's verdict, keeping the format, is under
      *After the closed test*.
- [x] **Take phase 1's phone readings before phase 2 builds on MapLibre.** Taken 2026-10-19: R1
      verdict 1, R8 verdict 3 (undecided until E), R9 after fixing a crash, R10's screen
      ([`phase-1.md`](phase-1.md) § 1).

## After the closed test

- [x] **The production-access application is in, with its answers recorded verbatim** in
      [`play-app-content.md`](play-app-content.md). Until it is granted the production track does not
      exist. The app this template was extracted from waited one day; that is one datapoint, not a
      promise. **If it comes back rejected, read the reason before changing any artifact.** Changing
      the build first leaves you arguing the reason against a different build.
- [x] **Decide the first production number.** release-please never jumps to `1.0.0` by itself (with
      the major at 0 even `feat!:` bumps the minor), so it takes a `Release-As: 1.0.0` footer
      ([`RELEASING.md`](RELEASING.md)), or a deliberate decision to stay on 0.x. In order: production
      access granted, *then* that version's release notes in every locale on an ordinary branch (never
      on release-please's own, which it force-pushes), *then* the AAB and the listing go up together.
      The owner chose 1.0.0 on 2026-12-08: the `Release-As: 1.0.0` footer and its notes went in
      together.

- [x] **Tell a pause from a stall in the frame log, before the next frame gate.** Done 2026-10-30;
      the rule is `frame-stats.py`'s, R3's reread is in [`phase-6c.md`](phase-6c.md).
- [x] **Weigh the position dot's redraws at rest against real use.** With the dot shown the map draws
      frames with the camera at rest; the figures are in R3's row of [`phase-6c.md`](phase-6c.md), and
      the 25 frames that remain with location revoked are unexplained. Provisional until real use,
      such as a hike with the dot shown on the owner's phone, shows what it costs the battery; if it
      matters, find what about the dot draws them (its animation, compass bearing updates, or the
      fixes it is fed) before changing anything; either way, tick it and record the verdict.
      Skipped by the owner on 2026-12-06, risk accepted: no outdoor readings before production. The
      dot's redraws stay as they are; their battery cost is unmeasured.
- [x] **Take R10 and R11's verdict on the map format.** Two releases that only move the pin, read
      through the internal track: 0.14.1 → 0.14.2 queued 361.7 MB 33 minutes after its upload,
      patching six Regions on the sixth request after five refused; 0.14.2 → 0.14.3 queued 562.8 MB
      2 hours after its upload, at the first request, and patched nothing. The unchanged relief,
      268 MB, came whole every time, as it did with every pack in a code-only update
      ([`phase-2b.md`](phase-2b.md) R10, R11). Still unread: whether a later request, or a second
      device's, gets patches for a pair Play first sent whole, and whether Play ever patches or skips
      the relief. § 1's verdict 3, decided with the owner on 2026-11-01: the format stays, and the
      relief, the largest pack and sent whole every time, keeps whole metres instead of tenths, 86 MB
      instead of 257 MB with no visible change (ADR-0009's 2026-11-01 amendment).
- [x] **Keep the Route sheet's figures row whole at font scale 2.0.** At 360 dp and 2.0 the row broke
      ("Riding time" one character per line) and pushed Follow off the screen. Seen on `pixel-api37`
      on 2026-12-01 during phase 7d's readings; older than 7d, which did not touch the sheet. The figures
      of the Route, Trail, Bike route and Outing sheets now wrap whole onto a second line, keeping at least
      12 dp between figures. Read on `pixel-api37` on 2026-12-05 at 360 dp: at 2.0 the Cycling Route's
      figures sit two by two, the walking time on a line of its own in Hiking, Follow one scroll down;
      the Bike route sheet puts "60.2 km · with gaps" on its own line, the Trail and Outing sheets fit
      one line. At 1.0 the four figures share one line, 17 dp apart; at 1.3 in Polish the time wraps
      and "Długość", "Podejścia" and "Zejścia" stand apart.
- [x] **Turn on the weekly CI run once the app is live on Play.** Add
      `schedule: [{cron: '47 1 * * 0'}]` under `on:` in `.github/workflows/ci.yml`. Until then
      edge-to-edge runs only from the Run workflow button. GitHub's schedule is best-effort, so a
      week with no run is not a green week: read the run list.
      Turned on 2026-12-09, the day after 1.0.0 went live on Play.
- [x] **Install 1.0.0 from Play on a phone and open it** ([`phase-n.md`](phase-n.md) R1): the app opens,
      the Region and relief packs arrive, the map draws. Read by the owner on 2026-12-09: downloaded
      from Play, opens and works; the relief pack was not checked on its own.

## Phase 6d — the map keeps up

- [x] **Read the camera on the emulator** ([`phase-6d.md`](phase-6d.md) R1–R3): while Recording it
      keeps up north up; course-up turns at a 90° corner and holds at a stop; a pan lets go and the
      camera comes back after 15 s and 25 m, not before; back from the home screen it jumps to the user.
      2026-11-29 on `pixel-api37` and `pixel-api36`: [`phase-6d.md`](phase-6d.md) R1–R3.
- [x] **Keep the dot's cone across a return to the foreground while Recording**
      ([`phase-6d.md`](phase-6d.md) R3): on `pixel-api37` the direction cone was missing for three
      fixes after the resume while the user was still moving, against § 3 (shown whenever the last
      20 m took under 60 s). Find why the Course, or the moving state, is dropped when the app comes
      back to the foreground mid-Recording, and fix it.
      2026-12-05: the map's fixes started over with its subscription; the Track's last minute now fills
      the gap (§ 2). On `pixel-api37` the cone shows from the return on: [`phase-6d.md`](phase-6d.md) R3.
- [x] **Read course-up and the pocket on a real hike** (R4): the map turns at corners and not on a
      straight path, and taking the phone out of the pocket shows the user. If it turns on wobble or
      too late at switchbacks, move the 20 m or the 15° in `ui/map/Course.kt`, nothing else.
      Skipped by the owner on 2026-12-06, risk accepted: no outdoor readings before production. Risk: on
      noisy GPS or at switchbacks the map may turn on wobble or late; the compass returns it to north
      up.
- [x] **Read full screen** (R5, checkpoint B) in Hiking, Following and Recording, with Back leaving it.
      2026-11-29 on `pixel-api37`: [`phase-6d.md`](phase-6d.md) R5.
- [x] **Give the map room in landscape** ([`phase-6d.md`](phase-6d.md) § 6): a rail for the tabs and
      a pane beside the map for the banners, the search, the sheets and the recording bar, from the
      window's size; portrait unchanged. Read 2026-12-05 on `pixel-api37` in Hiking and Cycling at
      font scale 1.0, 1.3 and 2.0 and at 640 × 360 dp: [`phase-6d.md`](phase-6d.md) R6.

## Phase 7d — following a ride

- [x] **Pick the junction card by eye** ([`phase-7d.md`](phase-7d.md) § 2): the cue card, its compact
      form and Hiking's card, picked by the owner on 2026-11-29.
- [x] **Read the screen kept on** (R1, checkpoint A) on an emulator with `dumpsys window`: on while
      Following and Recording in Cycling, off in Hiking, after Stop and with the switch off. Passed
      2026-11-30 on `pixel-api37`: [`phase-7d.md`](phase-7d.md) R1.
- [x] **Read Junctions on replayed Routes** (R2) and set § 3's thresholds by them. Read 2026-11-30;
      the bends over 45° with no card were checked against the network on 2026-12-05: degree-2 nodes
      or a point within one way, so no card is right. The thresholds stay as set from the replays, R6
      skipped by the owner on 2026-12-06: [`phase-7d.md`](phase-7d.md) R2.
- [x] **Read the voice offline on a real phone** (R3) with its offline Polish voice: airplane mode,
      each sentence in Polish, music heard ducked. Every sentence of § 4 passed on `pixel-api37` in
      English on 2026-12-01. Read on the owner's phone on 2026-12-06 in airplane mode with Wi-Fi off:
      nine Polish sentences spoken offline, music ducked under each. The replayed Routes had no
      coloured or sharp Junction, "then" pair or via point, so those four forms move to R6 below:
      [`phase-7d.md`](phase-7d.md) R3.
- [x] **Read a phone with no offline voice** (R4) on an emulator: the switch says so, "Install a voice"
      opens the system's settings, the card still works. Passed 2026-12-01 on `pixel-api37` in Polish:
      [`phase-7d.md`](phase-7d.md) R4; its live region is in the TalkBack item below.
- [x] **Read the card's accessibility** (R9) on an emulator: the sentence as one TalkBack node, font
      scale 2.0 with nothing clipped, the plate and stripe in light and dark. Passed 2026-11-30 on
      `pixel-api37`, its overlap with the Record button fixed. On 2026-12-01 at checkpoint D, at 360 dp
      and font scale 2.0 with Record's row higher on the screen, the compact card overlapped Record again
      by 4 px: owed in *Fix the compact card* below, [`phase-7d.md`](phase-7d.md) R9.
- [x] **Hear the rest of R9 with TalkBack on a phone**: the card's sentence spoken as one node and the
      swipe order (sentence, then the mute switch), and a black-marked Junction in the dark theme.
      On `pixel-api36` on 2026-12-05 the live region passed muted, off and unavailable (only the
      Junction's change is announced), and the mute switch read "Off, Mute voice directions, Switch",
      its icon readable in light and dark; TalkBack there ignored injected swipes, so the sentence and
      the order were read only from the tree: [`phase-7d.md`](phase-7d.md) R9.
      Skipped by the owner on 2026-12-09, risk accepted: the tree gives the sentence as one node
      before the mute switch, but TalkBack's spoken order and a black-marked Junction in the dark
      theme stay unheard.
- [x] **Read the voice with the screen off while Recording** (R5) on the test phone, then on the owner's
      phone with autostart read first; battery per hour at 2 s fixes. The emulator half passed on
      2026-12-01 (the hand-over at Record, Pause, Resume and Stop, the leg back, 2 s fixes, the Track's
      filter, the app swiped away); the card going while a leg back with no Junctions is followed is by
      design: [`phase-7d.md`](phase-7d.md) R5.
      Skipped by the owner on 2026-12-06, risk accepted. The test-phone half was not scripted: while
      Recording, Following reads the recording's own fixes, which the debug position override does not
      reach (found 2026-12-06, R3's row); a test GPS provider, as phase 6's R4 used, might, untried. The
      owner's-phone half needs a real ride: no outdoor readings before production. Risk: on HyperOS the
      voice with the screen off is unread, though the 2 h 13 min Hike of 2026-11-29 showed the recording
      itself survives, and Following in Cycling keeps the screen on; the battery per hour at 2 s fixes
      is unmeasured.
- [x] **Ride a Followed Route** (R6): calls before the turn at speed, no false Junctions, the leaving
      rule at riding speed. Change 40 m / 30 s only by this reading. In Polish, hear the four forms R3
      could not: a Bike route's colour, a via point, a sharp turn and a "then" pair.
      Skipped by the owner on 2026-12-06, risk accepted: no outdoor readings before production. The
      owner has no bike. Risk: on real GPS a call may come late, a Junction may be false, or the leaving
      rule may fire on a noisy stretch; 40 m / 30 s stay as set from replays, and the four Polish forms
      stay unheard.
- [x] **Ride descents with sharp-bend warnings on** (R7) and decide whether they stay off by default.
      Skipped by the owner on 2026-12-06, risk accepted: no outdoor readings before production. The
      owner has no bike, so sharp-bend warnings stay off by default.
- [x] **Fix the compact card at 360 dp and font scale 2.0**: the word ("Bend", the colour) shown without a
      scroll, the arrow in its row, no overlap with Record, the OpenStreetMap credit uncovered, the full-screen
      button usable and "Stop" unbroken while Recording. Found 2026-12-01; the Route sheet now folds to one
      line where the card cannot fit, read on the emulator 2026-12-02: [`phase-7d.md`](phase-7d.md) § 3, R9.
- [x] **Keep the card after Stop while "You've left the Route" shows.** Found 2026-12-01 gone until the
      next fix. Read again 2026-12-02: Stop keeps the card; a leg back with no Junctions empties it, as § 2
      says, and the owner kept that: [`phase-7d.md`](phase-7d.md) R5.
- [x] **Read whether a display size or density change freezes the app on a real phone** while Recording
      and Following. On the emulator, changing the density froze it (an ANR in MapLibre's surface resize).
      The owner's phone did not freeze on 2026-12-05: density 400, 560 and back, and a size change and
      back, each redrawn with no ANR, so the emulator's freeze did not reproduce on the owner's phone
      (API 36); its cause is unknown: [`phase-7d.md`](phase-7d.md) R9.
- [x] **Read the card on a real hike** (R8): Junctions where the signposts are, colours right.
      Skipped by the owner on 2026-12-06, risk accepted: no outdoor readings before production. Risk: a
      Junction's place or colour may differ from the signposts on the ground; the replays matched the
      network.

## Standing checks that never close

- [ ] **Every release: run the artifact checks on the built AAB**, not on the source.
      `aab-permissions.py` is the one that finds what a *dependency* merged into your manifest —
      a permission you never declared, or a `uses-feature` that quietly filters the app off devices.
- [ ] **Every release: read the release notes gate's output** rather than trusting it passed.
- [ ] **Every dependency bump: re-run `licensee`.** The build fails on an unallowed licence, which is
      the point — but the fix is two things, the allowlist *and* the bundled text.
- [ ] **Test the release-shaped build on a device.** A missing R8 keep rule does not crash; it makes
      a feature silently stop working.
