# Architecture

The shell uses native Android Views and plain SDK build tools. Sizes use a centered 960×540 design canvas fitted by output resolution, independent of TV diagonal and Android density.

- `MainActivity` owns lifecycle, asynchronous catalog loading, navigation and Search hosting.
- `AppRegistry` resolves real launch intents/artwork; `HomeLayout` persists stable ordering, explicit folders and idempotent legacy Apple TV migration.
- `HomeScreen` owns focus-driven grid, scrolling and organization; `TopShelf` owns per-app art and stale-request protection.
- `ShellOverlays` owns modal focus, context actions, profiles, authorized media controls and real launcher history.
- `TvStyle`, `ClassicMaterial`, `FocusCard` and `Motion` share typography, diffuse materials and interruptible focus behavior. Panels sample one pre-blurred image; there is no live blur/refraction pass.
- `NativeUiActivity`, `SettingsActivity`, `SetupActivity` and the visibility manager own their corresponding screens. `ScreenSaverScene` is shared by preview and Android dream service.
- `Search`, `AppRows`, `WatchNext`, `Inputs`, permissions and Home/power integration retain real platform backends. `Suggestions` now contains only media item/artwork/deep-link utilities; the inherited news/weather/catalog feed was deleted.

Artwork catalog: `assets/artwork/catalog.json`; provenance: `assets/artwork/sources.json`. Installed apps must match explicit package ownership. Icon pack artwork is cached; native foreground/background layers are prepared on the catalog worker. Artwork memory is bounded by heap/10, capped at20MiB; icon cache8MiB. Workers/callbacks are released on teardown. Screen Saver has timed image changes, not a frame loop.

Profiles preserve the existing home preference namespace for p1 and isolated namespaces for other local profiles. Order, hidden and icon override keys remain compatible. Explicit folders use versioned JSON keyed by stable component/native IDs. Hidden apps never become an automatic folder. Legacy synthetic Apple TV references migrate to the installed Apple TV component when present.

Build uses a persistent local debug keystore unless RELEASE_KEYSTORE/RELEASE_KEYSTORE_PASS are supplied. Never generate a fresh signing key on every published build. Update compatibility must be checked against the actual previously published APK certificate.
