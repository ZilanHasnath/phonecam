package com.phonecam

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.phonecam.camera.CameraStreamer
import com.phonecam.data.PairingCode
import com.phonecam.network.NetworkAddress
import com.phonecam.server.FrameServer
import com.phonecam.ui.MainScreen

class MainActivity : ComponentActivity() {
    private lateinit var screen: MainScreen
    private lateinit var camera: CameraStreamer
    private lateinit var server: FrameServer

    private val cameraPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) camera.start() else screen.showStatus(getString(R.string.camera_denied))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        screen = MainScreen(this)
        camera = CameraStreamer(this, screen.preview) { server.push(it) }
        screen.switchButton.setOnClickListener { camera.switchCamera() }
        setContentView(screen)
    }

    override fun onStart() {
        super.onStart()
        val code = PairingCode.get(this)
        server = FrameServer(code).also { it.start() }
        val address = NetworkAddress.local() ?: getString(R.string.no_network)
        screen.showStatus(getString(R.string.connection_info, address, code))
        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) camera.start()
        else cameraPermission.launch(Manifest.permission.CAMERA)
    }

    override fun onStop() {
        server.stop()
        super.onStop()
    }

    override fun onDestroy() {
        camera.release()
        super.onDestroy()
    }
}
