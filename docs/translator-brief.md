# Translator brief

Hand this to whoever translates the app — including yourself with a machine translator, which is a
legitimate first pass and never a last one.

**Sections 1 and 2 are yours to write** for this app. Everything from section 3 on is craft that
transfers between apps unchanged, and is the reason this file is worth having rather than a one-line
"please translate `strings.xml`".

Translate from **English only**, never from another translation: every interpretation the first
translator made gets compounded, silently.

## 1. What the app is, in one paragraph

Kozica is a free, ad-free Android map for walking and cycling in the Polish mountains — the Tatras,
the Beskids, the Sudetes, the Bieszczady — made by one person from OpenStreetMap data. It works with
no signal at all: every Region's map, the marked hiking Trails and the signed Bike routes arrive with
the app. The user plans a Route over the Trails (or the Bike routes), follows it with the map keeping
them in view, records a Hike or a Ride with its photos, and finds the mountain rescue numbers on the
Safety screen. Write for someone standing on a ridge with cold hands and a phone in airplane mode:
short, exact, never chatty.

## 2. The rules that outrank fluency

A fluent translation that breaks one of these is worse than a clumsy one that keeps it, because the
failure is invisible to everyone who cannot read the language.

1. **The app never calls anyone.** The Safety rows open the phone app with the number typed; the user
   places the call (`safety_dial_hint`, `safety_emergency_hint`, `safety_rescue_fallback_hint`). No
   string may say Kozica calls rescue, sends a position or alerts anyone. The services' names and the
   numbers are code, not strings.
2. **Without signal, the map works and a call or a page does not.** `safety_intro` says exactly that.
   Do not promise that anything online works offline, or that a call goes through.
3. **A Trail is marked; a Path is not.** In the Tatras only marked Trails may be walked, so no string
   may call an unmarked Path a Trail. Where your language uses one word for both on the ground, use
   the word for a *marked* hiking trail for Trail and a plain word for Path.
4. **A Trail is not a Bike route.** Hiking Trails and Bike routes stay two words, even where the signs
   in your language call both the same thing (Polish *szlak*). A Route in Hiking follows Trails only,
   in Cycling Bike routes only.
5. **A riding time is our estimate and says so.** Walking times follow the signposts' own rule; riding
   times do not, so they carry "≈" (`route_time_approximate`) and "<" (`route_time_under`). Keep both
   symbols, and never make an estimate sound exact.
6. **Experimental means experimental.** `settings_sharp_bends_hint` warns there will be warnings where
   there is no bend and silence at some that are. Do not soften it.
7. **Grades are the established scales.** "Demanding" in `route_demanding` is the SAC hiking scale's
   grade (*demanding mountain hiking*, T3): use your language's established name for it. The MTB
   scale's grades (S0–S5) are not translated.
8. **"© OpenStreetMap contributors"** is the licence's attribution: translate "contributors" with
   the wording OpenStreetMap itself uses in your language, and keep "OpenStreetMap" as it is.

## 3. Register

- **Source is British English** (*colours*, *licences*). Use your language's standard written form.
- **Second person, informal, as in every MaksForge app:** de *du*, fr *tu*, it *tu*, es *tú*, pt-BR
  *você*, cs *ty*, uk *ти*, pl *ty*. Hold it across every string.
- **The app is "Kozica" in sentences**, never "we". The developer speaks as "I" only in
  `settings_language_report_hint` and the shared Help and feedback rows.
- **Sentence case** for buttons, titles and labels. Not Title Case, and not ALL CAPS.
- **Plain and calm.** No exclamation marks and no emoji.
- Use your language's own quotation marks: German „ “, French « », Polish „ ”, Czech „ “,
  Ukrainian « », Italian and Spanish « », Portuguese “ ”.
- **Place names stay as OpenStreetMap writes them** (Zawrat, Kasprowy Wierch, Morskie Oko). The
  Regions' names are `translatable="false"` for that reason.

## 4. Do not translate

Three kinds of string, marked `translatable="false"` in `strings.xml` so lint and the gate leave
them alone. If you find yourself wanting to translate one, that is worth a conversation rather than
an edit.

