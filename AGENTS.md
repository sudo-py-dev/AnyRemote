# AnyRemote

An infrared remote for Android: Kotlin, Jetpack Compose, one module. No account, no ads, no tracking, works offline.

## Rules

- People use this app. Never change the application id, the key, the ids in `remote.json`, or the names of saved settings. A change to saved data needs a migration and a test that opens the old data (`SavedRemotesTest`).
- Sizes, colors and times are only in `ui/theme/Tokens.kt`. Buttons, chips and fields are only in `ui/components`. See [STYLE.md](STYLE.md).
- Every text is in `strings.xml`, in all 11 languages. `LanguagesTest` fails when one is missing.
- Start and end, never left and right. Only the arrow pad and the numbers stay as on a real remote.
- `val`, not `var`. No `!!`. An exception has a `// why:` note.
- Files under 200 lines, one job each. No dead code.
- Pass in the thread, the clock and the files, so it can be tested.
- Every action runs in `guard("what it does") { }`, and says in one sentence when it failed.
- Turning the phone, Back or a crash never loses what a person made (`KeepWorkTest`).
- No new permission without a reason in the README.
- Each fix starts with a test that fails.
- When the code changes, the files about it change in the same commit.

## Folders

```
src/main/kotlin/com/anyremote/remote/
  AppNavigation, Routes   which screen comes after which
  data/                   the catalog, search, names, backup files
  ir/                     signals: from a key to on and off times
  service/                saved remotes, settings, language, shortcuts
  update/                 asks GitHub for a new version (github only)
  crash/                  the crash screen and its report
  ui/theme                sizes, colors, text styles
  ui/components           buttons, keys, cards that are used twice or more
  ui/layouts              one file for each kind of remote
  ui/screens              one screen in a file, with its parts next to it
  widget/, quicksettings/ the home screen widget and the tile
src/main/assets/remote.json   all devices and brands
src/github/                   the internet permission, only in the GitHub version
src/preview/                  the name of the test app
src/test/                     tests, also a picture of every screen
```

## Commands

```bash
scripts/init.sh                                  # check the tools and build once
./gradlew ktlintFormat                           # fix the style
./gradlew ktlintCheck testGithubDebugUnitTest lintGithubRelease assembleGithubRelease
./gradlew testGithubDebugUnitTest --tests '*PicturesTest*' -Plooks=LIGHT,SMALL_BIG_TEXT
```

The pictures are in `build/pictures/`. Look at each one after a change to a screen. More is in [docs/development.md](docs/development.md).
