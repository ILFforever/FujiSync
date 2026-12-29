package com.ilfforever.fujisync.data.tether

/**
 * PTP codes for live view on a Fujifilm body set to USB TETHER SHOOTING AUTO (or PC SHOOT
 * AUTO). The loop comes from libgphoto2's Fujifilm driver; the X-H2 specifics come from the
 * firmware 5.33 analysis in docs/research/xh2-tether-liveview.md (static analysis, not yet
 * checked on a camera).
 *
 * Live view is a loop over one fixed object: open capture once, then for every frame ask for
 * the object's info until it exists, read it (a bare JPEG), and delete it so the camera makes
 * the next one. Close capture with the transaction ID that opened it.
 */
object TetherProtocol {
    const val DELETE_OBJECT = 0x100B
    const val INITIATE_CAPTURE = 0x100E
    const val TERMINATE_OPEN_CAPTURE = 0x1018
    const val INITIATE_OPEN_CAPTURE = 0x101C

    /** The object the camera keeps the current live view frame in. */
    const val LIVE_VIEW_HANDLE: Int = 0x80000001.toInt()

    // Readouts & exposure properties. The X-H2 answers the still codes only in stills mode and the
    // movie codes only in movie mode, and turns the other set down with access denied.
    const val F_NUMBER = 0x5007
    const val EXPOSURE_TIME = 0x500D
    const val EXPOSURE_INDEX = 0x500F
    const val MOVIE_F_NUMBER = 0xD240
    /** PTP string "1,<denominator>.<tenths>", such as "1,50.0" for 1/50. */
    const val MOVIE_SHUTTER = 0xD241
    const val MOVIE_ISO = 0xD242

    // Look of the picture. Standard PTP codes for exposure compensation (INT16, thousandths of a
    // stop) and white balance (UINT16, Fujifilm's mode values), and Fujifilm's film simulation
    // (UINT16, 1 Provia to 20 Reala Ace). From libgphoto2's Fujifilm list; not yet tried on the X-H2.
    const val EXPOSURE_BIAS = 0x5010
    const val WHITE_BALANCE = 0x5005
    const val FILM_SIMULATION = 0xD001

    /** PTP string "<body%>,<grip1%>,<grip2%>", in both modes. The X-H2 does not list 0x5001. */
    const val BATTERY_LEVELS = 0xD36B
    /** Standard UINT8 battery level, for bodies that list it. */
    const val BATTERY_LEVEL = 0x5001

    /** Movie recording elapsed time ("HH:MM:SS", movie mode only, RO). */
    const val MOVIE_REC_ELAPSED = 0xD284

    // Live view image size & quality (UINT16, RW, both still and movie).
    const val LIVE_VIEW_QUALITY = 0xD173
    const val LIVE_VIEW_SIZE = 0xD174

    // Focus point selection. Still mode uses PTP string "X,Y,Size"; movie mode uses INT16 X & Y.
    const val STILL_AF_POINT_ACTIVE = 0xD395
    const val STILL_AF_POINT_LANDSCAPE = 0xD347
    const val FOCUS_POINT_COUNT = 0xD025
    const val MOVIE_AF_X = 0xD22A
    const val MOVIE_AF_Y = 0xD22B

    // Release / capture control (set property, then call INITIATE_CAPTURE with [0, 0]).
    // 0xD039 (UINT32) is preferred because its movie rec codes press the dedicated Rec button.
    const val RELEASE_CONTROL_EXT = 0xD039
    const val EXT_S1_ON = 0x00010000
    const val EXT_S1_OFF = 0x00000001
    const val EXT_SHUTTER_FULL = 0x00020003
    const val EXT_AF_ON_PRESS = 0x04000000
    const val EXT_AF_ON_RELEASE = 0x00000400
    const val EXT_MOVIE_REC_START = 0x00040000
    const val EXT_MOVIE_REC_STOP = 0x00000004

    // Legacy UINT16 fallback if a body does not list 0xD039.
    const val RELEASE_CONTROL = 0xD208
    const val LEG_S1_ON = 0x0200
    const val LEG_S1_OFF = 0x0004
    const val LEG_SHUTTER_FULL = 0x0304
    const val LEG_AF_ON_PRESS = 0x9100
    const val LEG_AF_ON_RELEASE = 0x0001
    const val LEG_MOVIE_REC_START = 0x0804
    const val LEG_MOVIE_REC_STOP = 0x0080

    const val RESPONSE_INVALID_OBJECT_HANDLE = 0x2009
    const val RESPONSE_ACCESS_DENIED = 0x200F
    const val RESPONSE_DEVICE_BUSY = 0x2019
    /** Fuji vendor error returned by X-H2 when live view or settings are blocked (e.g. full tether buffer). */
    const val RESPONSE_FUJI_BUFFER_OR_STATE = 0xA002

    /** Answers the camera gives while busy or changing state. They pass, so they are retried. */
    val TRANSIENT_RESPONSES = setOf(RESPONSE_DEVICE_BUSY, RESPONSE_ACCESS_DENIED)

    /**
     * USB product IDs libgphoto2 lists for tether mode, with live view. The same X-H2 shows up
     * as 0x02F1 in webcam mode, so the ID alone tells the two apart. Bodies not listed here are
     * still tried when their DeviceInfo offers live view.
     */
    val KNOWN_TETHER_PRODUCT_IDS: Map<Int, String> = mapOf(
        0x02F0 to "X-H2S",
        0x02F2 to "X-H2",
    )
}
