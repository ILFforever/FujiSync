package com.ilfforever.fujisync.data.usb

enum class CameraUsbMode {
    NotPlugged,
    Ptp,
    CardReader,
    /** The camera's USB mode is set to webcam: it shows up as a UVC video device, no PTP. */
    Webcam,
    Other,
}
