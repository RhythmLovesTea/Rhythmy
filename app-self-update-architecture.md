# App Self-Update System Architecture (Extracted from `morphe-manager`)

This document explains the complete end-to-end self-update pipeline implemented in `morphe-manager`—from publishing a release and receiving the notification, to displaying the top alert banner, downloading the APK with progress feedback, handing it off to the Android/Google installer, and handling cancellation or post-install relaunch.

> [!NOTE]
> `morphe-manager` actually has **two** update systems:
> 1. **Manager App Self-Update** (covered in full here) — updates the app APK itself via `ManagerUpdateRepository`, `UpdateViewModel`, `ManagerChangelogDialog`, `UpdateNotifications`, and `SessionInstaller`.
> 2. **Patch Bundle Updates** — updates `.mpp` patch bundles (`PatchBundleRepository` + `BundleUpdateCard`). Where relevant, Section 3C notes how the compact top `BundleUpdateCard` progress ring works in case you want an inline progress bar in your top notification strip instead of a modal dialog.

---

## 1. End-to-End Flow

```mermaid
flowchart TD
    R["1. New Release Published (GitHub + app-release.json)"] --> N1["OS Push / Poll Notification"]
    R --> N2["In-App Launch / Pull-to-Refresh Check"]

    subgraph Trigger["Notification Layer ('Above Notification')"]
        N1 -->|"GMS: FcmService (High-Priority Data Push)"| OS["UpdateNotifications.showManagerUpdateNotification()"]
        N1 -->|"Non-GMS: UpdateCheckWorker (WorkManager)"| OS
        OS -->|"Tap body"| MainAct["MainActivity (EXTRA_TRIGGER_UPDATE_CHECK)"]
        OS -->|"Tap 'What's new'"| ChgDirect["MainActivity (ACTION_SHOW_MANAGER_CHANGELOG)"]
        N2 --> Repo["ManagerUpdateRepository.refresh()"]
        MainAct --> Repo
        Repo -->|"ReleaseAsset found & APK reachable"| Banner["Top Alert Strip: NotificationsOverlay ('manager_update' StatusCard)"]
    end

    Banner -->|"User taps update card"| Dialog["ManagerChangelogDialog (expectsUpdate = true)"]
    ChgDirect --> Dialog

    subgraph Download["Download & Verification Layer"]
        Dialog -->|"Tap 'Download'"| Metered{"Metered network & downloadsOnMobileData == false?"}
        Metered -->|"Yes"| MeteredDlg["MeteredDownloadDialog"]
        MeteredDlg -->|"Confirm"| DL["UpdateViewModel.downloadUpdate()"]
        Metered -->|"No"| DL
        DL -->|"State.DOWNLOADING"| UI["WavyProgressRing + MB / % / Offline Wait"]
        DL --> Http["AssetDownloader -> HttpService.downloadToFile() (5-conn 1MB chunks + API fallback)"]
        Http --> Temp["Staged at tempDir/updater.apk"]
        Temp --> ZipCheck["requireCompleteZip() (PK header + ZipFile central dir)"]
    end

    ZipCheck -->|"Valid APK"| Plan["InstallerManager.resolvePlanWithStatus()"]

    subgraph Install["Android Installer Layer"]
        Plan -->|"Internal / PlayStore"| IntentInst["SessionInstaller.launchIntentInstall / launchPlayStoreInstall"]
        IntentInst --> FileProv["InstallerFileProvider (content://.../updater.apk)"]
        FileProv --> SysUI["Android / Google Package Installer Prompt"]
        SysUI -->|"User taps Update"| Replace["OS replaces APK & kills old process"]
        SysUI -->|"User dismisses / cancels"| Grace["1.5s RESUMED grace -> resetIfInstallCancelled() -> State.CAN_INSTALL"]

        Plan -->|"Root / Shizuku"| Relaunch["selfRelaunchCommand() (detached setsid script)"]
        Relaunch --> Silent["RootInstaller / ShizukuInstaller silent pm session"]
        Silent --> Replace --> AutoOpen["Detached script detects new versionCode -> am start"]
    end
```

### Runtime Sequence Summary

```mermaid
sequenceDiagram
    actor User
    participant FCM as FcmService / UpdateCheckWorker
    participant Repo as ManagerUpdateRepository
    participant API as ReleaseAPI + HttpService
    participant Home as HomeViewModel / HomeScreen
    participant VM as UpdateViewModel (Activity-scoped)
    participant Dlg as ManagerChangelogDialog
    participant Android as Android Package Installer

    FCM->>User: High-priority notification (Channel: morphe_manager_updates)
    User->>Home: Opens app (or taps notification)
    Home->>Repo: refresh() (coalesced within 15s window)
    Repo->>API: checkAppUpdate() [JSON -> Morphe API -> GitHub API]
    API->>API: isNewerVersion() + HEAD/Range APK reachability check
    API-->>Repo: AppUpdateCheck.Available(ReleaseAsset)
    Repo-->>Home: availableUpdate StateFlow emits ReleaseAsset
    Home-->>User: Slides in 'manager_update' StatusCard below header

    User->>Dlg: Taps 'Morphe update available' card
    Dlg->>VM: getOrRefresh() + loadChangelog()
    User->>Dlg: Taps 'Download'
    VM->>Repo: download(release, onProgress)
    Repo->>API: downloadToFile() -> tempDir/updater.apk
    loop Every 200ms or 64KB
        API-->>VM: downloadedSize / totalSize
        VM-->>Dlg: State.DOWNLOADING (WavyProgressRing updates)
    end
    Repo->>Repo: requireCompleteZip() validates APK archive
    VM->>Android: ACTION_INSTALL_PACKAGE + InstallerFileProvider URI
    VM-->>Dlg: State.INSTALLING ('Morphe will close to finish the update')
    Android-->>User: System 'Do you want to update this app?' dialog
    User->>Android: Confirms install
    Android->>Android: Replaces APK, kills process, preserves app data
```

