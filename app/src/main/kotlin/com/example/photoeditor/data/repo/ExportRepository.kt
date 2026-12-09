package com.example.photoeditor.data.repo

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.example.photoeditor.data.db.PhotoEntity
import com.example.photoeditor.model.EditParams
import com.example.photoeditor.render.OffscreenExporter
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExportRepository @Inject constructor(@ApplicationContext private val context: Context) {

    /** Export JPEG ke Pictures/PhotoEditor. maxSide = sisi terpanjang hasil (px). */
    suspend fun exportJpeg(photo: PhotoEntity, params: EditParams, maxSide: Int = 4096, quality: Int = 92): Uri? =
        withContext(Dispatchers.Default) {
            val cr = context.contentResolver
            val src = BitmapLoader.load(cr, Uri.parse(photo.uri), maxSide) ?: return@withContext null
            val out = try {
                OffscreenExporter.render(src, params)
            } finally {
                src.recycle()
            }
            withContext(Dispatchers.IO) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, photo.displayName.substringBeforeLast('.') + "_edit.jpg")
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    if (Build.VERSION.SDK_INT >= 29) {
                        put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/PhotoEditor")
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                }
                val uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@withContext null
                cr.openOutputStream(uri)?.use { out.compress(Bitmap.CompressFormat.JPEG, quality, it) }
                if (Build.VERSION.SDK_INT >= 29) {
                    cr.update(uri, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
                }
                out.recycle()
                uri
            }
        }
}
