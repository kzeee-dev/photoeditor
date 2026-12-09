package com.example.photoeditor.data.repo

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import com.example.photoeditor.data.db.PhotoDao
import com.example.photoeditor.data.db.PhotoEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PhotoRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: PhotoDao,
) {
    fun observe(): Flow<List<PhotoEntity>> = dao.observeAll()

    suspend fun get(id: String): PhotoEntity? = dao.get(id)

    /** Impor URI dari OpenMultipleDocuments. Mengembalikan jumlah foto baru. */
    suspend fun import(uris: List<Uri>): Int = withContext(Dispatchers.IO) {
        val cr = context.contentResolver
        val existing = dao.allUris().toSet()
        val now = System.currentTimeMillis()
        val items = uris.filter { it.toString() !in existing }.mapNotNull { uri ->
            runCatching {
                cr.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val size = BitmapLoader.readSize(cr, uri) ?: return@mapNotNull null
            val name = cr.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
                if (it.moveToFirst()) it.getString(0) else null
            } ?: "photo"
            PhotoEntity(
                id = UUID.randomUUID().toString(),
                uri = uri.toString(),
                displayName = name,
                mimeType = cr.getType(uri) ?: "image/jpeg",
                width = size.first,
                height = size.second,
                orientation = BitmapLoader.exifOrientation(cr, uri),
                takenAt = readTakenAt(cr, uri),
                addedAt = now,
                updatedAt = now,
            )
        }
        dao.upsert(items)
        items.size
    }

    suspend fun delete(ids: List<String>) = withContext(Dispatchers.IO) { dao.delete(ids) }

    private fun readTakenAt(cr: android.content.ContentResolver, uri: Uri): Long? = runCatching {
        cr.openInputStream(uri)?.use {
            val s = android.media.ExifInterface(it).getAttribute(android.media.ExifInterface.TAG_DATETIME_ORIGINAL)
            s?.let { v -> SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US).parse(v)?.time }
        }
    }.getOrNull()
}
