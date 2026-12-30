package com.phonecam.camera

import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Size
import androidx.activity.ComponentActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors

class CameraStreamer(
    private val activity: ComponentActivity,
    private val previewView: PreviewView,
    private val onFrame: (ByteArray) -> Unit,
) {
    private val worker = Executors.newSingleThreadExecutor()
    private var front = false

    fun switchCamera() {
        front = !front
        start()
    }

    fun start() {
        val future = ProcessCameraProvider.getInstance(activity)
        future.addListener({ bind(future.get()) }, ContextCompat.getMainExecutor(activity))
    }

    fun release() = worker.shutdown()

    private fun bind(provider: ProcessCameraProvider) {
        val preview = Preview.Builder().build()
        preview.setSurfaceProvider(previewView.surfaceProvider)
        val selector = if (front) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
        provider.unbindAll()
        provider.bindToLifecycle(activity, selector, preview, analysis())
    }

    private fun analysis(): ImageAnalysis {
        val resolution = ResolutionStrategy(
            Size(1280, 720),
            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER,
        )
        return ImageAnalysis.Builder()
            .setResolutionSelector(ResolutionSelector.Builder().setResolutionStrategy(resolution).build())
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .apply { setAnalyzer(worker) { image -> image.use { onFrame(toJpeg(it)) } } }
    }

    private fun toJpeg(image: ImageProxy): ByteArray {
        val raw = image.toBitmap()
        val rotation = Matrix().apply { postRotate(image.imageInfo.rotationDegrees.toFloat()) }
        val bitmap = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, rotation, true)
        return ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.JPEG, 70, it) }.toByteArray()
    }
}
