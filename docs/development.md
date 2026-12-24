# Developing AnyRemote

The rules and the folders are in [AGENTS.md](../AGENTS.md), and how screens look is in [STYLE.md](../STYLE.md).

## Build and check

You need Java 25 and Android SDK platform 37.2. `scripts/init.sh` checks them and builds once.

```bash
./gradlew ktlintFormat
./gradlew ktlintCheck testGithubDebugUnitTest lintGithubRelease assembleGithubRelease
```

A test build, small like a release and installed next to the real app, is `./gradlew assembleGithubPreview`. It is signed with `test.p12`, which is public and worth nothing, so test builds can update each other.

The tests draw every screen in 8 looks into `build/pictures/`. Choose some with `-Plooks=LIGHT,HEBREW`. `scripts/screenshots.sh` makes the pictures for the README and the stores.

### Flavors

| Flavor | For | Updates | Internet |
| --- | --- | --- | --- |
| `github` (default) | GitHub releases | Asks GitHub, and opens the download in the browser | Yes |
| `fdroid` | F-Droid | Handled by the F-Droid client | None: no `INTERNET` permission |
| `play` | Google Play | Handled by the store | None: no `INTERNET` permission |

All share the code in `src/main/`. The `github` flavor adds only the internet permission, from `src/github/AndroidManifest.xml`. `BuildConfig.IN_APP_UPDATES` hides the update check in the others. F-Droid builds from the release tag with [this recipe](fdroid/com.anyremote.remote.yml), and takes the store page from `fastlane/metadata/android/`.

## Releases

1. Raise `versionName` and `versionCode` in `build.gradle.kts`. Give the version its own part in `CHANGELOG.md`, and add `fastlane/metadata/android/*/changelogs/<versionCode>.txt`.
2. When the checks on `main` pass, push the tag, such as `v0.0.9`.
3. `.github/workflows/release.yml` tests and builds without a key, then signs in a second job that runs nothing from the project. It checks that the key is the known one and makes a draft.
4. Try the APK of the draft, then publish it. A published release can never be changed, so a mistake needs a new version.

The key is only in the `release` environment on GitHub, which only `v*` tags can use. `./gradlew assembleGithubRelease` makes an APK with no signature.

## Editing the remote catalog

See the [missing IR brands inventory](missing-ir-brands.md) for candidates and example captures.

Edit `src/main/assets/remote.json` to add devices or brands. Each brand has a numeric `id`, a display name (`nameEn`), and a `category` used for search ranking. Keep existing device and brand IDs stable because favorites and launcher shortcuts use them. Add alternate names in `aliases` and model-specific signals in `ir`. For `NEC`, supply `address` and `secondAddress` as decimal bytes. For `SAMSUNG32`, supply the single address byte. Both protocols map logical button names such as `POWER` to command bytes in `keys`. Pairing uses `POWER` by default. Set `testKey` when the remote uses a different button for pairing. For AC profiles, use `GREE`, `ELECTRA`, or `AMCOR` as the protocol. Kotlin handles signal encoding.

## TV converters and receivers

Find these profiles under **Set-top box**. Pairing sends a model-specific power signal. Confirm that your receiver responds before saving the remote.

| Profile | IR capture |
| --- | --- |
| Apex Digital DT250 | [LIRC DT250](https://github.com/probonopd/lirc-remotes/blob/master/remotes/apex/DT250.lircd.conf) |
| Diprogress DVB-T | [Diprogress capture](https://github.com/Lucaslhm/Flipper-IRDB/blob/main/DVB-T/Diprogress/Diprogress_dvb_t.ir) |
| Octagon SF8008 | [SF8008 capture](https://github.com/Lucaslhm/Flipper-IRDB/blob/main/DVB-T/Octagon/Octagon_SF8008.ir) |
| Storex MediaZapper HD | [MediaZapper HD capture](https://github.com/Lucaslhm/Flipper-IRDB/blob/main/DVB-T/Storex/MediaZapperHD.ir) |
| Tesla TE-300 | [TE-300 capture](https://github.com/Lucaslhm/Flipper-IRDB/blob/main/DVB-T/Tesla/Tesla_TE-300.ir) |
| Thomson THT501 | [THT501 capture](https://github.com/Lucaslhm/Flipper-IRDB/blob/main/Cable_Boxes/Thomson/Thomson_THT501.ir) |
| Tilview DVB-T2 | [Tilview capture](https://github.com/Lucaslhm/Flipper-IRDB/blob/main/DVB-T/Tilview/TILVIEW_DVB-T_2.ir) |

## Profile compatibility notes

- **Air conditioners.** Search for Tadiran or תדיראן for the Gree wall-mounted profile. Tadiran documents a different setup for mini-central units in its [Smart IR guide](https://www.tadiran-group.co.il/wp-content/uploads/2020/12/Tadiran-IOT-and-Smart-IR-instructions-V01.pdf). Electra Classic INV 17 / AXW12DCS, AUX YKR-T/011, and Amcor ADR-853H / TAC-444 / TAC-495 have dedicated encoders based on the [IRremoteESP8266 protocol reference](https://github.com/crankyoldgit/IRremoteESP8266/blob/master/SupportedProtocols.md). Other legacy AC entries use Gree. Confirm compatibility on the appliance during setup.
- **Model-specific TV and streaming controls.** The [TCL 32S327](https://github.com/Lucaslhm/Flipper-IRDB/blob/main/TVs/TCL/TCL_32S327.ir), [LG TV NEC](https://github.com/Lucaslhm/Flipper-IRDB/blob/main/TVs/LG/LG.ir), and [onn. 4K Pro](https://github.com/Lucaslhm/Flipper-IRDB/blob/main/Streaming_Devices/onn/onn_4K_Pro.ir) entries send captured commands. Select the named profile to use them. Other non-AC catalog entries retain the generic NEC matching flow.
