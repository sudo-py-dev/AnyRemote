# Security Policy

## Report a vulnerability

Use GitHub’s [private vulnerability reporting form](https://github.com/sudo-py-dev/AnyRemote/security/advisories/new). Please report security issues there before discussing them publicly.

Include the AnyRemote version or commit, Android version, affected feature, and the steps and conditions needed to observe the issue. Describe the impact and include relevant logs with credentials and personal information removed. Test only on devices and systems you’re authorized to use.

Start with the [latest signed release](https://github.com/sudo-py-dev/AnyRemote/releases/latest) when checking whether an issue still applies. Reports affecting the current `main` branch are also welcome.

## What to review

AnyRemote is an Android infrared remote. Remote control and saved settings are local to the device. The GitHub version asks GitHub for the newest version number. The policy covers the Android app, its bundled IR catalog, and the GitHub workflows that build, sign, and publish releases.

- **Update check.** Only the GitHub version asks GitHub, over HTTPS, for the newest version. Treat the answer as untrusted: it is limited in size, and only a normal version number is accepted. The download link is made by the app from that number, always in this repository, and opens in the browser. The app itself downloads and installs nothing.
- **Backup files.** An imported file can be anything. It is limited in size, checked, and changes nothing before the person says so.
- **Android entry points.** Validate shortcut, widget, and Quick Settings requests before acting on them. Launcher shortcuts should only open saved remotes. Exported components and URI grants must expose only what they are meant to. Opening the app from a shortcut or tile should not send an IR command.
- **Release pipeline.** Keep signing credentials out of source, logs, and uploaded artifacts. Limit repository write permission to publication. Release APKs must be signed, and their published checksums must match the files users download.

Prioritize issues that could bypass installation or signing checks, compromise releases, disclose private app data, or trigger unintended device actions. Describe the access and user interaction required so maintainers can assess the impact.
