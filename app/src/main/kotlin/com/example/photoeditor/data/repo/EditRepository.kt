package com.example.photoeditor.data.repo

import com.example.photoeditor.data.db.EditDao
import com.example.photoeditor.data.db.EditVersionEntity
import com.example.photoeditor.model.EditParams
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EditRepository @Inject constructor(private val dao: EditDao) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    suspend fun load(photoId: String): EditParams =
        dao.current(photoId)?.let { runCatching { json.decodeFromString<EditParams>(it.paramsJson) }.getOrNull() }
            ?: EditParams()

    suspend fun save(photoId: String, params: EditParams) {
        val now = System.currentTimeMillis()
        val existing = dao.current(photoId)
        dao.upsert(
            EditVersionEntity(
                id = existing?.id ?: UUID.randomUUID().toString(),
                photoId = photoId,
                paramsJson = json.encodeToString(EditParams.serializer(), params),
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
            ),
        )
    }
}
