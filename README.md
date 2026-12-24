<div align="center">

<img src="docs/assets/anyremote-icon.svg" width="88" height="88" alt="AnyRemote icon">

# AnyRemote

**Your phone is the remote for your TV, air conditioner, fan and more.**

Free, no ads, no account. Android 8 or newer. 11 languages.

**[Download](https://github.com/sudo-py-dev/AnyRemote/releases/latest)** · [Website](https://sudopydev.vercel.app/tool/anyremote) · [Install](#install) · [Privacy](#privacy) · [Problems](#problems-and-fixes)

[![Latest release](https://img.shields.io/github/v/release/sudo-py-dev/AnyRemote?label=release)](https://github.com/sudo-py-dev/AnyRemote/releases/latest)
[![Build](https://github.com/sudo-py-dev/AnyRemote/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/sudo-py-dev/AnyRemote/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue)](LICENSE)

</div>

<p align="center">
  <img src="docs/screenshots/home.png" width="240" alt="First screen with four saved remotes">
  <img src="docs/screenshots/tv.png" width="240" alt="TV remote with an arrow pad, volume and channel keys">
  <img src="docs/screenshots/ac.png" width="240" alt="Air conditioner remote in dark mode, set to 24 degrees">
</p>

## Will it work on my phone?

Only if the phone has an **infrared sender**, a small dark dot, mostly on the top edge. Many Xiaomi, Redmi, POCO, Huawei and Honor phones have one. Samsung and Google phones of today do not. The app tells you on the first screen if yours has none.

Your device must listen to infrared too. Some TV sticks and new TVs use only Bluetooth or Wi-Fi, and those will not answer.

## Install

1. Open the [latest release](https://github.com/sudo-py-dev/AnyRemote/releases/latest) and download the file `AnyRemote-` with the version and `.apk`. The one with `fdroid` in its name is the same app without internet.
2. Open the file. Android may ask if your browser may install apps.

## How to use it

1. Tap **Add remote** and choose the device type and the brand.
2. Point the phone at the device and press the button. Nothing happened? Try the next code.
3. It works? Save it. It waits for you on the first screen.

**Faster:** add a remote to your home screen, or use the widget, which has the remote you used last.

**New phone?** Settings, Export remotes makes one file with your remotes and settings. Import it on the other phone.

## Privacy

AnyRemote collects nothing. Your remotes stay on your phone.

| Permission | Why |
|---|---|
| Infrared | To send the signals to your devices |
| Internet, only in the version from GitHub | Once a day it asks GitHub for the newest version number. Nothing about you is in the question, but GitHub sees your internet address, as with any website. You can turn it off in Settings |

After a crash you see a report with the app and Android versions, the phone model and where in the code it happened. It is sent only if you send it on GitHub, where everyone can read it.

## Problems and fixes

| Problem | Try this |
|---|---|
| Nothing answers | Point the top edge of the phone at the device, from 1 to 3 meters. Take off a thick case |
| Some keys work, others not | Remove the remote, add it again and try the next code |
| The brand is not there | [Ask for it](https://github.com/sudo-py-dev/AnyRemote/issues/new?template=remote_request.yml), with the model |
| The air conditioner shows something else | It cannot answer the phone. Press a key in the app, and both are the same again |

Something else? [Report it](https://github.com/sudo-py-dev/AnyRemote/issues/new?template=bug_report.yml), or [suggest an idea](https://github.com/sudo-py-dev/AnyRemote/issues/new?template=feature_request.yml). Security problems go [here](SECURITY.md), in private.

## For developers

Kotlin and Jetpack Compose. Run `scripts/init.sh` to check your tools and build once. Then read [AGENTS.md](AGENTS.md), [STYLE.md](STYLE.md) and the [developer guide](docs/development.md). New brands go in `src/main/assets/remote.json`; the [list of missing brands](docs/missing-ir-brands.md) is a good start.

## License

[MIT](LICENSE)
