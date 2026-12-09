package com.example.photoeditor.data.db

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoDao {
    @Query("SELECT * FROM photo ORDER BY addedAt DESC")
    fun observeAll(): Flow<List<PhotoEntity>>

    @Query("SELECT * FROM photo WHERE id = :id")
    suspend fun get(id: String): PhotoEntity?

    @Query("SELECT uri FROM photo")
    suspend fun allUris(): List<String>

    @Upsert
    suspend fun upsert(items: List<PhotoEntity>)

    @Query("DELETE FROM photo WHERE id IN (:ids)")
    suspend fun delete(ids: List<String>)
}

@Dao
interface EditDao {
    @Query("SELECT * FROM edit_version WHERE photoId = :photoId AND isCurrent = 1 LIMIT 1")
    suspend fun current(photoId: String): EditVersionEntity?

    @Query("SELECT photoId FROM edit_version WHERE isCurrent = 1")
    fun observeEditedIds(): Flow<List<String>>

    @Upsert
    suspend fun upsert(item: EditVersionEntity)
}
