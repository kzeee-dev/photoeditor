package com.example.photoeditor.ui.editor

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.photoeditor.data.db.PhotoEntity
import com.example.photoeditor.data.repo.BitmapLoader
import com.example.photoeditor.data.repo.EditRepository
import com.example.photoeditor.data.repo.ExportRepository
import com.example.photoeditor.data.repo.PhotoRepository
import com.example.photoeditor.model.EditKey
import com.example.photoeditor.model.EditParams
import com.example.photoeditor.model.with
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class EditorUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val photo: PhotoEntity? = null,
    val preview: Bitmap? = null,
    val params: EditParams = EditParams(),
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val exporting: Boolean = false,
    val message: String? = null,
)

@HiltViewModel
class EditorViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val photos: PhotoRepository,
    private val edits: EditRepository,
    private val exporter: ExportRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(EditorUiState())
    val state: StateFlow<EditorUiState> = _state.asStateFlow()

    // Riwayat undo/redo ada di memori, bukan di database.
    private var committed = EditParams()
    private val undoStack = ArrayDeque<EditParams>()
    private val redoStack = ArrayDeque<EditParams>()
    private var loadedId: String? = null

    fun load(photoId: String) {
        if (loadedId == photoId) return
        loadedId = photoId
        viewModelScope.launch {
            val photo = photos.get(photoId)
            if (photo == null) {
                _state.value = EditorUiState(loading = false, error = "Foto tidak ada di library")
                return@launch
            }
            val bmp = withContext(Dispatchers.IO) { BitmapLoader.load(context.contentResolver, Uri.parse(photo.uri), PREVIEW_MAX_SIDE) }
            if (bmp == null) {
                _state.value = EditorUiState(loading = false, photo = photo, error = "Foto tidak ditemukan atau tidak bisa dibuka")
                return@launch
            }
            committed = edits.load(photoId)
            _state.value = EditorUiState(loading = false, photo = photo, preview = bmp, params = committed)
        }
    }

    /** Dipanggil terus saat slider digeser: hanya memperbarui render, belum masuk riwayat. */
    fun onChange(key: EditKey, value: Float) = _state.update { it.copy(params = it.params.with(key, value)) }

    /** Dipanggil saat jari dilepas: masuk riwayat dan disimpan. */
    fun onCommit() {
        val cur = _state.value.params
        if (cur == committed) return
        undoStack.addLast(committed)
        redoStack.clear()
        committed = cur
        persistAndPublish()
    }

    fun undo() {
        val prev = undoStack.removeLastOrNull() ?: return
        redoStack.addLast(committed)
        committed = prev
        persistAndPublish()
    }

    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        undoStack.addLast(committed)
        committed = next
        persistAndPublish()
    }

    fun resetAll() {
        if (committed.isDefault) return
        undoStack.addLast(committed)
        redoStack.clear()
        committed = EditParams()
        persistAndPublish()
    }

    fun export() {
        val s = _state.value
        val photo = s.photo ?: return
        if (s.exporting) return
        _state.update { it.copy(exporting = true) }
        viewModelScope.launch {
            val uri = runCatching { exporter.exportJpeg(photo, s.params) }.getOrNull()
            _state.update {
                it.copy(exporting = false, message = if (uri != null) "Disimpan ke Pictures/PhotoEditor" else "Export gagal")
            }
        }
    }

    fun messageShown() = _state.update { it.copy(message = null) }

    private fun persistAndPublish() {
        _state.update { it.copy(params = committed, canUndo = undoStack.isNotEmpty(), canRedo = redoStack.isNotEmpty()) }
        val id = loadedId ?: return
        viewModelScope.launch { edits.save(id, committed) }
    }

    private companion object {
        const val PREVIEW_MAX_SIDE = 2048
    }
}
