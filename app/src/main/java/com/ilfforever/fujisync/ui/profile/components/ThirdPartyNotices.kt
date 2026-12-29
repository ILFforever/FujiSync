package com.ilfforever.fujisync.ui.profile.components

/**
 * Open-source components bundled in the app and the licence each is used under, shown on the
 * License page. Keep this in step with app/build.gradle.kts when a dependency is added or dropped.
 */
internal val THIRD_PARTY_NOTICES = """
FujiSync includes the following open-source components. Each is used under its own licence; the full licence texts are available from each project.

Apache License 2.0
- AndroidX and Jetpack Compose (The Android Open Source Project)
- CameraX (The Android Open Source Project)
- Dagger and Hilt (The Dagger Authors)
- Kotlin and kotlinx.coroutines (JetBrains)
- Guava (Google)
- Coil (Coil Contributors)
- metadata-extractor (Drew Noakes)
- ZXing (ZXing authors)
- UVCAndroid (herohan) and UVCCamera (saki t_saki)

BSD-style licences
- libuvc (Ken Tossell), BSD 3-Clause
- libyuv (The LibYuv Project Authors), BSD 3-Clause
- libjpeg-turbo (libjpeg-turbo Project and the Independent JPEG Group), IJG and BSD licences. This software is based in part on the work of the Independent JPEG Group.

GNU Lesser General Public License 2.1
- libusb (libusb contributors), shipped as a separate shared library (libusb1.0.so)

Mulan Permissive Software License v2
- Hutool core (Hutool contributors)

Google ML Kit text recognition is provided through Google Play services under the ML Kit Terms of Service.
""".trimIndent()
