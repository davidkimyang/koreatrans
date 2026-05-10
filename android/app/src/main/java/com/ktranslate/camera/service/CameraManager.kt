package com.ktranslate.camera.service

import android.content.Context
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.lifecycle.LifecycleOwner
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

interface CameraManager {
    fun bindToLifecycle(
        context: Context,
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        onFrame: (ImageProxy) -> Unit,
        onError: (Throwable) -> Unit = {}
    ): Boolean

    fun stop()
}

class AndroidCameraManager : CameraManager {
    private var controller: LifecycleCameraController? = null
    private var analyzerExecutor: ExecutorService? = null

    override fun bindToLifecycle(
        context: Context,
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        onFrame: (ImageProxy) -> Unit,
        onError: (Throwable) -> Unit
    ): Boolean {
        if (controller != null) return true

        val executor = Executors.newSingleThreadExecutor()
        analyzerExecutor = executor

        return runCatching {
            LifecycleCameraController(context).apply {
                setEnabledUseCases(CameraController.PREVIEW or CameraController.IMAGE_ANALYSIS)
                setImageAnalysisBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                setImageAnalysisAnalyzer(executor) { imageProxy -> onFrame(imageProxy) }
                bindToLifecycle(lifecycleOwner)
            }
        }.onSuccess { lifecycleController ->
            previewView.controller = lifecycleController
            controller = lifecycleController
        }.onFailure { error ->
            executor.shutdown()
            analyzerExecutor = null
            onError(error)
        }.isSuccess
    }

    override fun stop() {
        controller?.clearImageAnalysisAnalyzer()
        controller = null
        analyzerExecutor?.shutdown()
        analyzerExecutor = null
    }
}
