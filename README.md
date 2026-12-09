# Kozica

Kozica is an offline hiking and cycling map of the Polish mountains, from the Karkonosze to the
Bieszczady and across the Czech and Slovak borders, with every marked trail and signed bike route
drawn in its signposts' colour. Plan a route, follow it, record a hike or a ride, and look back at
it, all without signal. It is on [Google Play](https://play.google.com/store/apps/details?id=io.github.srednimax.kozica).

The app has no permission to use the internet and never opens a network connection. Free, no
ads, no account.

## Status

Live on [Google Play](https://play.google.com/store/apps/details?id=io.github.srednimax.kozica) since 1.0.0 on 2026-12-08; each release also goes to the internal and closed testing tracks.

## Contributing

Kozica is source-available, not open source: read it, verify it, file issues. Pull requests are not
accepted — see [LICENSE](LICENSE).

## Build

```bash
./gradlew assembleDebug          # build
./gradlew installDebug           # build + install on the connected phone
./gradlew test                   # JVM unit tests
./gradlew connectedAndroidTest   # instrumented tests — needs a device
./gradlew spotlessApply          # format (the CI gate is spotlessCheck)
python3 scripts/project.py       # what the toolchain thinks this app is called
```

Commit subjects are [Conventional Commits](https://www.conventionalcommits.org); release-please
derives the version and `CHANGELOG.md` from them. See [docs/RELEASING.md](docs/RELEASING.md).
