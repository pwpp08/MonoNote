package com.mononote.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mononote.app.data.repository.UserPreferencesRepository
import com.mononote.app.ui.screens.HomeScreen
import com.mononote.app.ui.screens.NoteEditorScreen
import com.mononote.app.ui.screens.NotesScreen
import com.mononote.app.ui.screens.SettingsScreen
import com.mononote.app.ui.theme.MonoNoteTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val preferencesRepository = UserPreferencesRepository(applicationContext)

        setContent {
            val darkModeTheme by preferencesRepository.darkModeTheme.collectAsState(initial = "SYSTEM")
            val appTheme by preferencesRepository.appTheme.collectAsState(initial = "ZINC")
            val designSystem by preferencesRepository.designSystem.collectAsState(initial = "MINIMAL")

            val isDark = when (darkModeTheme) {
                "DARK" -> true
                "LIGHT" -> false
                else -> isSystemInDarkTheme()
            }

            // Notification Permission Launcher (Android 13+)
            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                // Permission handled
            }

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ContextCompat.checkSelfPermission(
                            this@MainActivity,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }

            MonoNoteTheme(
                darkTheme = isDark,
                themePalette = appTheme,
                designSystem = designSystem
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MonoNoteNavigation()
                }
            }
        }
    }
}

@Composable
fun MonoNoteNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                onNavigateToNotes = { navController.navigate("notes") },
                onNavigateToSettings = { navController.navigate("settings") }
            )
        }

        composable("notes") {
            NotesScreen(
                onNavigateBack = { navController.popBackStack() },
                onNoteClick = { noteId -> navController.navigate("note_editor/$noteId") },
                onNewNoteClick = { navController.navigate("note_editor/0") }
            )
        }

        composable(
            route = "note_editor/{noteId}",
            arguments = listOf(navArgument("noteId") { type = NavType.LongType })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getLong("noteId") ?: 0L
            NoteEditorScreen(
                noteId = noteId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("settings") {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
