# Hume Launcher

Android TV launcher with tvOS 26 composition and classic diffuse blur. Native Java Views, no Gradle or web runtime. Android 7.0+ (API 24).

Home uses app-owned cinematic artwork, a five- or six-column icon grid, layered focus, explicit folders and per-profile visibility. Setup and Settings share the same hidden-app manager. Long-press an icon for organization; Menu opens Control Center; hold Menu for recent apps. Apple TV opens the installed Apple TV application. The App Store artwork maps the installed Play Store.

Music, Gallery, FaceTime, Arcade and Fitness are launcher-owned surfaces. Gallery imports local photos; installed games and music players can open. These surfaces do not implement Apple subscriptions, FaceTime calls, cloud accounts or fake playback. Screen Saver provides still landscapes/local photos and can be selected as an Android system dream.

The legacy weather widget, source toolbar, news/catalog feed, automatic More Apps folder and idle full-screen carousel have been removed. Reduce Motion, animation Off, Reduce Transparency and quiet original UI sounds are supported.

## Build

Requires JDK 17 and Android SDK platform 34/build-tools 34.0.0:

```sh
JAVA_HOME=/path/to/jdk17 ANDROID_HOME=/path/to/sdk \
  VERSION_CODE=260001 VERSION_NAME=0.26.0-preview.1 ./build.sh
```

Output: `build/tvos-home.apk`. The local debug key is persistent and ignored by Git. Distribution must use a stable signing key. An APK signed by a different key cannot update an existing installation; do not delete an existing installation to work around this without preserving its data.

## Design and validation

- [Full surface/state specification and Apple references](docs/tvos26-design.md)
- [Current features and platform adaptations](docs/features.md)
- [Architecture](docs/architecture.md)
- Device regression: `ANDROID_HOME=/path/to/sdk tests/device/run.sh` after installing the matching build on a test device.

Software-emulator screenshots demonstrate composition and behavior, not sustained physical-TV frame rate. Physical TV navigation and frame-time validation are required before a smoothness claim.

Code: Apache 2.0, see [LICENSE](LICENSE) and [NOTICE](NOTICE). Artwork/logo provenance is recorded in `assets/artwork/sources.json` and the icon pack manifest; these are not a blanket license for third-party brands.
