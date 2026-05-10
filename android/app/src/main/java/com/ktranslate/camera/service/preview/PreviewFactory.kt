package com.ktranslate.camera.service.preview

import android.content.Context
import androidx.camera.view.PreviewView

fun createPreviewView(context: Context): PreviewView {
    return PreviewView(context).apply {
        implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        scaleType = PreviewView.ScaleType.FILL_CENTER
    }
}