- **The app's own name.**
- **Language names in the switcher.** They are **endonyms** — each language named *in its own
  language*, in every locale — so someone who has landed in a language they cannot read can find
  their way out by a name they recognise. `settings_language_english` reads "English" in every file.
- **Brand names, and anything with a legal identity.** A product name that is the same in every
  market stays the same; translating it invents a different product.

### Things that look untranslatable and are not

- **Unit symbols.** SI symbols look invariant and are not: spacing, the decimal separator, and
  sometimes the symbol itself change by locale. Keep them in resources.
- **Numbers inside sentences.** Grouping and decimal separators are locale-specific. Never build a
  number into a string by hand.
- **Dates and times.** Format them through the platform, never by concatenating a resource.
- **Sample and debug data.** Not resources at all — they live in `src/debug/` and never ship.

## 5. Vocabulary

Keep a table here of **every English word that appears more than once**, with the target word for
each context. This is the single highest-value section of the file.

The trap it exists for: **one English word is often several target words.** English *Normal* covers
six different nouns in six different genders; a translator working string-by-string will produce a
different form each time, all of them defensible, and the app will look sloppy in a way no test
catches. Likewise *Name*: a person's given name and an organisation's name are different words in
most languages.

The domain words come from [`CONTEXT.md`](../CONTEXT.md): read its tables first. Each concept is
one word in every string it appears in; the Polish column there shows how one language settled them.

| English | Resource ids | Why they differ | Example |
| --- | --- | --- | --- |
| Trail | `trail_*`, `search_*`, `route_*` | A *marked hiking* trail; never a Path, a Bike route or a Route | "Red Trail" |
| Path | `place_*`, map legend | Any footway, marked or not | — |
| Route | `route_*`, `routes_*`, `following_*` | What the user plans; not a Trail and not a Track | "Save route" |
| Track | `hike_*`, `outing_*` | The line a recorded Hike or Ride leaves | — |
| Bike route / MTB route | `bike_route_*`, `mtb_route_*`, `filter_*` | Signed cycling routes; "Bike routes" alone means both kinds | "Blue Bike route" |
| Hut / Shelter | `place_hut`, `place_shelter` | A staffed mountain hut vs an unstaffed roof | — |
| Hike / Ride / Outing | `hike_*`, `ride_*`, `outing_*` | One recorded outing on foot / on a Bike / either | — |
| Following | `following_*` | Walking or riding a Route with the map keeping you in view | "Follow", "Stop" |
| Junction | `junction_*` | Where the Route turns at a meeting of three or more ways | — |
| Region | `region_*`, `regions_*` | A group of mountain ranges the map comes in | — |
| Start / End / Add | `route_start`, `route_end`, `route_add` | The first point, the last point, and the button that appends a point | — |
| Red, Blue, Green, Yellow, Black, Marked | `trail_colour_*` | Each goes into the Trail titles **and** the Bike route and MTB route titles: if your nouns for Trail and Bike route differ in gender, the adjective cannot agree with both — rephrase the titles (`trail_with_ends`, `trail_colour_only`, `bike_route_colour_only`, …) so it need not | "Red Trail" |

Words that genuinely *are* one word everywhere — *Settings*, *Close*, *Edit*, *Delete* — belong in
the same table with a note saying so, otherwise someone will vary them for variety.

## 6. Traps

### 6.1 A substituted fragment has to fit its sentence

English composes freely because it barely inflects. `"in the last %1$s"` with `"30 days"` works;
the same substitution in an inflecting language needs the fragment in the right case, and the case
depends on the host sentence.

**Pre-inflect the fragment for its host, and say in a comment which host it belongs to.** If one
fragment is used by two hosts that need different cases, it needs to become two resources — that is a
code change, and it is cheaper to find now than after the translation.

### 6.2 The app knows nobody's gender

Not the user's, not the subject's, not any third party's. English hides this behind *they* and *you*.
Most other languages do not, and a translator forced to choose will pick one, producing copy that is
wrong for half the users and reads as an apology to the rest.

