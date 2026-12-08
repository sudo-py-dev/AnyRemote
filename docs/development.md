# Developing AnyRemote

App, test, and screenshot preview code use Kotlin. The Gradle build uses Kotlin DSL. Android resources and the IR catalog use XML and JSON.

## Build and check

Use JDK 25 and Android SDK platform 37.2. The project targets Java 17 bytecode for Android compatibility.

```bash
./gradlew testGithubDebugUnitTest lintGithubDebug assembleGithubDebug
```

The APK is in `build/outputs/apk/github/debug/`. To install it on a connected device, run `./gradlew installGithubDebug`.

### Flavors

| Flavor | For | Updates | Internet |
| --- | --- | --- | --- |
| `github` (default) | GitHub releases | Checks GitHub and installs from the app | Yes |
| `fdroid` | F-Droid | Handled by the F-Droid client | None: no `INTERNET` permission |
| `play` | Google Play | Handled by the store | None: no `INTERNET` permission |

Both share all code in `src/main/`. The `github` flavor adds the internet, install and file-provider entries from `src/github/AndroidManifest.xml`, and `BuildConfig.IN_APP_UPDATES` switches the update check, dialog and Settings item off in `fdroid`. Build the F-Droid variant with `./gradlew assembleFdroidRelease`. F-Droid builds and signs it from the release tag using [`metadata/com.anyremote.remote.yml`](fdroid/com.anyremote.remote.yml), and the store listing comes from `fastlane/metadata/android/`.

Download the standalone jar for [ktfmt 0.64](https://kotlin.github.io/ktfmt/). Point `KTFMT_JAR` at it, or save it as `ktfmt.jar` in the repository root.

```bash
./format.sh
./format.sh --check
```

CI runs `./format.sh --check` with the same ktfmt version, so format before you push.

## Source layout

- `src/main/kotlin/com/anyremote/remote/` contains the app entry point, screens, catalog, IR encoders, platform integrations, and updater.
- `src/main/res/` contains Android resources and translations.
- `src/github/` contains what only the GitHub-release flavor ships: the update permissions and file provider.
- `fastlane/metadata/android/` contains the F-Droid store listing.
- `src/main/assets/remote.json` contains the local remote catalog.
- `src/test/kotlin/` contains unit tests. `src/screenshotTest/kotlin/` contains Compose previews for screenshot checks.
- `gradle/libs.versions.toml` contains dependency versions.

### Release builds

`./gradlew assembleGithubRelease` produces a minified build. It is signed only when a password is available, either from the `ANYREMOTE_KEYSTORE_PASSWORD` environment variable or a `keystore.password` file in the project root, together with `release.keystore` (key alias `key0`). Without them you get an unsigned APK. Keystore and password files are git-ignored; never commit them.

Pushing a `v*` tag runs `.github/workflows/release.yml`. It signs with the `ANYREMOTE_KEYSTORE_BASE64` and `ANYREMOTE_KEYSTORE_PASSWORD` secrets of the `release` environment, which only `v*` tags can use. Releases are immutable once published, so a broken release gets a new version, not a replaced APK.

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
