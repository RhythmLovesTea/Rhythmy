<div align="center">

<img src="androidApp/src/main/res/drawable-nodpi/app_icon_rhythmy_foreground.webp" alt="Rhythmy logo" width="180" />

<h1>Rhythmy</h1>

<p><strong>The most expressive UI of <a href="https://github.com/cromaguy/Rhythm">Rhythm</a> fused with the full YouTube Music engine of <a href="https://github.com/MetrolistGroup/Metrolist">Metrolist</a>.</strong></p>

<p>
  <a href="https://github.com/RhythmLovesTea/Rhythmy/releases/latest">
    <img src="https://img.shields.io/github/v/release/RhythmLovesTea/Rhythmy?style=for-the-badge&logo=github&color=7C4DFF&labelColor=0D1117" alt="Latest release" />
  </a>
  <a href="https://github.com/RhythmLovesTea/Rhythmy/releases">
    <img src="https://img.shields.io/github/downloads/RhythmLovesTea/Rhythmy/total?style=for-the-badge&logo=android&color=FF6B8B&labelColor=0D1117" alt="Total downloads" />
  </a>
  <a href="https://github.com/RhythmLovesTea/Rhythmy/stargazers">
    <img src="https://img.shields.io/github/stars/RhythmLovesTea/Rhythmy?style=for-the-badge&color=FFB300&labelColor=0D1117" alt="GitHub stars" />
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/github/license/RhythmLovesTea/Rhythmy?style=for-the-badge&color=00BFA5&labelColor=0D1117" alt="GPL-3.0 License" />
  </a>
</p>

<p>
  <img src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024%2B)-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 7.0+ (API 24+)" />
  <img src="https://img.shields.io/badge/Material%203-Expressive-E91E63?style=flat-square&logo=materialdesign&logoColor=white" alt="Material 3 Expressive" />
  <img src="https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin Multiplatform" />
  <img src="https://img.shields.io/badge/AGSL-Fluid%20Shaders-00BCD4?style=flat-square" alt="AGSL Fluid Shaders" />
</p>

<p>
  <a href="#about">About</a> •
  <a href="#screenshots">Screenshots</a> •
  <a href="#features">Features</a> •
  <a href="#customization">Customization</a> •
  <a href="#download">Download</a> •
  <a href="#architecture">Architecture</a> •
  <a href="#attribution">Attribution</a>
</p>

</div>

---

<a id="about"></a>

## ✨ What Is Rhythmy?

**Rhythmy** answers a simple question: *what happens when you pair the most expressive, tactile, head-turning music player UI on Android with the richest open-source YouTube Music engine?*

