# Cube Racer - Run To Escape

A native Android 3D-perspective neon arcade endless runner built with **Kotlin**, **Jetpack Compose**, **Material Design 3**, and **Google Mobile Ads (AdMob)**.

- **App Name**: Cube Racer - Run To Escape
- **Package ID**: `com.minutetoplay.cuberacer_runtoescape`
- **Orientation**: Portrait (9:16)

## Architecture
- `core/GameModels.kt` — Data models, 9 cube skins, 8 world themes, 12 levels, 6 power-ups, 6 upgrades, missions, achievements, and save schema.
- `core/SaveManager.kt` — Versioned atomic JSON persistence with backup recovery and non-negative currency validation.
- `core/AudioManager.kt` — Procedural synthwave music loops (`MENU`, `GAMEPLAY`, `INTENSE`) and punchy arcade sound effects + haptic feedback.
- `core/GameStrings.kt` — Live multi-language localization (`en`, `es`, `fr`, `de`, `pt`, `hi`, `ja`).
- `game/GameEngine.kt` — Decoupled 60 FPS runner simulation (3 lanes, jump/fast-drop/slide physics, solvable obstacle spawning, magnet pull, collision/shield handling, particles, world progression).
- `game/GameRenderer.kt` — Hardware-accelerated perspective-3D Canvas renderer with depth sorting, scrolling skyscrapers, hover vehicles, glowing lane rails, obstacles, coins, power-ups, and animated cube mascot.
- `ads/AdConfig.kt` & `ads/AdsManager.kt` — Complete AdMob lifecycle integration (App Open, Banner, Interstitial with frequency cap, Native Advanced, Rewarded, and Rewarded Interstitial ads).
- `viewmodel/GameViewModel.kt` — Coordinates navigation across all 9 screens, shop purchases, upgrades, daily rewards, missions, achievements, and persistence.
- `ui/screens/` — Splash, Main Menu, Level Select / Challenges, Gameplay HUD, Pause Overlay, Cube Garage / Shop, Settings, Game Over, and Level Complete.

## Controls
- **Swipe Left / Right** — Switch between the 3 glowing highway lanes.
- **Swipe Up** — Jump over crates, roadblocks, blades, electric barriers, and road gaps.
- **Swipe Down** — Slide under overhead barriers and laser gates (or fast-drop while airborne).

## AdMob Configuration
Production App ID is declared in `app/src/main/AndroidManifest.xml` via `res/values/strings.xml` (`ad_app_id`).
All 6 Ad Unit IDs are configured verbatim in `app/src/main/java/com/example/ads/AdConfig.kt`.
Debug builds automatically substitute Google's official test unit IDs so testing never triggers invalid-traffic flags; release builds use your production IDs.

## Play Store Assets
All listing copy and graphics are located in `playstore_assets/`:
- `icon_512x512.png`
- `feature_graphic_1024x500.png`
- `phone_screenshot_01_splash.png` .. `phone_screenshot_04_escape_danger.png`
- `PLAYSTORE_LISTING.md`

## Build & Verify
```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```
