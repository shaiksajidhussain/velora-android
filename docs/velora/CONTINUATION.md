# VELORA Android: continuation checklist

What's left after `v1.0.0-alpha.1`, most useful first. Statuses per feature are in [PARITY.md](PARITY.md).

## To verify (needs a signed-in account or a real device)

- [ ] Library's 6 layouts with a real saved library. Sign in on a test device and compare with `reference-ios/library-gallery.png`.
- [ ] Home's 10 layouts signed in, with Recents leading: compare each with `reference-ios/home-gallery.png`.
- [ ] Player's 13 layouts on audio tracks (*Prefer music-only version* on, or with songs that aren't videos). Compare with `reference-ios/player-gallery.png`.
- [ ] Battery and frame time on a physical phone. Emulator numbers aren't valid for this; see PERFORMANCE.md.
- [ ] Theme from Artwork with a playing song. Import a file exported by the iOS app on a device.

## To build

- [ ] A palette shortcut next to the avatar on Home, as on iOS.
- [ ] A colour wheel in the Custom Theme Studio (it has HEX + HSV sliders now).
- [ ] VELORA layouts for music videos: now the video picture wins, as upstream.
- [ ] Rename internal identifiers (`BitChordApp`, `BitChordPlayback`, `com.music.bitchord` package) only if upstream merges are no longer wanted.
- [ ] A production release key: create one, keep it out of git (`keystore.properties`, git-ignored), then `./gradlew :app:assembleProdRelease`.

## Before publishing

- [ ] Review the README, credits and LICENSE (GPL-3.0 requires the source to be offered with the APK).
- [ ] Push branch `velora/android` and tag `v1.0.0-alpha.1`. **Not pushed yet; this waits on your approval.**
