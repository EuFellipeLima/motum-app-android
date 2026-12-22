<div align="center">
  <img src="docs/assets/motum_logo.webp" alt="Motum logo" width="112" />

  <h1>Motum</h1>

  <p>
    <strong>Offline-first Android app for source-verified automotive technical specifications and mechanical genealogy.</strong>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Status-Alpha-7F52FF?style=flat-square" alt="Status: Alpha" />
    <img src="https://img.shields.io/badge/Kotlin-Native-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/Android-12%2B%20(API%2031)-3DDC84?style=flat-square&logo=android&logoColor=black" alt="Android 12+" />
    <a href="https://github.com/EuFellipeLima/motum-app-android/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/EuFellipeLima/motum-app-android/ci.yml?branch=main&style=flat-square&label=CI" alt="CI Status" /></a>
  </p>

  <p>
    <strong>English</strong> · <a href="README.pt-BR.md">Português (BR)</a>
  </p>
</div>

---

## Overview

**Motum** is a native Android application built for automotive enthusiasts, engineering students, and mechanics who want reliable, source-backed technical data instead of inconsistent scraped spec sheets.

Beyond individual vehicle specs, Motum connects brands, models, generations, engines, and shared platforms into a navigable mechanical lineage — stored locally on the device for instant offline access.

> **Project Status:** Motum is currently in **Alpha**. The vehicle browsing flow, technical specification sheets, offline database sync, dynamic unit conversion, and full-screen photo viewer are implemented. The **Engines** and **Platforms** tabs currently exist in the navigation bar as placeholders and will be implemented in upcoming releases.

---

## Screenshots

<table>
  <tr>
    <th align="center">Brands</th>
    <th align="center">Technical Specs</th>
    <th align="center">Photo Viewer</th>
    <th align="center">Unit Conversion</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/en/motum_brands_dark_en.webp" alt="Brands grid in dark theme" width="210" /></td>
    <td align="center"><img src="docs/screenshots/en/motum_specs_header_dark_en.webp" alt="Audi A3 8V specs header and carousel in dark theme" width="210" /></td>
    <td align="center"><img src="docs/screenshots/en/motum_specs_viewer_dark_en.webp" alt="Full-screen photo viewer with Creative Commons attribution" width="210" /></td>
    <td align="center"><img src="docs/screenshots/en/motum_settings_unit_modal_dark_en.webp" alt="Unit preference modal in dark theme" width="210" /></td>
  </tr>
</table>

<details>
  <summary><strong>Tablet Layout &amp; Additional Screens (Dark Theme)</strong></summary>
  <br />
  <table>
    <tr>
      <th align="center">Tablet — Specs Header</th>
      <th align="center">Tablet — Spec Cards</th>
    </tr>
    <tr>
      <td align="center"><img src="docs/screenshots/en/motum_specs_header_tablet_dark_en.webp" alt="Tablet adaptive layout showing specs header and navigation rail" width="420" /></td>
      <td align="center"><img src="docs/screenshots/en/motum_specs_cards_tablet_dark_en.webp" alt="Tablet adaptive staggered grid of technical spec cards" width="420" /></td>
    </tr>
  </table>
  <br />
  <table>
    <tr>
      <th align="center">Engine &amp; Output</th>
      <th align="center">Chassis &amp; Brakes</th>
      <th align="center">Lineage &amp; Sources</th>
      <th align="center">Settings</th>
    </tr>
    <tr>
      <td align="center"><img src="docs/screenshots/en/motum_specs_cards_1_dark_en.webp" alt="Engine mechanics and output spec cards" width="210" /></td>
      <td align="center"><img src="docs/screenshots/en/motum_specs_cards_3_dark_en.webp" alt="Chassis and brakes spec cards" width="210" /></td>
      <td align="center"><img src="docs/screenshots/en/motum_specs_cards_5_dark_en.webp" alt="Vehicle lineage and verified sources cards" width="210" /></td>
      <td align="center"><img src="docs/screenshots/en/motum_settings_1_dark_en.webp" alt="Appearance and unit settings screen" width="210" /></td>
    </tr>
  </table>
</details>

<details>
  <summary><strong>Light Theme Screenshots</strong></summary>
  <br />
  <table>
    <tr>
      <th align="center">Brands</th>
      <th align="center">Technical Specs</th>
      <th align="center">Photo Viewer</th>
      <th align="center">Unit Conversion</th>
    </tr>
    <tr>
      <td align="center"><img src="docs/screenshots/en/motum_brands_light_en.webp" alt="Brands grid in light theme" width="210" /></td>
      <td align="center"><img src="docs/screenshots/en/motum_specs_header_light_en.webp" alt="Audi A3 8V specs header and carousel in light theme" width="210" /></td>
      <td align="center"><img src="docs/screenshots/en/motum_specs_viewer_light_en.webp" alt="Full-screen photo viewer in light theme" width="210" /></td>
      <td align="center"><img src="docs/screenshots/en/motum_settings_unit_modal_light_en.webp" alt="Unit preference modal in light theme" width="210" /></td>
    </tr>
  </table>
  <br />
  <table>
    <tr>
      <th align="center">Tablet — Specs Header</th>
      <th align="center">Tablet — Spec Cards</th>
    </tr>
    <tr>
      <td align="center"><img src="docs/screenshots/en/motum_specs_header_tablet_light_en.webp" alt="Tablet specs header in light theme" width="420" /></td>
      <td align="center"><img src="docs/screenshots/en/motum_specs_cards_tablet_light_en.webp" alt="Tablet spec cards in light theme" width="420" /></td>
    </tr>
  </table>
