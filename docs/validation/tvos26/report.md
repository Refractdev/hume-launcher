# Hume tvOS 26 / classic blur — validation

## Verified

- Native Java Android build: version 0.26.0-preview.1, code 260001, Android API 24+, separate package `com.petrobot.hume.preview`.
- 50 device behavioral assertions passed on Android TV API 28 in the software emulator: installed/native catalog, real Apple TV routing key, exact native Home entries, hidden persistence/all-hidden recovery, order, folder reconstruction/de-duplication/dissolution, cancel Move, modal dismissal, Control Center, profiles, switcher, Search release, app-owned art and drawable opacity, and five internal surfaces.
- A second instrumentation runner passed actual held-Select context opening, modal focus, folder/profile/Search presentation and captured their real windows. The Android shell's `input --longpress` did not reproduce a timed hold; it was replaced with properly timed key down/up in the review runner.
- 85 icon masters checked at 5:3 and at least 800px wide; every catalog image exists and owners do not overlap. Static geometry bounds checked at 720p, 1080p, 2160p and 21:9. Device screenshots were captured at 1280×720; the other outputs have not been measured on physical displays.
- The signed distribution payload matches all 234 APK entries of the source build, excluding signature metadata. APK signature verified with Android apksigner. CI repeats source build, payload comparison and signer pin before publication.
- Classic blur samples a pre-blurred artwork image. No lens/refraction shader, weather widget or mixed news/catalog feed remains in the shell. The synthetic Apple TV surface was removed.

## Evidence

See [index.html](index.html) for official Apple references beside real emulator captures and the additional screen inventory. Home, full Top Shelf, lower grid, Control Center, long-press context, folders, profiles, Search, recent apps, setup, hidden-app settings, Settings and the five internal surfaces are included. No navigation video was finalized before the environment restarted. The evidence provided is the actual window screenshots; physical-TV motion and frame timing remain unverified.

The emulator contains minimal routing fixtures for streaming packages. Home artwork is real bundled editorial artwork, but opening a fixture is not a test of the actual Netflix/Apple TV streaming service. No fixtures or test instrumentation are bundled in the distribution APK.

## Installation compatibility

The earlier public 0.18 preview and the new build have different signing certificates. With the user's explicit choice, the new preview uses a separate application ID and can coexist with the earlier installation. Existing data is preserved there; the preview starts with its own settings. A persistent local preview signing key is kept outside Git. It has not been published or embedded in the APK/source. CI receives only the signed distribution and verifies it against a fresh source build.

## Remaining platform limits

No physical TV is connected: sustained 60fps, real remote hardware, sound levels, vendor power/permissions and actual service deep-link behavior still require TV verification. Music/FaceTime/Arcade/Fitness are launcher-owned interfaces, not implementations of Apple's subscription/cloud/calling services. Screen Saver contains still landscapes/local photos, not Aerial video downloads. App Switcher is launcher history without fabricated live snapshots. OS-only device controls use actual Android configuration screens.
