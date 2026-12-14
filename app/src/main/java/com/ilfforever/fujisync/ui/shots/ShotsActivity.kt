package com.ilfforever.fujisync.ui.shots

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.ilfforever.fujisync.data.local.LocalStore
import com.ilfforever.fujisync.ui.model.ThemeMode
import com.ilfforever.fujisync.ui.theme.ApplySystemBars
import com.ilfforever.fujisync.ui.theme.FujiRecipesTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Tether shots: each shot taken on the camera lands on the phone while this page is open.
 * Its own activity, like the Monitor, so the camera session follows this page's lifecycle
 * (stopped in the background, which frees USB for the recipe pages) and the screen stays on
 * during a shoot.
 */
@AndroidEntryPoint
class ShotsActivity : ComponentActivity() {

    @Inject lateinit var localStore: LocalStore

    private val viewModel: ShotsViewModel by viewModels()

    private var themeMode by mutableStateOf<ThemeMode?>(null)

    // Its own action, so MainActivity's and the Monitor's receivers do not also act on this answer.
    private val usbPermissionReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != ACTION_SHOTS_USB_PERMISSION) return
            viewModel.onUsbPermissionResult(intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        registerUsbPermissionReceiver()

        lifecycleScope.launch {
            themeMode = runCatching { localStore.loadSettings().themeMode }.getOrDefault(ThemeMode.Dark)
        }
        lifecycleScope.launch {
            viewModel.usbPermissionRequests.collect(::requestUsbPermission)
        }

        setContent {
            val mode = themeMode ?: return@setContent
            FujiRecipesTheme(mode = mode) {
                ApplySystemBars(this@ShotsActivity)
                ShotsScreen(viewModel = viewModel, onClose = ::finish)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.onForeground()
    }

    override fun onStop() {
        viewModel.onBackground()
        super.onStop()
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(usbPermissionReceiver) }
        super.onDestroy()
    }

    private fun requestUsbPermission(device: UsbDevice) {
        val intent = Intent(ACTION_SHOTS_USB_PERMISSION).setPackage(packageName)
        val pendingIntent = PendingIntent.getBroadcast(
            this, 2, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
        )
        (getSystemService(Context.USB_SERVICE) as UsbManager).requestPermission(device, pendingIntent)
    }

    private fun registerUsbPermissionReceiver() {
        val filter = IntentFilter(ACTION_SHOTS_USB_PERMISSION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(usbPermissionReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(usbPermissionReceiver, filter)
        }
    }

    companion object {
        private const val ACTION_SHOTS_USB_PERMISSION = "com.ilfforever.fujisync.SHOTS_USB_PERMISSION"

        fun start(context: Context) {
            context.startActivity(Intent(context, ShotsActivity::class.java))
        }
    }
}
