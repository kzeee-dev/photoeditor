package com.example.photoeditor.ui.library

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.photoeditor.ui.theme.Spacing
import com.example.photoeditor.ui.theme.Tokens

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryScreen(onOpen: (photoId: String) -> Unit, vm: LibraryViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { vm.import(it) }

    LaunchedEffect(state.message) {
        state.message?.let { snackbar.showSnackbar(it); vm.messageShown() }
    }

    Scaffold(
        containerColor = Tokens.Bg,
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            if (!state.selecting) {
                ExtendedFloatingActionButton(
                    onClick = { picker.launch(arrayOf("image/*")) },
                    containerColor = Tokens.Accent,
                    contentColor = Tokens.OnAccent,
                ) { Text("Tambah foto") }
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = Spacing.s4, vertical = Spacing.s2),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (state.selecting) "${state.selected.size} dipilih" else "Library",
                    style = MaterialTheme.typography.titleMedium,
                    color = Tokens.Text,
                )
                if (state.selecting) {
                    Row {
                        TextButton(onClick = vm::deleteSelected) { Text("Hapus dari library", color = Tokens.Danger) }
                        TextButton(onClick = vm::clearSelection) { Text("Batal", color = Tokens.TextMuted) }
                    }
                }
            }
            when {
                state.loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = Tokens.Accent) }
                state.photos.isEmpty() -> EmptyLibrary { picker.launch(arrayOf("image/*")) }
                else -> LazyVerticalGrid(
                    columns = GridCells.Adaptive(110.dp),
                    contentPadding = PaddingValues(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    items(state.photos, key = { it.id }) { p ->
                        val isSel = p.id in state.selected
                        Box(
                            Modifier
                                .aspectRatio(1f)
                                .clip(MaterialTheme.shapes.small)
                                .background(Tokens.Surface2)
                                .then(if (isSel) Modifier.border(3.dp, Tokens.Accent, MaterialTheme.shapes.small) else Modifier)
                                .semantics { contentDescription = "Foto ${p.displayName}" + if (isSel) ", dipilih" else "" }
                                .combinedClickable(
                                    onClick = { if (state.selecting) vm.toggle(p.id) else onOpen(p.id) },
                                    onLongClick = { vm.toggle(p.id) },
                                ),
                        ) {
                            AsyncImage(
                                model = p.uri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyLibrary(onAdd: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(Spacing.s6), Arrangement.Center, Alignment.CenterHorizontally) {
        Text("Library masih kosong", style = MaterialTheme.typography.titleMedium, color = Tokens.Text)
        Text(
            "Tambahkan foto dari perangkat untuk mulai mengedit. Foto asli tidak pernah diubah.",
            style = MaterialTheme.typography.bodyMedium,
            color = Tokens.TextMuted,
            modifier = Modifier.padding(vertical = Spacing.s3),
        )
        TextButton(onClick = onAdd) { Text("Tambah foto", color = Tokens.Accent) }
    }
}
