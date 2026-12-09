package com.example.photoeditor.render

import android.graphics.Bitmap
import android.opengl.GLES30
import android.opengl.GLSurfaceView
import com.example.photoeditor.model.EditParams
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/** Renderer preview. Parameter & bitmap boleh diubah dari thread UI; gambar di thread GL. */
class EditRenderer : GLSurfaceView.Renderer {
    private val pipeline = GlPipeline()

    @Volatile var params: EditParams = EditParams()
    @Volatile var showOriginal: Boolean = false
    @Volatile private var pending: Bitmap? = null
    private var surfaceW = 1
    private var surfaceH = 1

    private var lastSubmitted: Bitmap? = null

    /** Aman dipanggil berulang: tekstur hanya diunggah ulang jika bitmap-nya berbeda. */
    fun submitBitmap(bmp: Bitmap) {
        if (bmp === lastSubmitted) return
        lastSubmitted = bmp
        pending = bmp
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glClearColor(0.07f, 0.07f, 0.07f, 1f)
        pipeline.init()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        surfaceW = width
        surfaceH = height
    }

    override fun onDrawFrame(gl: GL10?) {
        pending?.let { pipeline.setBitmap(it); pending = null }
        GLES30.glViewport(0, 0, surfaceW, surfaceH)
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT)
        if (pipeline.imageWidth == 0) return
        // fit-center sesuai rasio gambar
        val scale = minOf(surfaceW.toFloat() / pipeline.imageWidth, surfaceH.toFloat() / pipeline.imageHeight)
        val w = (pipeline.imageWidth * scale).toInt()
        val h = (pipeline.imageHeight * scale).toInt()
        GLES30.glViewport((surfaceW - w) / 2, (surfaceH - h) / 2, w, h)
        pipeline.draw(params, showOriginal)
    }
}
