# Rhythm UI Migration Playbook for Metrolist (Android)

> **Purpose:** Step-by-step engineering specification for transforming Metrolist's Android UI (`androidApp`) into a faithful recreation of Rhythm's Material 3 Expressive UI (`reference/Rhythm`), **without modifying or breaking Metrolist's YouTube Music backend engine, playback pipeline, database, sync, or Desktop/iOS targets**.
>
> **Designed for Terminal Agent Execution:** Read this document once, follow the **Frozen Boundaries** and **Do-Not-Break Invariants**, and execute **one Task at a time** in order, passing every **Verification Gate** before moving to the next task.

---

## 1. Architectural Strategy (Why This Works Safely)

Metrolist is a **Kotlin Multiplatform (KMP) + Compose Multiplatform** project (`shared`, `androidApp`, `desktopApp`, `iosApp`, `listenTogetherProto`, `opusDecoder`), whereas Rhythm (`reference/Rhythm`) is an **Android-only** app.

Inside Metrolist, Android screens (`androidApp/src/main/kotlin/com/metrolist/android/ui/`) already act as thin hosts around shared ViewModels (`shared/.../viewmodels/`) and `PlaybackController` / `PlayerConnection`. This lets us use a **Strangler-UI Strategy**:

1. **Leave Metrolist's core engine frozen:** InnerTubeX, stream resolution, database, caching, downloads, lyrics fetching, Listen Together, Device Connect, Cast, and Media3 playback remain untouched.
2. **Leave `shared/ui` intact for Desktop & iOS:** Do **not** rewrite `shared/src/commonMain/kotlin/com/metrolist/shared/ui/**` into Android-coupled UI. Desktop (`desktopApp`) and iOS (`iosApp`) depend on `shared/ui`.
3. **Build the Rhythm Design System & Screens inside `androidApp`:**
   - Create a dedicated UI layer under `androidApp/src/main/kotlin/com/metrolist/android/ui/rhythm/`.
   - Port Rhythm's **visual composables, motion specs, shapes, cards, carousels, collapsible headers, mini/full player layouts, and settings visuals** as stateless, pure Compose UI components.
   - Wire those components inside `androidApp`'s existing Navigation 3 entry hosts (`MetrolistApp.kt`, `HomeScreen.kt`, `LibraryScreen.kt`, `SearchScreen.kt`, `AlbumScreen.kt`, `PlaylistScreen.kt`, `ArtistScreenHost.kt`, `SettingsScreen.kt`, `MiniPlayer.kt`) to Metrolist's Koin ViewModels and `LocalPlayerConnection.current`.

---

## 2. Frozen Boundaries (What NEVER to Touch vs. What to Change)

### RED ZONE — FROZEN (DO NOT MODIFY)

Do **not** edit files in these packages unless explicitly authorized for a specific bug:

- **YouTube / InnerTube / Stream Engine:**
  - `shared/src/commonMain/kotlin/com/metrolist/shared/api/**`
  - `shared/src/commonMain/kotlin/com/metrolist/shared/youtube/**` (including `SharedModule.kt`, `DefaultStreamResolver`, `YouTubeCipherService`, `ClientHealthTracker`)
  - `shared/src/commonMain/kotlin/com/metrolist/shared/state/**`
  - `shared/src/commonMain/kotlin/com/metrolist/shared/auth/**`
- **Database, Storage, Sync, Import, Features:**
  - `shared/src/commonMain/kotlin/com/metrolist/shared/db/**` (never touch Room 3 entities, DAOs, or migrations)
  - `shared/src/commonMain/kotlin/com/metrolist/shared/backup/**`, `cast/**`, `deviceconnect/**`, `listentogether/**`, `playback/**`, `playlist/**`, `playlistimport/**`, `recognition/**`, `repository/**`, `scrobble/**`, `storage/**`, `update/**`
  - `shared/src/commonMain/kotlin/com/metrolist/shared/viewmodels/**` (keep ViewModel business logic untouched; map `uiState` inside `androidApp` instead)
- **Android Playback & Services:**
  - `androidApp/src/main/kotlin/com/metrolist/android/playback/**` (`PlayerConnection`, `PlaybackService`, `AudioCacheManager`, `SongDownloadManager`, `AndroidPlaybackController`, `AndroidQueueCoordinator`, etc.)
  - `androidApp/src/main/kotlin/com/metrolist/android/backup/**`, `carlights/**`, `cast/**`, `deviceconnect/**`, `listentogether/**`, `playlistimport/**`, `recognition/**`, `scrobble/**`, `spotifyimport/**`, `update/**`
  - `androidApp/src/main/kotlin/com/metrolist/android/di/AppModule.kt` (keep backend bindings frozen)
- **Other Platforms & Submodules:**
  - `desktopApp/**`, `iosApp/**`, `listenTogetherProto/**`, `metroproto/**`, `opusDecoder/**`
- **Shared Cross-Platform UI:**
  - `shared/src/commonMain/kotlin/com/metrolist/shared/ui/**` (leave untouched so Desktop and iOS stay working — exception: reading helpers from `ShapeUtils.kt`, `BlurCompat.kt`, `ArtworkBackgroundShader.kt`, `MetrolistIcons`, `LyricsView`, `QueueScreen` is encouraged)
- **Translated Locale Catalogs & Versioning:**
  - `shared/src/commonMain/composeResources/values-*/strings.xml` (NEVER manually edit non-English catalogs; Weblate manages them)
  - `gradle.properties` `appVersion` (NEVER bump `appVersion`)
  - `reference/**` (treat `reference/Rhythm` strictly as read-only reference)

### GREEN ZONE — SAFE TO CREATE / MODIFY

- `androidApp/src/main/kotlin/com/metrolist/android/ui/rhythm/**` (new Rhythm design system, tokens, components, and screen/player implementations)
- `androidApp/src/main/kotlin/com/metrolist/android/ui/**` (Android host wrappers: `MetrolistApp.kt`, `Navigation.kt`, `MiniPlayer.kt`, `screens/**`, `menu/**`, `theme/**`)
- `androidApp/src/main/res/**` (only non-string assets if needed, e.g., optional `res/font/geom.ttf`; **never** create `androidApp/src/main/res/values/strings.xml`)
- `shared/src/commonMain/composeResources/values/strings.xml` (English UI strings **only**)
- `shared/src/commonMain/kotlin/com/metrolist/shared/constants/PreferenceKeys.kt` and `shared/src/commonMain/kotlin/com/metrolist/shared/settings/Settings.kt` (additive Rhythm UI preference keys **only**; never rename, delete, or change types/defaults of existing backend/shared keys)

---

## 3. Critical Rules & Traps ("Where Not to Fall Off")

### Trap 1: Copying Rhythm's State Singletons (`AppSettings.getInstance` / `MusicViewModel`)
- **What Rhythm does:** Rhythm screens and components directly call `AppSettings.getInstance(context)` (7,305-line `SharedPreferences` singleton), `PlaybackStatsRepository.getInstance(context)`, and an 11,111-line `MusicViewModel` (`AndroidViewModel`), plus `Toast.makeText(...)` and `context as android.app.Activity`.
- **What you MUST do:** Strip every reference to `AppSettings.getInstance` and Rhythm's `MusicViewModel`. Make every ported Rhythm component **stateless** (accepting explicit state parameters and lambdas) or read directly from `Settings.shared` (`com.metrolist.shared.settings.Settings`) and Metrolist's Koin ViewModels (`HomeViewModel`, `LibraryViewModel`, `SearchViewModel`, `AlbumViewModel`, `ArtistViewModel`, `PlaylistViewModel`, `PlayerViewModel`, `PlaybackViewModel`, `HistoryViewModel`, `StatsViewModel`).

