# Thumb Curfew

A small Android app that:

- **Instagram:** covers the home feed and Reels. Messages, search and profiles stay
  open (the bottom tab bar and the top bar stay usable).
- **TikTok:** covers TikTok with *"Are you eating or working out?"*. Tap **Yes** to
  turn the TikTok blocker off, or **No** to close TikTok. Turn it back on in the app.

Each blocker has its own switch in the app.

Thumb Curfew works offline. It has no internet permission, no accounts, no ads and no
analytics. See [PRIVACY.md](PRIVACY.md).

Thumb Curfew is not affiliated with, endorsed by or sponsored by Instagram, Meta,
TikTok or ByteDance. Those names are used only to describe which apps it works with.

## How it works

`BlockerService` is an Android Accessibility service. It checks which app is in
front; for Instagram it looks for known screen identifiers (view IDs) of the home
feed and the Reels viewer and draws a cover over them (pressing Back once to leave
Reels). For TikTok it draws a full-screen check-in. Instagram detection can break
when Instagram changes its layout; the IDs are listed at the bottom of
`BlockerService.kt`.

## Building

Debug: `./gradlew assembleDebug`. Release bundle for Google Play: see
[store/PUBLISHING.md](store/PUBLISHING.md).

## License

GPL-3.0-only. Thumb Curfew is a modified version of
[AwayDoomscrollin'](https://github.com/ResolveCommunity/AwayDoomscrollin);
see [NOTICE.md](NOTICE.md).