---

## 2. Source File Inventory

Everything required to understand or extract this system lives in the files below:

| Layer | File | Responsibility |
| --- | --- | --- |
| **Metadata & Versioning** | [app-release.json](file:///home/Rhythm/morphe-manager/app-release.json) | Static release manifest read by the app |
| | [ManagerReleaseInfo.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/network/dto/ManagerReleaseInfo.kt) | DTO matching `app-release.json` |
| | [ReleaseAsset.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/network/dto/ReleaseAsset.kt) | Unified release model across JSON, API, and GitHub |
| | [AppUpdateCheck.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/network/dto/AppUpdateCheck.kt) | Sealed result: `Available`, `UpToDate`, `Failed` |
| | [GitHubRelease.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/network/dto/GitHubRelease.kt) | GitHub Releases REST API DTOs |
| | [VersionUtils.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/util/VersionUtils.kt) | `normalizeVersion()`, `withVersionPrefix()`, `isNewerVersion()` |
| | [Constants.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/util/Constants.kt) | Raw JSON URLs, API base URL, branch constants, installer packages |
| **Network & Download** | [ReleaseAPI.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/network/api/ReleaseAPI.kt) | `checkAppUpdate()`, 3-tier fallback, `isReachable()`, changelog fetch |
| | [AssetDownloader.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/network/service/AssetDownloader.kt) | Direct download + GitHub API signed-URL detour on failure/404 |
| | [HttpService.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/network/service/HttpService.kt) | Range probe, 5-connection chunked downloader, 429 & offline retries |
| | [HttpModule.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/di/HttpModule.kt) | OkHttp (IPv4-preferred DNS, HTTP/1.1, 100MB cache) + Ktor setup |
| | [ArchiveUtils.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/util/ArchiveUtils.kt) | `requireCompleteZip()` magic-byte + central directory validation |
| | [NetworkInfo.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/data/platform/NetworkInfo.kt) | `isMetered()`, `isOnline()`, `offlineWhile()`, `awaitOnline()` |
| | [Filesystem.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/data/platform/Filesystem.kt) | Ephemeral `tempDir` (purged on start) + upgrade cache invalidation |
| **Repository & Preferences** | [ManagerUpdateRepository.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/repository/ManagerUpdateRepository.kt) | Singleton state (`availableUpdate`, `lastCheck`), 15s dedup, staging path |
| | [AutoUpdates.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/manager/AutoUpdates.kt) | `DOWNLOAD`, `WIFI_ONLY`, `CHECK_ONLY`, `OFF` modes |
| | [PreferencesManager.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/manager/PreferencesManager.kt) | Stores `autoUpdates`, `useManagerPrereleases`, `backgroundUpdateNotifications`, `snoozedAlerts` |
| **Notifications & Background** | [NotificationChannels.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/notification/NotificationChannels.kt) | `MANAGER_UPDATES` (`IMPORTANCE_HIGH`, vibration enabled) |
| | [UpdateNotifications.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/notification/UpdateNotifications.kt) | Builds & posts heads-up notification (`ID = 2001`) + action buttons |
| | [NotificationIntents.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/notification/NotificationIntents.kt) | Unique request codes for `PendingIntent` targets |
| | [FcmService.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/service/FcmService.kt) | Handles high-priority FCM push payloads when app is closed |
| | [FcmTopicManager.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/util/FcmTopicManager.kt) | GMS check + topic subscribe/unsubscribe matrix |
| | [UpdateCheckWorker.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/worker/UpdateCheckWorker.kt) | Periodic WorkManager fallback on non-GMS devices |
| | [ManagerApplication.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ManagerApplication.kt) | Bootstraps channels, FCM/WorkManager sync, and foreground tracking |
| **UI & ViewModels** | [MainActivity.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/MainActivity.kt) & [MainViewModel.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ui/viewmodel/MainViewModel.kt) | Notification tap routing (`pendingUpdateCheck`, `pendingManagerChangelog`) |
| | [HomeViewModel.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ui/viewmodel/HomeViewModel.kt) | Launch check, pull-to-refresh, `updatedManagerVersion` state |
| | [HomeScreen.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ui/screen/HomeScreen.kt) & [HomeNotifications.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ui/screen/home/HomeNotifications.kt) | Top notification strip (`NotificationsOverlay`, `StatusCard`, swipe-to-snooze) |
| | [UpdateViewModel.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ui/viewmodel/UpdateViewModel.kt) | Activity-scoped state machine driving check, download, install, changelog |
| | [ManagerChangelogDialog.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ui/screen/home/ManagerChangelogDialog.kt) | Changelog summary, `DownloadProgress`, `Installing` pulsing logo, retry/error |
| | [WavyProgress.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ui/screen/shared/WavyProgress.kt) | Material 3 `CircularWavyProgressIndicator` wrapper |
| | [AboutDialog.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ui/screen/settings/system/AboutDialog.kt) & [UpdatesItems.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ui/screen/settings/advanced/UpdatesItems.kt) | Secondary update trigger + pre-release / auto-update toggles |
| **Installer & Relaunch** | [InstallerManager.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/installer/InstallerManager.kt) | Resolves `InstallPlan` (Internal, PlayStore, Root, Shizuku, External) |
| | [SessionInstaller.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/installer/SessionInstaller.kt) | `ACTION_INSTALL_PACKAGE`, `PackageInstaller.Session`, Shizuku bridge |
| | [InstallerFileProvider.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/installer/InstallerFileProvider.kt) | Custom `ContentProvider` serving `updater.apk` safely to system installer |
| | [SelfRelaunch.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/installer/SelfRelaunch.kt) | Detached shell script to reopen app after privileged silent self-update |
| | [HandedOffInstall.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/installer/HandedOffInstall.kt) | Foreground-aware 60s timeout watcher for external installers |
| | [RootInstaller.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/installer/RootInstaller.kt) & [ShizukuInstaller.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/installer/ShizukuInstaller.kt) | Privileged silent `pm` / binder session installation |
| **CI / Release Tooling** | [.releaserc](file:///home/Rhythm/morphe-manager/.releaserc), [release.yml](file:///home/Rhythm/morphe-manager/.github/workflows/release.yml), [publish-release-json.sh](file:///home/Rhythm/morphe-manager/.github/scripts/publish-release-json.sh), [send_fcm.py](file:///home/Rhythm/morphe-manager/.github/scripts/send_fcm.py) | Release ordering guarantees & FCM dispatch |

---

## 3. Phase 1 — Release Manifest & Publishing Order

A clean self-update system avoids announcing an update before its APK is actually downloadable.

### Static Manifest Format (`app-release.json`)

```json
{
  "created_at": "2026-12-03T08:56:51",
  "description": "## [2.10.2](...) (2026-12-03)\n\n### Bug Fixes\n\n* ...",
  "download_url": "https://github.com/MorpheApp/morphe-manager/releases/download/v2.10.2/morphe-manager-2.10.2.apk",
  "signature_download_url": "https://github.com/MorpheApp/morphe-manager/releases/download/v2.10.2/morphe-manager-2.10.2.apk.asc",
  "version": "2.10.2"
}
```

Deserialized by [ManagerReleaseInfo.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/network/dto/ManagerReleaseInfo.kt) (`signature_download_url` is ignored by the client via `ignoreUnknownKeys = true`).

### Publishing Sequence (Why Timing Matters)

In [release.yml](file:///home/Rhythm/morphe-manager/.github/workflows/release.yml) and [publish-release-json.sh](file:///home/Rhythm/morphe-manager/.github/scripts/publish-release-json.sh):

1. `prepare-release.sh` updates `app/gradle.properties`, builds `./gradlew assembleRelease`, and renames the APK to `morphe-manager-${VERSION}.apk`.
2. `semantic-release` creates the Git tag/GitHub Release and uploads the `.apk` and `.apk.asc` assets.
3. **Only after assets are uploaded**, `publish-release-json.sh` polls `curl -sfIL` on `download_url` (up to 30 attempts × 10s) and then commits `app-release.json` to the branch (`main` or `dev`).
4. `release.yml` sleeps 300 seconds (`sleep 300`) so raw CDN caches settle, then runs [send_fcm.py](file:///home/Rhythm/morphe-manager/.github/scripts/send_fcm.py) to push a high-priority FCM message to `morphe_updates` (if `main`) or `morphe_updates_dev` (if `dev`).

---

## 4. Phase 2 — Detecting Updates & Showing the "Above Notification"

What the user sees as "an above notification" works across **two layers**: a system heads-up notification when the app is in the background/closed, and a floating top notification strip when the app is open.

### 2A. System Heads-Up Notification (FCM + WorkManager Fallback)

1. **Channel Configuration ([NotificationChannels.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/notification/NotificationChannels.kt))**:
   - `NotificationChannels.create(context)` is called in `ManagerApplication.onCreate()` (and re-run if the in-app language changes).
   - Channel ID: `NotificationChannels.MANAGER_UPDATES = "morphe_manager_updates"`.
   - Importance: `NotificationManager.IMPORTANCE_HIGH` with `enableVibration(true)`. This is what triggers Android's **heads-up banner** at the top of the screen.

2. **Push Delivery on GMS Devices ([FcmService.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/service/FcmService.kt), [FcmTopicManager.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/util/FcmTopicManager.kt))**:
   - Topic subscription matrix in `syncFcmTopics(...)`:
     - Notifications disabled → unsubscribes from all topics.
     - Notifications enabled → always subscribes to `morphe_updates` (so dev users still get notified of stable releases), and subscribes to `morphe_updates_dev` only when `useManagerPrereleases == true`.
   - Payload sent by [send_fcm.py](file:///home/Rhythm/morphe-manager/.github/scripts/send_fcm.py):
     ```json
     {
       "message": {
         "topic": "morphe_updates",
         "data": { "type": "manager_update", "version": "2.10.2" },
         "android": { "priority": "high" }
       }
     }
     ```
   - Using a **data-only** message with `"priority": "high"` ensures `FcmService.onMessageReceived()` executes even when the app is killed or in Doze mode, letting the app build its own localized notification.

3. **Periodic Polling Fallback on Non-GMS Devices ([UpdateCheckWorker.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/worker/UpdateCheckWorker.kt), [ManagerApplication.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ManagerApplication.kt))**:
   - `hasGooglePlayServices()` checks `GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS`.
   - When `!hasGms && backgroundUpdateNotifications`, `UpdateCheckWorker.schedule(context, interval)` enqueues a unique periodic work `"morphe_update_check"` with `NetworkType.CONNECTED`, `ExistingPeriodicWorkPolicy.UPDATE`, and `initialDelay = interval.minutes` (`HOURLY = 60m`, `DAILY = 1440m`, `WEEKLY`, `MONTHLY`).
   - On GMS devices, WorkManager is explicitly canceled (`UpdateCheckWorker.cancel`) so devices don't waste battery polling.
   - Inside `doWork()`, it calls `managerUpdateRepository.refresh()` and, if non-null, posts `notificationManager.showManagerUpdateNotification(newVersion)`.

4. **Notification Actions & Tap Handling ([UpdateNotifications.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/notification/UpdateNotifications.kt), [MainActivity.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/MainActivity.kt))**:
   - Notification ID: `2001` (`NOTIFICATION_ID_MANAGER_UPDATE`), `PRIORITY_HIGH`, `setAutoCancel(true)`.
   - **Body tap** (`REQUEST_CODE_UPDATE_CHECK = 1`): opens `MainActivity` (`FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TOP`) with `EXTRA_TRIGGER_UPDATE_CHECK = true`. `MainActivity.handleDeepLinkIntent` sets `MainViewModel.pendingUpdateCheck = true`, which triggers `homeViewModel.checkForUpdates()` inside `HomeScreen`'s `LaunchedEffect`.
   - **"What's new" action button** (`REQUEST_CODE_MANAGER_CHANGELOG = 4`): opens `MainActivity` with `action = MainActivity.ACTION_SHOW_MANAGER_CHANGELOG`. `MainActivity` sets `vm.pendingManagerChangelog = true`, opening `ManagerChangelogDialog(expectsUpdate = true)` immediately over any screen.
   - `MainActivity` guards cold starts with `if (savedInstanceState == null) handleDeepLinkIntent(intent, vm)` and updates the intent in `onNewIntent` via `setIntent(intent)` so configuration changes/process restoration never replay stale notification intents.

---

### 2B. Repository & Update Resolution Logic

All callers (`HomeViewModel`, `UpdateViewModel`, `AboutViewModel`, `UpdateCheckWorker`) share a single Koin singleton: [ManagerUpdateRepository.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/repository/ManagerUpdateRepository.kt).

#### Concurrency & Deduplication (`awaitFetch`)
- Uses a `SupervisorJob() + Dispatchers.IO` scope so a caller's cancellation (e.g., navigating away) does not abort a check shared by another screen.
- Uses `refreshMutex` + `inFlight: Deferred<ReleaseAsset?>?`:
  - If a check resolved within the last `15_000L` ms (`RESULT_REUSE_WINDOW_MILLIS`), immediately returns `_availableUpdate.value`.
  - If a check is already running, awaits the same `Deferred`.
  - Otherwise starts one network fetch, updates `_lastCheck` (`AppUpdateCheck`) and `_availableUpdate` (`ReleaseAsset?`), and records `lastResolvedAt`.

#### 3-Tier Network Lookup & Validation ([ReleaseAPI.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/network/api/ReleaseAPI.kt))

`ReleaseAPI.checkAppUpdate()` executes:

1. **Channel Selection**:
   - `usePrereleases = prefs.useManagerPrereleases.get()` (`dev` branch if true, `main` if false).
   - Note: On first run of a dev build (`BuildConfig.VERSION_NAME.contains("-dev", ignoreCase = true)`), [PreferencesManager.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/manager/PreferencesManager.kt) automatically enables `useManagerPrereleases` once (`prereleaseAutoEnabled`).
2. **Metadata Fallback Chain** (when `USE_MANAGER_DIRECT_JSON = true`):
   - **Primary — Raw GitHub JSON**: `https://raw.githubusercontent.com/MorpheApp/morphe-manager/refs/heads/{main|dev}/app-release.json?t=<epochMinutes>` with `Cache-Control: no-cache`. Adding `?t=<minute>` bypasses GitHub raw CDN's multi-minute edge cache so `app-release.json` and `CHANGELOG.md` stay in sync.
   - **Fallback 1 — Project Backend API**: `https://api.morphe.software/v2/manager` (or `v2/manager/prerelease`). Survives GitHub outages/blocks.
   - **Fallback 2 — GitHub Releases API**: `GET https://api.github.com/repos/MorpheApp/morphe-manager/releases` (attaching user's Bearer PAT if configured and not rejected), picking the first release matching `!draft && (includePrerelease || !prerelease)` with an `.apk` or `application/vnd.android.package-archive` asset.
3. **Version Filtering**:
   ```kotlin
   val update = candidate.takeIf {
       (usePrereleases || !it.version.contains('-')) &&
           isNewerVersion(BuildConfig.VERSION_NAME, it.version)
   } ?: return AppUpdateCheck.UpToDate
   ```
   - Stable channel ignores pre-release strings (`contains('-')`) because backmerging `dev` into `main` can briefly leave a dev `app-release.json` on `main`.
   - `isNewerVersion(old, new)` delegates to `compareVersions(old, new) < 0`.
4. **Download Reachability Gate (`client.isReachable(update.downloadUrl)`)**:
   - Sends `HEAD` (or `GET` with `Range: bytes=0-0` if server returns `405 Method Not Allowed`) with `Cache-Control: no-cache`.
   - Returns `false` **only** on `404 Not Found` or `410 Gone` → treated as `AppUpdateCheck.UpToDate` (release announced before APK upload completed).
   - Rate limits (`429`), 5xx, or network hiccups return `null` and **do not hide** a valid update.

---

### 2C. In-App Top Notification Strip (`NotificationsOverlay`)

When the app opens:
1. [HomeViewModel.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ui/viewmodel/HomeViewModel.kt) checks `prefs.autoUpdates.get().checksOnLaunch` (`true` for `DOWNLOAD`, `WIFI_ONLY`, `CHECK_ONLY`; `false` for `OFF`) and calls `checkForManagerUpdates()`.
2. `observeManagerUpdate()` collects `managerUpdateRepository.availableUpdate` and updates `updatedManagerVersion` (keeping the previous value if a subsequent network check fails).
3. [HomeScreen.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ui/screen/HomeScreen.kt) builds:
   ```kotlin
   managerUpdate = AlertState.about(
       listOfNotNull(homeViewModel.updatedManagerVersion?.takeIf(String::isNotEmpty))
   ) { showUpdateDetailsDialog.value = true }
   ```
4. [HomeNotifications.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ui/screen/home/HomeNotifications.kt) defines `NotificationsOverlay`, anchored directly under `HomeHeader` (`Modifier.align(Alignment.TopCenter).padding(top = alertsTop)`):
   - Renders a priority-ordered deck of `StatusCard` alerts (`AlertStackControls` allows expanding if multiple alerts exist).
   - `HomeAlert(key = "manager_update")` draws a `StatusCard` with `SemanticTone.Primary`, `MaterialSymbols.Rounded.Update`, title `"Morphe update available"`, subtitle `"New version ready to install"`, and a forward chevron.
   - **Snooze behavior**: `remembered = false` means swiping the card left/right snoozes it for the current session only (putting a ringing bell icon with a count badge in [HomeHeader.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ui/screen/home/HomeHeader.kt) to restore it). Because `revision` is set to the version string, if an even newer release comes out, it un-snoozes and reappears automatically.
   - **Note on `BundleUpdateCard` in the same strip**: For patch bundle updates, `HomeNotifications.kt` also shows `BundleUpdateCard` inside this top strip, replacing the circular `StatusDisc` with a compact `44.dp` `ProgressRing` (`WavyProgressRing` + MB counter + `%` badge). If you prefer an **inline progress bar inside the top notification** rather than opening a fullscreen modal dialog for your app update, `BundleUpdateCard` is the exact UI component to copy.

---

## 5. Phase 3 — Clicking Update, Progress Bar UI & Chunked Download

### State Machine (`UpdateViewModel.State`)

[UpdateViewModel.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ui/viewmodel/UpdateViewModel.kt) is scoped to `ComponentActivity` (`koinViewModel(viewModelStoreOwner = LocalActivity.current as ComponentActivity)`), so opening it from the Home banner, an FCM action, `AboutDialog`, or `IncompatiblePatcherVersionDialog` shares the exact same download state and staged APK.

| State | Title Resource | Dialog Body | Footer Actions |
| --- | --- | --- | --- |
| `CAN_DOWNLOAD` | `An update is available` | `ChangelogUpdateSummary` + `ChangelogList` (or loading/error/not-ready notice) | Release Page + Translate + **Download** (or **Retry** if check returned null) |
| `DOWNLOADING` | `Downloading update…` | `DownloadProgress` (`WavyProgressRing`, `%`, MB read/total, or `"Waiting for network…"`) | **Close** (download continues in `UpdateViewModel` scope) |
| `CAN_INSTALL` | `Ready to install update` | `ChangelogUpdateSummary` + `ChangelogList` | Release Page + Translate + **Install** |
| `INSTALLING` | `Installing update…` | `PulsingLogoWithCaption` (`"Morphe will close to finish the update"`) | *(None — cannot cancel system dialog)* |
| `FAILED` | `Failed to install update` | `Notice` error banner with `installError` | Release Page + **Install** (retry) + **Cancel** |
| `SUCCESS` | `Update installed` | Animated green `Check_circle` + version label | **Close** |

### UI Progress & Network Gating ([ManagerChangelogDialog.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ui/screen/home/ManagerChangelogDialog.kt))

1. **Metered Data Check**:
   - Before starting, `downloadUpdate(ignoreInternetCheck = false)` checks:
     `!prefs.autoUpdates.get().downloadsOnMobileData && networkInfo.isMetered() && !ignoreInternetCheck`
   - Only `AutoUpdates.DOWNLOAD` skips the prompt on mobile data; `WIFI_ONLY`, `CHECK_ONLY`, and `OFF` show `MeteredDownloadDialog` first.
2. **Progress Display (`DownloadProgress` + [WavyProgress.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ui/screen/shared/WavyProgress.kt))**:
   - `totalSize` starts at `0L` until the first callback so the `WavyProgressRing` (`CircularWavyProgressIndicator`, `220.dp`) rests cleanly at 0% instead of flashing an indeterminate spinner.
   - `animatedProgress` uses a `spring(stiffness = Spring.StiffnessMediumLow)` so chunked byte updates animate smoothly.
   - If the server omits `Content-Length` (`totalSize <= 0L && downloadedSize > 0L`), it switches to indeterminate wavy animation and shows `"X MB downloaded"`.
   - **Offline Indicator**: `waitingForNetwork` (`networkInfo.offlineWhile(snapshotFlow { state == State.DOWNLOADING })`) uses `ConnectivityManager.registerDefaultNetworkCallback` only while `DOWNLOADING` is active and replaces the MB readout with `"Waiting for network…"`.

### Parallel Chunked Downloader & Integrity Check

1. **Staging Path & Cleanup ([Filesystem.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/data/platform/Filesystem.kt))**:
   - Downloaded to `fs.tempDir.resolve("updater.apk")` (`app.getDir("ephemeral", Context.MODE_PRIVATE)`).
   - `Filesystem` calls `tempDir.purgeDirectoryAsync(appScope)` on every fresh app startup, ensuring old/incomplete APKs never linger across restarts.
2. **Resilient Download Engine ([AssetDownloader.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/network/service/AssetDownloader.kt), [HttpService.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/network/service/HttpService.kt))**:
   - **HTTP Client Configuration ([HttpModule.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/di/HttpModule.kt))**: Prefers IPv4 DNS results (falls back to IPv6 if none), forces `Protocol.HTTP_1_1` (avoids HTTP/2 stream resets from GitHub/CDNs), 20s connect / 5m socket / 10m request timeouts.
   - **Range Probing (`probeRangeSupport`)**: Sends `HEAD` (then `GET Range: bytes=0-0` if needed).
   - **Multi-Connection Download (`downloadConcurrent`)**: When range requests are supported and size >= 1 MB (`MIN_MULTIPART_SIZE`), splits the file into **1 MB chunks** (`CHUNK_SIZE`), pushed into an unlimited `Channel<LongRange>`, consumed by **up to 5 parallel workers** (`CONNECTIONS_PER_DOWNLOAD = 5`, bounded globally by `Semaphore(8)`).
   - **Pre-Resolved Redirect & Random-Access Write**: Resolves the GitHub CDN redirect once (`headRedirect`), writes each chunk directly to its byte offset via `FileChannel` (`StandardOpenOption.CREATE, WRITE, READ`), refreshes expired signed URLs on `400/401/403/410`, cuts off slow chunk attempts after 15s (`CHUNK_ATTEMPT`), and throttles UI progress callbacks to every **64 KB** or **200 ms**.
   - **Offline Survival & Retries**: `runWithRetry(..., outlastsOffline = true)` detects `!connection.isOnline()` on `IOException`/5xx/408 errors, pauses via `connection.awaitOnline(5.minutes)` instead of failing, and resets retry counters when connectivity returns. Also handles HTTP `429` (`Retry-After`) and uses a 60s host circuit breaker (`HostFailureTracker`).
   - **GitHub API Fallback (`AssetDownloader`)**: If `github.com` fails with a transient error (e.g., ISP-blocked host) or `404` (private repo with PAT), `AssetDownloader` resolves the asset API URL via `api.github.com/repos/{owner}/{repo}/releases/tags/{tag}`, fetches the pre-signed `release-assets.githubusercontent.com` redirect URL (`Accept: application/octet-stream`), and retries. On any failure, deletes `updater.apk` so a sparse partial file is never left behind.
3. **ZIP/APK Validation ([ArchiveUtils.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/util/ArchiveUtils.kt))**:
   - Immediately after download, `ManagerUpdateRepository.download()` calls `downloadedApk.requireCompleteZip("Downloading manager update")`:
     - Checks the first 4 bytes match `0x50 0x4B 0x03 0x04` (`PK..`) — catches HTML error pages or captive portal responses.
     - Opens `ZipFile(this).close()` — verifies the ZIP central directory at the end of the file so truncated downloads are caught.
     - If invalid, deletes `updater.apk` and throws `IOException` (causing `UpdateViewModel` to reset to `State.CAN_DOWNLOAD` and display a failure message).

---

## 6. Phase 4 — Handing Off to the Android / Google Installer

Once `download()` returns cleanly, `UpdateViewModel.downloadUpdate()` immediately calls `installUpdate().join()`.

### Resolving the Install Plan ([InstallerManager.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/installer/InstallerManager.kt))

`installerManager.resolvePlanWithStatus(location, app.packageName, appName)` selects an `InstallPlan` based on user preference (`prefs.installerPrimary`) and device capabilities, falling back to `InstallPlan.Internal` if unavailable:
- `InstallPlan.Internal` (default Android Package Installer)
- `InstallPlan.PlayStore` (Android Package Installer attributed to `com.android.vending`)
- `InstallPlan.Root` / `InstallPlan.RootPlayStore`
- `InstallPlan.Shizuku` / `InstallPlan.ShizukuPlayStore`
- `InstallPlan.External` (a user-selected third-party installer `ComponentName`)

### Path A: Standard System / Google Package Installer (`Internal` & `PlayStore`)

> [!IMPORTANT]
> **Why `UpdateViewModel` does NOT use `PackageInstaller.Session` (`installInternal`) for self-updates:**
> As noted in [UpdateViewModel.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ui/viewmodel/UpdateViewModel.kt#L208-L215), replacing the running manager kills its process mid-commit, so a `PackageInstaller.Session` status receiver inside the app never receives `STATUS_SUCCESS`. Instead, `UpdateViewModel` delegates directly to `SessionInstaller.launchIntentInstall(location)` (or `launchPlayStoreInstall(location)`).

1. **Content URI Exposure ([InstallerFileProvider.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/installer/InstallerFileProvider.kt))**:
   - Instead of `androidx.core.content.FileProvider` (which crashed on some devices due to XML path parsing with third-party installers), a custom `ContentProvider` is registered under `${applicationId}.installerfileprovider`.
   - `getUriForFile(app, apkFile)` copies `updater.apk` into `cacheDir/installer_share/updater.apk` (only skipping the copy if `exists && length() == src.length() && lastModified() == src.lastModified()`, preventing stale APK caching), stamps `lastModified`, and returns `content://<applicationId>.installerfileprovider/updater.apk`.
   - Enforces path traversal protection (`..` check + `canonicalFile.path.startsWith(canonicalDir.path)`).

2. **Launching the Installer Activity ([SessionInstaller.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/installer/SessionInstaller.kt#L289-L324))**:
   ```kotlin
   val uri = InstallerFileProvider.getUriForFile(app, apkFile)
   val intent = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
       setDataAndType(uri, "application/vnd.android.package-archive")
       addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
       putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
       putExtra(Intent.EXTRA_RETURN_RESULT, false)
       putExtra(Intent.EXTRA_INSTALLER_PACKAGE_NAME, installerPackageName)
   }
   app.startActivity(intent)
   ```
   - `Internal` passes `app.packageName`; `PlayStore` passes `"com.android.vending"`.
   - `UpdateViewModel` transitions to `State.INSTALLING` (`PulsingLogoWithCaption("Morphe will close to finish the update")`) and sets `installHandedOff = true`.
   - Android opens the system/Google Package Installer sheet ("Do you want to update this app?"). Once confirmed, Android installs the APK in place, terminates the old process, and preserves user data/settings (assuming matching signing keys and higher `versionCode`).

3. **Handling Dismissal / Cancellation (`resetIfInstallCancelled`)**:
   - Because `EXTRA_RETURN_RESULT = false` and `ACTION_INSTALL_PACKAGE` emits no callback when dismissed, [ManagerChangelogDialog.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/ui/screen/home/ManagerChangelogDialog.kt#L123-L129) watches lifecycle resumption:
     ```kotlin
     LaunchedEffect(lifecycleOwner, updateViewModel) {
         lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
             delay(1500.milliseconds) // AbandonedInstallGrace
             updateViewModel.resetIfInstallCancelled()
         }
     }
     ```
   - The 1.5s grace avoids resetting while the system installer activity is still animating open.
   - If the user canceled and returned to the dialog, `resetIfInstallCancelled()` clears `installHandedOff` and switches to `State.CAN_INSTALL` (if `updater.apk` still exists) or `State.CAN_DOWNLOAD`—letting the user tap **Install** immediately without re-downloading.

### Path B: Privileged Silent Update & Auto-Relaunch (`Root` & `Shizuku`)

When Root or Shizuku is selected, installing silently kills the running process and leaves the user on the home screen unless the app schedules a relaunch first:

1. **Detached Relaunch Script ([SelfRelaunch.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/installer/SelfRelaunch.kt))**:
   - Reads the current launcher component (`pm.getLaunchIntentForPackage(packageName)?.component`) and current `LongVersionCode`.
   - Runs a detached shell session (`setsid sh -c '...' </dev/null >/dev/null 2>&1 &`) so Android killing the app's process group doesn't kill the watcher:
     - Polls `dumpsys package <pkg> | grep -m 1 -o 'versionCode=[0-9]*'` every `0.5s` (up to `240` iterations = 2 minutes).
     - Once non-empty and different from the old `versionCode`, waits `2s` (`RELAUNCH_SETTLE_SECONDS`) so Android's final package stop doesn't close the new activity.
     - Executes `am start --user <appUserId> -n <component>` (where `appUserId = Process.myUid() / 100_000` from [AppUser.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/installer/AppUser.kt) to handle work profiles/multi-user).
2. **Silent Install Execution**:
   - **Root ([RootInstaller.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/installer/RootInstaller.kt#L471-L495))**: Copies `updater.apk` (plus optional baseline profile `base.dm` generated by [DexMetadataFiles.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/installer/DexMetadataFiles.kt)) into `/data/local/tmp/...` (`chmod 644` so `system_server` can read it under KernelSU/APatch SELinux), and executes `pm install-create -t -r --user <appUserId> [-i com.android.vending]` → `pm install-write` → `pm install-commit` (retrying without `base.dm` if `INSTALL_FAILED_BAD_DEX_METADATA` occurs).
   - **Shizuku ([ShizukuInstaller.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/installer/ShizukuInstaller.kt))**: Wraps `IPackageInstaller` via `ShizukuBinderWrapper`, sets `INSTALL_REPLACE_EXISTING` (`0x00000002`) via reflection and `setRequestUpdateOwnership(true)` on API 34+, writes `base.apk` + `base.dm`, and commits via a custom `IIntentSender.Stub` (5-minute timeout).

### Path C: Third-Party External Installer (`InstallPlan.External`)

- `UpdateViewModel` registers a `BroadcastReceiver` (`ContextCompat.RECEIVER_NOT_EXPORTED`) listening for `Intent.ACTION_PACKAGE_ADDED` / `Intent.ACTION_PACKAGE_REPLACED` (`scheme = "package"`).
- Sends `Intent(Intent.ACTION_VIEW)` with `InstallerFileProvider` URI and `FLAG_GRANT_READ_URI_PERMISSION or FLAG_GRANT_PERSISTABLE_URI_PERMISSION or FLAG_GRANT_PREFIX_URI_PERMISSION or FLAG_ACTIVITY_NEW_TASK` to the chosen component.
- Launches `awaitHandedOffInstall` ([HandedOffInstall.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/domain/installer/HandedOffInstall.kt)), which only counts up to **60 seconds** while `ManagerApplication.isInForeground == true` (pausing the timer while the external installer UI is in front).

### Comparison: `PackageInstaller.Session` (`SessionInstaller.installInternal`) for Other Apps

If in your own app you want **session-based installs with a background "Confirm installation" notification** (e.g., if you download in the background or use Android 12+ silent updates for apps you own), see how `SessionInstaller.installInternal()` works for *patched target apps*:
- Uses `PackageInstaller.SessionParams(MODE_FULL_INSTALL)` with `setOriginatingUid`, `setRequestUpdateOwnership(true)` (API 34+), `setPackageSource(PACKAGE_SOURCE_LOCAL_FILE)` (API 33+), and `setRequireUserAction(USER_ACTION_NOT_REQUIRED)` (API 31+, falling back to `USER_ACTION_REQUIRED` if an OEM like HyperOS aborts the session).
- On `PackageInstaller.STATUS_PENDING_USER_ACTION`:
  - If `ManagerApplication.isInForeground`, immediately calls `app.startActivity(confirmIntent)`.
  - If backgrounded (Android blocks background activity starts), posts a notification via [PatchingNotifications.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/notification/PatchingNotifications.kt#L195-L212) (`"Confirm the installation"`) and sets `ManagerApplication.onReturnToForeground` to auto-launch the dialog if the user returns manually.
- Runs a `2s`-polling watchdog (`awaitSessionGone`) + `5s` grace period (`SESSION_GONE_GRACE`) to detect OEMs killing sessions without broadcasting status, and falls back to `launchIntentInstall()` on `SessionDeadException`.
- Again: for **self-updates**, `ACTION_INSTALL_PACKAGE` (`launchIntentInstall`) is simpler and avoids dead-process `Session` callback issues unless you install via Root/Shizuku.

---

## 7. Manifest, Build & Post-Update Hygiene

### Required `AndroidManifest.xml` Declarations

From [AndroidManifest.xml](file:///home/Rhythm/morphe-manager/app/src/main/AndroidManifest.xml):

```xml
<!-- Required to launch the Android package installer -->
<uses-permission android:name="android.permission.REQUEST_INSTALL_PACKAGES" />
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<!-- Required on Android 13+ (API 33) for update notifications -->
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

<!-- Optional (only needed if using PackageInstaller.Session silent/owned updates) -->
<uses-permission android:name="android.permission.ENFORCE_UPDATE_OWNERSHIP" />
<uses-permission android:name="android.permission.UPDATE_PACKAGES_WITHOUT_USER_ACTION" />

<application android:name=".ManagerApplication" ...>
    <!-- Exposes staged APK to the system / external installers -->
    <provider
        android:name=".domain.installer.InstallerFileProvider"
        android:authorities="${applicationId}.installerfileprovider"
        android:exported="false"
        android:grantUriPermissions="true" />

    <!-- Optional: FCM push receiver -->
    <service
        android:name=".service.FcmService"
        android:exported="false">
        <intent-filter>
            <action android:name="com.google.firebase.MESSAGING_EVENT" />
        </intent-filter>
    </service>
</application>
```

### Gradle Versioning & Signing Requirements ([app/build.gradle.kts](file:///home/Rhythm/morphe-manager/app/build.gradle.kts))

1. **Monotonic `versionCode`**: `morphe-manager` computes `versionCode` at build time from epoch minutes plus an offset (`(System.currentTimeMillis() / 60_000).toInt() + 10010100`). Every new release is guaranteed a higher `versionCode`, avoiding Android downgrade errors.
2. **Consistent Signing Key**: Every release APK must be signed with the exact same release keystore (`app/keystore.jks` in CI), or Android's installer will reject the update with a signature conflict.
3. **Post-Upgrade Workspace Cleanup ([Filesystem.kt](file:///home/Rhythm/morphe-manager/app/src/main/java/app/morphe/manager/data/platform/Filesystem.kt#L41-L56,L135-L144))**:
   - Tracks `BuildConfig.VERSION_CODE` in `noBackupFilesDir/.manager_version`.
   - When the running `VERSION_CODE` changes after an update, wipes stale cached artifacts (`cacheDir/framework`, `cacheDir/patcher`) before anything reads them.
   - Also purges `tempDir` (`updater.apk`) on fresh process start.

---

## 8. Minimal Extraction Blueprint for Your App

If you want to implement this exact user experience cleanly in your own app **without** Morphe's patcher/root/Shizuku machinery, you only need **7 focused components**:

1. **Static Release JSON + CI Upload Order**: Host an `app-release.json` (`version`, `download_url`, `created_at`, `description`) and publish it only *after* the release APK returns HTTP `200`/`302`.
2. **Update Checker (`UpdateRepository` + `ReleaseAPI`)**:
   - Fetch JSON (with `?t=<epochMinute>` cache-buster) → compare semver (`isNewerVersion`) → verify APK reachability (`HEAD` / `Range: bytes=0-0` != `404`/`410`).
   - Coalesce concurrent checks with a `Mutex` + `15s` cache window.
3. **Notification Delivery**:
   - Create an `IMPORTANCE_HIGH` `NotificationChannel` (`enableVibration(true)`) so Android pops a heads-up notification above the screen.
   - Trigger via WorkManager (`PeriodicWorkRequest` with `NetworkType.CONNECTED`) and/or high-priority data-only FCM (`FcmService`).
   - Deep-link notification taps into `MainActivity` (`FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TOP`) using unique `PendingIntent` request codes.
4. **In-App Top Alert Strip (`NotificationsOverlay` / `StatusCard`)**:
   - Check on app launch (and pull-to-refresh), store `availableUpdate: StateFlow<ReleaseAsset?>`, and animate a swipeable banner card below your top app bar when non-null.
5. **Activity-Scoped `UpdateViewModel` + Progress UI**:
   - States: `CAN_DOWNLOAD`, `DOWNLOADING`, `CAN_INSTALL`, `INSTALLING`, `FAILED`, `SUCCESS`.
   - Check `ConnectivityManager` for metered networks before downloading; observe `NetworkCallback` while `DOWNLOADING` to display `"Waiting for network…"`.
   - Render progress either inside a dialog (`WavyProgressRing` + `%` + `MB`) or inline in your top alert card (`BundleUpdateCard` pattern).
6. **Verified Downloader (`HttpService.downloadToFile` + `requireCompleteZip`)**:
   - Stage into an ephemeral directory wiped at app startup (`tempDir/updater.apk`).
   - Optionally use 5-connection 1 MB `Range` chunking + `FileChannel` for fast CDN downloads, and always delete on error and run `requireCompleteZip()` (`PK\x03\x04` header + `ZipFile` check) before handing off to Android.
7. **System Installer Handoff (`InstallerFileProvider` + `ACTION_INSTALL_PACKAGE`)**:
   - Expose `updater.apk` via `ContentProvider` (or `FileProvider`) under `${applicationId}.installerfileprovider`.
   - Launch `Intent(Intent.ACTION_INSTALL_PACKAGE)` with `FLAG_GRANT_READ_URI_PERMISSION or FLAG_ACTIVITY_NEW_TASK`, `EXTRA_NOT_UNKNOWN_SOURCE = true`, and `EXTRA_INSTALLER_PACKAGE_NAME = packageName`.
   - Recover cleanly from user dismissal via a `1.5s` `Lifecycle.State.RESUMED` grace check transitioning `INSTALLING` → `CAN_INSTALL`.
