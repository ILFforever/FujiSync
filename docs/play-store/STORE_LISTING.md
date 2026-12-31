# Google Play store listing (draft)

Draft text for the Play Console "Main store listing" page. Character limits are Play's own:
app name 30, short description 80, full description 4,000. Play rejects listings that use
testimonials, rankings ("#1", "best"), emoji in the name, or other brands as keywords, so this
draft names Fujifilm only to say which cameras it works with.

## App name (24 / 30)

```
FujiSync: Recipe Manager
```

## Short description (79 / 80)

```
Read, edit and write film simulation recipes on your X-series camera over USB-C
```

## Full description

```
FujiSync is a free recipe manager for Fujifilm X-series cameras. Plug your camera into your phone with a USB-C cable and see what is loaded in the seven custom slots, C1 to C7. Edit any setting, write a recipe to a slot, and keep a library of your favourite looks on your phone.

CAMERA SLOTS
• Reads all seven custom slots: film simulation, grain, colour chrome, white balance and shift, dynamic range, tone, colour, sharpness, noise reduction, clarity and more
• Writes a recipe to any slot, and tells you which recipe it will replace before it does
• Rearranges slots and backs up all seven at once, so you can restore a whole set later
• Shows how many slots your body has and never writes past them

LIBRARY
• Save recipes from the camera or build new ones from scratch
• Sort recipes into folders, attach your own sample photos and find duplicates
• Filter and sort by film simulation and other settings

IMPORT AND SHARE
• From a photo: open an unedited JPEG from an X-series camera and FujiSync reads the settings stored in it
• From a screenshot: a Quick Settings tile reads recipe values off your screen with on-device text recognition
• QR codes: share any recipe as a QR code and scan one to import it, all offline

PRIVATE BY DESIGN
No account, no ads and no analytics. Your recipes stay on your phone. FujiSync makes no network requests of its own.

HOW TO CONNECT
1. On the camera, set USB mode to USB RAW CONV. / BACKUP RESTORE
2. Connect the camera to your phone with a USB-C cable or an OTG adapter
3. Open FujiSync and allow USB access

Needs a phone or tablet with USB host (OTG) support and Android 8.0 or newer. Most X-series bodies with C1 to C7 custom slots should work; the X-T5 and X-H2 are confirmed.

FujiSync is an independent, open-source project. It is not made, endorsed or supported by FUJIFILM Corporation. FUJIFILM and the X-series names are trademarks of FUJIFILM Corporation and are used only to describe compatibility. Writing settings to your camera is at your own risk.
```

Before submitting, check each line against the app you upload. In particular:
- The X-Pro3 is listed as "not working" in the README, so the listing avoids claiming all X-series bodies.
- If Monitor or tether shooting is made visible in the Play build later, add them here and to the privacy policy.

## Category and tags

- Category: Photography
- Tags (pick from Play's list): Photography, Camera tools

## Contact details

- Email: required. Use the address you want public on the listing.
- Website: the GitHub repository page.
- Privacy policy URL: the public address of `docs/privacy-policy.html` (for example its GitHub Pages address). Play needs a live, public page, not a GitHub file view.

## Graphics Play asks for

| Asset | Size | Notes |
|---|---|---|
| App icon | 512 × 512 PNG, 32-bit, up to 1 MB | Export from the launcher icon |
| Feature graphic | 1024 × 500 JPG or 24-bit PNG | Required |
| Phone screenshots | 2 to 8, 16:9 or 9:16, 320 to 3840 px a side | `docs/screenshots/` has the current screens, but at 9:20. Crop or frame them to 9:16 first |
| Tablet screenshots | Optional, 7" and 10" | `tablet_camera.jpg` and `tablet_library.jpg` in `docs/screenshots/` |

Do not use Fujifilm's logo or official product photos in the store graphics.
