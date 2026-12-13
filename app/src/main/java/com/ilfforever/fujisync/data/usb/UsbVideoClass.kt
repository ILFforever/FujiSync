package com.ilfforever.fujisync.data.usb

import android.hardware.usb.UsbDevice
import com.ilfforever.fujisync.data.ptp.PtpConstants

/** USB Video Class (UVC) facts used to spot a Fujifilm body that is in webcam mode. */
object UsbVideoClass {
    /** bInterfaceClass for video. A webcam-mode body exposes this instead of PTP (0x06). */
    const val VIDEO_INTERFACE_CLASS = 0x0E
    const val VIDEO_STREAMING_SUBCLASS = 0x02

    /**
     * Webcam-mode product IDs seen on real bodies. Detection does not depend on this list
     * (any Fujifilm device with a video interface counts); it only gives the model a name.
     */
    val KNOWN_WEBCAM_PRODUCTS: Map<Int, String> = mapOf(
        0x02F1 to "Fuji webcam", // seen on an X-H2, fw 5.33, checked on a Mac 2026-12-13
    )
}

fun UsbDevice.hasVideoInterface(): Boolean =
    (0 until interfaceCount).any { getInterface(it).interfaceClass == UsbVideoClass.VIDEO_INTERFACE_CLASS }

/** A Fujifilm body that is currently exposed as a UVC webcam. */
fun UsbDevice.isFujiWebcam(): Boolean =
    vendorId == PtpConstants.FUJI_VENDOR_ID && hasVideoInterface()

fun UsbDevice.webcamModelName(): String? = UsbVideoClass.KNOWN_WEBCAM_PRODUCTS[productId]