</details>

<sub>*Vehicle photos displayed in screenshots (Audi A3 8V) by Damian B Oh, licensed under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/), via Wikimedia Commons (resized and converted to WebP).*</sub>

---

## Key Features

* **Offline-First Database & Remote Sync:** Local persistence backed by Room with remote dataset updates, progress stages, expandable changelogs, temporary file cleanup, and a **Schema Compatibility Guard** to prevent breaking migrations across app versions.
* **Structured Technical Specifications:** Detailed breakdown covering engine mechanics, power/torque figures per fuel type, performance, transmission, dimensions, off-road geometry, chassis/brakes (with factory-optional indicators), economy, emissions, and primary sources.
* **Interactive Vehicle Lineage:** Direct navigation between predecessor and successor generations from inside the specification sheet.
* **Dynamic Unit Conversion & Localization:** Instant conversion across 11 measurement categories (power, torque, pressure, speed, temperature, weight, distance, dimensions, displacement, fuel economy, and volume) with locale-aware decimal formatting and full **English** and **Portuguese (BR)** support.
* **Adaptive Material 3 UI:** Responsive layouts tailored for portrait phones, landscape phones, and tablets/foldables (`WideNavigationRail` + `LazyVerticalStaggeredGrid`), supporting Light, Dark, and System themes.
* **Media Carousel & Full-Screen Viewer:** Material 3 carousel backed by Coil 3 with skeleton loading states, horizontal pager, axis-locked vertical drag-to-dismiss gestures, and clickable license/source attribution.

---

## Tech Stack & Architecture

| Category | Technology |
| :--- | :--- |
| **Language** | Kotlin |
| **UI & Design System** | Jetpack Compose, Material 3 (Expressive), Navigation Compose |
| **Architecture** | MVVM with Unidirectional Data Flow (`StateFlow` / Coroutines) |
| **Local Persistence** | Room (SQLite) |
| **Serialization & Networking** | Retrofit, OkHttp, Moshi |
| **Image Loading** | Coil 3 (`coil-compose`, `coil-network-okhttp`) |
| **SDK Targets** | Min SDK 31 (Android 12) · Target SDK 37 (Android 17) |

---

## Related Repositories

Motum is split into three repositories to keep application code, technical datasets, and media assets decoupled under appropriate licenses:

| Repository | Purpose | License |
| :--- | :--- | :--- |
| **motum-app-android** *(this repo)* | Native Android client | Source-available (see [LICENSE](LICENSE)) |
| **[motum-db](https://github.com/EuFellipeLima/motum-db)** | Source-verified vehicle, engine, and platform datasets | [CC BY-NC-SA 4.0](https://creativecommons.org/licenses/by-nc-sa/4.0/) |
| **[motum-media](https://github.com/EuFellipeLima/motum-media)** | Vehicle photo pipeline and curated image manifests | Scripts: [Apache-2.0](https://www.apache.org/licenses/LICENSE-2.0) · Photos: individual licenses per file |

---

## Roadmap

- [x] Offline Room database (Schema v2) & remote updater with compatibility guard
- [x] Brands → Models → Generations → Technical Specs flow
- [x] Interactive generation lineage navigation
- [x] Dynamic unit conversion & full PT-BR / EN localization
- [x] Material 3 photo carousel & full-screen viewer with CC attribution
- [x] Adaptive layouts for phones and tablets
- [ ] Dynamic remote image manifest integration & local image caching table
- [ ] Dedicated **Engines** and **Platforms** explorer tabs
- [ ] Global search & side-by-side vehicle comparison

---

## Building from Source

### Prerequisites
* Android Studio (latest stable release)
* JDK 17+
* Android SDK 37

### Steps
```bash
git clone https://github.com/EuFellipeLima/motum-app-android.git
cd motum-app-android
./gradlew assembleDebug
```

> **Note on Proprietary Assets:** Brand logos are maintained in a separate private submodule due to trademark restrictions. The Gradle build dynamically checks for that directory and compiles cleanly without it — the UI automatically falls back to styled brand monograms when logos are absent.

---

## Contributing

Bug reports, UI/UX suggestions, and code improvements are welcome (for technical specification corrections, please open a PR in [motum-db](https://github.com/EuFellipeLima/motum-db) citing the primary source):

1. Fork the repository.
2. Create a feature branch (`git checkout -b feat/your-feature`).
3. Commit your changes using Conventional Commits.
4. Open a Pull Request describing the change.

By contributing to this repository, you agree that your contribution is licensed under the project's [LICENSE](LICENSE).

---

## License

Copyright © 2026 Fellipe Lima.

The source code in this repository is **source-available** for educational, portfolio review, and collaborative purposes. Commercial use, redistribution, or sale of this software (or derivatives) is not permitted without prior written consent. See the [LICENSE](LICENSE) file for full terms.

> **Third-Party Media:** Screenshots in `docs/screenshots/` include third-party vehicle photos under their own licenses (see caption under [Screenshots](#screenshots)); the repository license does not apply to them.
