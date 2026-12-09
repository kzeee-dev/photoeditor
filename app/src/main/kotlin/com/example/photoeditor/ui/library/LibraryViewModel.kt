package com.example.photoeditor.ui.library

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.photoeditor.data.db.PhotoEntity
import com.example.photoeditor.data.repo.PhotoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LibraryUiState(
    val loading: Boolean = true,
    val photos: List<PhotoEntity> = emptyList(),
    val selected: Set<String> = emptySet(),
    val message: String? = null,
) {
    val selecting: Boolean get() = selected.isNotEmpty()
}

@HiltViewModel
class LibraryViewModel @Inject constructor(private val repo: PhotoRepository) : ViewModel() {
    private val selected = MutableStateFlow<Set<String>>(emptySet())
    private val message = MutableStateFlow<String?>(null)

    val state: StateFlow<LibraryUiState> =
        combine(repo.observe(), selected, message) { photos, sel, msg ->
            LibraryUiState(loading = false, photos = photos, selected = sel.intersect(photos.map { it.id }.toSet()), message = msg)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    fun import(uris: List<Uri>) = viewModelScope.launch {
        if (uris.isEmpty()) return@launch
        val added = repo.import(uris)
        message.value = if (added == 0) "Tidak ada foto baru yang bisa diimpor" else "$added foto diimpor"
    }

    fun toggle(id: String) = selected.update { if (id in it) it - id else it + id }
    fun clearSelection() { selected.value = emptySet() }
    fun deleteSelected() = viewModelScope.launch {
        repo.delete(selected.value.toList())
        selected.value = emptySet()
    }
    fun messageShown() { message.value = null }
}
