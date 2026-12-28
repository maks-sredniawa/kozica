# Changelog

## [1.3.0](https://github.com/maks-sredniawa/kozica/compare/v1.2.2...v1.3.0) (2026-12-28)


### Features

* choose what the map shows with a Map layers sheet: full, calm or plain, and a switch for each layer ([824d679](https://github.com/maks-sredniawa/kozica/commit/824d6799d9fff3eef10c3f7a643948d2a32590ed))


### Bug Fixes

* close the layers sheet when a map tap or a search finds what is already selected ([5e748a7](https://github.com/maks-sredniawa/kozica/commit/5e748a7836e4d97f918ce849e751156826153aae))
* keep the map's buttons clear of the layers button on a small screen ([4b30682](https://github.com/maks-sredniawa/kozica/commit/4b306823a759c8042e17fee7acf869e342dc5b8e))
* refresh the map data to OpenStreetMap as of 26 December 2026 ([7570cdc](https://github.com/maks-sredniawa/kozica/commit/7570cdc1d8c9872f18ec8cd5b0e5f8752e222f5a))
* return focus to the layers button when its sheet closes, and tell TalkBack the button's state, the sheet and the presets ([956dddf](https://github.com/maks-sredniawa/kozica/commit/956dddf6109651289aa709dc9d495f05e5e9cd8a))

## [1.2.2](https://github.com/maks-sredniawa/kozica/compare/v1.2.1...v1.2.2) (2026-12-12)


### Bug Fixes

* refresh the map data to OpenStreetMap as of 11 December 2026 ([aafc1ac](https://github.com/maks-sredniawa/kozica/commit/aafc1ac862d7ddbffb45995f27bfbe0f94feeaca))

## [1.2.1](https://github.com/maks-sredniawa/kozica/compare/v1.2.0...v1.2.1) (2026-12-12)


### Bug Fixes

* keep the Credits helpers heading in release builds, and check the bundle's strings as the template does ([effe171](https://github.com/maks-sredniawa/kozica/commit/effe171b58e81699ea4677795a9c2d0383df98ba))

## [1.2.0](https://github.com/maks-sredniawa/kozica/compare/v1.1.0...v1.2.0) (2026-12-12)


### Features

* speak Czech, German, Spanish, French, Italian, Brazilian Portuguese and Ukrainian ([4338882](https://github.com/maks-sredniawa/kozica/commit/433888207ab7974d8617bb0c858b23e8e0613443))
* swipe the Route sheet up or down to show or hide its details ([50c8f54](https://github.com/maks-sredniawa/kozica/commit/50c8f5449593ce5e9a4aaf8d90371d85d63896d6))


### Bug Fixes

* give Brazilian Portuguese its own voice and keep every shared:support header ([d85c90d](https://github.com/maks-sredniawa/kozica/commit/d85c90d65a81abe73faab874d26de6c71df7ffe1))
* let a swipe that changes nothing on the Route sheet scroll on ([11aec9b](https://github.com/maks-sredniawa/kozica/commit/11aec9b0a2ab576931d867ac043b94069889da73))
* wrap the Settings chip rows so every language can be picked on a narrow phone ([51de5a8](https://github.com/maks-sredniawa/kozica/commit/51de5a835888d35ae0fb593aa8f002c25c49e2eb))

## [1.1.0](https://github.com/maks-sredniawa/kozica/compare/v1.0.0...v1.1.0) (2026-12-12)


### Features

* tap a place's label on the map to add it to the Route, and name the button Add ([81ce7d2](https://github.com/maks-sredniawa/kozica/commit/81ce7d2422fdf84fed505420720dd56a260ee243))


### Bug Fixes

* announce the offered place to TalkBack, assert a search pick centres it, and drop two restating KDocs ([1d51201](https://github.com/maks-sredniawa/kozica/commit/1d51201fb1aebcfd50d1e86844a6794657f77224))
* centre a searched place again after a tapped label was offered ([30bf0ff](https://github.com/maks-sredniawa/kozica/commit/30bf0ffd6068dfbe0fc19ce15ce9373384b6e269))

## [1.0.0](https://github.com/maks-sredniawa/kozica/compare/v0.29.1...v1.0.0) (2026-12-08)


### Documentation

* write 1.0.0's release notes for the first public release ([f799a7d](https://github.com/maks-sredniawa/kozica/commit/f799a7d262bb3b49377c416ede314985409e9911))

## [0.29.1](https://github.com/maks-sredniawa/kozica/compare/v0.29.0...v0.29.1) (2026-12-06)


### Bug Fixes

* drop 0.29.0's duplicated notes and name the banner's height ([3eea0d7](https://github.com/maks-sredniawa/kozica/commit/3eea0d72e1617e009015ba87fc49ede4846ff3ef))
* keep the side pane's off-Route banner whole where it fits ([fcb86d7](https://github.com/maks-sredniawa/kozica/commit/fcb86d73bb74c9fc14cfe747b9501145eb5f529f))

## [0.29.0](https://github.com/maks-sredniawa/kozica/compare/v0.28.1...v0.29.0) (2026-12-05)


### Features

* give the map room in landscape with a rail and a side pane ([ca7fb7e](https://github.com/maks-sredniawa/kozica/commit/ca7fb7e17906ae900331df68f1439969dc2288ef))


### Bug Fixes

* keep the map column's controls apart in the side pane ([b09f650](https://github.com/maks-sredniawa/kozica/commit/b09f650a84aaac083d9ce1fe6a41e4f43f34b3d5))
* wrap the side pane's recording bar instead of ellipsising its measures ([18dbb4d](https://github.com/maks-sredniawa/kozica/commit/18dbb4da7279eaca5a78eaeec069893c4c32c96a))

## [0.28.1](https://github.com/maks-sredniawa/kozica/compare/v0.28.0...v0.28.1) (2026-12-05)


### Bug Fixes

* fold the Route sheet where the compact Junction card cannot fit ([0b66f24](https://github.com/maks-sredniawa/kozica/commit/0b66f2436c1b0f2084153fd7d999c60368ccb2da))
* keep a gap between figures before the row wraps ([ac1bbde](https://github.com/maks-sredniawa/kozica/commit/ac1bbde5b3f387e2d6f5d02468aab933083606cd))
* keep the dot's cone when the map returns to the foreground mid-Recording ([0092053](https://github.com/maks-sredniawa/kozica/commit/00920538025505a21b9e93ed785e0ff1e32a891c))
* let four figures share a line at 360 dp with a 12 dp gap ([e011994](https://github.com/maks-sredniawa/kozica/commit/e0119949e78570ef78daa7004aa5e23cbcc126bb))
* make each Settings switch one labelled switch to TalkBack ([eb3edba](https://github.com/maks-sredniawa/kozica/commit/eb3edba6094e25bd2900cc19f3e47812fa6d37b0))
* measure the search row with its padding for the Route sheet's fold ([3e530e3](https://github.com/maks-sredniawa/kozica/commit/3e530e3aacf36a7e49a94c1b38f4c1d8e51d1e0f))
* wrap the sheets' figures onto a second line where they cannot fit ([7153d7b](https://github.com/maks-sredniawa/kozica/commit/7153d7b0ba5a253b0807c8c1383c179852870769))

## [0.28.0](https://github.com/maks-sredniawa/kozica/compare/v0.27.0...v0.28.0) (2026-12-01)


### Features

* warn of sharp bends on descents, experimental and off by default ([a605676](https://github.com/maks-sredniawa/kozica/commit/a6056761ca87fb577780ce282e8d82e5718b6222))

## [0.27.0](https://github.com/maks-sredniawa/kozica/compare/v0.26.0...v0.27.0) (2026-12-01)


### Features

* keep Following and the voice in the recording service with the screen off ([2f62f22](https://github.com/maks-sredniawa/kozica/commit/2f62f228a1d031d3ab10d06bfac2f6641cf77428))


### Bug Fixes

* forget the recording's last fix on Pause, so a leg back never plans from the paused spot ([40e7460](https://github.com/maks-sredniawa/kozica/commit/40e7460f65b445acfadc58726b28c7f623c000bc))
* let a Following the recording ended go instead of resuming its stored Route ([aa657ca](https://github.com/maks-sredniawa/kozica/commit/aa657cacf89e073f9c86988a2d9924ba795f3c1f))

## [0.26.0](https://github.com/maks-sredniawa/kozica/compare/v0.25.0...v0.26.0) (2026-12-01)


### Features

* speak the next Junction while following a Route in Cycling ([9313a82](https://github.com/maks-sredniawa/kozica/commit/9313a821803b8ba7f97e0a2a8949dc5f273f6f59))


### Bug Fixes

* share the Junction sentence between card and voice, make the mute a switch, and let a dead engine go ([cc4de4f](https://github.com/maks-sredniawa/kozica/commit/cc4de4f9d78e57112f9a94395d731f745d28aa38))

## [0.25.0](https://github.com/maks-sredniawa/kozica/compare/v0.24.1...v0.25.0) (2026-11-30)


### Features

* show the next Junction while Following and keep the screen on while riding ([01a1452](https://github.com/maks-sredniawa/kozica/commit/01a1452f32066e224c7c6e497500059f38e7a5fc))


### Bug Fixes

* bound the junction card above the full-screen button too, and never under one compact row ([51f89e0](https://github.com/maks-sredniawa/kozica/commit/51f89e026f1ae81e0885655b878a8c4ff9623fdf))
* keep the junction card above the Record button's row ([c73f741](https://github.com/maks-sredniawa/kozica/commit/c73f741c485c446b22d34d4a2c60dbededcf7d99))
* treat going on into the next Section of the same whole as staying on the route ([88e8d0f](https://github.com/maks-sredniawa/kozica/commit/88e8d0f48d0dfee6504b9908d24f6814c5fd1566))
* wrap the junction card's colour word and size its compact probe by the tallest word ([69dcf36](https://github.com/maks-sredniawa/kozica/commit/69dcf36aebf0de3bb1c91bd459038e71fd78d08e))

## [0.24.1](https://github.com/maks-sredniawa/kozica/compare/v0.24.0...v0.24.1) (2026-11-29)


### Bug Fixes

* label the Trail and Bike route sheets' planning bar for TalkBack ([8a4ed53](https://github.com/maks-sredniawa/kozica/commit/8a4ed53f167d4ef3090f8db7dfb03d477200eed6))

## [0.24.0](https://github.com/maks-sredniawa/kozica/compare/v0.23.0...v0.24.0) (2026-11-29)


### Features

* let the map take the whole screen ([29678db](https://github.com/maks-sredniawa/kozica/commit/29678dbcf37470169905f377cf603e165fa72c8b))


### Bug Fixes

* show the leg back on the full-screen line and keep the photos banner clear of the navigation bar ([153dbfb](https://github.com/maks-sredniawa/kozica/commit/153dbfb5d55a4a7b50a35e8c12f1b12d963a0ab5))

## [0.23.0](https://github.com/maks-sredniawa/kozica/compare/v0.22.2...v0.23.0) (2026-11-29)


### Features

* keep the map on the user while recording, with course-up on the position button ([e21c73e](https://github.com/maks-sredniawa/kozica/commit/e21c73e50525f3205fdefb65e1f91c1bae77d439))


### Bug Fixes

* draw the Course arrow in the compass render mode so the accuracy circle stays ([3209eee](https://github.com/maks-sredniawa/kozica/commit/3209eeea8e6266460874320efbe9e20656e0eaf4))
* start the Course over after a gap and keep its fixes bounded ([ac40fb0](https://github.com/maks-sredniawa/kozica/commit/ac40fb045ae4255d93ca8e84c3cf6027e4142e54))

## [0.22.2](https://github.com/maks-sredniawa/kozica/compare/v0.22.1...v0.22.2) (2026-11-29)


### Bug Fixes

* arm or cancel auto-resume at once when its switch flips during a pause ([1ac89dd](https://github.com/maks-sredniawa/kozica/commit/1ac89dd795b0ce929da0c0bb72cf0f4c49732f2f))
* tell a paused recording to tap Resume when auto-resume is off ([1b520a2](https://github.com/maks-sredniawa/kozica/commit/1b520a2fcd93d714542f35586b6532b11181c6eb))

## [0.22.1](https://github.com/maks-sredniawa/kozica/compare/v0.22.0...v0.22.1) (2026-11-29)


### Bug Fixes

* leave auto-resume off until the user turns it on ([f64ae09](https://github.com/maks-sredniawa/kozica/commit/f64ae093deb7d9097bfb5e18fd528d73b575a9c6))

## [0.22.0](https://github.com/maks-sredniawa/kozica/compare/v0.21.0...v0.22.0) (2026-11-29)


### Features

* cut the owner's downhill bike into a taller crag as every build's mark ([f058794](https://github.com/maks-sredniawa/kozica/commit/f0587941a81975b8ec94162603b230debd9c4395))
* draw the current Mode's Bike routes or Trails above the other's ([6e4001c](https://github.com/maks-sredniawa/kozica/commit/6e4001cfeecb7292c15d03012466e036b2d404bc))
* make the chamois on the bike every build's mark ([541438d](https://github.com/maks-sredniawa/kozica/commit/541438de869c0b780c1816966dbe3cadaba56f22))
* open Cycling to every build, with one filter chip and Outing-named asks ([cd1ed62](https://github.com/maks-sredniawa/kozica/commit/cd1ed6278dd0d4b6812f660d1dbe4ff53fed3f9b))
* show riding times at the current Bike's Pace, with its line and Bike chip on the Route sheet ([0904bff](https://github.com/maks-sredniawa/kozica/commit/0904bffa86da7f98f3dbbe5ba05133818cbdecb2))
* time a Ride by the Bike routes it rode and learn a Pace per Bike and kind ([cf60435](https://github.com/maks-sredniawa/kozica/commit/cf604355bfe5de59228e64a5d41d5978e8990a55))


### Bug Fixes

* frame camera fits in the map actually left on a short screen ([c202ece](https://github.com/maks-sredniawa/kozica/commit/c202ece59bd07b4a214f588ec07f86730c13fe8b))
* give the other Mode's search row a button role for TalkBack ([f583199](https://github.com/maks-sredniawa/kozica/commit/f58319930b79cb75794116467a5935b42123cc5c))
* read a chip's or Record's name once to TalkBack, not its label after it ([f80e390](https://github.com/maks-sredniawa/kozica/commit/f80e3906e5da29f7ce57d871958192b053a4faf9))

## [0.21.0](https://github.com/maks-sredniawa/kozica/compare/v0.20.0...v0.21.0) (2026-11-28)


### Features

* keep Bikes in schema 5 and add My bikes, behind the Cycling seam ([fd91cf0](https://github.com/maks-sredniawa/kozica/commit/fd91cf00fe3b5dc275baa19269117d014b301273))
* make a Bike added while none is current the current one, and back up Bikes' photos ahead of thumbnails ([a375011](https://github.com/maks-sredniawa/kozica/commit/a375011f694ed22e00e4ec78d3974916deea7cff))
* record Rides on the current Bike, tell them from Hikes in Outings and make one the other, behind the Cycling seam ([25ecf01](https://github.com/maks-sredniawa/kozica/commit/25ecf01ef28f2e204575789cde82b69997fb59ae))


### Bug Fixes

* ask before removing a Bike's photo, as a Hike's Delete photo does ([fd62197](https://github.com/maks-sredniawa/kozica/commit/fd6219750d33ee986da8216e071f92f0c581886c))
* name the Record button by what it records and the Bike chip by what it picks, for screen readers ([afb5aec](https://github.com/maks-sredniawa/kozica/commit/afb5aecf4330143d3404399084e6fa62eeab8e3f))
* read a current Bike id with no Bike as no Bike, and bind the Rides' mode in BikeDao ([d6bfc03](https://github.com/maks-sredniawa/kozica/commit/d6bfc03e2efed3d3c01b373090803a8944a48483))

## [0.20.0](https://github.com/maks-sredniawa/kozica/compare/v0.19.0...v0.20.0) (2026-11-13)


### Features

* label a changed saved Route's Save button Save changes ([4f7fdf9](https://github.com/maks-sredniawa/kozica/commit/4f7fdf9815a117e17103814455ef979657876fd8))
* let Back close a Route, with Undo for a few seconds, rather than leave the app ([75f7b85](https://github.com/maks-sredniawa/kozica/commit/75f7b8585e53b50a0cafd458a80f05ca55234d63))


### Bug Fixes

* let the Route's Undo expire on its own, follow the system's action time and be announced ([113621c](https://github.com/maks-sredniawa/kozica/commit/113621c85bb6a9675edcf23e10b66dcd8329f093))
* show a ride under 5 minutes as &lt; 5 min rather than ≈ 5 min ([575e8fd](https://github.com/maks-sredniawa/kozica/commit/575e8fd136f558a91c0e8dd9b03be9a6411f93d6))

## [0.19.0](https://github.com/maks-sredniawa/kozica/compare/v0.18.1...v0.19.0) (2026-11-13)


### Features

* let search find a Bike route by its number ([ee09057](https://github.com/maks-sredniawa/kozica/commit/ee09057a115bb03990cb111a3fd04ef393252355))
* **support:** adopt the shared Help and feedback from android-starter ([c080814](https://github.com/maks-sredniawa/kozica/commit/c08081491a3eb642aea6480a5a4d547b97f28ba9))
* **support:** link licence terms and show licence names on Credits ([a7ef332](https://github.com/maks-sredniawa/kozica/commit/a7ef332daba67cc734331285fa8544fddfa11e91))
* **support:** open Credits with the people who made the app, from android-starter's latest shared module ([852749a](https://github.com/maks-sredniawa/kozica/commit/852749a7485f6662597ca45d2edaca0453a8bf4f))


### Bug Fixes

* count the climbs of part of an edge walked backward in the edge's own order, as the build does ([8d44ca8](https://github.com/maks-sredniawa/kozica/commit/8d44ca85404be429707b2269100dfc74e5fc2f96))
* leave out a ref-only Bike route's number under its search title, which already shows it ([8d5f03f](https://github.com/maks-sredniawa/kozica/commit/8d5f03f6c29b48bb6da221075992466d0b9d1f38))
* leave out a widened loop a rider may take neither way round, as before, rather than break the walk there ([b33eaf9](https://github.com/maks-sredniawa/kozica/commit/b33eaf98e15d5c88709cfc1207a68583c416b786))
* let Reverse on a Route along a Bike route ride its back walk from where it starts ([d8c5e47](https://github.com/maks-sredniawa/kozica/commit/d8c5e4747a8fd0d5c2872bc433d8d1661075d241))
* ride a loop a Bike route's walk takes against the rider round the other way, and widen a run up to 250 m ([7ec27fb](https://github.com/maks-sredniawa/kozica/commit/7ec27fb2574796533c73d00e0811522b74baf98b))
* **support:** say when the language report finds no mail app, and keep the licence screen safe ([d9f350c](https://github.com/maks-sredniawa/kozica/commit/d9f350c17f821ec2a73cf9602c8f2ccfe922bf33))
* **support:** say when the map-data offer row finds no browser ([324a5df](https://github.com/maks-sredniawa/kozica/commit/324a5df2b2d2a18b948619ea3abfd7cc8716822d))

## [0.18.1](https://github.com/maks-sredniawa/kozica/compare/v0.18.0...v0.18.1) (2026-11-13)


### Bug Fixes

* let a Mode tap leave the stored chip to land, and test a chip read late ([154689e](https://github.com/maks-sredniawa/kozica/commit/154689ef06ff9e4bbbf50da0cc0ba9596f623e10))
* store the map's chip beside its Mode, so a closed app opens under it ([037f06c](https://github.com/maks-sredniawa/kozica/commit/037f06c607e4ca22be6d7c1db8519793e8c420cf))

## [0.18.0](https://github.com/maks-sredniawa/kozica/compare/v0.17.0...v0.18.0) (2026-11-12)


### Features

* give a Bike route a walk each way it is ridden, each keeping to the rider direction ([7bf63bb](https://github.com/maks-sredniawa/kozica/commit/7bf63bb5f49c3e3b95aee2f98e4e6bbee57d3cb6))
* hold a Route along a Bike route on its there walk, and its Reverse on the back walk ([39d3502](https://github.com/maks-sredniawa/kozica/commit/39d35023283013b1a015763c8bd1ef46e1992705))


### Bug Fixes

* give an empty walk no points, and test a gap in the back walk alone ([529a9ab](https://github.com/maks-sredniawa/kozica/commit/529a9ab8fe3eac225f79db85dcc57a14935d7dad))

## [0.17.0](https://github.com/maks-sredniawa/kozica/compare/v0.16.0...v0.17.0) (2026-11-12)


### Features

* a saved Route keeps its Mode and chip, and opens and replans in them ([0cd47c1](https://github.com/maks-sredniawa/kozica/commit/0cd47c185b5febd27a3c88e4ce419e5273844994))
* cut only a Bike route's edges by surface class, so the Hiking network keeps 7a's edges ([e118dc5](https://github.com/maks-sredniawa/kozica/commit/e118dc556e3b8fce985eb32648638bb38331e9ff))
* follow a ride with no time yet, its window reaching as far as the rule rides ([3303b76](https://github.com/maks-sredniawa/kozica/commit/3303b760a081eb25d90d678cf95c5c38342c7733))
* give the network each edge's surface, Bike route kinds, rider direction per kind and riding seconds, at a fresh pin ([6312a2f](https://github.com/maks-sredniawa/kozica/commit/6312a2f8563f4917e8d35a29188d536ef6470c0e))
* plan a ride over the Bike routes the chips allow, by riding seconds and never against a one-way line ([cb348a3](https://github.com/maks-sredniawa/kozica/commit/cb348a33b5c41231f1fbf9191786427c1c1ffe59))
* plan a Route along a Bike route under its own kind, and export its walk as GPX ([2b4bed5](https://github.com/maks-sredniawa/kozica/commit/2b4bed53d3c0f8117d274ff44bf3f6e3e4c3cdba))
* read a Bike route relation's own oneway as the direction it is ridden in ([d9fbc69](https://github.com/maks-sredniawa/kozica/commit/d9fbc69f9ca64d363950f45b0df866ae8e9667e7))
* show the riding time on the Route sheet and in Following ([522512e](https://github.com/maks-sredniawa/kozica/commit/522512e4b3cdf27efc4a27445d1f24c885a857e5))


### Bug Fixes

* bound Cycling's heuristic by the fastest flat or descent cap ([315d38e](https://github.com/maks-sredniawa/kozica/commit/315d38e326f5668054a2a669931beded8cc8bc12))
* hide the other Mode's search hint while Following ([1e618ce](https://github.com/maks-sredniawa/kozica/commit/1e618ce3508bc226bd71c564521d9155cbe80697))
* let a chip picked during a Route along a Bike route win over it ([04da7a4](https://github.com/maks-sredniawa/kozica/commit/04da7a4dbb25e9833cc9fd4d6c810e993ceefc52))
* say the surface class cuts a Trail's edge shared with a Bike route, and test it ([c817ad1](https://github.com/maks-sredniawa/kozica/commit/c817ad102cc54331fe3aa6dc1976fb4dd570c4e5))
* start riding-time.py's fit and its starting report from § 2's constants ([7c4f293](https://github.com/maks-sredniawa/kozica/commit/7c4f29355b8a3465a17286d15b3a03f5453d0a96))

## [0.16.0](https://github.com/maks-sredniawa/kozica/compare/v0.15.0...v0.16.0) (2026-11-10)


### Features

* draw the Bike routes on the map, with a developer-only switch to Cycling ([4d234f1](https://github.com/maks-sredniawa/kozica/commit/4d234f13a4cf9688127a943a7fd1d27658d5c1cc))
* give the debug build's mark wheels under its crag ([2b64b16](https://github.com/maks-sredniawa/kozica/commit/2b64b16d245d4f3fc5f8f0859ca42892e9286d72))
* search Bike routes in Cycling, with a row offering the other Mode's matches ([503757a](https://github.com/maks-sredniawa/kozica/commit/503757a5af581522266e23f6fcbba3b01cf11683))
* tap a Bike route in Cycling for its highlight and its sheet ([da22159](https://github.com/maks-sredniawa/kozica/commit/da22159d76a7192a59eac5aaad56c95a4b72c579))


### Bug Fixes

* a Bike route layer with no filter of its own stays without one between chips ([5f7c7c5](https://github.com/maks-sredniawa/kozica/commit/5f7c7c5f1332a59fb646ec42185dad58ab22dfcc))
* draw the Bike routes beneath the Trails, which is all a release user sees until 7c ([0be7b08](https://github.com/maks-sredniawa/kozica/commit/0be7b0861dc97aefd4f146454de637f03937e9b9))
* draw the MTB plate's rough ground in white on the black bar ([bbfe3ee](https://github.com/maks-sredniawa/kozica/commit/bbfe3ee9aa3f7e2db5c0eccf5ec4b9f1bfe7dccb))
* draw the plates' bicycle in the Trails' black, not a new literal ([0ee227b](https://github.com/maks-sredniawa/kozica/commit/0ee227b10bb05ef23d732cd4186b5cb6aaf283ab))
* drop the KDocs that only restate their signatures ([7d6883c](https://github.com/maks-sredniawa/kozica/commit/7d6883cbc4d1de64f9faabdb6a7468d0edbddd82))
* fit a Hike opened again while it is already on the map ([8b0e960](https://github.com/maks-sredniawa/kozica/commit/8b0e960b91eb9f7dc999bea000cb9e9372af09a3))
* fit a route picked from search once the keyboard has closed ([a563b54](https://github.com/maks-sredniawa/kozica/commit/a563b543044d5e5bf16dc1632d3c587dbda626c5))
* fit a saved Route opened from the Routes tab ([81c69e5](https://github.com/maks-sredniawa/kozica/commit/81c69e5a955bf3b032c41c49bdccc0f79525a590))
* fit a saved Route when it is opened again ([b0bc651](https://github.com/maks-sredniawa/kozica/commit/b0bc65144fc8a2dd1ac4910f7d87e22eb1cebf6b))
* hide the Sections button under an unnamed parent and keep selected chevrons on their strands ([55466fd](https://github.com/maks-sredniawa/kozica/commit/55466fdf0c347d0a1945c9c60fd5e1b8e5f79594))
* narrow the Mode switch's segments so the row stays on one line at 360 dp ([d49a0c8](https://github.com/maks-sredniawa/kozica/commit/d49a0c836f486d1936c1c12cfa34749f874e8fe0))
* wrap the Mode switch's chips under it where the row runs out of width ([f43c445](https://github.com/maks-sredniawa/kozica/commit/f43c44520ce092f81a2864b1725aba62b599a201))

## [0.15.0](https://github.com/maks-sredniawa/kozica/compare/v0.14.4...v0.15.0) (2026-11-07)


### Features

* put Bike routes in the tiles, the network and the name index, and drop routes that are not signed ([b8747a6](https://github.com/maks-sredniawa/kozica/commit/b8747a6e1ad4676586ff47d2f52b68f6de23bcf1))


### Bug Fixes

* decide a route's walk over its own kind's ways, and keep a Bike route's backward stretches on it ([09b5f8c](https://github.com/maks-sredniawa/kozica/commit/09b5f8c9ce7874f3f3b9f90a2e869844982f5bda))
* take a ring on a one-way Bike route round with the ride ([149eb5c](https://github.com/maks-sredniawa/kozica/commit/149eb5c236f5c7f43fd0516912d38f7e98912198))

## [0.14.4](https://github.com/maksforge/kozica/compare/v0.14.3...v0.14.4) (2026-11-01)


### Bug Fixes

* the relief keeps whole metres, a third of its download ([06ffd5e](https://github.com/maksforge/kozica/commit/06ffd5ede9c6655367bee618f481a543460afb0c))

## [0.14.3](https://github.com/maksforge/kozica/compare/v0.14.2...v0.14.3) (2026-11-01)


### Bug Fixes

* rebuild the map data from OpenStreetMap as of 30 October 2026 ([f1658f7](https://github.com/maksforge/kozica/commit/f1658f75bcefa2dd2a6d6f5c47200d8a9e32c50f))

## [0.14.2](https://github.com/maksforge/kozica/compare/v0.14.1...v0.14.2) (2026-11-01)


### Bug Fixes

* refresh the map data to OpenStreetMap as of 31 October 2026 ([78fa0ac](https://github.com/maksforge/kozica/commit/78fa0ac1b78745a770013a42c31c5b99abce746e))

## [0.14.1](https://github.com/maksforge/kozica/compare/v0.14.0...v0.14.1) (2026-10-31)


### Bug Fixes

* let the Route sheet scroll as a whole, so Follow, Reverse and Save are reachable in landscape ([18925da](https://github.com/maksforge/kozica/commit/18925da143bdd78399e084771e2a426e709f9449))
* **scripts:** screenshots.py honours the network and dirtying scenes, and a failed retry reseed stays in its scene ([e48997f](https://github.com/maksforge/kozica/commit/e48997f65a0b2e2349d845d0e246231ce45163a3))

## [0.14.0](https://github.com/maksforge/kozica/compare/v0.13.0...v0.14.0) (2026-10-31)


### Features

* pick up a followed Route where it was when the app is opened again ([a447847](https://github.com/maksforge/kozica/commit/a44784783c3a14241fb24b2ff7b4c82480b9b01d))


### Bug Fixes

* keep a resumed Route's stamp and write its last value past the screen ([6a57824](https://github.com/maksforge/kozica/commit/6a57824adb9e6fad37ffb84348f291bf94c886af))
* leave the feature graphic's mark a little clear of the copy ([e6dfa22](https://github.com/maksforge/kozica/commit/e6dfa224039370aa425c8384b63e6defb3025aa8))
* remove a followed Route that no longer decodes when the app opens ([7711769](https://github.com/maksforge/kozica/commit/7711769fd3d620382e903aefaf41b87365fa0084))
* shorten the mark's long horn, tuck the crag's base and scale the icon up to the safe zone ([013c0df](https://github.com/maksforge/kozica/commit/013c0df4bd599deaefb8cfbe4bd4995d79c3d79d))
* take the way out at a turn while following, not the way back ([e8e6c31](https://github.com/maksforge/kozica/commit/e8e6c310b7f87f5ca162cc49531329b93fb3fda2))

## [0.13.0](https://github.com/maksforge/kozica/compare/v0.12.0...v0.13.0) (2026-10-30)


### Features

* say when you've left a followed Route, and plan a leg back to it ([1930933](https://github.com/maksforge/kozica/commit/1930933e6455c8d29abbc9aa6a186cacdbfa91d5))


### Bug Fixes

* cap the follow camera's top padding at half the map's height ([949ac38](https://github.com/maksforge/kozica/commit/949ac386ffd4c1065619514091ef5b781c9b93fd))
* draw the leg back above the Track, in its own colour ([753f459](https://github.com/maksforge/kozica/commit/753f4596ec565c12b666f12b71a494fb6d8c607f))
* keep the user below the search row and banners while following ([1fdf9ff](https://github.com/maksforge/kozica/commit/1fdf9ff35be42e8b9cf2d9f2d5c468b5f46fed0f))

## [0.12.0](https://github.com/maksforge/kozica/compare/v0.11.0...v0.12.0) (2026-10-30)


### Features

* follow a Route on the map, with what is left to the next point and the end ([82f108a](https://github.com/maksforge/kozica/commit/82f108a43e959a5a60d93060c54130e7c2fc1ac2))
* match a position to a Route's line, forward only, and count what is left ([49a1b25](https://github.com/maksforge/kozica/commit/49a1b255356ba677d2fb6af864fcf84cb076fa86))
* walking times from the user's own pace, beside the signposts' ([f1e1183](https://github.com/maksforge/kozica/commit/f1e1183ca56a37e272ddba97c8de6f73e5152425))


### Bug Fixes

* count the climb and time left once along the line, so neither rises ([b028455](https://github.com/maksforge/kozica/commit/b028455fc40194f74031cdc0fa6bb31c587850f0))
* end following only on a fix that counts ([3599ce1](https://github.com/maksforge/kozica/commit/3599ce1a4a562dd464741188da3f22bb052d8ab0))
* hide Follow while planning, clear the note on an edit, and say when Find me finds nothing ([849ea8e](https://github.com/maksforge/kozica/commit/849ea8ede77297104f3290f8ea78f632f89a9f03))
* keep the user in view north up while following ([fa6217b](https://github.com/maksforge/kozica/commit/fa6217b460e4a29613633eb54b9492e452ea3835))
* let the pace stop with its last screen, as the map's state does ([b35cf05](https://github.com/maksforge/kozica/commit/b35cf056fffe41d7f0df0b18c92e0ca9d71b4d83))
* measure following's window by the fix's own time ([1ef866a](https://github.com/maksforge/kozica/commit/1ef866aece4f69c6abcada2402a62eaface87691))
* read the pace again when the relief arrives or leaves ([237b063](https://github.com/maksforge/kozica/commit/237b06300e505862defcf85d406e33964bcb3871))
* remember a Hike that cannot be timed, and read a failed one again ([72423c1](https://github.com/maksforge/kozica/commit/72423c158b63441bb346b9f455f24eb542501b0b))
* say the signposts' time as "wg drogowskazów" in Polish ([8739f2f](https://github.com/maksforge/kozica/commit/8739f2f8548b572c4db6064be9a90c426e4da894))
* show Follow's precise-location dialog for every refused ask ([77b89e2](https://github.com/maksforge/kozica/commit/77b89e253cdf038ab73ae159fd7fc8b19a15dceb))
* word the Polish Find me note as the app's Polish does ([8c628f2](https://github.com/maksforge/kozica/commit/8c628f212b8f6ccc51de2d870b1bf8905a48c1c3))

## [0.11.0](https://github.com/maksforge/kozica/compare/v0.10.0...v0.11.0) (2026-10-30)


### Features

* find Trails by name in search, and select one from its result ([602806d](https://github.com/maksforge/kozica/commit/602806d702c9805e0d96503782c6b31348cffb60))
* plan a Route along a Trail, and export a Trail as GPX ([2a7a5fc](https://github.com/maksforge/kozica/commit/2a7a5fc9db23f919ad98d07da67b71f91e1dffb5))
* put each Trail's id in the tiles and build the Trail index and walks, at a fresh pin ([db7cbb1](https://github.com/maksforge/kozica/commit/db7cbb141fdc9163dfd2550191533faa34aa2ffd))
* tap a Trail to see all of it, with a chooser where Trails share a way ([713064f](https://github.com/maksforge/kozica/commit/713064f29a23e4b8b12f325da35e2c75a9697ff8))


### Bug Fixes

* close a selected Trail when a place is picked, and pick a Long-distance Trail's Section by search's distance ([6fe7ef2](https://github.com/maksforge/kozica/commit/6fe7ef2854d5e5535231e0075396d27f3deb307c))
* compare the two builds' membership files in --check-determinism ([ecfe079](https://github.com/maksforge/kozica/commit/ecfe0794eee42b9d9ae1d77cb9d563364390e0e1))
* hold a Route along a Trail on the walk's own edges in order, and let its search be cancelled and seen ([71e86a7](https://github.com/maksforge/kozica/commit/71e86a7df2b4c786b60c5b5948acc9f7dc7f1b64))
* join a gapped walk's stretches by least gap, and keep backward on a walk with no forward strand ([4ae74f6](https://github.com/maksforge/kozica/commit/4ae74f6f4398c17d827a005ec34a431d3f904494))
* keep the Trail fit counter, the chooser's back and a late Long-distance load in step with the selection ([14b2677](https://github.com/maksforge/kozica/commit/14b267720af0deede811088623368480b1ebd626))
* read the Trails search matches nearest the centre first, before the limit ([8e0e961](https://github.com/maksforge/kozica/commit/8e0e961b8f4d35d76ba1bc701e984368aed5cd8e))
* turn a Route along a Trail's planning off when a tap on several Trails or none stops it ([c2a42fd](https://github.com/maksforge/kozica/commit/c2a42fd2b84abe0f461127d3962dbc5a3a51af05))
* walk a branched Trail by its longest path that takes no edge twice, not its longest shortest one ([49c5a38](https://github.com/maksforge/kozica/commit/49c5a38e5397c7cbaac4c53f87733cb90d42f4a9))


### Performance Improvements

* read the profile's membership without a lock once it is built ([8c50cb6](https://github.com/maksforge/kozica/commit/8c50cb6f47a63279fddb491682a36f7f0111e810))

## [0.10.0](https://github.com/maksforge/kozica/compare/v0.9.0...v0.10.0) (2026-10-27)


### Features

* replace the placeholder mark with a Tatra chamois on its crag ([1194c37](https://github.com/maksforge/kozica/commit/1194c377359252b9360cccdd37fec0a6622e13fb))


### Bug Fixes

* leave the context alone on Android 13+, where the platform already follows the app's language ([38b2290](https://github.com/maksforge/kozica/commit/38b2290e641689df1b9807292738bb13a6ee85d4))
* show the recording notification and a new hike's name in the app's language, not the phone's, below Android 13 ([e8d8819](https://github.com/maksforge/kozica/commit/e8d881988a17d4fcfa99e68d398b936962303a34))

## [0.9.0](https://github.com/maksforge/kozica/compare/v0.8.1...v0.9.0) (2026-10-27)


### Features

* add photos and a note to a Hike, from the camera while recording or picked afterwards, pinned to its Track ([6580447](https://github.com/maksforge/kozica/commit/65804472a4f2f14349c8caa80b4a9460fce93917))
* add the Hikes tab, with each Hike's Track, totals, ascent, profile, rename, trim and delete ([c41f6c2](https://github.com/maksforge/kozica/commit/c41f6c2bf25c0ddbb1202acb50ec37ce3eea7e11))
* draw the map's compass in the app's colours, with an N at its north tip ([a6cfd2d](https://github.com/maksforge/kozica/commit/a6cfd2da97c6b308ed53efcb1f945f54ca656eae))
* export a Hike or a saved Route as GPX through the share sheet ([007cc64](https://github.com/maksforge/kozica/commit/007cc644f84e917fe029c3ee647c3c5e1e66221c))
* port binky's backup, with the Backup row back in Settings and a banner for photos no export has covered ([0e00ae4](https://github.com/maksforge/kozica/commit/0e00ae452dff06eb721f25e6c2a0942177330fd3))
* record a hike: a location foreground service, pause and auto-resume, schema 3 ([b4845d4](https://github.com/maksforge/kozica/commit/b4845d402143ad949498c3f93c0d3ecb7eb8ed4f))
* say how many photos couldn't be added, and word unpinning a photo as Remove from map ([b4a67d8](https://github.com/maksforge/kozica/commit/b4a67d876bd2b3b653acfb05bda5791ad56c7898))
* translate the Hikes tab and a Hike's sheet into Polish ([3bc2303](https://github.com/maksforge/kozica/commit/3bc2303d66062e319d15fc4e701469cb816c1152))


### Bug Fixes

* centre the compass needle on its disc and line the disc up under Settings ([85be826](https://github.com/maksforge/kozica/commit/85be826eb59c655b99d673f322a2d3c7f476ebd9))
* count GPS ascent from the last turn, as phase 6 § 5 says ([7a80c6d](https://github.com/maksforge/kozica/commit/7a80c6d0e686a19ff122c7411d6f5476a5b9a3d7))
* delete a Hike and its photos' rows in one transaction, so a photo written meanwhile leaves no files behind ([48a3bf1](https://github.com/maksforge/kozica/commit/48a3bf145b7447bcc61f4f9c703704272ab68896))
* derive the compass rim from its size and set the N from its measured cap ([90a19a6](https://github.com/maksforge/kozica/commit/90a19a602853e1d180416c37bfb9b3740a3ee957))
* discard a hike that recorded no point ([735eaaf](https://github.com/maksforge/kozica/commit/735eaaf707b24a42f58f795fc57f5245497471d8))
* don't ask to stop again when the app returns from recents ([999779d](https://github.com/maksforge/kozica/commit/999779d77b1b4f174b65e177cb8d3644709359a4))
* draw a Hike's sheet without its profile when the heights can't be read ([5df4c9e](https://github.com/maksforge/kozica/commit/5df4c9e844e023c1056e74b5d9ffc021c4ae5caa))
* draw the compass as a bezel compass, the owner's pick of three designs ([a1445e0](https://github.com/maksforge/kozica/commit/a1445e083205f85c72847d528c3b2c42aae9ad8e))
* finish a Hike once, reading its points in the transaction that deletes them ([4257630](https://github.com/maksforge/kozica/commit/4257630ba7f2b3ae73c1ffffea93a4b9de8650bb))
* give a late-reported pick its grant back after its share was taken as cancelled ([63a80d6](https://github.com/maksforge/kozica/commit/63a80d65acab60c56886006c1d63eefff5569cd4))
* give the compass needle a centre hub ([d520502](https://github.com/maksforge/kozica/commit/d520502b4786282dfba6b7868ec01b5620187789))
* grant every app that takes a share read access first, since MIUI's share sheet drops the intent's grant ([2816d13](https://github.com/maksforge/kozica/commit/2816d13f97f692091b30261b5414eb81603244ae))
* harden backup and restore against interruption, quota, concurrency and a running recording ([e3d329e](https://github.com/maksforge/kozica/commit/e3d329ec15ed98c597df78835e677b0add6db34d))
* hide a Hike's ascent and descent when none is stored and no height could be read ([b9908d9](https://github.com/maksforge/kozica/commit/b9908d9e56911be4d0355ac0c217bb5e28cfb2de))
* keep a Hike's end when Trim's handle is left there, whatever the slider's float rounding ([b2729e0](https://github.com/maksforge/kozica/commit/b2729e0c03f23f6144c6cb1c40c7cb2c342505ac))
* keep an emoji whole when a GPX file name is cut to length ([fa1fbb5](https://github.com/maksforge/kozica/commit/fa1fbb5ffdd0238cdc0803a51d98909cb03fff4d))
* keep picked photos across a process death, and keep the viewer open on the next photo after a delete ([fe7eff4](https://github.com/maksforge/kozica/commit/fe7eff4366d0e036c0d839dcba873cf61c077c3a))
* keep the map's compass below the banners under the search row ([1c09169](https://github.com/maksforge/kozica/commit/1c091699147f40890efd39d867b426f432d29dbf))
* keep the map's compass below the Safety and Settings buttons ([82d27e4](https://github.com/maksforge/kozica/commit/82d27e4a649845d454ea8e70a64afa08809fbcde))
* keep the notification's Stop confirmation across a recreated activity ([c6232d2](https://github.com/maksforge/kozica/commit/c6232d286e8f5b0c317b4d68a626fc1a01e9826d))
* keep the notification's time counting while paused, as the bar's does ([3d054b4](https://github.com/maksforge/kozica/commit/3d054b47458330e8a9054c84798b0ed76c038bd9))
* let a restore repair images already on the phone, count what it wrote, and hold the backup lock through the folder hand-off ([54eb1da](https://github.com/maksforge/kozica/commit/54eb1daa7308374da5aefc5ce2ba047f2f6bfe05))
* name finishing a lost recording without pointing at a place in Polish ([4f2e7e1](https://github.com/maksforge/kozica/commit/4f2e7e1bacdda92b4e0e0eb25c6416c2e6d4b538))
* read a Hike's ascent off Stop's and Trim's paths, and leave it unread when the read fails ([e47a2e3](https://github.com/maksforge/kozica/commit/e47a2e334f43fb0a7f567b6b003552e98b7faae2))
* revoke a cancelled share's grants when the app is back, instead of sweeping at launch ([799bfce](https://github.com/maksforge/kozica/commit/799bfce702598eb4ce373040fb47591542046c75))
* run a GPX export in its view model, one at a time, and say when it fails ([f0ab70f](https://github.com/maksforge/kozica/commit/f0ab70ffa288860ae4ad0c400902b2f678120fa6))
* run each recording handler whole under one lock, and resume only an open Hike ([c571f29](https://github.com/maksforge/kozica/commit/c571f299159dadd5bcd444117226612017728b41))
* span the compass disc with the needle and set the N inside its north half ([4fe14e8](https://github.com/maksforge/kozica/commit/4fe14e86958cf0afb6b56c0e40ce8cfc3f6d079e))
* sweep share grants only on the user's own launch, not when a share target restarts the process ([24bd01b](https://github.com/maksforge/kozica/commit/24bd01b3b45cc6fa42a6cec31a78fa828517f143))
* take back a share's read grants from every app but the pick, and from all before the files go ([3f2b779](https://github.com/maksforge/kozica/commit/3f2b779e91ef85cd571d78ebdb150feded5fcad7))

## [0.8.1](https://github.com/maksforge/kozica/compare/v0.8.0...v0.8.1) (2026-10-26)


### Bug Fixes

* clear the outside-position banner on any camera move or a fix inside the Regions ([e265861](https://github.com/maksforge/kozica/commit/e265861c7d937a4604db53dfa0652bcb4226c28d))
* fall back to an older Geofabrik extract when a dated one has lost its md5 ([6eec81a](https://github.com/maksforge/kozica/commit/6eec81aa4be3f886c74c787c6a3c6e29e8833fb3))
* keep fading Region names from hiding the towns and peaks beneath them ([36ebf9a](https://github.com/maksforge/kozica/commit/36ebf9aeef003aadc41734b48df5bde164e1d131))
* keep the map over the Regions, shade what lies outside them, and name them when zoomed out ([5a421fb](https://github.com/maksforge/kozica/commit/5a421fb91cddc62ddf6feae2d5625da3aa508ecc))
* let a Route's fit finish while the sheet grows, and say so when the position lies outside the Regions ([c54f6b4](https://github.com/maksforge/kozica/commit/c54f6b4d70ba4df1e41265c29d05447e66fcd4c2))
* pass over a dated extract whose md5 or file answers 404 on the download itself ([6c93822](https://github.com/maksforge/kozica/commit/6c93822906fe3be31bcc0ff72b513a428cc6008b))

## [0.8.0](https://github.com/maksforge/kozica/compare/v0.7.0...v0.8.0) (2026-10-26)


### Features

* build the Trail network and the name index, and plan a leg over them in the debug build ([056c5ef](https://github.com/maksforge/kozica/commit/056c5ef17273ebd06ee405423f019e7a6e24614e))
* count a descent as steep from a 10 % grade, as R2's signposts read it ([1cde8ff](https://github.com/maksforge/kozica/commit/1cde8ff4a6a45fe38445b88ee499d227198cfb0b))
* plan a Route through its points, with its totals, the time to each point, its profile and its demanding stretches ([bfac0c0](https://github.com/maksforge/kozica/commit/bfac0c03291e4c45e19127b80f4d6cd297590ae7))
* save Routes under a name and list them in a Routes tab beside the map ([097276c](https://github.com/maksforge/kozica/commit/097276c9d7f5aceee6aaab1d51b1e9bb150464b4))
* search places and plan a Route over the Trails on the map ([b9b8b2a](https://github.com/maksforge/kozica/commit/b9b8b2aba11d23c49c4a6882075ba3e93f60a2da))
* translate saved Routes and the tab bar into Polish ([891c198](https://github.com/maksforge/kozica/commit/891c1987eb3e947f0cee0aa3417121818d1eef48))
* translate search and the Route into Polish ([3438779](https://github.com/maksforge/kozica/commit/3438779cbf88628f3b2cc457f1e6a7897e2d20ee))


### Bug Fixes

* add long-pressed points in press order and keep the last Route shown while the next is planned ([968e45b](https://github.com/maksforge/kozica/commit/968e45bcce7efc2f818c33ae0442b577c1c2a394))
* cap the Route sheet at half the height, warnings in its scroll, and label its handle ([dee7720](https://github.com/maksforge/kozica/commit/dee77208f77f40e6fe0aa86d7ae409329a5967f1))
* copy the name index once per install and show the placeholder when the copy fails ([1e03d89](https://github.com/maksforge/kozica/commit/1e03d89c220d4abe84f1b8c81b46bb6bb76e470d))
* fit the camera to each Route and centre each offered place only once ([52c2298](https://github.com/maksforge/kozica/commit/52c2298f53b10021a612f42df6cea9087fdbd0e8))
* give part of an edge its own climb and time, and give no time after a missing leg ([0bd2eef](https://github.com/maksforge/kozica/commit/0bd2eef3e0a1d0d285ad9473bb3827126f301567))
* hide the keyboard on its Search key ([3ce1d77](https://github.com/maksforge/kozica/commit/3ce1d77839fb2506395a9f9d9df71069d569e340))
* keep a Trail way that closes on itself in the network ([d84bad9](https://github.com/maksforge/kozica/commit/d84bad93fbc8bcaa94acb80784cba464806da838))
* keep the map's Route in step with the saved one, and Save over it without a cascade ([7cc6556](https://github.com/maksforge/kozica/commit/7cc6556bea75fbe7345e62bccde991163aeb768b))
* keep the Save dialog's text in Compose state so typing does not lag behind the field ([990cac4](https://github.com/maksforge/kozica/commit/990cac4ee44f0bfed9f32b165e5ff941a85ae70c))
* lose no climb at a way's end, and let a join on a one-way edge's node stand on it ([90b230a](https://github.com/maksforge/kozica/commit/90b230a4308955d567a7f7e5ae0b71d191f34909))
* run the dead band and the steep rule over the part of an edge walked, not a share of its raw rise ([55ee94b](https://github.com/maksforge/kozica/commit/55ee94b1a0010b290be473997ffaffdc06638a46))
* run the push hook's notes gate in the checkout the push comes from, and only on a push ([a703cfe](https://github.com/maksforge/kozica/commit/a703cfea6edaf9ad6db915bc5eea58464d64e121))


### Performance Improvements

* plan each saved Route's totals once per process, not on every visit to the tab ([1cc01d4](https://github.com/maksforge/kozica/commit/1cc01d41bb3c48b6a6eafc7142babb55a7d93a1a))

## [0.7.0](https://github.com/maksforge/kozica/compare/v0.6.0...v0.7.0) (2026-10-25)


### Features

* show the shape of the mountains: shading and contours from the relief pack ([db44601](https://github.com/maksforge/kozica/commit/db4460164540c80821ad37774a5b1d47a9600e2d))


### Bug Fixes

* build the map style once, from the Regions and the relief read together, and read the packs afresh for a new collector ([887f1a1](https://github.com/maksforge/kozica/commit/887f1a113b0b090e6657d43ac0a692e7e4189434))

## [0.6.0](https://github.com/srednimax/kozica/compare/v0.5.0...v0.6.0) (2026-10-22)


### Features

* every Region arrives with the app, and the Regions and welcome screens are gone ([5898cfd](https://github.com/srednimax/kozica/commit/5898cfddda055014e717a9f4f3f989e94b81da65))
* leave a failed or cancelled Region to Retry, which shows its size ([872edbb](https://github.com/srednimax/kozica/commit/872edbb62a8856d33eb622c8cbb6e72bd7642864))


### Bug Fixes

* fail a Region Play still calls not downloaded once asked, and log each fetch's outcome ([c77590a](https://github.com/srednimax/kozica/commit/c77590a9540553281cc281905e6c2311366de90d))
* say in the map's first fetch that a cancelled Region waits for Retry ([34b83fa](https://github.com/srednimax/kozica/commit/34b83fa0154eb1f674128a431aac8266b6d7a957))

## [0.5.0](https://github.com/srednimax/kozica/compare/v0.4.1...v0.5.0) (2026-10-22)


### Features

* add the Safety screen, with each country's mountain rescue, rescue app, avalanche bulletin and weather ([7f41a89](https://github.com/srednimax/kozica/commit/7f41a89a4e285ca0957b4cc76329ef6fb7a0a1b8))


### Bug Fixes

* bring the Safety screen into line with phase 3's targets and copy ([61df62d](https://github.com/srednimax/kozica/commit/61df62d58e71e87a2824b593c883110b26b566fb))
* say the Polish fallback number needs a SIM, unlike 112 ([f7cb85a](https://github.com/srednimax/kozica/commit/f7cb85ad930400ea46f0af03dcefa25fa00a5351))

## [0.4.1](https://github.com/srednimax/kozica/compare/v0.4.0...v0.4.1) (2026-10-20)


### Bug Fixes

* address support mail to kozica.support@maksforge.com ([3c98266](https://github.com/srednimax/kozica/commit/3c98266ecc4a9423e4305cb6335e6291c9dc947d))

## [0.4.0](https://github.com/srednimax/kozica/compare/v0.3.0...v0.4.0) (2026-10-20)


### Features

* ask on the first launch which Regions to download, and say where to change them ([3ec89df](https://github.com/srednimax/kozica/commit/3ec89dffa998a8a0848abc2749c2f7261430b3f4))


### Bug Fixes

* hold the first launch's answer for the process, so a recreated Activity draws on its first frame ([ff598b9](https://github.com/srednimax/kozica/commit/ff598b99ddc322b0745a914077331328dcd84a54))
* keep an unset prompt dismissal out of the capture driver's needles so locale runs start ([7a70e80](https://github.com/srednimax/kozica/commit/7a70e80fa177e4de0e2036da8fd39c8b156633d1))
* keep the welcome screen's ticks through process death, and open the map when no Region is left to choose ([a590bb6](https://github.com/srednimax/kozica/commit/a590bb69b1c81167813942e5088c71b85bcc9a37))
* move the map to an arrived Region at no less than the Trails' zoom, and record R7 to R9 ([c21894d](https://github.com/srednimax/kozica/commit/c21894d3cbc323752566aa1b6a10dec59ebea1ee))
* show All Regions as partly checked, and a fixed Region's state under its name, on the welcome screen ([20be3a6](https://github.com/srednimax/kozica/commit/20be3a6317856270da810b92417ef5a578615ce1))

## [0.3.0](https://github.com/srednimax/kozica/compare/v0.2.0...v0.3.0) (2026-10-20)


### Features

* add the Regions screen, to download and remove each Region or all of them ([9c7803c](https://github.com/srednimax/kozica/commit/9c7803c2051d5e96f6555b80a144d9d7a0a0cf71))
* build every Region in the Play release and offer its map data under ODbL on the GitHub release ([e6025a1](https://github.com/srednimax/kozica/commit/e6025a1263758e8d40015b456f01c1ace5fa86d2))


### Bug Fixes

* attach an ODbL notice beside the map archives on the GitHub release ([b0b91fa](https://github.com/srednimax/kozica/commit/b0b91fa55199d44e3b062e97ad4e4e5651889cfb))
* fail a branch dispatch or a missing upload key before the map data build ([ef979cc](https://github.com/srednimax/kozica/commit/ef979ccec0f353cbb4020a7c1c5a58106285b607))
* move the map to one arrived Region, only when it shows no downloaded data, and remember it once shown ([f30ecee](https://github.com/srednimax/kozica/commit/f30ecee692db1ca43d7d0c1d42d5e1169689b86f))
* send Confirm's fallback download from the application scope ([0d21221](https://github.com/srednimax/kozica/commit/0d2122119b82e4eef8eb64f7e13f9f0c11cdba93))

## [0.2.0](https://github.com/srednimax/kozica/compare/v0.1.0...v0.2.0) (2026-10-19)


### Features

* draw Trails side by side with their symbols, over the full map schema, light and dark ([07ffa86](https://github.com/srednimax/kozica/commit/07ffa86c948c3ad96b75591e0b7fc2627f180694))
* give Kozica its chamois-ochre palette ([5d5e222](https://github.com/srednimax/kozica/commit/5d5e22266494ad11901ae1211bece5e83446bdb4))
* open on a home screen that holds the map's place ([048830d](https://github.com/srednimax/kozica/commit/048830d03b3241ef2798e9568cb8c321f9a331ec))
* open the app on the offline map ([133e3bd](https://github.com/srednimax/kozica/commit/133e3bd9e86712a3135986ac8ae830f2b438b422))
* show where you are on the map, with the ask, its answers and a stale fix ([76c1420](https://github.com/srednimax/kozica/commit/76c1420f1164cbcbc2900000d9c53711ac1e3ae7))


### Bug Fixes

* address support mail to the developer's Gmail ([abbf8b8](https://github.com/srednimax/kozica/commit/abbf8b8a2f5fe9d61e465c7017d1f5580d8a1a8b))
* draw the map before the first position fix arrives ([0019336](https://github.com/srednimax/kozica/commit/00193366502036ed67ea4b985fc77291543ded40))
* feed the dot only after its first frame, so a cold start's single approximate fix is drawn ([11b44b0](https://github.com/srednimax/kozica/commit/11b44b0b09288764bde3665a06623278537f21b9))
* give the feature graphic Kozica's own tagline ([f7cadfd](https://github.com/srednimax/kozica/commit/f7cadfda36a2139a09056e3052ac5f0261798de5))
* hide the schema-mismatch continue button where the open would throw ([6369e6d](https://github.com/srednimax/kozica/commit/6369e6d8ffc3b5584beac6320a9fa3d6d21d3c16))
* keep the map style as state so a return from the background never sets it again ([9152545](https://github.com/srednimax/kozica/commit/91525459f0a576d5db89e0d2d928651b6bf28cc4))
* let aab-locale.py pass a string the release shrinks away ([a28c8ea](https://github.com/srednimax/kozica/commit/a28c8eaf1494dc12d26c961cfe1a44ac0874242f))
* name the ODbL row's subject OpenStreetMap so the map's credit stays Home's alone ([c9e7154](https://github.com/srednimax/kozica/commit/c9e71548610f1673c0f9bda46507eb12c56b97f6))
* put temu after the Polish stale age so its abbreviation's full stop does not double ([c81d1fe](https://github.com/srednimax/kozica/commit/c81d1fe059da5fec9048c3a0e63b71ab9631cfdc))
* re-read the location switch while Home is open, and let a pan cancel a pending centre ([e95b37e](https://github.com/srednimax/kozica/commit/e95b37e0c205a0bfaa59dd7bda5c9e1d8580da3d))
* read a Trail's colour= only when its relation has no osmc:symbol ([2b43748](https://github.com/srednimax/kozica/commit/2b43748436797fbf1b05351ab651a4bf77dad720))
* store the map camera when Home is left for another screen and when Back finishes the app ([73e03b8](https://github.com/srednimax/kozica/commit/73e03b87035c782effae31cbadf737e04a20da11))
* survive an osmc:symbol made only of separators ([baf26e7](https://github.com/srednimax/kozica/commit/baf26e7cbc8528886756dd2fb6eb657ea8e5ff86))


### Reverts

* let aab-locale.py check every translated string again ([d2759af](https://github.com/srednimax/kozica/commit/d2759af380f28f9d224a751efef41e08772b2b47))

## Changelog

Nothing released yet.
