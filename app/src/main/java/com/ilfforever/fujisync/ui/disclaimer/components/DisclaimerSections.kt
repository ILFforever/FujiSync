package com.ilfforever.fujisync.ui.disclaimer.components

/** One point of the disclaimer: a title, a one-line summary, and the full wording. */
internal data class DisclaimerSection(val title: String, val summary: String, val body: String)

internal val DisclaimerSections = listOf(
    DisclaimerSection(
        title = "No Affiliation",
        summary = "Not made or backed by Fujifilm.",
        body = "FujiSync is an independent, community-built tool. It is not made, endorsed, " +
            "licensed, or supported by FUJIFILM Corporation or any of its affiliates. " +
            "FUJIFILM Corporation bears no responsibility for this application.",
    ),
    DisclaimerSection(
        title = "Warranty Risk",
        summary = "Third-party USB access may affect your warranty.",
        body = "Connecting your camera to third-party software may void your Fujifilm " +
            "manufacturer warranty. Fujifilm has indicated this applies to all third-party " +
            "USB camera access, including PTP-based connections. FujiSync accepts no " +
            "responsibility for any effect on your warranty coverage.",
    ),
    DisclaimerSection(
        title = "No Liability",
        summary = "You use it at your own risk.",
        body = "FujiSync is provided \"as is\" without warranty of any kind. The developer is " +
            "not liable for any damage to your camera, loss of recipes or data, voided " +
            "warranties, failed writes, incorrect settings, or any other direct or indirect " +
            "loss arising from the use of this application. You assume all risk.",
    ),
    DisclaimerSection(
        title = "How It Works",
        summary = "It uses the camera's own backup mode.",
        body = "This app communicates with your camera over PTP (Picture Transfer Protocol) " +
            "via USB-C OTG — the same mode your camera uses for standard backup " +
            "(USB RAW Conv. / Backup Restore). No Fujifilm SDK or licensed library is used. " +
            "Always back up your camera settings before making changes.",
    ),
)

internal const val DisclaimerFinePrint =
    "By continuing you confirm that you have read and understood the above, " +
        "and that you accept full responsibility for your use of this application."
