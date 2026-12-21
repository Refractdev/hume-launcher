# Hume — tvOS 26 composition, classic blur

This is the implementation contract. The visual target is tvOS 26; materials use classic diffuse blur, with no Liquid Glass lens, refraction, rainbow edge or moving specular animation. tvOS 18 is used to cross-check behavior and the classic material treatment. Launcher-owned UI is Android native Views, not a web shell.

## References and interpretation

- Apple tvOS 26 announcement: https://www.apple.com/newsroom/2025/06/apple-tv-brings-a-beautiful-redesign-and-enhanced-home-entertainment-experience
- Versioned navigation: https://support.apple.com/guide/tv/navigate-apple-tv-atvbe55a4b4e/26/tvos/26
- Control Center: https://support.apple.com/guide/tv/navigate-control-center-atvb0a416871/26/tvos/26
- Organization: https://support.apple.com/guide/tv/rearrange-apps-on-the-home-screen-atvbad14dc6a/26/tvos/26
- App switching: https://support.apple.com/guide/tv/switch-between-apps-atvbbcec4f4e/26/tvos/26
- Music: https://support.apple.com/guide/tv/music-app-at-a-glance-atvb9380f7dd/26/tvos/26
- Photos: https://support.apple.com/guide/tv/photos-app-at-a-glance-atvb399f3391/26/tvos/26
- Accessibility/focus: https://developer.apple.com/design/human-interface-guidelines/focus-and-selection
- Icon construction: https://developer.apple.com/design/human-interface-guidelines/app-icons
- tvOS 18 video supplied by the user: https://www.youtube.com/watch?v=bNg7-OjL8Ag (transcript checked; not used to claim measured animation timings).

Official Home, Control Center and App Switcher images were inspected directly. Reference captures live in /workspace/shared/tvos26-reference. Guides can change their hosted assets even with a versioned URL: measurements below are Hume design decisions based on the inspected composition, not Apple's private implementation constants.

## Inventory and fixed design

All coordinates use 960×540 design units, scaled by min(outputWidth/960, outputHeight/540), centered for other aspect ratios. Physical TV diagonal does not change proportions. Inter is the bundled open font; never claim it is SF. Full-screen artwork uses sampled decode; artwork and blur work run off the UI thread.

| Surface | Final layout and behavior | Replacement / platform adaptation |
|---|---|---|
| Home: first row | Cinematic background, rounded 5:3 icon cards; six columns (five with Large Icons); top row at y=411 in a padded diffuse dock; next row partially visible. Status at top right. | Delete weather, source tabs, refresh widgets, recommendation header, memory meter, idle zoom and hidden More Apps folder. |
| Home: lower rows | First row dock scrolls with grid; lower rows align to same icon edges. Focus scroll coordinated with 300 ms transition; neutral blurred backdrop beneath grid. Only focused label appears below icon. | No opaque Android tiles, uniform white borders or endlessly animated icons. |
| Top Shelf | Owner selected in first row determines content. Up reveals full art with discreet title/action and left/right stepping; Back returns to same icon. Maintain prior art until replacement decoded. | Editorial offline assets first, then exact owner-published TV content for unsupported apps; no India catalog, mixed-service feed or fabricated history. Missing owner artwork restores neutral background instead of previous app art. Music uses sharp square cover on diffuse cover background. |
| Icon focus | Interruptible damped spring, max 1.15 scale, shadow and slight directional tilt; separate foreground layers where supplied; no idle loop. | Full / Reduced / Off, matching system animation scale. Hold OK opens context, short OK launches. |
| Context / editing | Diffuse centered action sheet; Move, Move to Folder, Hide, Icon, App Info for real apps. Move mode uses arrows, OK commits, Back cancels. | Explicit folders only; hidden apps remain in visibility manager and can be found in Search. |
| Folders | Named folder, 3-column inner grid, Back returns to exact folder card. Add via context menu, remove app via context. | Folder persistence keyed by stable component/native key; uninstall removes dead membership; no automatic dumping ground. |
| Control Center | Compact right-hand panel with top category strip. General tiles: Power, Wi-Fi, DND, audio, timer, Search/Settings/Screensaver. Profiles and Now Playing pages. | Omit Siri/HomeKit/SharePlay/VPN/AirPods-only features without working platform integration. Audio uses real Android outputs; media uses authorized sessions. Unsupported permission action opens a clear explanation and Android-owned permission page. |
| Profiles / wake | Centered avatar row, title Who’s Watching?, current checkmark; local profiles isolated; switch regenerates Home and art without reordering saved layout. | Local launcher profiles, no Apple account sign-in. Optional wake prompt. Add/edit managed in Settings. |
| App Switcher | Horizontal row of large launch cards, icon and name below; exact Hume launch history; Back restores Home. | No fabricated screenshots, process kill or false system-wide app history. Android remotes use Menu long press / context shortcuts where TV double-press cannot be intercepted. |
| Search | Existing working horizontal keyboard/result interaction retained; diffuse Home behind, uniform typography/buttons; no weather action or refresh-news action. | Real apps and available inputs remain searchable. No Siri overlay. |
| Settings | Wide title left, grouped full-width rows right; white focused row, subdued trailing value, hierarchy with Back. Sections Profiles and Accounts, General, Video and Audio, Screen Saver, Remotes and Devices, Apps, Network, System. | Own launcher controls styled consistently. OS-only resolution/output/Bluetooth/storage configuration uses actual system Settings and returns cleanly. Hidden app manager accessible directly under Apps. |
| Setup | Centered single-purpose pages: welcome, local profile, Home app visibility, appearance/motion, Home/default/optional permissions, finish. | No region, weather, feed-provider or pretend Apple activation pages. Hide apps is a first-class setup step. |
| Screen Saver | Landscape chooser with previews; full-screen local landscape/photo with subtle clock; optional system screensaver entry. | Static offline images are described as landscapes, not genuine Aerial videos. No falsely advertised aerial playback. |
| Gallery | Top floating Memories/Albums/Library tabs; Memories backdrop reacts to cards; Albums is collection list; Library photo grid and real photo import; full-screen photo traversal. | Distinguish bundled landscape collection from user's imported photos; URI errors cannot show another photo as if it were the selected one. |
| Music | Top Home/New/Radio/Library; square art, editorial album metadata, focused cards. Home and New show album/editorial arrangements; Radio shows station destinations; Library opens installed music player. Album detail uses art left, metadata/actions right. | No simulated audio progress/lyrics/playback. Real listening launches installed player. Stations link real service pages, no fake streaming. |
| FaceTime | Clean onboarding composition with large heading, device illustration/contacts style and Recents empty state. | UI-only; disclose required Apple hardware locally, no QR that cannot connect or fake call history. |
| Arcade / Fitness | Artwork hero, top tabs, featured collection and installed game/library state. | Installed games launch; workout library empty unless data exists. No fake subscription, achievements or activity metrics. |
| Apple TV / Store | Apple TV icon opens actual installed Apple TV app; Play Store uses App Store pack artwork. | No native Apple TV demo, no fake store checkout. Not installed means no synthetic Apple TV icon. |
| Dialogs / banners | Diffuse restrained panels, sentence case, consistent selection, return focus to launching control. | Android security prompts remain OS-owned. No unsolicited promotional banners. |

