package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.data.SubjectEntity
import com.example.data.VideoEntity
import com.example.ui.screens.*
import com.example.ui.theme.SyrianCurriculumTheme
import com.example.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SyrianCurriculumTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val navController = rememberNavController()
                    val currentUser by viewModel.currentUser.collectAsState()

                    var showOnboarding by remember { mutableStateOf(false) }

                    NavHost(
                        navController = navController,
                        startDestination = "splash"
                    ) {
                        composable("splash") {
                            SplashScreen(
                                onSplashFinished = {
                                    if (currentUser != null) {
                                        navController.navigate("main") {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    } else {
                                        navController.navigate("onboarding") {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }

                        composable("onboarding") {
                            OnboardingScreen(
                                onFinishOnboarding = {
                                    navController.navigate("auth") {
                                        popUpTo("onboarding") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("auth") {
                            AuthScreen(
                                viewModel = viewModel,
                                onAuthSuccess = {
                                    navController.navigate("main") {
                                        popUpTo("auth") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("main") {
                            MainDashboardScreen(
                                viewModel = viewModel,
                                onLogout = {
                                    viewModel.logout()
                                    navController.navigate("auth") {
                                        popUpTo("main") { inclusive = true }
                                    }
                                },
                                onSubjectClick = { subject ->
                                    navController.navigate("subject_detail/${subject.id}")
                                },
                                onNavigateToAddVideo = {
                                    navController.navigate("add_video")
                                },
                                onVideoClick = { video ->
                                    navController.navigate("video_player/${video.id}")
                                }
                            )
                        }

                        composable(
                            route = "subject_detail/{subjectId}",
                            arguments = listOf(navArgument("subjectId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val subjectId = backStackEntry.arguments?.getString("subjectId") ?: ""
                            val subjects by viewModel.subjects.collectAsState(initial = emptyList())
                            val subject = subjects.find { it.id == subjectId } ?: SubjectEntity(subjectId, "المادة", "9th", "book", "#5B5FEF", "")

                            SubjectDetailScreen(
                                subject = subject,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onVideoClick = { video ->
                                    navController.navigate("video_player/${video.id}")
                                }
                            )
                        }

                        composable(
                            route = "video_player/{videoId}",
                            arguments = listOf(navArgument("videoId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val videoId = backStackEntry.arguments?.getString("videoId") ?: ""
                            // fetch video
                            var video by remember { mutableStateOf<VideoEntity?>(null) }
                            LaunchedEffect(videoId) {
                                video = com.example.data.AppDatabase.getDatabase(applicationContext).appDao().getVideoById(videoId)
                            }

                            if (video != null) {
                                VideoPlayerScreen(
                                    video = video!!,
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable("add_video") {
                            AddVideoScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MainDashboardScreen(
    viewModel: AppViewModel,
    onLogout: () -> Unit,
    onSubjectClick: (SubjectEntity) -> Unit,
    onNavigateToAddVideo: () -> Unit,
    onVideoClick: (VideoEntity) -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    val items = listOf("الرئيسية", "المواد", "الإنجازات", "الإعدادات")
    val icons = listOf(Icons.Default.Home, Icons.Default.School, Icons.Default.EmojiEvents, Icons.Default.Settings)

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { Icon(icons[index], contentDescription = item) },
                        label = { Text(item) },
                        selected = selectedTab == index,
                        onClick = { selectedTab = index }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> HomeScreen(user = currentUser, viewModel = viewModel, onSubjectClick = onSubjectClick)
                1 -> SubjectsScreen(viewModel = viewModel, onSubjectClick = onSubjectClick)
                2 -> AchievementsScreen(viewModel = viewModel)
                3 -> SettingsScreen(user = currentUser, viewModel = viewModel, onNavigateToAddVideo = onNavigateToAddVideo, onLogout = onLogout)
            }
        }
    }
}
