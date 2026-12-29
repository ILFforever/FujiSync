package com.ilfforever.fujisync.ui.monitor

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.ilfforever.fujisync.data.local.LocalStore
import com.ilfforever.fujisync.data.uvc.WebcamLog
import com.ilfforever.fujisync.ui.model.ThemeMode
import com.ilfforever.fujisync.ui.theme.ApplySystemBars
import com.ilfforever.fujisync.ui.theme.FujiRecipesTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Full-screen monitor. Its own activity so live view follows this page's lifecycle (stopped
 * and capture closed in the background), the screen stays on, and rotating the
 * phone does not tear the picture down.
 *
 * It rotates freely on phones too: it deliberately does not call the portrait lock that
 * MainActivity uses, since the picture is biggest sideways.
 */
@AndroidEntryPoint
class MonitorActivity : ComponentActivity() {

    @Inject lateinit var localStore: LocalStore

    private val viewModel: MonitorViewModel by viewModels()

    private var themeMode by mutableStateOf<ThemeMode?>(null)

    /** Picks a .cube file. Android has no type for .cube, so any file can be chosen and the parser checks it. */
    private val lutPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(viewModel.tools::importLut)
    }

    private val monitorPermissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        WebcamLog.i("permission results: $result")
        viewModel.onCameraPermissionResult(result.values.all { it })
    }

    // Its own action, so MainActivity's receiver does not also act on this answer.
    private val usbPermissionReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != ACTION_MONITOR_USB_PERMISSION) return
            viewModel.onUsbPermissionResult(intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WebcamLog.init(this)
        WebcamLog.i("MonitorActivity created (restored=${savedInstanceState != null}, camera permission: ${viewModel.hasCameraPermission()})")
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        registerUsbPermissionReceiver()

        // Same theme as the rest of the app, read before the first frame is drawn.
        lifecycleScope.launch {
            themeMode = runCatching { localStore.loadSettings().themeMode }.getOrDefault(ThemeMode.Dark)
        }
        lifecycleScope.launch {
            viewModel.usbPermissionRequests.collect(::requestUsbPermission)
        }

        setContent {
            val mode = themeMode ?: return@setContent
            FujiRecipesTheme(mode = mode) {
                ApplySystemBars(this@MonitorActivity)
                MonitorScreen(
                    viewModel = viewModel,
                    onClose = ::finish,
                    onRequestCameraPermission = { monitorPermissions.launch(MONITOR_PERMISSIONS) },
                    onImportLut = { lutPicker.launch(arrayOf("*/*")) },
                    onRotate = ::rotateScreen,
                )
            }
        }
    }

    /**
     * Turns the page the other way up and holds it there, so the button works with the phone's
     * auto-rotate off. The activity handles orientation itself, so live view keeps running.
     */
    private fun rotateScreen() {
        val sideways = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        requestedOrientation = if (sideways) {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
    }

    override fun onStart() {
        super.onStart()
        WebcamLog.d("MonitorActivity onStart")
        viewModel.onForeground()
    }

    override fun onStop() {
        WebcamLog.d("MonitorActivity onStop (finishing=$isFinishing)")
        viewModel.onBackground()
        super.onStop()
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(usbPermissionReceiver) }
        super.onDestroy()
    }

    private fun requestUsbPermission(device: UsbDevice) {
        val intent = Intent(ACTION_MONITOR_USB_PERMISSION).setPackage(packageName)
        val pendingIntent = PendingIntent.getBroadcast(
            this, 1, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
        )
        (getSystemService(Context.USB_SERVICE) as UsbManager).requestPermission(device, pendingIntent)
    }

    private fun registerUsbPermissionReceiver() {
        val filter = IntentFilter(ACTION_MONITOR_USB_PERMISSION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(usbPermissionReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(usbPermissionReceiver, filter)
        }
    }

    companion object {
        // The microphone is only the key Android wants before it opens a USB camera that has one.
        private val MONITOR_PERMISSIONS = arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
        private const val ACTION_MONITOR_USB_PERMISSION = "com.ilfforever.fujisync.MONITOR_USB_PERMISSION"

        fun start(context: Context) {
            WebcamLog.init(context)
            WebcamLog.i("MonitorActivity.start requested")
            context.startActivity(Intent(context, MonitorActivity::class.java))
        }
    }
}