### Trap 2: Replacing Navigation 3 with Navigation Compose 2
- **What Rhythm does:** Uses `androidx.navigation:navigation-compose` (`2.10.2`), string routes, and `NavHostController`.
- **What you MUST do:** Keep Metrolist's **AndroidX Navigation 3** (`navigation3-runtime` / `navigation3-ui` `1.3.0-alpha05`), `Navigator`, `Screen` `NavKey`s (`shared/.../ui/navigation/Screen.kt`), `DetailViewModelNavEntryDecorator`, `NavigationBackHandler`, and `NavDisplayZIndexFallback` (`androidApp/build.gradle.kts`). Replace **only** the visual bars (`Navigation.kt`) and the screen composables rendered inside `getEntryProvider` (`MetrolistApp.kt`).

### Trap 3: Violating Compose Multiplatform Strings & Build Checks
- **Rule:** Never hardcode user-facing English strings in Kotlin. Never create `androidApp/src/main/res/values/strings.xml`. Never use Android `\'` or `%%` escapes in `shared/src/commonMain/composeResources/values/strings.xml`.
- **Why:** `GenerateAndroidStringsTask` in `androidApp/build.gradle.kts` scans `androidApp/src` for `R.string.*` and generates Android string XMLs from the shared Compose catalog. In Compose code, import `com.metrolist.shared.generated.resources.Res` and use `stringResource(Res.string.<key>)` / `pluralStringResource(Res.plurals.<key>, ...)`. Use **plain** apostrophes `'` and single `%` in `values/strings.xml`.
- **Never** add/edit/delete keys in `values-*/strings.xml`.

### Trap 4: Coil 2 vs. Coil 3 & Image Requests
- **What Rhythm does:** `coil.compose.AsyncImage`, `coil.request.ImageRequest` (Coil `2.7.0`).
- **What Metrolist uses:** Coil `3.6.3` (`coil3.compose.*`, `coil3.request.ImageRequest`) and `com.metrolist.shared.ui.components.images.AsyncImage`. Always convert Coil 2 imports and APIs to Coil 3 / Metrolist's `AsyncImage`.

### Trap 5: `minSdk = 24` vs. Rhythm's `minSdk = 26` & API 33+ Shaders
- Metrolist supports **Android 7.0 (`minSdk = 24`)**, while Rhythm targets `minSdk = 26`.
- `BeatSyncFluidBackground` uses `android.graphics.RuntimeShader` (AGSL), which requires **API 33+ (`TIRAMISU`)**. Always gate AGSL shaders with `Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU`.
- Rhythm's `AmbientBackdrop` uses Compose `Modifier.blur(80.dp)`, which only applies `RenderEffect` on **API 31+** (invisible/unblurred on API 24–30). Use Metrolist's `ArtworkTextureBlur` / `ArtworkBackgroundShader` / `BlurCompat` fallback on API < 31 so player backdrops never turn into raw unblurred images on older Android versions.
- Guard any `java.time.*` calls (desugaring is enabled in `androidApp/build.gradle.kts`, or prefer `kotlinx.datetime` / `Calendar`).

### Trap 6: Dropping YouTube Music Capabilities During UI Overhaul
Rhythm is primarily an offline file player (plus Jellyfin/Subsonic "Go" mode). Metrolist is a full YouTube Music client. **Every redesigned screen must retain clean UI entry points for Metrolist-only capabilities:**
- **Global Shell:** `PlaylistImportProgressCard`, `DynamicNotificationPill` snackbar, `BottomSheetMenu`, `ContinuePlayback` dialog, `ListenTogetherPlaybackRequestHandler`, Picture-in-Picture (`isInPipMode`), `LocalMiniPlayerBottomInset`, TV/keyboard focus handling (`focusOutline`, `tvFocusHighlight`), and Android 15+ caption bar (`shouldUseDesktopCaption`).
- **Home:** `ChipShelf` (YouTube mood/activity chips), `SpeedDialGrid` / Speed Dial items, continuation pagination (`HomePaginationTrigger`), `WrappedHomeCard`, Hidden Home Items undo snackbar, Offline mode banner, and Account menu.
- **Player:** Audio/Video mode toggle + `MusicVideoSurface` + Video Fullscreen + PiP, YouTube Canvas (`AnimatedCoverVideo`), Cast dialog, Device Connect (`PlayerDeviceConnectSheet`), Listen Together guest restrictions/room controls, SponsorBlock, `LyricsView` (word-by-word, translation, AI/offset editor, share image), Queue radio chips & suggested tracks, `MetroEq`, Sleep Timer, Speed & Pitch.
- **Library & Details:** Local vs synced YouTube playlists, owned vs read-only playlist controls, playlist track drag-reordering & playlist suggestions, playlist cover editing, album/artist subscribe + `SubscribeConfetti`, Podcast shows & episodes (`PodcastScreen`), Downloads & Cache status badges, Multi-selection toolbar (`SelectionToolbar`).

### Trap 7: `MaterialShapes` Path Reuse & 60fps Recomposition
- As documented in `shared/.../utils/ShapeUtils.kt`, Material's default `toShape()` reuses a `Path` instance; use Metrolist's `FittedPolygonShape` / `toPolygonShape()` or Rhythm's cached matrix-scaled `Path` builder in `MaterialShapesUtils.kt` (creating a fresh scaled `Path` safely).
- Keep playback progress reads **deferred via lambdas** (`progress: () -> Float`) inside `DrawScope` / `graphicsLayer` so the full player and mini-player do **not** recompose 60 times per second during playback.
- Do not break `NavDisplayZIndexFallback` or `PlayerSheetContainer` / `BottomSheet` collapse/expand contracts when dragging down or pressing Back.

### Trap 8: Project Code Quality Rules (`AGENTS.md`)
- Use proper `import` statements; **never** write inline fully qualified class names (`com.metrolist...Foo`) in code.
- Format all changed Kotlin files with `./gradlew :androidApp:ktlintFormat` (and `:shared:ktlintFormat` if `Settings.kt` / `PreferenceKeys.kt` changed).
- Do not add unit tests for UI/ViewModels/layout/motion (per `AGENTS.md` Tests policy). Only keep/run existing backend & resource checks.
- Note on upstream vs personal fork: `AGENTS.md` is Metrolist's upstream policy (e.g., keeping stock M3 `Slider` on `DEFAULT` player and rejecting audio visualizers / Liquid Glass). Since your goal is a personal/custom Rhythm-style UI fork, follow Rhythm's design while preserving `strings.xml`, `ktlint`, and non-destructive separation.

---

## 4. Reference File Mapping (Metrolist <-> Rhythm)

Use this lookup table whenever implementing a task instead of searching blindly:

