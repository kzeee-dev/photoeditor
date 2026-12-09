package com.example.photoeditor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.photoeditor.ui.editor.EditorScreen
import com.example.photoeditor.ui.library.LibraryScreen
import com.example.photoeditor.ui.theme.PhotoEditorTheme
import dagger.hilt.android.AndroidEntryPoint

private data object LibraryRoute
private data class EditorRoute(val photoId: String)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { PhotoEditorTheme { AppNav() } }
    }
}

@Composable
private fun AppNav() {
    val backStack = remember { mutableStateListOf<Any>(LibraryRoute) }
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<LibraryRoute> { LibraryScreen(onOpen = { backStack.add(EditorRoute(it)) }) }
            entry<EditorRoute> { key -> EditorScreen(photoId = key.photoId, onBack = { backStack.removeLastOrNull() }) }
        },
    )
}
