package com.ilfforever.fujisync.ui.camera

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext

/** What the phone's port is doing, used to explain a scan that found no camera. */
enum class PhonePower {
    /** Neither charging nor plugged into a computer. */
    None,

    /** Charging from something that isn't a computer: a wall charger, or a camera that only gives power. */
    Charging,

    /** Plugged into a computer, which can never be the camera. */
    Computer,
}

/**
 * The charger type is no help here: a Mi 9 plugged into a PC reports AC power. A data link to a USB
 * host is what gives a computer away. [hostMode] is the phone being the host itself.
 */
internal fun phonePower(charging: Boolean, dataLink: Boolean, hostMode: Boolean): PhonePower = when {
    dataLink && !hostMode -> PhonePower.Computer
    charging -> PhonePower.Charging
    else -> PhonePower.None
}

/** Follows the port while on screen. */
@Composable
internal fun rememberPhonePower(): PhonePower {
    val context = LocalContext.current
    return produceState(initialValue = PhonePower.None) {
        var battery: Intent? = null
        var usb: Intent? = null
        fun refresh() {
            val status = battery?.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            value = phonePower(
                charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL,
                dataLink = usb?.getBooleanExtra("configured", false) == true,
                hostMode = usb?.getBooleanExtra("host_connected", false) == true,
            )
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                if (intent.action == ACTION_USB_STATE) usb = intent else battery = intent
                refresh()
            }
        }
        // Both are sticky, so registering also answers with the current state.
        battery = context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        usb = context.registerReceiver(receiver, IntentFilter(ACTION_USB_STATE))
        refresh()
        awaitDispose { context.unregisterReceiver(receiver) }
    }.value
}

/** `UsbManager.ACTION_USB_STATE`, which Android sends to every app but leaves out of the SDK. */
private const val ACTION_USB_STATE = "android.hardware.usb.action.USB_STATE"
