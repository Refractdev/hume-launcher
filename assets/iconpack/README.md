# tvappOS TV icon pack — Classic Satin v7

85 cards: 11 tvOS-style app/function identities, 7 optional companion symbols and 67 third-party identities. Runtime PNGs are 1600×960 (5:3), with separate background and transparent foreground images for every card. The launcher applies the corner mask; source images remain rectangular. `cornerRadiusRatio: 0.125` is tvappOS's optical calibration, not an Apple-published measurement or an exact continuous-curve mask.

## This revision

- Fit the actual outlined mark bounds, rather than its padded SVG canvas. Marks keep their aspect ratio and individual optical size.
- Refine Music, Arcade, Fitness, FaceTime, Search, Podcasts and the mechanical Settings gear with softer classic materials.
- Use identified outlined brand marks instead of typed approximations for Hayu, Crave, Citytv, Plex, Stremio, Peacock, Discovery+, Rakuten TV, Viki, Globoplay, RTP Play, SPORT TV, NOS, MEO, TSN, FXNOW and BBC iPlayer.
- Use the 2024 Disney+ white identity on teal, the 2022 Chrome mark, the 2019 Firefox browser identity, the 2023 Deezer heart and the official TuneIn website mark. Keep the source's colours where appropriate.
- EveryCine's EC silhouette is reconstructed as vector geometry from its published raster. TryBox retains its published 1920px source. Neither is presented as an official supplied TV icon.
- Preserve all existing IDs, package matches and explicit label aliases. No new app is added to Home by installing artwork.

Only the previously requested Home entries remain relevant to Home visibility: Search, Arcade, Music, installed Apple TV, Gallery, FaceTime, Settings and Fitness. App Store artwork maps to the actual Play Store. Other artwork remains available for installed apps or explicit icon choices. Companion symbols are not claimed to be native tvOS apps. Camera, Bluetooth, Notifications, Accessibility, Movies and TV Shows are absent from this catalog.

## Identity and sources

These are custom tvappOS TV compositions, not extracted or certified Apple icons. Full-colour and monochrome treatments are chosen per background for legibility. Native-style materials intentionally adapt the tvOS reference to classic shading rather than Liquid Glass. `manifest.json` records each identity's source; `sources/v7/sources.json` records newly acquired vector URLs. Native Photos uses the identified Apple Photos mark from Trace Logos. Authored symbols and third-party logos remain distinguished in metadata.

Brand marks retain their owners' identity and rights. Original source files and provenance are kept under `sources/`; they are excluded from the APK by the existing build staging. Mozilla's Firefox source is supplied under MPL 2.0: https://www.mozilla.org/MPL/2.0/ . Most retained monochrome source marks are from Simple Icons 11.15.0 (CC0 project), with project/source links in the manifest. The SVG sources are included with the complete downloadable pack for inspection.

EveryCine: https://everycine.com/wp-content/themes/everycine/assets/images/home/logo.png . Published package evidence: https://apkpure.com/everycine-tv/com.android.everycine.tv/download .
TryBox: https://trybox.app/__l5e/assets-v1/fa96f25f-e648-498f-b4f6-cf44857e2518/trybox-logo.png . Its package remains unconfirmed: existing explicit `TryBox` / `TryBox TV` label aliases are preserved; no package ID is invented.
FXNOW is retained as an optional legacy identity; its service is discontinued. The HBO Max identity uses the May 2025 return to that name while preserving the existing `max` catalog ID. Retained legacy alternatives are artwork options, not evidence of a working service.

## Rebuild and review

Requires Python, Pillow, CairoSVG, Playwright, Chromium and imagequant. Generation uses cached local sources, with no network calls.

```sh
python3 tools/build_iconpack_v7.py
python3 tools/optimize_iconpack_v7.py
python3 tools/preview_iconpack_v7.py
python3 tools/package_iconpack_v7.py
```

The high-quality PNG palette encoder keeps full-colour files when its quality threshold cannot be met. SVG masters remain available independently of runtime encoding. `docs/iconpack/v7/encoding.json` records output sizes and pixel error after downsampling to 400×240.

Preview sheets show the exact runtime PNGs with display-only rounded corners and shadows, not Android screenshots. `docs/iconpack/v7/REVIEW.md` records references, corrections and limits. Existing IDs, hidden apps, order and profile choices are preserved. Runtime motion, visual focus on a physical TV and the wider launcher overhaul are not validated by these asset sheets.
