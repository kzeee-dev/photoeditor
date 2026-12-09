package com.example.photoeditor.ui.editor

import android.opengl.GLSurfaceView
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.photoeditor.model.ColorKeys
import com.example.photoeditor.model.LightKeys
import com.example.photoeditor.model.get
import com.example.photoeditor.render.EditRenderer
import com.example.photoeditor.ui.components.EditSlider
import com.example.photoeditor.ui.theme.Spacing
import com.example.photoeditor.ui.theme.Tokens

@Composable
fun EditorScreen(photoId: String, onBack: () -> Unit, vm: EditorViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var tab by remember { mutableStateOf(0) }
    var showOriginal by remember { mutableStateOf(false) }
    val renderer = remember { EditRenderer() }

    LaunchedEffect(photoId) { vm.load(photoId) }
    LaunchedEffect(state.message) { state.message?.let { snackbar.showSnackbar(it); vm.messageShown() } }

    Scaffold(containerColor = Tokens.Bg, snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).statusBarsPadding().navigationBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = Spacing.s2),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onBack) { Text("Kembali", color = Tokens.Text) }
                Row {
                    TextButton(onClick = vm::undo, enabled = state.canUndo) { Text("Undo") }
                    TextButton(onClick = vm::redo, enabled = state.canRedo) { Text("Redo") }
                    TextButton(onClick = vm::resetAll, enabled = !state.params.isDefault) { Text("Reset") }
                    TextButton(onClick = vm::export, enabled = state.preview != null && !state.exporting) {
                        Text(if (state.exporting) "Mengekspor…" else "Export", color = Tokens.Accent)
                    }
                }
            }

            Box(Modifier.weight(1f).fillMaxWidth().background(Tokens.Bg)) {
                when {
                    state.loading -> CircularProgressIndicator(Modifier.align(Alignment.Center), color = Tokens.Accent)
                    state.error != null -> Column(
                        Modifier.align(Alignment.Center).padding(Spacing.s6),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(state.error ?: "", color = Tokens.Text, style = MaterialTheme.typography.bodyLarge)
                        TextButton(onClick = onBack) { Text("Kembali ke library", color = Tokens.Accent) }
                    }
                    else -> {
                        AndroidView(
                            modifier = Modifier.fillMaxSize().semantics { contentDescription = "Pratinjau foto" },
                            factory = { ctx ->
                                GLSurfaceView(ctx).apply {
                                    setEGLContextClientVersion(3)
                                    setRenderer(renderer)
                                    renderMode = GLSurfaceView.RENDERMODE_WHEN_DIRTY
                                }
                            },
                            update = { view ->
                                renderer.params = state.params
                                renderer.showOriginal = showOriginal
                                state.preview?.let { bmp -> view.queueEvent { renderer.submitBitmap(bmp) } }
                                view.requestRender()
                            },
                        )
                        // Tekan-tahan = tampilkan versi asli (before/after)
                        Box(
                            Modifier.fillMaxSize().pointerInput(Unit) {
                                detectTapGestures(onPress = {
                                    showOriginal = true
                                    tryAwaitRelease()
                                    showOriginal = false
                                })
                            },
                        )
                        if (showOriginal) {
                            Text(
                                "Before",
                                color = Tokens.Text,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.align(Alignment.TopCenter).padding(Spacing.s3)
                                    .background(Tokens.Surface2, MaterialTheme.shapes.small)
                                    .padding(horizontal = Spacing.s3, vertical = Spacing.s1),
                            )
                        }
                    }
                }
            }

            if (state.preview != null) {
                TabRow(selectedTabIndex = tab, containerColor = Tokens.Surface, contentColor = Tokens.Accent) {
                    Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Light") })
                    Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Color") })
                }
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 300.dp).background(Tokens.Surface).verticalScroll(rememberScrollState()),
                ) {
                    (if (tab == 0) LightKeys else ColorKeys).forEach { key ->
                        EditSlider(
                            key = key,
                            value = state.params.get(key),
                            onChange = { vm.onChange(key, it) },
                            onCommit = vm::onCommit,
                        )
                    }
                }
            }
        }
    }
}
