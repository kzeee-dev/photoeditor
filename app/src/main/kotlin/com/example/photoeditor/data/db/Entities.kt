package com.example.photoeditor.data.db

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(tableName = "photo", indices = [Index(value = ["uri"], unique = true), Index("takenAt"), Index("rating"), Index("flag")])
data class PhotoEntity(
    @PrimaryKey val id: String,
    val uri: String,
    val displayName: String,
    val mimeType: String,
    val width: Int,
    val height: Int,
    val orientation: Int = 0,
    val takenAt: Long? = null,
    val rating: Int = 0,
    val flag: String = "none", // none | pick | reject
    val exifJson: String = "{}",
    val addedAt: Long,
    val updatedAt: Long,
)

@Entity(
    tableName = "edit_version",
    foreignKeys = [ForeignKey(PhotoEntity::class, parentColumns = ["id"], childColumns = ["photoId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("photoId"), Index(value = ["photoId", "isCurrent"])],
)
data class EditVersionEntity(
    @PrimaryKey val id: String,
    val photoId: String,
    val name: String = "Version 1",
    val isCurrent: Boolean = true,
    val paramsJson: String,
    val presetId: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
)
