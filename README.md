<div align="center">

<img src="app/src/main/res/drawable-nodpi/velora_icon_original.png" alt="VELORA icon" width="128" />

# VELORA for Android

### Feel every sound.

A premium native Android music player: Kotlin and Jetpack Compose, with the design of the VELORA iOS app.

</div>

> **Based on [BitChord](https://github.com/kushagrasinghx/BitChord) by Kushagra Singh, licensed under GPL-3.0.**
> VELORA for Android is a modified version of BitChord, distributed under the same licence ([LICENSE](LICENSE)).
> The upstream README is kept at [docs/UPSTREAM-README.md](docs/UPSTREAM-README.md).

## What VELORA adds

All of it runs on one appearance engine (`sharedUi/.../ui/velora/VeloraAppearance.kt`). It uses the same settings keys and JSON format as the iOS app.

| Area | What's there |
|---|---|
| Themes | 20 themes and a Custom Theme Studio slot. Day/night schedule. Pure black while Battery Saver is on |
| Custom Theme Studio | Colour wheel, brightness and HEX; solid, linear, radial and mesh fills; colour stops, direction and centre; text, accent, card and surface colours; glass, border and corners; live preview; 8 templates; theme from the playing cover; save, use, rename, duplicate, delete, import and export |
| Backgrounds | 10 still backgrounds (Silk, Liquid Metal, Liquid, four Soft gradients, Artwork Adaptive, OLED, Theme), each with intensity and brightness |
| Experience Packs | 14 built-in looks, plus your own packs: save the current look, rename, duplicate, delete, import and export (iOS-compatible JSON) |
| Home | Palette button beside the profile opens Appearance. 10 layouts: Signature, Native Elegance, Cinematic, Mosaic Flow, Editorial Studio, Cover Stories, Compact Daily, Modular Bento, Artist First, Coverflow |
| Player | 13 layouts, including Floating Glass Dock, Vinyl Studio, Orbit Glass, Hi-Fi Studio, Lyrics First and Queue Focus. Hide Controls. **Player Appearance** in the player's ⋯ menu changes layout, progress bar, controls, artwork, spacing and background live |
| Progress Bar Studio | 9 styles, with thickness, thumb, time labels and accent |
| Controls | 6 control styles, spacing, artwork shape, 4 mini-player styles |
| Library | 6 layouts: Standard, Aurora Glass, Mosaic Flow, Liquid Glass, Poster Wall, Index |
| Brand | App ID `com.velora.music`, 7 launcher icons, splash screen, VELORA name throughout |
| About | Developer profile and Open Source Credits |

Battery: backgrounds are drawn once, at low resolution, and cached (at most four). Nothing decorative animates continuously. The vinyl record turns only while a song plays and the Vinyl layout is open. The system's *Remove animations* setting always wins.

## Build

Requirements: JDK 17, the Android SDK (compileSdk 37) and NDK 27.0.12077973 (Gradle installs it).

```bash
./gradlew :app:assembleProdDebug          # debug APKs in app/build/outputs/apk/prod/debug
./gradlew :sharedUi:jvmTest               # unit tests
./gradlew :app:assembleProdRelease        # release (see Signing)
```

**SDK note.** AGP 8.2.1 can't read the platform folder `platforms/android-37.0`. If the build reports *Failed to find target with hash string 'android-37'*, copy that folder to `platforms/android-37`, then set `ApiLevel=37` in its `source.properties`, and in `package.xml` set the path to `platforms;android-37` and api-level to 37.

## Signing

Release builds use `keystore.properties` if it is present. That file and every `*.jks` / `*.keystore` file are git-ignored. Without one, the release build falls back to the local debug **test** key. That APK installs for testing, but it is not a production signing identity.

## Credits

- [BitChord](https://github.com/kushagrasinghx/BitChord) by Kushagra Singh: the upstream app, GPL-3.0.
- VELORA design and Android port by [Shaik Sajid Hussain](https://sanjusazid.vercel.app/).
- Third-party libraries keep their own licences; see the upstream project.

VELORA is not affiliated with YouTube, Google or any music service.