| Surface | Metrolist Entry / Host (Modify Wiring Here) | Metrolist Data / Backend Source (Read Only) | Rhythm Visual Reference (`reference/Rhythm/app/src/main/java/chromahub/rhythm/app/...`) |
| --- | --- | --- | --- |
| **Theme & Colors** | `androidApp/.../ui/theme/Theme.kt`, `Type.kt` | `shared/.../ui/theme/CommonTheme.kt` (`materialKolor`), `Settings.shared` | `shared/presentation/theme/Theme.kt`, `Color.kt`, `Type.kt`, `Dimensions.kt` |
| **Shapes** | `androidApp/.../ui/rhythm/theme/` | `shared/.../ui/utils/ShapeUtils.kt` (`toPolygonShape`), `MaterialShapes` | `shared/presentation/theme/MaterialShapesUtils.kt`, `Shape.kt`, `shared/presentation/components/common/ExpressiveShapeProvider.kt` |
| **Icons** | `shared/.../ui/icons/MetrolistIcons.kt` | `MetrolistIcons.Outlined/Filled/Rounded` | `shared/presentation/components/icons/RhythmIcons.kt`, `RhythmIcon.kt` |
| **Core Components** | `androidApp/.../ui/rhythm/components/` | `Settings.shared`, `Res.string.*` | `shared/presentation/components/common/ExpressiveComponents.kt`, `RhythmButtonGroup.kt`, `RhythmDesignComponents.kt`, `CollapsibleHeader.kt`, `ExpressiveScrollBar.kt`, `WaveSlider.kt`, `ProgressBarStyles.kt`, `Loaders.kt` |
| **Root Shell & Nav** | `androidApp/.../ui/MetrolistApp.kt`, `Navigation.kt` | `Navigator`, `NavigationState`, `Screen` (`shared/.../ui/navigation/Screen.kt`) | `features/local/presentation/navigation/LocalNavigation.kt` (L1600–1940), `shared/presentation/components/common/ExpressiveNavigation.kt` |
| **MiniPlayer & Sheet** | `androidApp/.../ui/components/MiniPlayer.kt`, `MetrolistApp.kt` (`BottomSheet`) | `LocalPlayerConnection.current`, `PlayerViewModel` | `shared/presentation/components/player/MiniPlayer.kt`, `ExpressiveMiniPlayer.kt`, `MaterialMiniPlayer.kt`, `MorphingPlayPauseButton.kt`, `RhythmPlayerSheet.kt` |
| **Full Player** | `androidApp/.../ui/player/` (wrapped from `MetrolistApp.kt`) | `PlayerViewModel`, `PlaybackController`, `AndroidPlayerPlatform`, `LyricsView`, `QueueScreen` | `shared/presentation/screens/player/PlayerScreen.kt`, `ExpressivePlayerScreen.kt`, `MaterialPlayerScreen.kt`, `AmbientBackdrop.kt`, `BeatSyncFluidBackground.kt` |
| **Home** | `androidApp/.../ui/screens/HomeScreen.kt` | `HomeViewModel.shared.uiState`, `GlobalYouTubeRepository` | `features/local/presentation/screens/HomeScreen.kt` (`ModernScrollableContent`, `ModernFeaturedSection`, `ModernAlbumCard`, `ModernSectionTitle`) |
| **Library** | `androidApp/.../ui/screens/LibraryScreen.kt` | `LibraryViewModel.shared`, `MusicDatabase` | `features/local/presentation/screens/LibraryScreen.kt` |
| **Search** | `androidApp/.../ui/screens/SearchScreen.kt` | `SearchViewModel.shared` | `shared/presentation/screens/UniversalSearchScreen.kt` |
| **Album / Playlist / Artist** | `androidApp/.../ui/screens/AlbumScreen.kt`, `PlaylistScreen.kt`, `AutoPlaylistScreen.kt`, `ArtistScreenHost.kt`, `PodcastScreen.kt`, `BrowseScreen.kt`, `HomeSectionScreen.kt` | `AlbumViewModel`, `PlaylistViewModel`, `ArtistViewModel`, `BrowseViewModel` | `features/local/presentation/screens/AlbumDetailScreen.kt`, `PlaylistDetailScreen.kt`, `ArtistDetailScreen.kt` |
| **Menus & Sheets** | `androidApp/.../ui/component/BottomSheetMenu.kt`, `androidApp/.../ui/menu/*` | `SongMenu`, `AlbumMenu`, `ArtistMenu`, `PlaylistMenu`, `QueueMenu`, `SongDetailsSheet` | `shared/presentation/components/bottomsheets/RhythmAdaptiveModalSheet.kt`, `SongOverflowBottomSheet.kt`, `QueueBottomSheet.kt`, `SongInfoBottomSheet.kt`, `AddToPlaylistBottomSheet.kt`, `common/RhythmGroupedMenu.kt` |
| **Settings & Stats** | `androidApp/.../ui/screens/SettingsScreen.kt`, `settings/*` | `Settings.shared`, `SharedSettingsHost`, `StatsViewModel` | `shared/presentation/screens/settings/SettingsScreen.kt`, `Material3SettingsGroup.kt`, `RhythmStatsScreen.kt` |

---

## 5. Task-Wise Execution Plan

> **Agent Execution Protocol:** Work through **Tasks 0 -> 9** sequentially. Complete **one task at a time**, run its **Verification Gate**, and update the **Progress Ledger** (Section 7) before ending or starting the next task. Never batch unrelated tasks together.

---

### Task 0: Baseline Verification & Branch Setup
**Goal:** Confirm the unedited Metrolist repository builds cleanly and establish a safe rollback point.

**Do:**
1. Check `git status` and ensure a clean branch (e.g., `git checkout -b feat/rhythm-ui`).
2. Run baseline checks:
   ```bash
   ./gradlew :androidApp:assembleDebug :androidApp:ktlintCheck :shared:testAndroidHostTest
   python3 scripts/check_compose_resource_escapes.py
   python3 scripts/check_translation_mechanics.py
   ```
3. Inspect `androidApp/src/main/kotlin/com/metrolist/android/ui/MetrolistApp.kt` and `Navigation.kt` to confirm current integration points.

**Do NOT:**
- Do not modify any code yet.
- Do not bump `appVersion`.

**Verification Gate 0:** All baseline Gradle and Python checks pass with exit code 0.

---

### Task 1: Rhythm Design Tokens, Palette Presets, Typography & Expressive Shapes
**Goal:** Establish Rhythm's visual foundation (`Color`, `Shapes`, `Dimensions`, `Typography`, and 35+ `ExpressiveMaterialShape` targets) inside `androidApp` without breaking Metrolist's dynamic theming.

**Files to inspect first:**
- `androidApp/src/main/kotlin/com/metrolist/android/ui/theme/Theme.kt`, `Type.kt`
- `shared/src/commonMain/kotlin/com/metrolist/shared/ui/theme/CommonTheme.kt`, `Shapes.kt`
- `shared/src/commonMain/kotlin/com/metrolist/shared/ui/utils/ShapeUtils.kt`
- `shared/src/commonMain/kotlin/com/metrolist/shared/constants/PreferenceKeys.kt` & `Settings.kt`
- `reference/Rhythm/.../shared/presentation/theme/{Color.kt, Shape.kt, Dimensions.kt, Type.kt, MaterialShapesUtils.kt}`
- `reference/Rhythm/.../shared/presentation/components/common/ExpressiveShapeProvider.kt`

**Do:**
1. Add additive Rhythm UI preferences to `PreferenceKeys.kt` and `Settings.kt` (under `Settings.shared`):
   - Per-target shape IDs (`ALBUM_ART`, `PLAYER_ART`, `SONG_ART`, `PLAYLIST_ART`, `ARTIST_ART`, `PLAYER_CONTROLS`, `MINI_PLAYER`, default `"ROUNDED_SQUARE"` or sensible M3 defaults)
   - Rhythm visual options (e.g., `rhythmThemeIntensity`, `rhythmAmbientBackdropEnabled`, `rhythmAmbientBackdropIntensity`, `rhythmAgslFluidBackdropEnabled`, `rhythmProgressStyle`, `rhythmProgressThumbStyle`, `rhythmMorphingPlayButton`, `rhythmHomeShowGreeting`, `rhythmHomeShowDiscoverCarousel`)
2. Create `androidApp/src/main/kotlin/com/metrolist/android/ui/rhythm/theme/`:
   - `RhythmColors.kt`: Rhythm's M3 baseline color tokens (`#6750A4`, `#FAF5FF` light surface, `#141218` dark surface, container elevations) + Rhythm preset theme definitions compatible with Metrolist's `themeColorScheme` (`materialKolor`).
   - `RhythmShapes.kt`: `ExpressiveShapes` (`28.dp`, `24.dp`, `16.dp`, `12.dp`, `8.dp`, Squircle tokens `32.dp`, `28.dp`, `20.dp`, `14.dp`) + `MusicShapes`.
   - `RhythmDimensions.kt`: `RhythmSpacing` (`4/8/16/24/32/48/64.dp`) and `RhythmMusicDimensions` (`listItemHeight = 72.dp`, `albumCoverSize = 280.dp`, etc.).
   - `RhythmExpressiveShapes.kt`: Port `ExpressiveMaterialShape` (all 35 `MaterialShapes` polygons) and `ExpressiveShapeTarget` + `rememberRhythmExpressiveShapeFor(...)` backed by `Settings.shared` and safe `Path` scaling (reusing `FittedPolygonShape` / `toPolygonShape()` patterns so `Path` instances are never mutated across layers).
