# tvOS 18 native UI preview

Version 0.18.0-preview.1, Android TV 7+ (API 24), package com.petrobot.hume.

Home adds exactly eight Hume-owned entries: Search, Arcade, Music, Apple TV, Gallery, FaceTime, Settings and Fitness. Installed third-party apps remain available. Search opens Hume Search; Settings opens Hume Settings with the bundled gear artwork. The other six screens are offline visual demonstrations with browsing tabs, sample original landscape illustrations, detail screens, empty collections, and a music player preview with a UI-only seek control. No Apple account, streaming, calls, microphone/camera access or exercise service is provided by these screens. Back exits details before returning Home.

The current 85-artwork catalog excludes Camera, Bluetooth, Notifications, Accessibility, Movies and TV Shows. App Store artwork maps to the real installed Google Play Store, without creating an App Store service. The icon chooser retains other optional artwork. Inputs, Presentation and OEM Settings are no longer added as extra Hume-owned Home cards; their integrations remain available through Settings or Control Center.

Settings uses a larger gear artwork and capsule-shaped rows. Classic frosted backdrop and the shared rounded icon mask remain the target. This is an original Android adaptation, not a verified 1:1 tvOS implementation.

Validation: Android compilation/packaging/signature; 85 image dimensions/integrity; removal checks; exact eight-entry route list; internal Activity registration; Play Store mapping; clean diff formatting. No current-device screenshots, physical remote tests or frame-time measurements were possible in this environment. The APK is a development-signed prerelease; an installation signed with a different key cannot be updated in place.
