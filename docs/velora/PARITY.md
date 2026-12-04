# VELORA Android: parity with iOS

Status as of `v1.0.0-alpha.2`. The iOS app (`Velora/App/BitChord`) is the design authority. Screenshots of it are in `reference-ios/`.

✅ done and checked on the emulator · 🟡 done, but only partly checked or partly matching · ⬜ not done

| Area | Status | Notes |
|---|---|---|
| App ID, name, tagline, 7 launcher icons, splash | ✅ | `com.velora.music`; adaptive icons with a themed (monochrome) layer |
| Upstream branding removed from ordinary screens | ✅ | Strings, the shared logo, Replay/lyrics share cards and the export folders (Music/VELORA, …). Log tags, code comments and internal names (`BitChordApp`, `com.music.bitchord` package) stay, to keep upstream merges simple; credit links to BitChord stay on purpose |
| Open Source Credits / GPL notice | ✅ | Settings › Open Source Credits; README |
| Developer profile | ✅ | Photo, bio, skills, projects, 4 links, India; follows the theme |
| Appearance engine (one store, iOS keys) | ✅ | `VeloraAppearance`; 20 unit tests |
| 20 themes + studio slot | ✅ | Names, order and every canvas/card/accent hex checked against iOS `AppearanceTheme.swift` (identical). All upstream screens follow them through the Material ColorScheme |
| Day/night schedule, OLED under Battery Saver | ✅ | Unit tested; the schedule wakes once per change, never on a tick |
| 10 backgrounds with intensity/brightness | ✅ | Still images, rendered once. Liquid Metal checked against a render of the iOS code (same 14 pt blur); fixed a fill bug that left part of it unpainted |
| Custom Theme Studio | ✅ | All editing features. Colour wheel (hue round the rim, saturation outwards) with a Brightness slider and HEX, in place of iOS's system ColorPicker. The 8 templates match iOS `CustomThemes.swift` value for value |
| Import/export JSON compatible with iOS | ✅ | Unit test decodes a file in the iOS shape; exports write every key iOS requires, with UUID ids |
| 14 Experience Packs + custom packs | ✅ | Order and every pack's theme, background, Home, Player, Library and glass checked against iOS `ExperiencePacks.swift` (identical) |
| Home: 20 layouts | 🟡 | The 10 originals plus 10 object layouts (Gallery Wall, Record Crate, Card Deck, Polaroid Wall, Radio Dial, Timeline, Mixtape, Film Strip, Bookshelf, Ticket Stubs), built on iOS first and ported. All but Ticket Stubs checked on the emulator, signed out; Top Picks takes each layout's cards. Signed-in Recents not checked |
| Player: 13 layouts | 🟡 | All built; names and order match iOS. Cinematic, Vinyl and Hi-Fi Studio checked. **Music videos keep upstream's video picture**, so the layouts show on audio tracks only |
| Appearance sheet (Home palette) | ✅ | As on iOS: Experience Packs strip, then Theme, Background, Home, Now Playing, Library and Visual Studio previews; each opens its gallery |
| Player Appearance (player ⋯ menu) | ✅ | As on iOS, plus progress, controls, artwork, spacing and background strips. Changes apply live; checked that playback continued and the queue stayed |
| Progress Bar Studio (9) | 🟡 | Built, with a live preview in the Studio; on the player it applies once options differ from the default |
| Control styles (6), spacing, artwork shape | 🟡 | Built; not visually compared with iOS |
| Mini player (4 styles) | 🟡 | Built; Liquid Glass checked |
| Hide Controls | ✅ | Only the cover until a tap; not kept across launches (as on iOS) |
| Library: 6 layouts | 🟡 | Built. Needs a signed-in library to show saved items; **not checked**, since no account was used |
| Search / Explore / artist / album / playlist pages | 🟡 | Take on the theme and backgrounds; no layout redesign beyond upstream |
| Palette shortcut in the Home top bar | ✅ | Beside the profile in the same glass capsule; opens Appearance |
| Release signing with a production key | ⬜ | Needs your keystore; the alpha APK is signed with the local debug **test** key |

## Gates (final build, `472787ef`+)

- Unit tests: 134 passed, 0 failed (`:sharedUi:jvmTest`), 20 of them VELORA's.
- Lint (`:app:lintProdDebug`): 293 errors, the **same count as the upstream baseline** (`a085ac6f`). Nothing new from VELORA; the one VELORA error found was fixed.
- Builds: `assembleProdDebug` and `assembleProdRelease` (R8-minified) succeed.
- Playback: checked on the emulator in debug and release. The AudioTrack started and the position advanced. Signed out; no account used.
- ANRs: the emulator (2 GB RAM, under heavy load) showed "isn't responding" during startup, for **upstream BitChord as well (3×)**. The release build recovered and played. Check this on a real device.
