# Play Console declarations (suggested answers)

Suggested answers for the "App content" pages, based on the code on main in December 2026 and
the **play** flavor. You submit these yourself and you are responsible for them, so check each
one against the build you upload.

## Privacy policy

URL of the public page built from `docs/privacy-policy.html`.

## Ads

No, the app does not contain ads.

## App access

Choose "All or some functionality is restricted" and add instructions, because the main screen
needs a camera on a USB cable that a reviewer will not have:

```
FujiSync manages recipes on Fujifilm X-series cameras connected by USB-C. Without a camera the
Camera tab shows a "connect your camera" state; that is expected. Everything else works without
a camera and without an account: open the Library tab, tap + to create a recipe by hand, scan
or show a recipe QR code, or import an unedited Fujifilm JPEG. No login is needed.
```

## Content rating (IARC questionnaire)

Category: "Utility, productivity, communication or other". Answer No to violence, sexual
content, language, controlled substances, gambling and user-to-user communication. The app has
no user-generated content shared with others and no location sharing. Expected result:
Everyone / PEGI 3.

## Target audience and content

Ages 18 and over (or 13 and over). Not designed for children, so do not tick under-13 groups;
picking a children's age group brings in the Families policy.

## Data safety

The app itself sends nothing. The one thing to weigh is Google ML Kit text recognition, which
Google says sends diagnostics (device model and OS, app package and version, a device or
installation identifier, performance figures and error codes) over HTTPS for diagnostics and
analytics, and does not share them with third parties. Google leaves the final answer to the
developer. The careful answer, which matches the updated privacy policy:

- Does your app collect or share any required user data types? **Yes**
- Is all user data encrypted in transit? **Yes**
- Do you provide a way for users to request that their data is deleted? **No** (the
  developer holds no data; uninstalling removes everything on the device)
- Data types collected:
  - App info and performance → **Diagnostics**: collected, not shared, processed
    ephemerally: No, required (users can't turn it off), purpose: Analytics
  - Device or other IDs: collected, not shared, required, purpose: Analytics
- Nothing else is collected: recipes, photos, camera serial numbers and settings stay on the
  device and are not "collected" in Play's sense.

If you decide ML Kit's diagnostics fall outside what you need to declare, answer "No data
collected", but then the privacy policy's ML Kit paragraph should stay as it is, since it is
true either way.

## Foreground service permissions

The app declares a foreground service of type **mediaProjection** (the "Scan Recipe" Quick
Settings tile captures one frame of the screen for on-device text recognition). Play asks
for a description and a short video:

```
Use: when the user taps the "Scan Recipe" Quick Settings tile, Android's screen-capture consent
dialog appears. After the user allows it, a foreground service captures a single frame of the
screen, reads recipe settings from it with on-device text recognition, and stops. The frame is
not saved or sent anywhere. The service only runs while that one capture is in progress.
```

Video: record the phone screen showing a recipe post, pull down Quick Settings, tap "Scan
Recipe", allow the consent dialog, and show the imported recipe in FujiSync. Upload it
unlisted (for example on YouTube) and paste the link.

## Government apps, financial features, health, news

Not applicable: answer No to each.

## Advertising ID

No. The app does not use the advertising ID (no ads or analytics SDK). Targeting API 33+
means Play asks this; answering No is correct as long as no SDK adds the
`com.google.android.gms.permission.AD_ID` permission. Check the merged manifest in Android
Studio (app/build/intermediates/merged_manifest) after your first release build.
