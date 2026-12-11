# Publishing Thumb Curfew on Google Play

## Status (11 December 2026)

Done:
- Name: Thumb Curfew (`com.thumbcurfew.app`), version 1.0.0 (versionCode 1).
- Source: https://github.com/ArunRamesh-GITHUB/thumb-curfew
- Privacy policy: https://arunramesh-github.github.io/thumb-curfew/privacy.html
- Upload key created (`app/play-upload.keystore`, git-ignored; password kept
  outside the repo) and signed bundle built.
- Store icon and feature graphic: `store/graphics/`.

Still to do in Play Console: screenshots, the Accessibility demo video,
closed testing (12+ testers for 14 days), then production.

Do these steps in order. Items marked **YOU** need your own accounts or details.

## 1. Before anything else

- [ ] **YOU – check the name.** Search "Thumb Curfew" on Google Play and in a
      trademark database (for example the USPTO search, the UK IPO and the EUIPO
      search) for apps or wellbeing products already using it. If it's taken,
      pick another name: change `app_name` in `app/src/main/res/values/strings.xml`
      (and the `applicationId` in `app/build.gradle.kts` if you like).
- [ ] **YOU – publish the source code.** GPL-3.0 requires it. Create a public
      GitHub repo (for example `github.com/<you>/thumb-curfew`) and push this folder
      to it, keeping `LICENSE`, `NOTICE.md` and the git history. Then put that URL
      in `source_code_url` in `app/src/main/res/values/strings.xml` (a "Source
      code" button appears on the main screen). Put your privacy policy URL in
      `privacy_policy_url` in the same file.
- [ ] **YOU – privacy policy.** Fill in the date and contact email in
      `PRIVACY.md`, and host it at a public URL. The simplest is the GitHub repo
      file link or GitHub Pages. Play needs that URL.
- [ ] **YOU – support email.** Create one, for example a new Gmail address. It
      appears on your store page.

## 2. Release signing (one time, keep it safe forever)

Create an upload key. Run this in the project folder and pick strong passwords:

```
keytool -genkeypair -v -keystore app/play-upload.keystore -alias upload -keyalg RSA -keysize 4096 -validity 10000
```

Back up `play-upload.keystore` and its passwords somewhere safe, such as a
password manager. If you lose the key, Google can reset it, but that takes
days. It is git-ignored, so never commit it.

Build the bundle (PowerShell):

```
$env:PLAY_UPLOAD_KEYSTORE_PASSWORD="..."; $env:PLAY_UPLOAD_KEY_ALIAS="upload"; $env:PLAY_UPLOAD_KEY_PASSWORD="..."
./gradlew bundleRelease
```

The bundle to upload is `app/build/outputs/bundle/release/app-release.aab`.
Before every new upload, raise `versionCode` in `app/build.gradle.kts`.

## 3. Play Console

1. **YOU:** create a developer account at play.google.com/console (US$25 one-time,
   with ID verification). New personal accounts must run a **closed test with at
   least 12 testers for 14 days** before going public. Friends and family count.
2. Create the app: name "Thumb Curfew", app (not game), free.
3. **App content** section:
   - **Privacy policy:** your URL from step 1.
   - **Ads:** No ads.
   - **App access:** all features are available without login.
   - **Target audience:** 18+ (avoid "children" so you don't fall under Families policy).
   - **Data safety:** see section 4.
   - **Accessibility API declaration:** see section 5. This is the part most
     likely to get the app rejected, so fill it in carefully.
   - **Health apps / government / financial:** No.
4. **Store listing:** use section 6. Screenshots must show *Thumb Curfew's own
   screens* (the settings screen and the curtain). Don't show other apps'
   logos or make it look official.
5. Upload the `.aab` to the closed-testing track, then production after the
   14-day test.

## 4. Data safety form answers

- Does your app collect or share any of the required user data types? **No.**
- Is all user data encrypted in transit? Not applicable (no data leaves the device).
- Do you provide a way for users to request deletion? Not applicable (no data collected; uninstalling deletes local data).

(On-device-only processing doesn't count as "collection" under Play's
definition, because nothing is sent off the device.)

## 5. Accessibility API declaration

The service has `isAccessibilityTool="false"`, so Google will ask you to justify
it. Use the answers below and record a short video (about 1–2 minutes, screen
recording, uploaded to YouTube as *unlisted*) showing:

1. opening Thumb Curfew and reading the in-app disclosure, then tapping **Agree**;
2. turning on Thumb Curfew in Android's Accessibility settings;
3. opening Instagram: the home feed is covered, and opening Reels goes back;
4. opening Messages in Instagram, which still works;
5. opening TikTok: the "Are you eating or working out?" screen appears; tap
   **No, close TikTok**, open it again, tap **Yes, turn off the blocker**.

**Core functionality that requires the API (paste this):**

> Thumb Curfew is a digital-wellbeing app that helps users stop compulsive scrolling.
> Its core and only feature is to detect, on the device, when the user is on the
> Instagram home feed or Reels and cover them (pressing Back to leave Reels) while
> leaving messages and search usable, and to show a check-in screen when TikTok is
> opened that lets the user close TikTok or turn that blocker off. This requires
> the Accessibility API to know which app and which Instagram screen is in the
> foreground, to draw the cover, and to perform Back/Home actions. No
> accessibility data is stored or transmitted: the app has no INTERNET
> permission. The user must accept an in-app prominent disclosure before the
> Accessibility settings are opened.

## 6. Store listing text

**App name:** Thumb Curfew

**Short description (max 80 chars):**

> Block the Instagram feed and Reels. Check in before you open TikTok.

**Full description:**

> Thumb Curfew helps you stop doomscrolling without giving up the apps you need.
>
> INSTAGRAM
> • The home feed and Reels are covered.
> • Messages, search and profiles still work.
>
> TIKTOK
> • When TikTok opens, Thumb Curfew asks: "Are you eating or working out?"
> • Say yes to turn the blocker off, or no to close TikTok.
>
> Each blocker has its own switch, so you're in control.
>
> PRIVATE BY DESIGN
> Thumb Curfew has no internet access. No accounts, no ads, no tracking. Everything
> stays on your phone.
>
> ACCESSIBILITY SERVICE
> Thumb Curfew uses Android's Accessibility service only to see which app is open and
> which Instagram screen is showing, so it can cover the feed and Reels and show
> the TikTok check-in. It doesn't read your messages or store screen content.
>
> Open source under the GNU GPL v3. Based on AwayDoomscrollin'.
> Not affiliated with Instagram, Meta, TikTok or ByteDance.

**Category:** Productivity (or Lifestyle) · **Tags:** digital wellbeing, focus

**Graphics you need (YOU):** a 512×512 PNG icon, a 1024×500 feature graphic and
at least 2 phone screenshots of Thumb Curfew's own screens (the settings screen, the
"Feed blocked" cover and the TikTok check-in). Don't use Instagram or TikTok logos.

## 7. Things that can still go wrong

- Instagram changes its app often. If the feed or Reels stop being covered after
  an Instagram update, the screen IDs at the bottom of
  `app/src/main/java/com/thumbcurfew/app/BlockerService.kt` need updating.
- Google may still reject the Accessibility declaration. If it does, reply to
  the review with the video and the text above; these appeals are routine for
  wellbeing apps.
