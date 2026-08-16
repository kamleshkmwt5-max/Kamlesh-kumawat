package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.AppDatabase
import com.example.data.local.ProjectRepository
import com.example.ui.editor.EditorScreen
import com.example.ui.editor.EditorViewModel
import com.example.ui.home.HomeScreen
import com.example.ui.home.SettingsDialog
import com.example.ui.importmedia.MediaPickerScreen
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.KamleshVideoEditorTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(applicationContext)
        val repository = ProjectRepository(database.projectDao())

        setContent {
            KamleshVideoEditorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DarkBackground
                ) {
                    KamleshVideoEditorApp(repository = repository)
                }
            }
        }
    }
}

@Composable
fun KamleshVideoEditorApp(
    repository: ProjectRepository
) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val projects by repository.allProjects.collectAsState(initial = emptyList())

    var showSettingsDialog by remember { mutableStateOf(false) }

    // Seed sample projects on startup if database is empty
    LaunchedEffect(Unit) {
        if (projects.isEmpty()) {
            repository.seedInitialDataIfEmpty()
        }
    }

    // Single shared EditorViewModel
    val editorViewModel: EditorViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return EditorViewModel(repository) as T
            }
        }
    )

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        // 1. Home Screen
        composable("home") {
            HomeScreen(
                projects = projects,
                onNewProjectClick = {
                    navController.navigate("media_picker")
                },
                onProjectClick = { projectId ->
                    editorViewModel.loadProject(projectId)
                    navController.navigate("editor/$projectId")
                },
                onTemplateClick = { template ->
                    scope.launch {
                        val created = repository.createFromTemplate(template)
                        editorViewModel.setProject(created)
                        navController.navigate("editor/${created.id}")
                    }
                },
                onDeleteProject = { projectId ->
                    scope.launch {
                        repository.deleteProject(projectId)
                    }
                },
                onOpenSettings = {
                    showSettingsDialog = true
                },
                onQuickAiToolClick = { toolType ->
                    scope.launch {
                        val project = repository.createNewProject(title = "AI Creation Reel")
                        editorViewModel.setProject(project)
                        when (toolType) {
                            "captions" -> editorViewModel.generateAiAutoCaptions()
                            "beatsync" -> editorViewModel.applyAiBeatSync()
                            "voiceover" -> editorViewModel.generateAiVoiceover("Epic trending shorts video", "Energetic Creator")
                            "montage" -> editorViewModel.applyAiAutoMontage("Cyberpunk neon beat")
                        }
                        navController.navigate("editor/${project.id}")
                    }
                }
            )
        }

        // 2. Media Picker Screen
        composable("media_picker") {
            MediaPickerScreen(
                onClipsImported = { selectedClips ->
                    scope.launch {
                        val created = repository.createNewProject(
                            title = "Project ${projects.size + 1}",
                            initialClips = selectedClips
                        )
                        editorViewModel.setProject(created)
                        navController.navigate("editor/${created.id}") {
                            popUpTo("home")
                        }
                    }
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // 3. Video Editor Screen
        composable(
            route = "editor/{projectId}",
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId") ?: ""
            LaunchedEffect(projectId) {
                if (editorViewModel.project.value.id != projectId) {
                    editorViewModel.loadProject(projectId)
                }
            }

            EditorScreen(
                viewModel = editorViewModel,
                onNavigateToMediaPicker = {
                    navController.navigate("media_picker")
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }

    if (showSettingsDialog) {
        SettingsDialog(onDismiss = { showSettingsDialog = false })
    }
}
