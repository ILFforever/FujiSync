package com.ilfforever.fujisync.ui.monitor

import android.Manifest
import android.content.Context
import android.content.Intent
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
 * Full-screen monitor for a body in USB webcam mode. Its own activity so the stream follows
 * this page's lifecycle (closed in the background), the screen stays on, and rotating the
 * phone does not tear the stream down.
 *
 * It rotates freely on phones too: it deliberately does not call the portrait lock that
 * MainActivity uses, since a 16:9 picture is biggest sideways.
 */
@AndroidEntryPoint
class MonitorActivity : ComponentActivity() {

    @Inject lateinit var localStore: LocalStore

    private val viewModel: MonitorViewModel by viewModels()

    private var themeMode by mutableStateOf<ThemeMode?>(null)

    private val monitorPermissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        WebcamLog.i("permission results: $result")
        viewModel.onCameraPermissionResult(result.values.all { it })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WebcamLog.init(this)
        WebcamLog.i("MonitorActivity created (restored=${savedInstanceState != null}, camera permission: ${viewModel.hasCameraPermission()})")
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // Same theme as the rest of the app, read before the first frame is drawn.
        lifecycleScope.launch {
            themeMode = runCatching { localStore.loadSettings().themeMode }.getOrDefault(ThemeMode.Dark)
        }

        setContent {
            val mode = themeMode ?: return@setContent
            FujiRecipesTheme(mode = mode) {
                ApplySystemBars(this@MonitorActivity)
                MonitorScreen(
                    viewModel = viewModel,
                    onClose = ::finish,
                    onRequestCameraPermission = { monitorPermissions.launch(MONITOR_PERMISSIONS) },
                )
            }
        }

        if (!viewModel.hasCameraPermission()) {
            WebcamLog.i("asking for camera and microphone permission")
            monitorPermissions.launch(MONITOR_PERMISSIONS)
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

    companion object {
        // The microphone is only the key Android wants before it opens a USB camera that has one.
        private val MONITOR_PERMISSIONS = arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)

        fun start(context: Context) {
            WebcamLog.init(context)
            WebcamLog.i("MonitorActivity.start requested")
            context.startActivity(Intent(context, MonitorActivity::class.java))
        }
    }
}
