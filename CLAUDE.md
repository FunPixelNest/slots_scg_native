# FunPixel Slots (native Android)

Kotlin + Jetpack Compose port of the Unity project `FunPixelNest/slots_android_New`.
Package `com.funpixelnest.slots`. Work branch: `claude/practical-fermat-xk00ny`.
The owner writes in English and Telugu (Telugu in Latin script); reply in English.

## Layout
- `engine/` pure Kotlin slot math, economy, features, quests (unit tests run on the JVM).
- `app/` Compose UI. Key files: `ui/skin/Skin.kt` (shared look), `ui/game/` (GameScreen, Cabinet, ReelsView,
  JackpotBar, GamePopups, BonusGames, GameViewModel), `ui/lobby/`, `ui/flow/FlowScreens.kt` (popups, store,
  quests, reward dialog), `data/AppGraph.kt` (player store, singletons), `ads/` (AdMob, Firebase, interstitial rules).
- `themes/theme_<id>/src/main/assets/themes/<id>/` 23 machines; `theme.json` per theme.
- `tools/` generators: `symbols/` (new symbol art), `economy/model.py`, `store/` (Play icons + screenshots),
  `prototype/screens/` (HTML design mockups), `covers/`, `unity_import/`.
- `store_assets/` Play icons (512) and screenshots (phone 1080x1920, tablet 1600x2560).

## Build and CI
- No Android SDK in the cloud container (Google downloads are blocked); APKs are built by GitHub Actions
  (`.github/workflows/android.yml`) and published to release `test-apk`:
  https://github.com/FunPixelNest/slots_scg_native/releases/download/test-apk/FunPixelSlots-test.apk
- Commit message tags: `[apk-only]` = skip engine tests (~35 min) and screenshots, just build the APK (~4 min);
  `[skip ci]` = no build. The owner often says "don't build" — then use `[skip ci]`.
- Engine tests locally (~25 min, run in background): a settings file that includes only `:engine` with the
  version catalog, then `./gradlew -p <dir> :engine:test`.

## Decisions already made (do not undo without asking)
- **Design:** "arcade night" look based on the owner's BingoFlash project: deep-space navy, glowing blue rims, glossy
  pills, Lilita One gold lettering. Gameplay: compact coins on the right, GRAND light-bulb sign with counter digits +
  MAJOR/MINOR/MINI plaques, symbols straight on the reels (no white tiles), bottom deck = bet + MAX BET left,
  rectangular SPIN right (hold = auto, no AUTO button), small purple "i" paytable by the title. Pink
  "WATCH VIDEO & GET" x2 button with gold x2 burst. Approved mockups: tools/prototype/screens (published artifact
  https://claude.ai/artifact/ECeBTY5quW9cTzwT8B8h7m).
- **Symbols:** original art for all 23 themes in `symbols_v2/`; originals kept, `theme.original.json` backups.
  Revert: `python3 tools/symbols/apply.py --revert`. New symbols have no spin blur or win animation yet.
- **Economy** (Economy.kt; model tools/economy/model.py; test keeps burn/give in 0.4-0.6): burned coins = half
  of free coins given at the minimum bet. Bets 10K..100M, 5-step window, minimum bet rises with level
  (L1 10K, L5 20K, L10 50K, L15 100K, L20 200K, L30 500K, L40 1M, L50 2M, L70 5M). All free rewards are in
  "units" of the minimum bet. Start 1M + welcome 500K. Levels 1-4 fast (XP 3/5/8/12), then 9 x level XP.
  Refill free once per 4 h, else video only. Hold & Spin pay scale 0.86 (RTP ~93%).
- **Ads:** AdMob + mediation adapters (AppLovin, Unity, Mintegral, Liftoff/Vungle); Google TEST ids until real ids
  are set as gradle properties `admob.appId`, `admob.banner`, `admob.interstitial`, `admob.rewarded`.
  3 units: banner (bottom), interstitial, rewarded. Rewarded falls back to the in-app placeholder video.
- **Interstitials** (Remote Config keys, defaults): `interstitial_every_spins`=10 (shown before the spin),
  `interstitial_every_home`=2, `interstitial_every_level_up_close`=2, `interstitial_every_big_win_close`=2,
  `interstitial_every_free_spins_win_close`=2; 0 disables. Free spins don't count.
- **Firebase** (Analytics, Crashlytics, Remote Config) is applied only when `app/google-services.json` exists.
- **App icon:** "777 SLOTS" (store_assets/icons/icon_777.png), adaptive + legacy mipmaps.

## Done for release (Dec 2026)
- Google Play Billing (`data/Billing.kt`, PlayBilling): consumables coins_1..coins_6, welcome_offer, piggy_bank;
  Robolectric tests use PlaceholderBilling. UMP consent before AdMob starts; "Ad privacy options" in Settings.
- Settings links: https://www.funpixelnest.com/funpixel-slots/privacy-policy.html and /terms.html
  (pages in FunPixelNest/funpixelnest-website, branch claude/practical-fermat-xk00ny; live after merge to main).
- compileSdk/targetSdk 36 (AGP 8.11.1), android:appCategory="game".
- store_assets/feature_graphic.png and store_assets/PLAY_LISTING.md (listing text, Play Console answers, products).
- CI tag `[no-publish]`: full checks and build, but the test APK release is not replaced.

## Pending for release
Claude: signed release AAB + size check (owner said later), device test.
Owner: google-services.json, AdMob app id + 3 unit ids + mediation + GDPR/US messages in AdMob, AppLovin line in
app-ads.txt, upload keystore, create the in-app products in Play Console, merge the website branch, Play Console
forms (answers in store_assets/PLAY_LISTING.md), closed test if the account needs it.
