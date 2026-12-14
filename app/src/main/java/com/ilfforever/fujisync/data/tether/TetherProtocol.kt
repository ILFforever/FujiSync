package com.ilfforever.fujisync.data.tether

/**
 * PTP codes for live view on a Fujifilm body set to USB TETHER SHOOTING AUTO (or PC SHOOT
 * AUTO). Taken from libgphoto2's Fujifilm driver, which drives the same calls on the X-H2.
 *
 * Live view is a loop over one fixed object: open capture once, then for every frame ask for
 * the object's info until it exists, read it (a bare JPEG), and delete it so the camera makes
 * the next one. Close capture with the transaction ID that opened it.
 */
object TetherProtocol {
    const val DELETE_OBJECT = 0x100B
    const val TERMINATE_OPEN_CAPTURE = 0x1018
    const val INITIATE_OPEN_CAPTURE = 0x101C

    /** The object the camera keeps the current live view frame in. */
    const val LIVE_VIEW_HANDLE: Int = 0x80000001.toInt()

    /**
     * Who the camera takes orders from: 1 is the camera's own controls, 2 is the USB host.
     * Live view usually runs without touching it. FujiSync only sets it when the camera refuses
     * live view otherwise, and sets it back to the camera when Monitor closes.
     */
    const val PRIORITY_MODE = 0xD207
    const val PRIORITY_CAMERA = 0x0001
    const val PRIORITY_USB = 0x0002

    // Read-only exposure readouts. Standard PTP properties; Fujifilm fills them in tether mode.
    const val BATTERY_LEVEL = 0x5001
    const val F_NUMBER = 0x5007
    const val EXPOSURE_TIME = 0x500D
    const val EXPOSURE_INDEX = 0x500F

    const val RESPONSE_INVALID_OBJECT_HANDLE = 0x2009
    const val RESPONSE_ACCESS_DENIED = 0x200F
    const val RESPONSE_DEVICE_BUSY = 0x2019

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
