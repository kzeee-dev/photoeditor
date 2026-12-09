package com.example.photoeditor.model

import kotlinx.serialization.Serializable

/**
 * Semua parameter edit untuk satu foto. Nilai dalam satuan UI:
 * exposure dalam EV (-5..5), lainnya -100..100. Nol = tidak ada perubahan.
 * Disimpan sebagai JSON (schemaVersion untuk migrasi parameter di masa depan).
 */
@Serializable
data class EditParams(
    val schemaVersion: Int = 1,
    val exposure: Float = 0f,
    val contrast: Float = 0f,
    val highlights: Float = 0f,
    val shadows: Float = 0f,
    val whites: Float = 0f,
    val blacks: Float = 0f,
    val temp: Float = 0f,
    val tint: Float = 0f,
    val vibrance: Float = 0f,
    val saturation: Float = 0f,
) {
    val isDefault: Boolean get() = this == EditParams()
}

enum class EditKey(val label: String, val min: Float, val max: Float, val step: Float) {
    Exposure("Exposure", -5f, 5f, 0.05f),
    Contrast("Contrast", -100f, 100f, 1f),
    Highlights("Highlights", -100f, 100f, 1f),
    Shadows("Shadows", -100f, 100f, 1f),
    Whites("Whites", -100f, 100f, 1f),
    Blacks("Blacks", -100f, 100f, 1f),
    Temp("Temp", -100f, 100f, 1f),
    Tint("Tint", -100f, 100f, 1f),
    Vibrance("Vibrance", -100f, 100f, 1f),
    Saturation("Saturation", -100f, 100f, 1f),
}

fun EditParams.get(key: EditKey): Float = when (key) {
    EditKey.Exposure -> exposure
    EditKey.Contrast -> contrast
    EditKey.Highlights -> highlights
    EditKey.Shadows -> shadows
    EditKey.Whites -> whites
    EditKey.Blacks -> blacks
    EditKey.Temp -> temp
    EditKey.Tint -> tint
    EditKey.Vibrance -> vibrance
    EditKey.Saturation -> saturation
}

fun EditParams.with(key: EditKey, value: Float): EditParams = when (key) {
    EditKey.Exposure -> copy(exposure = value)
    EditKey.Contrast -> copy(contrast = value)
    EditKey.Highlights -> copy(highlights = value)
    EditKey.Shadows -> copy(shadows = value)
    EditKey.Whites -> copy(whites = value)
    EditKey.Blacks -> copy(blacks = value)
    EditKey.Temp -> copy(temp = value)
    EditKey.Tint -> copy(tint = value)
    EditKey.Vibrance -> copy(vibrance = value)
    EditKey.Saturation -> copy(saturation = value)
}

val LightKeys = listOf(EditKey.Exposure, EditKey.Contrast, EditKey.Highlights, EditKey.Shadows, EditKey.Whites, EditKey.Blacks)
val ColorKeys = listOf(EditKey.Temp, EditKey.Tint, EditKey.Vibrance, EditKey.Saturation)
