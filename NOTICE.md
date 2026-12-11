# Notice

Thumb Curfew is a modified version of **AwayDoomscrollin'**
(https://github.com/ResolveCommunity/AwayDoomscrollin, version 1.5.0),
Copyright (C) 2026 Resolve Community, licensed under GPL-3.0-only.

Thumb Curfew is distributed under the same license, GPL-3.0-only. See LICENSE.

Thumb Curfew is not endorsed by Resolve Community.

## Summary of changes (GPL-3.0 section 5a)

Changed in 2026 by the Thumb Curfew developer:

- Renamed the app and its package (`com.thumbcurfew.app`), with a new icon, theme and
  name. The original project's logos, store assets and website links are removed.
- Replaced the protection engine and the whole interface with a much smaller app:
  `BlockerService.kt` (covers the Instagram home feed and Reels, and shows a
  check-in screen over TikTok), `OverlayViews.kt`, `Prefs.kt` and a new
  `MainActivity.kt`. YouTube support, modes, schedules, stats, notifications and
  telemetry are removed. The Instagram screen identifiers it looks for come from
  the original project.
- Removed the INTERNET, notification, vibration and boot permissions.
- Replaced the Gradle wrapper JAR with the official Gradle 8.13 one, pinned by
  checksum.