**Every string with a human doing something in it needs checking**, and the fix is usually to rewrite
the *English* into a form that does not need a gender — a noun phrase instead of a verb with a
subject. That is a change to the base language, made once, rather than a workaround in eight files.

### 6.3 Names the app cannot touch

Anything the user typed — a name, a label, a note — is substituted verbatim into a sentence. It
cannot be inflected, so the sentence has to be built so that it does not need to be. Watch for
possessives and for any preposition that would govern a case.

### 6.4 Plurals

**A count-dependent string is a `<plurals>`, never string concatenation, and never `if (n == 1)`.**

Which categories a language uses is **CLDR's** decision, not the translator's. English has `one` and
`other`; Polish has `one`, `few`, `many` and `other`; Arabic has six. Supplying only the English pair
in a language that needs four is a silently wrong app — `TranslationTest` fails the build on it,
which is the whole reason that test exists.

`%d` is not always the right placeholder either: some categories in some languages read better
without the number, and `quantity="one"` in Polish means *exactly* one, not "the singular".

### 6.5 Format arguments

- **Positional (`%1$s`), never bare (`%s`), whenever there is more than one.** Word order changes; a
  translator must be able to reorder the arguments, and bare placeholders make that impossible.
- **The same arguments must appear in every locale.** A missing one crashes at format time, on a
  screen you did not test in that language. `TranslationTest` checks this continuously.
- **A literal `%` must be escaped as `%%`.**

## 7. What happens to your draft

1. It goes into `res/values-<tag>/strings.xml`, or — while it is still a draft — into
   `translations/<tag>/` one directory up, which is staged and reported but **never shipped**.
2. `TranslationTest` checks it mechanically: format arguments, plural categories, orphans,
   untranslatable resources, array lengths. This runs on every build.
3. `scripts/translation-gate.py` checks it is *complete*, and that nothing has gone **stale** — the
   English changed and the translation did not. A stale translation is invisible to every other
   check: it parses, it carries its arguments, and it says something the app no longer means.
4. The language is offered to users only when its tag is added to `res/xml/locales_config.xml` and
   `AppLanguage`. Until then it exists and reaches nobody, which is the correct state for a draft.

## 8. What a language ships on

**An audit against §2, a look at it on a device, and a route back — a native speaker's read-through
when you can get one, but not as the gate.** The first app built from this template promised a
native read-through per language and shipped nine languages; seven reviewers never materialised, and
the promise had one outcome — mechanically green drafts sitting unshipped while they rotted against
every English string added after them. A read-through was doing two jobs. *Fluency* needs a native
speaker; the rules that outrank fluency (§2) are a bounded checklist answerable from this brief and
the string. So the second half is the gate, and the first half gets a channel after shipping.

Before a language goes into `locales_config.xml`:

- **Every string that §2 governs is read against §2**, in that language. Nothing softened, sharpened
  or promised beyond what the app can know.
- **The §5 table is checked for consistency**, because a term translated two ways is the failure that
  makes an app look sloppy in a way no test catches.
- **Every string that names another — a button, a section header — uses that string's exact word.**
  Both halves read fluently on their own, so only the pairing is wrong. Once a pairing is found, add it
  to `quotedPairs` in `TranslationTest`, which holds it in every locale from then on.
- **It is compiled, installed and looked at.** A staged draft has never met `aapt2`: clipped labels and
  lint's plural warnings are invisible until it does, and neither needs a native speaker to see.

After it ships, a way to report a bad string is how fluency findings arrive, as ordinary bug
reports. **That route is already wired**: *Settings → Language → Something read wrong?* opens a mail
tagged `#language` with the resolved locale already in it (`ui/support/SupportHandoff.kt`), which is
the one fact such a report cannot do without and the one nobody should have to type. It sits beside
the picker rather than on the Support screen because that is where somebody is standing the moment a
translation reads wrong. **What a report must not do is talk
the app back across §2**: the reporter has the fluency, and this file has the reasoning.

If this is not your policy, replace this section *and* say so in ADR-0004 — `translation-gate.py`
cites it as the thing no script stands in for.
