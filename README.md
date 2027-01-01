# FujiSync — Fujifilm Recipe Manager for Android

**Read, edit, and push film simulation recipes to your Fujifilm X-series camera over USB-C.**

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-8.0%2B-brightgreen.svg)](https://developer.android.com/about/versions/oreo)
[![Buy Me a Coffee](https://img.shields.io/badge/Buy%20Me%20a%20Coffee-ilfforever-FFDD00?style=flat&logo=buy-me-a-coffee&logoColor=black)](https://buymeacoffee.com/ilfforever)

> Connect your camera over USB-C OTG, read what's loaded in C1–C7, edit the settings, and write them back. Or build a library of your favorite looks and swap them in whenever you want.

This is a free, open-source Android app for Fujifilm X-series photographers who manage film simulation presets and want a faster alternative to navigating camera menus by hand. Fork it, contribute, suggest features. All welcome.

> **Warranty notice** — FujiSync is not made or endorsed by FUJIFILM Corporation. Connecting your camera to third-party software may void your Fujifilm manufacturer warranty. Use at your own risk.

---

![FujiSync on three phones: the library, a connected X-H2, and a recipe just written to C1](docs/screenshots/hero.jpg)

---

## What is a film simulation recipe?

Fujifilm X-series cameras let you dial in a custom "recipe" — film simulation, grain, tone curve, color saturation, sharpness, white balance — and save it to one of the custom slots (C1 through C7 on most bodies). Photographers share these recipes online to recreate the look of classic films or describe a particular vibe. FujiSync is the easiest way to get those recipes onto your camera without navigating through menus by hand.

---

## Who is this for?

If you own a Fujifilm X-series camera and you:

- swap recipes regularly and find menu-diving tedious
- follow the recipe community (Fuji X Weekly, Instagram, YouTube) and want to try new looks fast
- back up your current camera settings before traveling
- shoot JPEG and care deeply about in-camera rendering

...this app is for you.

---

## Screenshots

**Camera.** See what's in every slot, move recipes around, and save or restore a whole set.

| Your slots | A slot in full | Drag to swap | Restore a set |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/camera.jpg" width="180" alt="Your slots"> | <img src="docs/screenshots/slot_detail.jpg" width="180" alt="A slot in full"> | <img src="docs/screenshots/rearrange.jpg" width="180" alt="Drag to swap"> | <img src="docs/screenshots/restore.jpg" width="180" alt="Restore a set"> |

**Writing a recipe.** Pick a slot, and the button shows you how it went. If the camera refuses a setting, you see which one and what it kept.

| Recipe | Pick a slot | Written | Settings refused |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/recipe.jpg" width="180" alt="Recipe"> | <img src="docs/screenshots/sync_slot.jpg" width="180" alt="Pick a slot"> | <img src="docs/screenshots/written.jpg" width="180" alt="Written"> | <img src="docs/screenshots/refused.jpg" width="180" alt="Settings refused"> |

**Library.** Keep your recipes in folders, and build sets for the camera.

| Library | Folders | Compose a set | Editor |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/library.jpg" width="180" alt="Library"> | <img src="docs/screenshots/library_folders.jpg" width="180" alt="Folders"> | <img src="docs/screenshots/compose_set.jpg" width="180" alt="Compose a set"> | <img src="docs/screenshots/editor.jpg" width="180" alt="Editor"> |

**Import and share.** Bring recipes in from photos, screenshots or QR codes.

| Transfer | From a JPEG | From a screenshot | Share as QR |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/transfer.jpg" width="180" alt="Transfer"> | <img src="docs/screenshots/import_jpeg.jpg" width="180" alt="From a JPEG"> | <img src="docs/screenshots/import_screenshot.jpg" width="180" alt="From a screenshot"> | <img src="docs/screenshots/qr_share.jpg" width="180" alt="Share as QR"> |

**Themes.** Auto, Light, Dark and AMOLED.

| Light | Light library | AMOLED | Settings |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/camera_light.jpg" width="180" alt="Light"> | <img src="docs/screenshots/library_light.jpg" width="180" alt="Light library"> | <img src="docs/screenshots/camera_amoled.jpg" width="180" alt="AMOLED"> | <img src="docs/screenshots/settings.jpg" width="180" alt="Settings"> |

**Tablets.** Your list on one side, the recipe on the other.

![Library and recipe side by side on a tablet](docs/screenshots/tablet_library.jpg)

<details>
<summary>More screenshots</summary>

<br>

| Connect | Reading the slots | Restoring a set | Back up a set |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/connect.jpg" width="180" alt="Connect"> | <img src="docs/screenshots/reading.jpg" width="180" alt="Reading the slots"> | <img src="docs/screenshots/restoring.jpg" width="180" alt="Restoring a set"> | <img src="docs/screenshots/backup.jpg" width="180" alt="Back up a set"> |

| Add a recipe | Smart reference | Profile |
|:---:|:---:|:---:|
| <img src="docs/screenshots/add_recipe.jpg" width="180" alt="Add a recipe"> | <img src="docs/screenshots/smart_reference.jpg" width="180" alt="Smart reference"> | <img src="docs/screenshots/profile.jpg" width="180" alt="Profile"> |

![Camera page on a tablet](docs/screenshots/tablet_camera.jpg)

</details>

<sub>Taken with sample recipes and a simulated camera.</sub>

---

## Features

### Camera connection
- Plug in your X-series camera over USB-C in **USB RAW Conv. / Backup Restore** mode
- Reads every custom slot: film simulation, grain, tone, color, sharpness, white balance and more
- Follows your camera's own slots, such as C1 to C4 on the X-M5
- Checks a recipe against what your camera supports before writing, and tells you what will be changed or left out
- Reports any setting the camera refuses, with what's in the slot instead
- Drag one slot onto another to swap their recipes

### Sets
- Back up all your slots to the phone as one set and restore them later
- Compose a set from your library. Fill only the slots you want, and restoring leaves the others alone

### Library
- Save recipes from the camera or build new ones from scratch
- Organize into folders, with search, sorting and favorites
- Attach sample photos so you remember what the recipe looks like
- **Smart reference**: pick several JPEGs and the app matches each one to the recipe it was shot with
- Duplicate detection keeps things tidy

### Import and sharing
- **JPEG to recipe**: open any unedited X-series JPEG and the app reads the recipe from its Fujifilm MakerNote EXIF data
- **Screenshot to recipe**: on-device text recognition reads recipe settings from recipe apps, camera menus or social posts. Works with full labels (`Highlight Tone: -2`) and shorthand (`H -2, SH +1, NR 0`)
- **Scan from anywhere**: a Quick Settings tile reads a recipe off whatever is on your screen
- **QR codes**: every recipe can make a QR code or a share card. Scanning one imports the recipe, with no internet needed on either end

### Extras
- Shutter count from a JPEG
- Backup and restore of your library and photos
- Auto, Light, Dark and AMOLED themes, and tablet layouts

---

## Requirements

| | |
|---|---|
| **Phone** | Android 8.0 (API 26) or newer |
| **Camera** | Fujifilm X-series with custom recipe slots |
| **Cable** | USB-C to C cable or adapter |
| **Camera mode** | USB Setting > USB RAW Conv. / Backup Restore |

---

## Supported cameras

The app communicates with the camera over the Fujifilm PTP protocol via USB. Most modern X-series bodies with custom slots should work. If you run into issues with a specific body, [open an issue](../../issues) with your camera model.

| Camera | Status |
|---|---|
| X-H2, X-T5, X-E5, X-M5 | Confirmed |
| X-S10 | Confirmed. DR400% needs the slot's ISO at Auto or 640 and above, DR200% at 320 and above |
| X100VI, X-T30 III | Works, but Dynamic Range and D Range Priority were sometimes refused. v1.2.5 has a fix that still needs confirming on these two |
| X-Pro3 | Didn't work in earlier versions, not retested since |
| *Other X-series* | Likely works, untested |

---

## Download

Grab the latest APK from [Releases](../../releases).

---

## Support

FujiSync is free and always will be. If it saves you time, a coffee is always appreciated.

[![Buy Me a Coffee](https://img.shields.io/badge/Buy%20Me%20a%20Coffee-ilfforever-FFDD00?style=flat&logo=buy-me-a-coffee&logoColor=black)](https://buymeacoffee.com/ilfforever)

<details>
<summary>💳 สนับสนุนกันผ่าน PromptPay ได้นะครับ (คนไทย)</summary>

<br>

ถ้าใครใช้แอพนี้เเล้วชอบหรืออยากสนับสนุนให้พัฒนาต่อ โอนเงินมาช่วยซัพพอร์ตเล็กน้อยก็จะเป็นกำลังใจให้ผมได้ทำต่อไปครับ 😊

<img src="docs/promptpay_qr.jpg" width="300" alt="PromptPay QR Code">

สแกนตรงนี้ได้เลย ขอบคุณมากๆครับ 🙏

</details>

---

## Film simulation parameters supported

What the app can read and write. Your camera may support fewer:

| Parameter | Range |
|---|---|
| Film Simulation | Provia, Velvia, Astia, Classic Chrome, Reala Ace, Pro Neg Hi/Std, Classic Neg, Nostalgic Neg, Eterna, Eterna Bleach Bypass, Acros (+Y/R/G), Monochrome (+Y/R/G), Sepia |
| Grain Effect | Off, Weak Small/Large, Strong Small/Large |
| Color Chrome Effect | Off, Weak, Strong |
| Color Chrome FX Blue | Off, Weak, Strong |
| Smooth Skin | Off, Weak, Strong |
| White Balance | Auto, Auto White Priority, Ambience Priority, Daylight, Shade, Fluorescent 1–3, Incandescent, Underwater, Color Temperature (2500–10000K) |
| WB Shift R / B | +/−9 |
| Dynamic Range | DR100 / DR200 / DR400 / Auto |
| D Range Priority | Off, Auto, Weak, Strong |
| Highlight Tone | −2 to +4 |
| Shadow Tone | −2 to +4 |
| Color | −4 to +4 |
| Monochromatic Color (WC / MG) | −18 to +18 |
| Sharpness | −4 to +4 |
| High ISO NR | −4 to +4 |
| Clarity | −5 to +5 |
| Slot name | Up to 25 characters |

---

## Building from source

```bash
./gradlew assembleGithubDebug
```

Open the project root in Android Studio and sync Gradle. No API keys or local config needed for a debug build.

**Release signing** — add to `local.properties`:
```
releaseStoreFile=/path/to/keystore.jks
releaseStorePassword=...
releaseKeyAlias=...
releaseKeyPassword=...
```

### Project layout

```
app/src/main/java/com/ilfforever/fujisync/
├── data/
│   ├── capability/    What each camera body accepts
│   ├── exif/          JPEG MakerNote -> RecipePreset
│   ├── ocr/           ML Kit OCR + regex parser for screenshots
│   ├── qr/            Recipe <-> QR code
│   ├── local/         JSON persistence (library, sets, settings)
│   ├── mapper/        PTP wire values <-> display dial values
│   ├── ptp/           PTP packet / transaction primitives
│   ├── update/        In-app update check
│   └── usb/           USB scanning, PTP session, camera read/write
├── domain/            RecipePreset, FujiPropertyCode, FujiFilmSimulation, CameraSlot
└── ui/
    ├── camera/        Slot board, sets, writing, connection guide
    ├── detail/        Recipe page
    ├── editor/        Recipe editor
    ├── library/       Library, folders, sort/filter
    ├── transfer/      Import and share
    ├── smartref/      Match photos to recipes
    ├── profile/       Settings, cameras, tools
    ├── adaptive/      Tablet layouts
    ├── theme/         Light, Dark and AMOLED palettes
    ├── model/         UI models and mappers
    └── components/    Shared pieces and icons
```

Tech stack:

| Layer | What |
|---|---|
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM, Hilt DI, single-module |
| Camera comms | USB OTG, Fujifilm PTP protocol |
| EXIF parsing | `com.drewnoakes:metadata-extractor` |
| OCR | Google ML Kit (on-device, download-on-demand) |
| Storage | JSON flat files in `filesDir` |
| Min SDK | 26 (Android 8.0) |

Community documentation for the Fujifilm PTP protocol is available at [fujifilm-ptp-recipes](https://github.com/ILFforever/fujifilm-ptp-recipes) if you want to build something with it.

---

## Contributing

This started as a personal project and it's staying free. If you find it useful, contributions are genuinely appreciated — whether that's code, bug reports, or just telling me which camera body you tested it on.

**Ways to get involved:**

- **Found a bug?** [Open an issue](../../issues) with your camera model and Android version
- **Have a feature idea?** Open an issue and describe what you're trying to do. Most good ideas come from people actually using the thing
- **Want to contribute code?** Fork the repo, make your changes, and open a pull request. No formal process — just a quick description of what and why
- **Camera not working?** The dev screen in the app can capture raw PTP response bytes. Attach those to an issue and it's usually enough to diagnose the problem

If a recipe parameter reads wrong or a camera model behaves differently, that's worth filing.

---

## Related

- [fujifilm-ptp-recipes](https://github.com/ILFforever/fujifilm-ptp-recipes) — community documentation for the Fujifilm USB/PTP recipe protocol

---

## Disclaimer

FujiSync is an independent project and is not made, endorsed, or supported by FUJIFILM Corporation.

**Warranty** — Connecting your camera to third-party software may void your Fujifilm manufacturer warranty. Fujifilm has indicated this applies to USB-based third-party access regardless of whether their SDK is used. You accept full responsibility for any effect on your warranty coverage.

**How it works** — The app communicates over PTP (Picture Transfer Protocol), the same USB connection mode your camera uses for standard backup (`USB RAW Conv. / Backup Restore`). No Fujifilm SDK or licensed library is used.

**Liability** — The author accepts no liability for camera damage, data loss, voided warranties, or any other issues arising from use of this app. Always back up your camera settings before making changes.

## License

Released under the [MIT License](LICENSE). Free to use, modify, and distribute.

---

Made with ❤️ by [ILFforever](https://github.com/ILFforever)
