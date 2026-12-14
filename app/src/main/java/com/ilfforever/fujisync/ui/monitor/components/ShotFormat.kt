package com.ilfforever.fujisync.ui.monitor.components

import com.ilfforever.fujisync.data.tether.IncomingShot
import com.ilfforever.fujisync.data.tether.ShotStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** "12.4 MB", "830 KB": one decimal for megabytes, whole kilobytes below that. */
internal fun formatBytes(bytes: Long): String = when {
    bytes <= 0 -> "Size unknown"
    bytes >= 1_000_000 -> "%.1f MB".format(Locale.US, bytes / 1_000_000.0)
    else -> "${(bytes + 999) / 1_000} KB"
}

/** The time a shot arrived, on the phone's clock, to the second. */
internal fun formatArrival(millis: Long): String =
    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(millis))

/** The right-hand word of a shot's row: progress while it comes in, then the time it landed. */
internal fun shotTrailing(shot: IncomingShot): String = when (shot.status) {
    ShotStatus.Receiving -> "${shot.percent}%"
    ShotStatus.Saved -> formatArrival(shot.arrivedAtMillis)
    ShotStatus.Failed -> "Not saved"
}