## Geometry, material and timing tokens

- Home side 45; icon width (870 - (columns−1)×25)/(columns); icon height width×0.6; row pitch height+51. Dock edge 24, horizontal inset21, vertical inset14, corner27. Icon corner is 10% width and 16.7% height, continuous-looking rounded shape; artwork stays 5:3, never stretch square logos.
- Status y24, right32, height30, clock13, avatar23; focus white capsule, otherwise translucent. Grid labels14, general text16, section24, page38. Text contrast remains independent of bright background art.
- Material: low-resolution cover-crop backdrop blurred once off-thread; desaturated dark tint #C9242C3A, thin non-luminous white separator only where useful. Reduced Transparency uses solid dark surface. No per-frame blur, no lens shaders.
- Focus spring stiffness380/damping36; fast navigation620/48; retarget existing velocity. Menu220ms, profile250ms, grid300ms, TopShelf380ms, app launch180ms; navigation cadence cancels stale artwork requests. Reduce Motion removes tilt, spring, travel; Off applies final state immediately.
- Focus/select/back are quiet original synthesized sounds, separately disableable. Do not present them as Apple's copyrighted system sound files.
- Artwork memory budget20MiB plus currently displayed composited frame; sampled decode max1920px; bounded icon cache. Cancel callbacks and release overlays/worker requests on activity teardown.

## State and compatibility

Use existing package, native IDs, profile prefs, order and hidden keys. Migrate legacy native:apple-tv to actual installed Apple TV key in order/hidden/folders; remove obsolete synthetic entries. Preserve unknown hidden entries for temporarily uninstalled apps. Persist folders separately as versioned JSON with stable keys and name; de-duplicate membership, keep order. No source country preference or background content network refresh.

MainActivity owns lifecycle/navigation only. HomeScreen owns grid, TopShelf owns per-owner presentation, HomeLayout owns persistence/folders, ShellOverlays owns modal focus, TvStyle owns shared components. Existing installed-app discovery, WatchNext, input and search backends may be reused, not the old Home's view tree. Native pages never route Apple TV into a showcase.

## Completion gates

1. Complete this full surface/state specification before replacing UI code; no emulator-driven piecemeal patching.
2. Build whole shell and internal pages; remove unused inherited weather/feed/material UI paths. Verify migration and hidden-app/setup paths.
3. Build and run functional tests only after the integrated redesign; capture Home first/lower row, per-owner art, full shelf, context, folder, profiles, Control Center, switcher, Settings, setup and native pages. Compare alongside official references, label adaptation clearly. Record remote traversal video.
4. Test 720p/1080p/2160p geometry, rapid repeated navigation, reduced/off motion, art failure, empty/all-hidden apps, install/uninstall, profile switch and process recreation. Physical-TV frame traces are required before claiming sustained 60fps; software emulator time is not a device benchmark.
5. Verify signing certificate against previously published APK before update publication. Never ship an incompatible-signature APK under the same update promise. Keep final APK and source references reviewable; publish only after final validation, with direct public download URL.
