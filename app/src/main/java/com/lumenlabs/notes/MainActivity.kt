package com.lumenlabs.notes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lumenlabs.notes.data.AppDatabase
import com.lumenlabs.notes.data.NoteRepository
import com.lumenlabs.notes.ui.editor.NoteEditorScreen
import com.lumenlabs.notes.ui.editor.NoteEditorViewModel
import com.lumenlabs.notes.ui.list.NoteListScreen
import com.lumenlabs.notes.ui.list.NoteListViewModel
import com.lumenlabs.notes.ui.settings.SettingsRepository
import com.lumenlabs.notes.ui.settings.SettingsScreen
import com.lumenlabs.notes.ui.settings.ThemeMode
import com.lumenlabs.notes.ui.theme.LumenNotesTheme

class MainActivity : ComponentActivity() {

    private val repository by lazy {
        NoteRepository(AppDatabase.get(applicationContext).noteDao())
    }
    private val settingsRepository by lazy {
        SettingsRepository(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppContent(repository, settingsRepository)
        }
    }

    @Composable
    private fun AppContent(repository: NoteRepository, settingsRepository: SettingsRepository) {
        val themeMode by settingsRepository.themeMode.collectAsState()
        val systemDark = isSystemInDarkTheme()
        val darkTheme = when (themeMode) {
            ThemeMode.SYSTEM -> systemDark
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }

        LumenNotesTheme(darkTheme = darkTheme) {
            val navController = rememberNavController()
            val widgetNoteId = (intent?.getLongExtra("note_id", -1L) ?: -1L).takeIf { it > 0 }
            LaunchedEffect(widgetNoteId) {
                if (widgetNoteId != null) navController.navigate("notes/$widgetNoteId")
            }

            NavHost(
                navController = navController,
                startDestination = "notes",
                enterTransition = { slideInHorizontally(tween(280)) { it } + fadeIn(tween(280)) },
                exitTransition = { slideOutHorizontally(tween(280)) { -it / 3 } + fadeOut(tween(200)) },
                popEnterTransition = { slideInHorizontally(tween(280)) { -it / 3 } + fadeIn(tween(280)) },
                popExitTransition = { slideOutHorizontally(tween(280)) { it } + fadeOut(tween(200)) }
            ) {
                composable("notes") {
                    val listViewModel: NoteListViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            @Suppress("UNCHECKED_CAST")
                            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                                NoteListViewModel(applicationContext, repository) as T
                        }
                    )
                    NoteListScreen(
                        viewModel = listViewModel,
                        onNoteClick = { id -> navController.navigate("notes/$id") },
                        onCreateNote = {
                            listViewModel.createNote { id -> navController.navigate("notes/$id") }
                        },
                        onOpenSettings = { navController.navigate("settings") }
                    )
                }
                composable(
                    route = "notes/{noteId}",
                    arguments = listOf(navArgument("noteId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val noteId = backStackEntry.arguments?.getLong("noteId") ?: 0L
                    val editorViewModel: NoteEditorViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            @Suppress("UNCHECKED_CAST")
                            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                                NoteEditorViewModel(applicationContext, repository, noteId) as T
                        }
                    )
                    NoteEditorScreen(
                        viewModel = editorViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable("settings") {
                    SettingsScreen(
                        settingsRepository = settingsRepository,
                        repository = repository,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
