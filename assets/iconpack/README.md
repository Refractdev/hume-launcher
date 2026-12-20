# Hume TV icon pack v5

85 horizontal cards, 800×480 PNG (5:3). Five collections: native-style, entertainment, music, games and utilities. The catalog excludes Camera, Bluetooth, Notifications, Accessibility, Movies and TV Shows. Only Search, Arcade, Music, Apple TV, Gallery, FaceTime, Settings and Fitness are added as native Home entries. Other artwork stays in the chooser or maps to installed third-party apps. App Store artwork maps to the actual Play Store; it is not added as a fake store. Runtime uses one manifest; the separate ZIPs are asset collections for browsing or reuse, not selectable themes inside the app.

Artwork: original Hume gradients and proportional placements around sourced brand marks. Most SVG marks are from Simple Icons 11.15.0 (CC0 project); trademarks remain with owners. These are custom Hume compositions, not official tvOS icons. Corners and focus shadows are applied by the launcher. Runtime uses flattened artwork. Background/foreground files for system-style artwork are included for future motion work; layered parallax is not implemented. The shared corner mask is configured by cornerRadiusRatio in manifest.json. See docs/iconpack/TVOS18-V4.md for the tvOS 18 research and visual decisions.

EveryCine: source image from https://everycine.com/wp-content/themes/everycine/assets/images/home/logo.png ; package evidence https://apkpure.com/everycine-tv/com.android.everycine.tv/download . Both TV and mobile package variants are listed there. Source raster is 192×192, kept at native size rather than upscaled.

TryBox: source image from https://trybox.app/__l5e/assets-v1/fa96f25f-e648-498f-b4f6-cf44857e2518/trybox-logo.png ; app identity cross-checked with https://t.me/s/tryboxapp . Package ID remains unconfirmed. The explicit names `TryBox` and `TryBox TV` are temporary exact-label aliases; no package ID was invented. Package matches take priority over labels.

Only installed apps are affected. Missing artwork retains installed app art. Runtime never downloads icons. Build with `python3 tools/build_iconpack.py`, then `python3 tools/package_iconpack.py` (Pillow, CairoSVG). Sources are cached under sources/ for reproducibility. Additional marks without available vectors use explicitly recorded Hume typographic variants, not exact official brand logos. Native-style SVG artwork is original Hume drawing inspired by the supplied Apple TV references; it is not extracted Apple artwork.

Hold OK on an app, choose Change Icon, then select any artwork. Use default icon resets the per-profile override. FaceTime, Arcade, etc. are artwork choices and do not install or emulate the Apple services. Unassigned artwork remains selectable. Native sources are in sources/native/; generation modules are tools/native_artwork.py and tools/extra_artwork.py.

Previews are asset sheets, not Android screenshots. The pack is not a certification of visual equivalence to Apple.
