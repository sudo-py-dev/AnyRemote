# Submitting AnyRemote to F-Droid

F-Droid builds the `fdroid` flavor from a pinned release commit and verifies it against the signed APK published on GitHub. [`com.anyremote.remote.yml`](com.anyremote.remote.yml) is the build recipe. The store listing (title, descriptions, changelogs) comes from [`fastlane/metadata/android/`](../../fastlane/metadata/android/en-US) in this repository, so F-Droid picks up changes there with each release.

## Before you submit

1. **Publish the GitHub release.** Raise the version in `build.gradle.kts`, write `CHANGELOG.md` and the Fastlane changelog, and push the matching version tag. The workflow makes a draft with both signed APKs. Try it, then publish it.
2. **Update the recipe.** Use the full hash of the tagged commit and update the version fields. Keep the reference APK URL and signing fingerprint in sync with the release.
3. **Check the F-Droid build.** Run `fdroid lint com.anyremote.remote` and `fdroid build -v -l com.anyremote.remote` from an fdroiddata checkout with the updated recipe. See the [build metadata guide](https://f-droid.org/docs/Build_Metadata_Reference/).

The build uses JDK 25 (`jvmToolchain(25)`), which F-Droid's Debian build server has.

## Submit

AnyRemote is already under review in [fdroiddata!59410](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/59410). Update `metadata/com.anyremote.remote.yml` on its existing source branch. Check the pipeline and address the review threads there.

The `fdroid` flavor transmits IR and leaves app updates to F-Droid. Check that `TRANSMIT_IR` is its only Android permission, and that `INTERNET` is not there. Fastlane supplies the store listing and changelog.

## Things to know

- **Reproducible builds, one signing key.** Each GitHub release also publishes `AnyRemote-<version>-fdroid.apk`, the fdroid flavor signed with the release key. F-Droid builds the same commit from source, checks that its APK matches that file apart from the signature, and then publishes the signed copy (`Binaries:` and `AllowedAPKSigningKeys:` in the recipe). Users can switch between the GitHub and F-Droid versions without uninstalling. If a release doesn't reproduce, F-Droid won't publish it, so keep builds deterministic: no timestamps or machine-specific paths in the APK, and the same JDK major version as the recipe installs.
- **Category.** The recipe uses `Remote Controller` from F-Droid's [category list](https://gitlab.com/fdroid/fdroiddata/-/blob/master/config/categories.yml).
- **Updates after inclusion.** With `AutoUpdateMode: Version` and `UpdateCheckMode: Tags`, every new `vX.Y.Z` tag with a higher `versionCode` gets built and published automatically. Add `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt` for each release.