- **From [Rhythm](https://github.com/cromaguy/Rhythm):** Rhythmy brings over Rhythm's **Material 3 Expressive** design language—35 organic polygon clip shapes, curated color palettes, `Geom` display typography, morphing play/pause controls, wavy & styled seekbars, floating pill navigation, collapsible headers, A–Z expressive scrollbars, activity heatmaps, and real-time GPU **AGSL fluid backdrops**.
- **From [Metrolist](https://github.com/MetrolistGroup/Metrolist):** Underneath that redesigned Android surface runs Metrolist's complete **YouTube Music** streaming and playback core—ad-free `InnerTubeX` streaming, `Media3 ExoPlayer` gapless audio & music videos, synced & translated lyrics, Canvas, `MetroEq` with `AutoEq`, Listen Together rooms, Cast & DLNA, Discord RPC, scrobbling, Shazam recognition, SponsorBlock, and full backup/playlist imports.

No compromises between looks and capability—**Rhythmy** gives you Rhythm's signature visual polish without giving up a single YouTube Music superpower.

> [!WARNING]
> <details>
>   <summary>The use of Rhythmy to access YouTube Music may violate YouTube's Terms of Service.</summary>
>   <p>You use Rhythmy at your own risk and are solely responsible for any consequences. Neither Rhythmy's maintainer nor upstream Metrolist/Rhythm contributors are liable for damages, claims, or actions against your account. No account bans or restrictions have been attributed to upstream usage, though account safety cannot be guaranteed.</p>
> </details>
>
> YouTube Music is region-restricted. If the service is unavailable in your region, use a [VPN or proxy in a supported region](https://one.one.one.one/), or try [changing your DNS](https://developers.cloudflare.com/1.1.1.1/setup/).

---

<a id="screenshots"></a>

## 📱 Screenshots

<div align="center">
  <table>
    <tr>
      <td align="center" width="33%">
        <img src="assets/screenshots/home.jpeg" alt="Rhythmy Home and Discover screen" width="220" /><br />
        <b>🏠 Home &amp; Discover</b>
      </td>
      <td align="center" width="33%">
        <img src="assets/screenshots/player-wavy.jpeg" alt="Rhythmy Expressive Player with wavy seekbar" width="220" /><br />
        <b>🌊 Expressive Player &amp; Wavy Seekbar</b>
      </td>
      <td align="center" width="33%">
        <img src="assets/screenshots/player-yellow.jpeg" alt="Rhythmy Player with dynamic artwork theming" width="220" /><br />
        <b>🎨 Dynamic Artwork Theming</b>
      </td>
    </tr>
    <tr>
      <td align="center" width="33%">
        <img src="assets/screenshots/settings.jpeg" alt="Rhythmy Rhythm Customization Settings" width="220" /><br />
        <b>⚙️ Rhythm Customization Hub</b>
      </td>
      <td align="center" width="33%">
        <img src="assets/screenshots/theme-home.jpeg" alt="Rhythmy Theme and Color Intensity settings" width="220" /><br />
        <b>🌈 Themes &amp; Color Intensity</b>
      </td>
      <td align="center" width="33%">
        <img src="assets/screenshots/expressive-shapes.jpeg" alt="Rhythmy 35 Expressive Polygon Shapes" width="220" /><br />
        <b>✨ 35 Expressive Shapes</b>
      </td>
    </tr>
  </table>
</div>

---

<a id="features"></a>

## 🔥 Why Choose Rhythmy?

<table>
  <tr>
    <th width="50%">🎨 Rhythm Expressive UI (Android)</th>
    <th width="50%">⚡ Metrolist Streaming &amp; Audio Engine</th>
  </tr>
  <tr>
    <td>
      <ul>
        <li><strong>Material 3 Expressive Overhaul:</strong> Complete Android UI built with Rhythm's motion curves, tonal surfaces, and collapsible headers.</li>
        <li><strong>35 Expressive Shapes:</strong> Clip album art, player covers, song rows, playlists, artists, controls, and the mini-player individually or via 7 presets.</li>
        <li><strong>13 Palettes + Material You:</strong> Wallpaper &amp; artwork-reactive theming with 3 color intensity tiers (<em>Standard</em>, <em>Medium</em>, <em>Vivid</em>).</li>
        <li><strong>AGSL &amp; Ambient Backdrops:</strong> Real-time GPU <code>RuntimeShader</code> fluid wave gradients (Android 13+) plus blurred breathing artwork backdrops down to Android 7.0.</li>
        <li><strong>3 Full Players &amp; 3 Mini-Players:</strong> Switch between <em>Expressive</em>, <em>Material</em>, and <em>Classic</em> full players, and floating pill or docked mini-players with swipe controls.</li>
        <li><strong>Morphing Controls &amp; 8 Seekbars:</strong> Animated morphing play/pause button (circle ↔ cookie ↔ rounded square) and 8 seekbar styles with spinning expressive thumbs.</li>
        <li><strong>Geom Display Typography:</strong> Bundled <code>Geom</code> display font alongside custom Android font loading and expressive corner tokens.</li>
        <li><strong>Smart Navigation &amp; Discovery:</strong> Floating pill or slim docked nav bar, adaptive tablet rail, time-of-day greetings, Discover carousel, and A–Z expressive scrollbar.</li>
      </ul>
    </td>
    <td>
      <ul>
        <li><strong>Ad-Free YouTube Music:</strong> Stream songs, albums, podcasts, and mixes with or without signing in—zero ads.</li>
        <li><strong>Gapless Media3 Playback:</strong> Powered by <code>InnerTubeX</code> and <code>Media3 ExoPlayer</code> with full-song caching and offline downloads.</li>
        <li><strong>Music Videos &amp; PiP:</strong> Seamless audio/video switching, fullscreen video player, and Picture-in-Picture mode.</li>
        <li><strong>MetroEq &amp; AutoEq:</strong> Built-in parametric equalizer with direct <code>AutoEq</code> headphone/IEM preset catalog integration, speed &amp; pitch controls, and sleep timer.</li>
        <li><strong>Synced Lyrics &amp; Translation:</strong> Word-by-word lyrics, AI translation, on-device romanization, timing offset editor, and shareable lyric cards.</li>
        <li><strong>Canvas Backgrounds:</strong> Animated looping artwork Canvas from Apple Music, Spotify, and YouTube Music.</li>
        <li><strong>Listen Together &amp; Casting:</strong> Synchronized online listening rooms (<code>metroserver</code>), Device Connect, Google Cast, F-Cast, SONOS, and DLNA.</li>
        <li><strong>Rich Integrations:</strong> Discord Rich Presence, Last.fm &amp; ListenBrainz scrobbling, Shazam music recognition, SponsorBlock, and AI/explicit/SFW content filters.</li>
      </ul>
    </td>
  </tr>
  <tr>
    <th>📊 Analytics, Library &amp; Ecosystem</th>
    <th>🛡️ Open, Customizable &amp; Updatable</th>
  </tr>
  <tr>
    <td>
      <ul>
        <li><strong>Visual Listening Stats:</strong> Metric overview cards, calendar activity heatmap, hourly listening breakdown, date-range picker, and shareable recap cards.</li>
        <li><strong>Backups &amp; Playlist Imports:</strong> Local/scheduled backups plus playlist migration from 30+ clients and 6 streaming services.</li>
        <li><strong>Android Auto, TV &amp; Widgets:</strong> Home screen widgets (including expressive &amp; turntable widgets), Android Auto queue/pinned playlists, and TV navigation.</li>
      </ul>
    </td>
    <td>
      <ul>
        <li><strong>In-App GitHub Updater:</strong> Built-in update banner &amp; background worker pointed at <code>RhythmLovesTea/Rhythmy</code>, supporting System Installer, Root, and Shizuku.</li>
        <li><strong>Custom App Icons &amp; Localization:</strong> Multiple launcher icon variants (including Rhythmy's signature adaptive icon) and multi-language resource support.</li>
        <li><strong>100% Free &amp; Open Source:</strong> Licensed under GNU GPL v3.0 with full source transparency.</li>
      </ul>
    </td>
  </tr>
</table>

> **Platform Note:** **Android 7.0+ (API 24+)** delivers the complete Rhythm Material 3 Expressive UI transformation (`androidApp`). The underlying repository retains Metrolist's Kotlin Multiplatform foundation (`shared`, `desktopApp`, and `iosApp`) for cross-platform engine compatibility.

---

<a id="customization"></a>

## 🎨 Customization Depth

<details>
  <summary>Explore all built-in Rhythm visual customization options inside Rhythmy</summary>

| Category | Available Options |
| --- | --- |
| **Color Themes (13 + Dynamic)** | System &amp; Artwork Dynamic (Material You), Rhythm Default, Warm Sunset, Cool Ocean, Forest Green, Rose Pink, Monochrome, Lavender, Deep Ocean, Northern Lights, Golden Amber, Deep Crimson, Emerald Dream, Mint |
| **Color Intensity** | Standard, Medium, Vivid, plus Expressive high-chroma color roles |
| **Shape Presets (7 + Custom)** | Default, Friendly, Modern, Playful, Organic, Geometric, Retro, Custom |
| **35 Expressive Polygon Shapes** | Basic (`Circle`, `Square`, `Oval`, `Pill`, `Diamond`, `Triangle`, `Pentagon`), Organic (`Flower`, `4-Leaf Clover`, `8-Leaf Clover`, `Heart`), Playful (`Boom`, `Soft Boom`, `Burst`, `Soft Burst`, `Sunny`, `Very Sunny`), Cookie (`4`, `6`, `7`, `9`, `12`), Whimsical (`Ghostish`, `Puffy`, `Puffy Diamond`, `Bun`, `Fan`, `Arrow`), Special (`Arch`, `Clam Shell`, `Gem`, `Semi Circle`, `Slanted`), Pixel (`Pixel Circle`, `Pixel Triangle`) |
| **Shape Targets (7)** | Album Artwork, Player Artwork, Song Thumbnails, Playlist Artwork, Artist Artwork, Player Controls, Mini-Player |
| **Player &amp; Mini-Player Styles** | Full Player: `Expressive (Rhythm)`, `Material (Clean)`, `Legacy classic` • Mini-Player: `Expressive floating pill`, `Material pill`, `Classic bar` |
| **Progress Bars (8) &amp; Thumbs** | `Standard`, `Wavy`, `Rounded`, `Slim`, `Bold`, `Gradient`, `Segmented`, `Dotted` + 22 thumb styles with optional playback spin |
| **Backdrops** | AGSL GPU Fluid Shader (`Android 13+`), Ambient Moving Blurred Artwork with Infinite Zoom (`Android 7.0+`), plus Metrolist backdrop modes |
| **Navigation &amp; Home** | Floating Pill vs Docked Curved-Fillet bar, Slim mode, Always-Bottom override, Time-of-Day Greeting, Discover Hero Carousel |

</details>

---

<a id="download"></a>

## 📥 Download & Install

### Android (Primary Release — Android 7.0+ / API 24+)

<div align="center">
  <a href="https://github.com/RhythmLovesTea/Rhythmy/releases/latest">
    <img src="https://img.shields.io/badge/Download%20APK-GitHub%20Releases-7C4DFF?style=for-the-badge&logo=android&logoColor=white" alt="Download APK from GitHub Releases" />
  </a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/RhythmLovesTea/Rhythmy/">
    <img src="https://img.shields.io/badge/Track%20Updates-Obtainium-1F6FEB?style=for-the-badge&logo=github&logoColor=white" alt="Add Rhythmy to Obtainium" />
  </a>
</div>

1. Grab the latest APK from **[GitHub Releases](https://github.com/RhythmLovesTea/Rhythmy/releases/latest)** (or track releases automatically with **Obtainium**).
2. Install the APK on your Android 7.0+ device.
3. Subsequent updates can be checked, downloaded with live wavy progress feedback, and installed right inside **Settings → Updates** (supporting the standard Android package installer, **Root**, or **Shizuku**).

### Build From Source

Requires **JDK 25** (or matching Android Studio JBR) and the **Android SDK** (`compileSdk 37` / `minSdk 24`).

```sh
git clone https://github.com/RhythmLovesTea/Rhythmy.git
cd Rhythmy
./gradlew :androidApp:assembleDebug
```

For a release build (with keystore env vars configured) or cross-platform KMP targets (`desktopApp` / `iosApp`), see [`Makefile`](Makefile) and [`docs/development.md`](docs/development.md).

---

<a id="architecture"></a>

## 🧱 Architecture

Rhythmy uses a clean **Strangler-UI** separation layered onto Metrolist's Kotlin Multiplatform project so UI innovation never compromises streaming reliability:

| Layer | Location | Responsibility |
| --- | --- | --- |
| **Rhythm Design System &amp; Screens** | `androidApp/src/main/kotlin/com/metrolist/android/ui/rhythm/` | Stateless Material 3 Expressive tokens, 35 polygon clip shapes, AGSL fluid &amp; API 24+ blur backdrops, players, mini-players, navigation, stats, and screens wired to Navigation 3 &amp; Koin ViewModels. |
| **Rhythmy Self-Updater** | `androidApp/src/main/kotlin/com/metrolist/android/update/` | GitHub release polling, download progress overlay (`RhythmUpdateBanner`), signature/digest verification, and System / Root / Shizuku installation. |
| **Core KMP Engine (Metrolist)** | `shared/` | `InnerTubeX` API &amp; cipher resolution, Room 3 database, caching, downloads, lyrics, Listen Together, Cast/DLNA, scrobbling, `MetroEq`/`AutoEq`, and `Settings.shared`. |
| **Multiplatform Hosts** | `desktopApp/`, `iosApp/` | Preserved upstream Compose Multiplatform desktop and Swift/KMP iOS targets. |

---

<a id="attribution"></a>

## 💖 Attribution & Credits

Rhythmy stands on the shoulders of two remarkable open-source music projects. Full credit and gratitude belong to both teams:

- **Created &amp; Maintained by:** **[Rhythm Grover](https://github.com/RhythmLovesTea)** (`@RhythmLovesTea`) — UI fusion, Navigation 3 &amp; `Settings.shared` integration, Android 7.0+ compatibility backports, Rhythmy branding, and in-app updater.
- **UI Design System &amp; Expressive Inspiration — [Rhythm](https://github.com/cromaguy/Rhythm):**
  Created by **[Anjishnu Nandi](https://github.com/cromaguy)** (`@cromaguy`) and **Team ChromaHub**. Rhythmy's entire Material 3 Expressive look and feel—including the color schemes, `Geom` typography, 35 polygon shapes, collapsible headers, A–Z scrollbar, floating navigation pill, morphing play/pause button, wavy/styled seekbars, AGSL fluid shader, ambient backdrops, and expressive stats—is adapted directly from Rhythm's pioneering design and components.
- **Core YouTube Music &amp; Multiplatform Engine — [Metrolist](https://github.com/MetrolistGroup/Metrolist):**
  Developed by **[the Metrolist development team](https://github.com/MetrolistGroup)** (including [Mostafa Alagamy](https://github.com/mostafaalagamy) and all upstream contributors). Rhythmy is built directly on Metrolist's codebase, powered by its streaming pipeline, database, playback services, lyrics system, widgets, casting, Listen Together, scrobbling, and backup/import ecosystem.

### Ecosystem &amp; Upstream Dependencies

| Project / Organization | Contribution |
| --- | --- |
| **[InnerTubeX](https://github.com/MetrolistGroup/innertubex)** &amp; **[ZemerTeam](https://github.com/ZemerTeam/)** | YouTube Music streaming and client resolution engine |
| **[MusicRecognizer](https://github.com/aleksey-saenko/MusicRecognizer)** | Music recognition powered by the Shazam API |
| **Lyprio** | Synced &amp; word-level lyrics provider |
| **[metroserver](https://github.com/MetrolistGroup/metroserver)** | Listen Together real-time playback synchronization backend |
| **[AutoEq](https://github.com/jaakkopasanen/AutoEq)** | Parametric headphone &amp; IEM equalization measurement catalog |
| **Google Material Design Team, AOSP &amp; JetBrains** | Material 3 Expressive, AndroidX Media3, Jetpack Compose, and Kotlin Multiplatform |

---

> [!CAUTION]
> **Legal Disclaimer**
>
> This project is not affiliated with, funded, authorized, or endorsed by YouTube, Google LLC, MetroList MLS, or their affiliates and subsidiaries. All trademarks, service marks, and intellectual property rights belong to their respective owners.

<div align="center">

<br />

**Licensed under the [GNU General Public License v3.0](LICENSE)**

<sub>Crafted with ❤️ by <a href="https://github.com/RhythmLovesTea">Rhythm Grover</a> — uniting <a href="https://github.com/cromaguy/Rhythm">Rhythm</a> and <a href="https://github.com/MetrolistGroup/Metrolist">Metrolist</a>.</sub><br />
<sub>⭐ If Rhythmy elevates your listening experience, consider starring the repository! ⭐</sub>

</div>