3. Wire Rhythm's palette presets / optional `geom.ttf` font (if copied into `androidApp/src/main/res/font/geom.ttf` or registered via `Type.kt`) into `androidApp/.../ui/theme/Theme.kt` cleanly while keeping `SystemDynamicColorScheme` and `pureBlack` intact.

**Do NOT:**
- Do not replace `CommonTheme.kt` in `shared` with Android-only `com.google.android.material.color.utilities`.
- Do not break existing `ThemeMode`, `ThemePaletteStyle`, `pureBlack`, or `SystemBarAppearance`.

**Verification Gate 1:** `./gradlew :androidApp:assembleDebug :androidApp:ktlintCheck :desktopApp:compileKotlinJvm` passes.

---

### Task 2: Stateless Rhythm Core Component Library
**Goal:** Port Rhythm's reusable Compose primitives into `androidApp/src/main/kotlin/com/metrolist/android/ui/rhythm/components/` with **zero coupling** to Rhythm's singletons or `MusicViewModel`.

**Files to reference:**
- `reference/Rhythm/.../shared/presentation/components/common/{RhythmDesignComponents.kt, RhythmButtonGroup.kt, ExpressiveComponents.kt, CollapsibleHeader.kt, ExpressiveScrollBar.kt, WaveSlider.kt, ProgressBarStyles.kt, Loaders.kt, RhythmGroupedMenu.kt, MarqueeText.kt, EdgeBlend.kt}`
- `reference/Rhythm/.../shared/presentation/components/Material3SettingsGroup.kt`
- `reference/Rhythm/.../shared/presentation/components/bottomsheets/RhythmAdaptiveModalSheet.kt`
- `reference/Rhythm/.../shared/presentation/components/player/{PlayingEqIcon.kt, MorphingPlayPauseButton.kt}`

**Do:**
1. **Cards & Settings Primitives (`RhythmCards.kt`, `RhythmSettingsComponents.kt`):**
   - `RhythmCardGroup` (`RoundedCornerShape(28.dp)`, `surfaceContainerLow`, 0dp elevation), `RhythmPreferenceCategory`, `RhythmSettingsToggle`, `SettingsPalettes` (Pixel-style tinted 40dp circular icon badges: `Amber`, `Yellow`, `Emerald`, `Purple`, `SkyBlue`, `Rose`, `Orange`, `Cyan`, `Coral`, `Teal`, `Slate`, `Lime`), and grouped settings items with press-corner morphing.
2. **Spring Button Groups (`RhythmButtonGroup.kt`):**
   - `RhythmGroupedButton`, `RhythmButtonWeighted`, `RhythmToggleButtonGroup`, `RhythmDetailActionButton` (bouncy `Spring.DampingRatioLowBouncy` weight animation + animated inner/outer corner radii on selection/press).
3. **Collapsible Header (`RhythmCollapsibleHeader.kt`):**
   - `RhythmCollapsibleHeaderScreen` using `LargeTopAppBar` + `TopAppBarDefaults.exitUntilCollapsedScrollBehavior()`, supporting Metrolist's back button, action slots, optional header subtitle/content, and `WindowInsets` safety (do **not** double-consume status bar insets).
4. **Expressive Fast Scrollbar (`RhythmExpressiveScrollBar.kt`):**
   - `ExpressiveScrollBar` for `LazyListState` and `LazyGridState` with draggable pill thumb and floating alphabetical/section label popup.
5. **Wave Slider, Progress Bars & Loaders (`RhythmProgressComponents.kt`):**
   - `WaveSlider` (`ProgressStyle`, `ThumbStyle`, `StyledProgressBar` with `valueProvider: () -> Float` deferred reads), `M3LinearLoader`, `M3CircularLoader`, `PlaybackBufferingLoader`, `PlayingEqIcon`.
6. **Edge Blend, Marquee & Adaptive Modal Sheet (`RhythmContainers.kt`):**
   - `horizontalEdgeBlend`, `AutoScrollingTextOnDemand`, `RhythmAdaptiveModalSheet` (bottom sheet on compact phones, centered scaled dialog on tablets), `RhythmGroupedMenu`.
7. Add any new generic UI strings to `shared/src/commonMain/composeResources/values/strings.xml` and access via `stringResource(Res.string.<key>)`.

**Do NOT:**
- Do not use `AppSettings.getInstance(context)` inside any component; accept parameters with defaults from `Settings.shared` or caller lambdas.
- Do not import `coil.*` (Coil 2); use `coil3.*` or Metrolist's `AsyncImage`.
- Do not add audio visualizers or microphone-based PCM hooks unless gated; `PlayingEqIcon` should animate cleanly from `isPlaying: Boolean`.

**Verification Gate 2:** `./gradlew :androidApp:assembleDebug :androidApp:ktlintCheck` + string scripts pass.

---

### Task 3: Root Shell, Top App Bar & Expressive Navigation Chrome
**Goal:** Restyle Metrolist's top-level navigation chrome (`Navigation.kt` & `MetrolistApp.kt`) to replicate Rhythm's Floating Pill Navigation Bar, Detached Circular Search Button, and Docked Curved-Fillet Navigation Bar while preserving Navigation 3 and all adaptive/TV/inset invariants.

**Files to inspect & update:**
- `androidApp/src/main/kotlin/com/metrolist/android/ui/Navigation.kt`
- `androidApp/src/main/kotlin/com/metrolist/android/ui/MetrolistApp.kt`
- `androidApp/src/main/kotlin/com/metrolist/android/ui/component/FloatingTopAppBar.kt`
- `reference/Rhythm/.../features/local/presentation/navigation/LocalNavigation.kt` (L1600–1940, L5034–5250)
- `reference/Rhythm/.../shared/presentation/components/common/ExpressiveNavigation.kt`

