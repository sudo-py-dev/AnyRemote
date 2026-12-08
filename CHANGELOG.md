# Changelog

All notable changes to AnyRemote are listed here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/). The store notes for each release are in
`fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`.

## [Unreleased]

### Fixed

- The Quick Settings tile no longer always shows as on.
- Home screen widgets send IR off the main thread.
- Launcher shortcut text is localized.

## [0.0.8] - 2026-11-29

### Added

- IR profiles for more major brands and models.
- A localized About screen.

### Changed

- Localized brand search with ranked model results.
- Air conditioner controls reworked for smaller screens, with separate panels for temperature,
  mode, fan speed and airflow.

## [0.0.7] - 2026-11-27

### Fixed

- F-Droid packaging. No changes to the app.

## [0.0.6] - 2026-11-27

### Changed

- Reproducible builds: the F-Droid APK is signed with the same key as the GitHub APK, so you can
  switch between them without reinstalling.

## [0.0.5] - 2026-11-27

### Added

- First F-Droid release. The F-Droid build has no internet permission; F-Droid handles updates.
- A crash screen that shows the report before you send it, follows the app theme and supports
  Hebrew and Arabic.
- Country flags in the language picker.

## [0.0.4] - 2026-11-27

### Added

- Crash reporting and a manual update check.

### Fixed

- The update prompt no longer repeats.

## [0.0.3] - 2026-11-27

### Added

- In-app updates from signed GitHub releases, installed through the system installer.

### Changed

- Faster brand search and better letter navigation.

### Fixed

- Launcher shortcuts for removed remotes are disabled.

## [0.0.2] - 2026-11-27

### Added

- A Quick Settings tile that opens the app.
- Israeli AC and TV profiles, set-top box and converter remotes, and Hebrew search.
- Hebrew app name and localized labels.

### Changed

- The remote catalog is stored as editable JSON.
- Redesigned launcher and splash icon.

## [0.0.1] - 2026-11-27

### Added

- First release: infrared remote for TVs, air conditioners, fans, audio, projectors and cameras.

[Unreleased]: https://github.com/sudo-py-dev/AnyRemote/compare/v0.0.8...HEAD
[0.0.8]: https://github.com/sudo-py-dev/AnyRemote/compare/v0.0.7...v0.0.8
[0.0.7]: https://github.com/sudo-py-dev/AnyRemote/compare/v0.0.6...v0.0.7
[0.0.6]: https://github.com/sudo-py-dev/AnyRemote/compare/v0.0.5...v0.0.6
[0.0.5]: https://github.com/sudo-py-dev/AnyRemote/compare/v0.0.4...v0.0.5
[0.0.4]: https://github.com/sudo-py-dev/AnyRemote/compare/v0.0.3...v0.0.4
[0.0.3]: https://github.com/sudo-py-dev/AnyRemote/compare/v0.0.2...v0.0.3
[0.0.2]: https://github.com/sudo-py-dev/AnyRemote/compare/v0.0.1...v0.0.2
[0.0.1]: https://github.com/sudo-py-dev/AnyRemote/releases/tag/v0.0.1
