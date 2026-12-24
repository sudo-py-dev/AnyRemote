#!/usr/bin/env bash
# Draws the screens again and copies the ones for the README and the stores.
set -euo pipefail
cd "$(dirname "$0")/.."

./gradlew testGithubDebugUnitTest --tests '*PicturesTest*' -Plooks=LIGHT,DARK,HEBREW --rerun
mkdir -p docs/screenshots
pictures=build/pictures
cp $pictures/LIGHT/home.png docs/screenshots/home.png
cp $pictures/LIGHT/tv.png docs/screenshots/tv.png
cp $pictures/DARK/ac.png docs/screenshots/ac.png
copy() { # language, look, look of the dark one
  folder=fastlane/metadata/android/$1/images/phoneScreenshots
  mkdir -p "$folder"
  cp "$pictures/$2/home.png" "$folder/1.png"
  cp "$pictures/$2/tv.png" "$folder/2.png"
  cp "$pictures/$3/ac.png" "$folder/3.png"
  cp "$pictures/$2/set-up.png" "$folder/4.png"
}
copy en-US LIGHT DARK
copy iw-IL HEBREW HEBREW