**Do:**
1. **Floating Bottom Navigation Mode (matching Rhythm `LocalNavigation.kt`):**
   - Pill `Surface(shape = CircleShape, color = surfaceContainer, tonalElevation = 3.dp)` with spring-animated `primaryContainer` pill indicator (`DampingRatioMediumBouncy`) and horizontal `AnimatedVisibility` label reveal on the active item.
   - Detached circular Search button beside the pill (preserving Metrolist's `searchLongPressModifier` for voice search / song recognition!).
2. **Docked Bottom Navigation Mode:**
   - Implement Rhythm's signature `24.dp` **concave inverted corner fillets** drawn above the `NavigationBar` (`Canvas` arc cutouts matching `surfaceContainer`), supporting Metrolist's `slimNavBar` (icon-only) setting.
3. **Navigation Rail (Medium/Expanded screens & Tablets):**
   - Match Rhythm's `LocalNavigationRail` visual treatment while keeping Metrolist's `AdaptiveLayout` breakpoints (`compact < 600dp`, `medium >= 600dp`, `expanded >= 840dp`) and `focusRequester` / TV focus support.
4. **Preserve Global Metrolist Overlays in `MetrolistApp.kt`:**
   - Keep `NavDisplay` + `rememberSceneState` + `NavigationBackHandler` + `DetailViewModelNavEntryDecorator` intact.
   - Keep `PlaylistImportProgressCard`, `DynamicNotificationPill` snackbar host, `BottomSheetMenu`, `ListenTogetherPlaybackRequestHandler`, `ContinuePlayback` dialog, and `isInPipMode` overlay intact.
   - Keep `LocalMiniPlayerBottomInset` calculation accurate so lists always clear both the navigation bar and floating/attached mini-player!

**Do NOT:**
- Do not change `Screen` sealed class routes or remove `Navigation.kt`'s `visibleNavigationItems()` / `visibleSidebarScreens()` logic.
- Do not break Android TV D-pad focus traversal or predictive Back (`routeBackDispatcher`).

**Verification Gate 3:** `./gradlew :androidApp:assembleDebug :androidApp:lintDebug :androidApp:ktlintCheck` passes. Manually verify floating nav, docked nav, rail transition, search long-press, and back stack.

---

### Task 4: Rhythm MiniPlayer & Persistent Morphing Player Sheet
**Goal:** Give the MiniPlayer and collapsed-to-expanded sheet transition Rhythm's exact Expressive pill look, morphing play/pause cookie button, and 1:1 track-swipe carousel physics while retaining Metrolist's `PlayerViewModel`, video preview, and dismiss-to-stop behavior.

**Files to inspect & update:**
- `androidApp/src/main/kotlin/com/metrolist/android/ui/components/MiniPlayer.kt`
- `androidApp/src/main/kotlin/com/metrolist/android/ui/MetrolistApp.kt` (L830–965, L1879–2016)
- `shared/src/commonMain/kotlin/com/metrolist/shared/ui/components/BottomSheet.kt` & `PlayerSheetContainer.kt`
- `reference/Rhythm/.../shared/presentation/components/player/{MiniPlayer.kt, ExpressiveMiniPlayer.kt, MaterialMiniPlayer.kt, MorphingPlayPauseButton.kt, MiniPlayerMotion.kt, RhythmPlayerSheet.kt}`

**Do:**
1. Port Rhythm's `MorphingPlayPauseButton` (`Circle` <-> `Cookie9Sided` morph with slow continuous rotation while playing and smooth emphasized deceleration when paused + `M3CircularLoader` when buffering).
2. Port Rhythm's `RhythmExpressiveMiniPlayer` & `RhythmMaterialMiniPlayer` into `androidApp/.../ui/rhythm/player/`:
   - **Expressive MiniPlayer:** Pill container (`CircleShape` or configurable corner radius), integrated animated progress backdrop fill behind the pill, expressive-shaped artwork (`ExpressiveShapeTarget.MINI_PLAYER`), directional horizontal swipe carousel physics to skip Next/Previous (`seekToNext` / `seekToPrevious`), swipe-up to expand, swipe-down to dismiss, and `MorphingPlayPauseButton`.
   - **Material MiniPlayer:** Top drag handle divider, padded `StyledProgressBar`, artwork with live/status badge, marquee title/artist + duration chip, `MorphingPlayPauseButton`, and tonal Next button.
   - **Video in MiniPlayer:** Preserve Metrolist's `PlayVideosInMiniPlayer` support inside the mini-player artwork slot when `isVideoModeActive` is true.
3. Wire into `androidApp/.../ui/components/MiniPlayer.kt` (keeping desktop-mode `DesktopMiniPlayerContent` intact for DeX/desktop windows!).
4. Keep Metrolist's persistent `BottomSheet` (`PlayerSheetContainer`) or ensure `playerBottomSheetState`, `prepareDismissal`, `LocalMiniPlayerBottomInset`, and `NavDisplay` back precedence (`playerHandlesBack`) remain 100% synchronized.

**Do NOT:**
- Do not break `playerConnection.prepareDismissal()` (swiping away mini-player must still cleanly stop/clear playback).
- Do not let the collapsed mini-player run a 60fps coroutine loop when backgrounded, paused, or fully expanded (`docs/checks.md`). Use `() -> Float` progress providers in draw/layout phase.

**Verification Gate 4:** `./gradlew :androidApp:assembleDebug :androidApp:ktlintCheck`. Verify expand/collapse drag, reversal mid-drag, swipe-left/right track skip, swipe-down dismiss, video thumbnail preview, and IME keyboard hiding.

---

### Task 5: Full Player Screen (Rhythm Expressive & Material Variants + Backdrops + Queue/Lyrics)
**Goal:** Build Rhythm's flagship full-screen player (`ExpressivePlayerScreen` + `MaterialPlayerScreen` layouts) on top of Metrolist's `PlayerViewModel` and `PlaybackController`, preserving every YouTube Music playback feature.

**Files to inspect & update:**
- `androidApp/src/main/kotlin/com/metrolist/android/ui/MetrolistApp.kt` (L1982–2016)
- `androidApp/src/main/kotlin/com/metrolist/android/ui/player/AndroidPlayerPlatform.kt`
- `shared/src/commonMain/kotlin/com/metrolist/shared/ui/player/PlayerScreen.kt` (inspect to ensure full feature parity!)
- `shared/src/commonMain/kotlin/com/metrolist/shared/ui/components/ArtworkBackgroundShader.kt` & `BlurCompat.kt`
- `reference/Rhythm/.../shared/presentation/screens/player/{PlayerScreen.kt, ExpressivePlayerScreen.kt, MaterialPlayerScreen.kt, SeekIntervalPolicy.kt}`
- `reference/Rhythm/.../shared/presentation/components/player/{AmbientBackdrop.kt, BeatSyncFluidBackground.kt}`

**Do:**
1. Create `RhythmFullPlayerHost` in `androidApp/.../ui/rhythm/player/` called from `MetrolistApp.kt` (keep `Tv` / `Desktop` fallback or support them cleanly) observing `PlayerViewModel`, `PlaybackController`, `LocalPlayerConnection`, and `AndroidPlayerPlatform`.
2. **Backdrops (`RhythmPlayerBackdrop.kt`):**
   - **Ambient Backdrop:** Blurred artwork layer (use `BlurCompat` / `ArtworkTextureBlur` on API < 31 so Android 7–10 never lose blur!) + luminance-aware wash + subtle infinite scale drift (`1.0f..1.07f`) + top-half clear artwork `DstIn` gradient mask (`clearArtworkAlpha`).
   - **AGSL Fluid Backdrop (API 33+):** Port `BeatSyncFluidBackground` guarded by `Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU`, driven smoothly by playback state/time (without requiring Rhythm's native C++ audio PCM engine; fall back cleanly to `AmbientBackdrop` below API 33).
   - **Dynamic Artwork Accent & Solid Modes:** Reuse Metrolist's `PlayerViewModel` `artworkColors` / `ThemeColorExtractor` (`materialKolor`) so text, play button, and chips stay high-contrast in both light and dark themes.
3. **Expressive Player Portrait & Tablet/Landscape Layouts:**
   - **Top Bar:** Collapse button, queue position / source context pill ("Playing from ..."), Song/Video segmented toggle (when `isVideoAvailable`), Cast / Device button, More menu.
   - **Artwork Slot:** Animated `artworkScale` (`0.85f` paused -> `1.0f` playing), animated corner radius (`48.dp` -> `32.dp`) wrapped in `ExpressiveShapeTarget.PLAYER_ART` polygon shape, horizontal swipe-to-skip with neighboring artwork preview, double-tap/tap controls — and seamlessly switches to Metrolist's `MusicVideoSurface` (with fullscreen & PiP buttons) or `AnimatedCoverVideo` (YouTube Canvas) when active!
   - **Signature Expressive Transport Grid (from `ExpressivePlayerScreen.kt` L1550–1730):**
     - Row 1: Wide `RhythmPlayButton` (`Modifier.weight(1f)`, morphing pill/squircle) + `RhythmControlButton` (`SkipNext`).
     - Row 2: `RhythmControlButton` (`SkipPrevious`) + `Column(Modifier.weight(1f))` containing `StyledProgressBar` / `WaveSlider` (or `M3LinearLoader` while buffering) + `currentTimeStr` / optional `-10s` & `+10s` quick-seek chips / `totalTimeStr`.
   - **Bottom Action Pill Row (`RhythmGroupedButton`):**
     - Customizable action pins (`LYRICS`, `FAVORITE`, `QUEUE`, `VIDEO`, `CAST`, `TIMER`, `SPEED_PITCH`, `EQUALIZER`, `ADD_TO_PLAYLIST`, `SHARE`, `MORE`), opening Metrolist's real sheets/dialogs (`AndroidPlayerMenu`, `SleepTimerDialog`, `CastDeviceDialog`, `PlayerDeviceConnectSheet`, `MetroEq`, `TempoPitchControls`).
4. **Material Player Variant (`MaterialPlayerScreen`):**
   - Also implement Rhythm's `MaterialPlayerScreen` layout option for users switching between Expressive and Material player themes.
5. **Queue & Lyrics Integration:**
   - Host Metrolist's `QueueScreen` (preserving radio chips, suggested tracks, drag reorder, lock toggle, Listen Together guest guards) inside a Rhythm-styled `RhythmAdaptiveModalSheet` / docked landscape panel.
   - Host Metrolist's `LyricsView` (preserving word-by-word lyrics, translations, offset editor, lyrics provider search, and share image) inside the player's lyrics view and fullscreen lyrics mode, preserving `onLyricsVisibleChange` and `KeepScreenOnMode`!

**Do NOT:**
- Do not break `seekTo` pending-target hold behavior, Music Video audio/video timestamp sync (`videoPositionMap`), Cast volume/playback routing, or Listen Together guest control restrictions.
- Do not forget predictive Back handling when Lyrics, Queue, or Player menus are open!

**Verification Gate 5:** `./gradlew :androidApp:assembleDebug :androidApp:ktlintCheck`. Verify portrait, landscape, tablet 2-pane, audio->video switching, Canvas, PiP, Cast, Lyrics, Queue reorder, and predictive Back.

---

### Task 6: Home Screen Redesign (Rhythm Visual Language over YouTube Music Feed)
**Goal:** Redesign `androidApp/src/main/kotlin/com/metrolist/android/ui/screens/HomeScreen.kt` to look like Rhythm's `ModernScrollableContent` while keeping 100% of Metrolist's `HomeViewModel` YouTube feed, Speed Dial, chips, continuations, and menus.

**Files to inspect & update:**
- `androidApp/src/main/kotlin/com/metrolist/android/ui/screens/HomeScreen.kt`
- `shared/src/commonMain/kotlin/com/metrolist/shared/viewmodels/HomeViewModel.kt` (read-only!)
- `shared/src/commonMain/kotlin/com/metrolist/shared/ui/screens/HomeContent.kt` (inspect to ensure all `HomeUiState` sections/actions are handled!)
- `reference/Rhythm/.../features/local/presentation/screens/HomeScreen.kt` (L1363–3000)

**Do:**
1. Create `RhythmHomeScreen` in `androidApp/.../ui/rhythm/screens/RhythmHomeScreen.kt` and swap `HomeScreen.kt` to render it.
2. **Home Header & Pull-to-Refresh:**
   - Rhythm greeting / header card with optional app icon & quick shortcuts (History, Wrapped when active, Stats, Account/Settings) + `PullToRefreshBox` with `PullToRefreshDefaults.LoadingIndicator` (M3 Expressive wavy/morphing loader!).
3. **Discover Hero Carousel (`ModernFeaturedSection` style):**
   - Phone: full-width `HorizontalUncontainedCarousel` (`screenWidth` height or `280.dp` compact height) with vertical background gradient blend, large `displaySmall` bold title, `titleMedium` artist/subtitle, pill `Play` button, and auto-scroll (pausing when offscreen/scrolled).
   - Tablet: `HorizontalMultiBrowseCarousel` (`preferredItemWidth = 280..360.dp`, `extraLarge` masked corners).
   - Source items dynamically from Metrolist's Speed Dial / Featured / Quick Picks / Top Album shelves!
4. **Filter Chips & Sections:**
   - Render `HomeUiState.chips` (`YouTube` mood/genre filter chips like Energize, Relax, Workout, Focus) in Rhythm's expressive filter chip row.
   - Render Metrolist's `HomeSection` shelves with Rhythm's `ModernSectionTitle` (bold title + subtitle + `RhythmGroupedButton` Play/Shuffle + View All arrow -> `onNavigateToHomeSection` / `onNavigateToBrowse`) and Rhythm's `ModernAlbumCard` (`ExpressiveShapes.SquircleLarge`, `surfaceContainerHigh`, `ExpressiveShapeTarget.ALBUM_ART` artwork + bottom-end Play FAB), `ModernArtistCard` (expressive polygon shape), `ModernSongCard` / Quick Picks grid, and `VideoShelf` cards.
   - Preserve `WrappedHomeCard`, `Moods & Genres` cards, continuation pagination when scrolling to the bottom, long-press context menus (`HomeItemMenu` / `SongMenu` / `AlbumMenu` / `PlaylistMenu`), hidden-item Undo snackbar, and offline empty/cached states!

**Do NOT:**
- Do not hardcode fake sections or drop YouTube continuation loading (`viewModel.shared.loadMoreHome(...)`).
- Do not forget `LocalMiniPlayerBottomInset` bottom content padding so the last shelf clears the floating nav & mini-player.

**Verification Gate 6:** `./gradlew :androidApp:assembleDebug :androidApp:ktlintCheck`. Verify Home loading shimmer, chip filtering, Speed Dial, Discover carousel, continuation pagination, item long-press menus, and pull-to-refresh.

---

### Task 7: Library, Search, Detail Screens & Bottom Sheet Menus
**Goal:** Redesign the remaining Android screens (`Library`, `Search`, `Album`, `Artist`, `Playlist`, `AutoPlaylist`, `Podcast`, `Browse`, `HomeSection`, `History`, `Downloads`) and context bottom sheets into Rhythm's design system.

**Files to inspect & update:**
- `androidApp/src/main/kotlin/com/metrolist/android/ui/screens/{LibraryScreen.kt, SearchScreen.kt, AlbumScreen.kt, PlaylistScreen.kt, AutoPlaylistScreen.kt, ArtistScreenHost.kt, AboutArtistScreen.kt, PodcastScreen.kt, BrowseScreen.kt, HomeSectionScreen.kt, HistoryScreen.kt, DownloadsScreen.kt}`
- `androidApp/src/main/kotlin/com/metrolist/android/ui/component/BottomSheetMenu.kt` & `androidApp/src/main/kotlin/com/metrolist/android/ui/menu/*`
- `reference/Rhythm/.../features/local/presentation/screens/{LibraryScreen.kt, AlbumDetailScreen.kt, ArtistDetailScreen.kt, PlaylistDetailScreen.kt}`
- `reference/Rhythm/.../shared/presentation/screens/UniversalSearchScreen.kt`
- `reference/Rhythm/.../shared/presentation/components/bottomsheets/{SongOverflowBottomSheet.kt, SongInfoBottomSheet.kt, AddToPlaylistBottomSheet.kt}`

**Do:**
1. **Library (`LibraryScreen.kt`):**
   - `RhythmCollapsibleHeaderScreen` + animated filter pills (`All`, `Songs`, `Albums`, `Artists`, `Playlists`, `Podcasts`, `Downloaded`), Rhythm sort/view-toggle menu, inline pill search, `ExpressiveScrollBar` fast-scroll thumb with floating letter indicator, expressive grid cards (`ExpressiveShapeTarget.ALBUM_ART / ARTIST_ART / PLAYLIST_ART`), pill current-song rows with `PlayingEqIcon`, multi-select action bar, swipe-to-queue (`SwipeGestureHandler`), and New Playlist / Import FABs.
2. **Search (`SearchScreen.kt`):**
   - Rhythm `UniversalSearchScreen` layout: pill search bar (`MusicShapes.SearchBar`), voice search + music recognition button (`Screen.Recognition`), recent search history items & deletion, YouTube search suggestions, horizontal filter chips (`All`, `Songs`, `Videos`, `Albums`, `Artists`, `Playlists`, `Podcasts`), and Rhythm-styled result rows/cards.
3. **Collection & Artist Detail Screens (`AlbumScreen`, `PlaylistScreen`, `AutoPlaylistScreen`, `ArtistScreenHost`, `PodcastScreen`, `BrowseScreen`, `HomeSectionScreen`):**
   - Rhythm hero header (large expressive artwork, blurred/gradient backdrop fade, `RhythmGroupedButton` for Play / Shuffle / Favorite / Subscribe+Confetti / Download / More), inline filter/search row, sort menu, track rows with `PlayingEqIcon` & downloaded/liked/explicit badges, two-pane tablet layout (`AdaptivePanes`), and preserved Metrolist features (playlist drag-reorder when unlocked, playlist suggestions, custom playlist cover editor, `Other versions`, `AboutArtist` gallery).
4. **Menus & Bottom Sheets (`BottomSheetMenu.kt`, `SongMenu`, `AlbumMenu`, `ArtistMenu`, `PlaylistMenu`, `QueueMenu`, `SongDetailsSheet`):**
   - Restyle `BottomSheetMenu` and media menus using `RhythmAdaptiveModalSheet` + Rhythm's `SongOverflowBottomSheet` aesthetic: top artwork + title/artist card, `RhythmGroupedButton` quick-action row (Play Next, Add to Queue, Like, Add to Playlist), and `RhythmCardGroup` action rows with rounded item shapes.

**Do NOT:**
- Do not break playlist reordering, multi-select mode, download permission gating (`rememberDownloadPermissionGate`), or YouTube playlist sync/edit dialogs.

**Verification Gate 7:** `./gradlew :androidApp:assembleDebug :androidApp:ktlintCheck`. Test every screen transition, search query flow, playlist edit/reorder, download, and context menu.

---

### Task 8: Settings, Customization Pages, Statistics & Onboarding Polish
**Goal:** Restyle Metrolist's Settings, Statistics, and Onboarding to match Rhythm's Pixel-inspired Settings cards (`SettingsPalettes` + `RhythmCardGroup`) and expose Rhythm's UI customization controls.

**Files to inspect & update:**
- `androidApp/src/main/kotlin/com/metrolist/android/ui/screens/SettingsScreen.kt` & `settings/*`
- `androidApp/src/main/kotlin/com/metrolist/android/ui/screens/settings/StatsScreen.kt`
- `androidApp/src/main/kotlin/com/metrolist/android/onboarding/OnboardingScreen.kt`
- `reference/Rhythm/.../shared/presentation/screens/settings/{SettingsScreen.kt, ExpressiveShapesSettingsScreen.kt, ThemeCustomizationSettingsScreen.kt, PlayerCustomizationSettingsScreen.kt, MiniPlayerCustomizationSettingsScreen.kt}`
- `reference/Rhythm/.../shared/presentation/screens/RhythmStatsScreen.kt`

**Do:**
1. Build an Android Rhythm Settings UI wrapper around `SharedSettingsHost` / `SettingsScreen.kt` (so **all** existing Metrolist settings — Account, Content, Playback, Lyrics, Integrations, Listen Together, Device Connect, Backup & Restore, Storage, Updates, About, Devtools — remain 100% functional!):
   - `RhythmCollapsibleHeaderScreen` + Rhythm's rounded `SettingsSearchBar`
   - `RhythmCardGroup` (`28.dp` container) + `SettingsPalettes` tinted 40dp circular badges for every top-level settings category and row!
2. Add Rhythm Customization Sub-pages/Dialogs (wired to Task 1's `Settings.shared` keys):
   - **Expressive Shapes Picker:** visual grid of all 35 `ExpressiveMaterialShape`s per target (`ALBUM_ART`, `PLAYER_ART`, `MINI_PLAYER`, `PLAYER_CONTROLS`, etc.).
   - **Player & MiniPlayer Style:** toggle Expressive vs Material player, Ambient backdrop intensity slider, AGSL fluid toggle (shown on API 33+), progress bar style & thumb style, morphing play/pause toggle.
   - **Theme & Home Layout:** Rhythm preset themes, color intensity (`Standard`/`Medium`/`Vivid`), floating vs docked nav bar, Discover carousel toggles.
3. Restyle `StatsScreen.kt` with Rhythm's `RhythmStatsScreen` card/pill aesthetic while keeping Metrolist's `StatsViewModel` & `StatisticsShareDialog` intact.

**Do NOT:**
- Do not delete any existing Metrolist setting (like `Content` locale/country, `Audio quality`, `SponsorBlock`, `Listen Together`, `Backup & Restore`, `Integrations`, `Updates`).
- Do not hardcode language lists (`AGENTS.md`: derive bundled languages dynamically from `composeResources/values*/`).

**Verification Gate 8:** `./gradlew :androidApp:assembleDebug :androidApp:ktlintCheck`. Open every settings sub-screen and search in settings.

---

### Task 9: Full Integration, Cross-Platform Guard & Final QA
**Goal:** Verify that the entire project — Android, Desktop, shared tests, lint, formatting, and string validators — passes cleanly and no backend regressions occurred.

**Automated Verification Commands:**
```bash
# 1. Android debug build, lint, unit tests, and formatting
./gradlew :androidApp:assembleDebug :androidApp:lintDebug :androidApp:testDebugUnitTest :shared:testAndroidHostTest :androidApp:ktlintCheck

# 2. Verify KMP shared, Desktop, and ListenTogether were NOT broken
./gradlew :desktopApp:build :shared:desktopTest :shared:ktlintCheck :listenTogetherProto:ktlintCheck

# 3. Verify Compose Multiplatform string catalogs and escapes
python3 scripts/check_compose_resource_escapes.py
python3 scripts/test_compose_resource_escapes.py
python3 scripts/check_translation_mechanics.py
python3 scripts/test_translation_mechanics.py

# 4. Hygiene check
git diff --check
git status
```

**Manual Device QA Matrix (per `docs/checks.md`):**
- [ ] **YouTube Music Engine:** Home feed loads, chips filter, continuation loads more shelves, Search finds songs/albums/artists/playlists/podcasts, streams play & cache, downloads work offline.
- [ ] **Player & Transitions:** MiniPlayer swipe left/right/up/down, morphing Play/Pause cookie animation, smooth expand/collapse sheet transition, Audio <-> Video switch, PiP, Cast, Device Connect, Listen Together, Lyrics (synced + word-by-word + translation), Queue reorder & swipe remove.
- [ ] **Navigation & Insets:** Floating nav bar vs Docked curved-fillet nav bar, predictive Back from full player / queue / lyrics / detail screens, rotation & split-screen, API < 31 vs API 33+ blur/AGSL fallback.
- [ ] **Theming:** Light, Dark, Pure Black, Dynamic Wallpaper (Material You), Artwork-extracted dynamic colors, and Expressive Shapes across all screens.

---

## 6. Context-Preservation Protocol (For Multi-Session Terminal Agents)

Because transforming an entire app UI across 9 tasks will span multiple context windows, every agent session **must** follow this protocol:

1. **Start of session:**
   - Read this file (`RHYTHM_UI_MIGRATION_GUIDE.md`), `AGENTS.md`, and check the **Progress Ledger** below.
   - Run `git status` and inspect only the files listed for the **next unchecked Task**. Do not read unrelated backend or desktop files.
2. **During the task:**
   - Keep scope strictly to the current Task.
   - If you discover a needed string key or preference key, add it immediately following `docs/strings.md` and `PreferenceKeys.kt`.
3. **End of task:**
   - Run the Task's **Verification Gate** (`assembleDebug`, `ktlintCheck`, resource checks).
   - Fix any compiler/lint/ktlint errors you introduced.
   - Update the **Progress Ledger** in this file with exact status, modified/created files, and observed command results before reporting to the user.

---

## 7. Progress Ledger (Update After Every Completed Task)

| Task | Description | Status | Key Files Created / Modified | Verification Observed |
| --- | --- | --- | --- | --- |
| Task 0 | Baseline audit & branch setup | `[x] Completed` | Branch `feat/rhythm-ui` off `main`; inspected `MetrolistApp.kt`, `Navigation.kt` | `:androidApp:assembleDebug :androidApp:ktlintCheck :shared:testAndroidHostTest`, `check_compose_resource_escapes.py`, `check_translation_mechanics.py` exited `0` |
| Task 1 | Rhythm theme, colors, typography & shapes | `[x] Completed` | `PreferenceKeys.kt`, `Settings.kt`, `values/strings.xml`, `res/font/geom.ttf`, `ui/rhythm/theme/{RhythmColors.kt, RhythmShapes.kt, RhythmDimensions.kt, RhythmExpressiveShapes.kt}`, `ui/theme/{Theme.kt, Type.kt}` | `:androidApp:assembleDebug :androidApp:ktlintCheck :shared:ktlintCheck :desktopApp:compileKotlinJvm :shared:testAndroidHostTest` passed (`BUILD SUCCESSFUL`); string & translation checks passed (0 unused `rhythm_*` keys) |
| Task 2 | Stateless Rhythm core UI components | `[x] Completed` | `values/strings.xml`, `ui/rhythm/components/{RhythmCards.kt, RhythmSettingsComponents.kt, RhythmButtonGroup.kt, RhythmCollapsibleHeader.kt, RhythmExpressiveScrollBar.kt, RhythmProgressComponents.kt, RhythmContainers.kt}` | `:androidApp:assembleDebug :androidApp:ktlintCheck`, `check_compose_resource_escapes.py`, `check_translation_mechanics.py`, and `find_unused_strings.py` passed (0 compiler warnings, 0 unused `rhythm_*` keys) |
| Task 3 | Root shell, top bar & expressive nav bar | `[x] Completed` | `ui/rhythm/navigation/RhythmNavigation.kt`, `ui/Navigation.kt`, `ui/component/FloatingTopAppBar.kt`, `ui/MetrolistApp.kt` | `:androidApp:assembleDebug :androidApp:lintDebug :androidApp:ktlintCheck` passed (`BUILD SUCCESSFUL`, 0 compiler/lint warnings in Task 3 files); manual device/emulator UI checks pending |
| Task 4 | Rhythm MiniPlayer & morphing player sheet | `[x] Completed` | `ui/rhythm/player/{RhythmMiniPlayerMotion.kt, RhythmMorphingPlayPauseButton.kt, RhythmMiniPlayers.kt}`, `ui/components/MiniPlayer.kt`, `ui/MetrolistApp.kt` | `:androidApp:ktlintFormat :androidApp:assembleDebug :androidApp:ktlintCheck :androidApp:lintDebug` passed (`BUILD SUCCESSFUL`, 0 lint warnings in Task 4 files), `git diff --check` clean; manual device/emulator UI checks pending |
| Task 5 | Full Player (Expressive/Material + backdrops) | `[x] Completed` | `ui/rhythm/player/{RhythmPlayerBackdrop.kt, RhythmPlayerSupport.kt, RhythmPlayerScreens.kt, RhythmFullPlayerHost.kt}`, `ui/MetrolistApp.kt` | `:androidApp:ktlintFormat :androidApp:assembleDebug :androidApp:ktlintCheck :androidApp:lintDebug` passed (`BUILD SUCCESSFUL`, 0 compiler warnings, 0 lint warnings in Task 5 files), `git diff --check` clean; manual device/emulator UI checks pending |
| Task 6 | Home screen redesign | `[x] Completed` | `values/strings.xml`, `ui/rhythm/screens/RhythmHomeScreen.kt`, `ui/screens/HomeScreen.kt` | `:androidApp:ktlintFormat`, `:androidApp:ktlintCheck`, `:androidApp:assembleDebug`, `:androidApp:lintDebug` passed (`BUILD SUCCESSFUL`, 0 compiler warnings, 0 lint warnings in Task 6 files); `check_compose_resource_escapes.py`, `check_translation_mechanics.py`, `find_unused_strings.py`, and `git diff --check` passed; manual device/emulator UI checks pending |
| Task 7 | Library, Search, Detail screens & Menus | `[x] Completed` | `ui/rhythm/components/{RhythmMediaMenuSheet.kt, RhythmItemComponents.kt}`, `ui/rhythm/screens/{RhythmSearchScreen.kt, RhythmLibraryScreen.kt, RhythmCollectionScreen.kt, RhythmArtistScreen.kt, RhythmSecondaryScreens.kt}`, `ui/component/BottomSheetMenu.kt`, `ui/menu/{AlbumMenu.kt, ArtistMenu.kt, MediaMenuComponents.kt, PlayerMenu.kt, PlaylistMenu.kt, PodcastMenu.kt, QueueMenu.kt, SongDetailsSheet.kt, SongMenu.kt}`, `ui/screens/{AlbumScreen.kt, ArtistScreenHost.kt, AutoPlaylistScreen.kt, BrowseScreen.kt, DownloadsScreen.kt, HistoryScreen.kt, HomeSectionScreen.kt, LibraryScreen.kt, PlaylistScreen.kt, PodcastLibraryScreen.kt, PodcastScreen.kt, SearchScreen.kt}` | `:androidApp:ktlintFormat`, `:androidApp:ktlintCheck`, `:androidApp:assembleDebug`, `:androidApp:lintDebug` passed (`BUILD SUCCESSFUL`, 0 compiler warnings, 0 lint warnings in Task 7 files); `git diff --check` passed; manual device/emulator UI checks pending |
| Task 8 | Settings, Customizer, Stats & Onboarding | `[x] Completed` | `values/strings.xml`, `ui/rhythm/screens/{RhythmCustomizationScreens.kt, RhythmSettingsScreen.kt, RhythmStatsScreen.kt}`, `ui/screens/SettingsScreen.kt`, `ui/screens/settings/StatsScreen.kt`, `onboarding/EditorialOnboarding.kt` | `:androidApp:ktlintFormat`, `:androidApp:ktlintCheck`, `:androidApp:assembleDebug`, `:androidApp:lintDebug` passed (`BUILD SUCCESSFUL`, 0 compiler warnings and 0 lint hits in Task 8 files); `check_compose_resource_escapes.py`, `check_translation_mechanics.py`, `find_unused_strings.py` (`unused_rhythm: []`), and `git diff --check` passed; manual device/emulator UI checks pending |
| Task 9 | Full QA, KMP guard & release hygiene | `[x] Completed` | `ui/rhythm/components/RhythmContainers.kt`, `RHYTHM_UI_MIGRATION_GUIDE.md` (Red-zone diff verified clean: 0 frozen files modified) | `:androidApp:assembleDebug`, `:androidApp:lintDebug` (`0` hits in `ui/rhythm/`), `:androidApp:testDebugUnitTest`, `:shared:testAndroidHostTest`, `:androidApp:ktlintCheck`, `:desktopApp:build`, `:shared:desktopTest`, `:shared:ktlintCheck`, `:listenTogetherProto:ktlintCheck`, `check_compose_resource_escapes.py`, `test_compose_resource_escapes.py`, `check_translation_mechanics.py`, `test_translation_mechanics.py` (10 tests), `find_unused_strings.py` (`unused_rhythm: []`), and `git diff --check` passed (`BUILD SUCCESSFUL` / exit `0`); manual device/emulator QA matrix pending |
