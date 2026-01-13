package com.example.climbdiary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.climbdiary.data.AppDatabase
import com.example.climbdiary.data.SettingsRepository
import com.example.climbdiary.data.ThemeMode
import com.example.climbdiary.data.WorkoutRepository
import com.example.climbdiary.data.settingsDataStore
import com.example.climbdiary.ui.AddEntryScreen
import com.example.climbdiary.ui.DetailScreen
import com.example.climbdiary.ui.MainScreen
import com.example.climbdiary.ui.SettingDetailScreen
import com.example.climbdiary.ui.SettingsScreen
import com.example.climbdiary.ui.TextStyleSettingsScreen
import com.example.climbdiary.ui.ThemeSettingsScreen
import com.example.climbdiary.ui.WorkoutViewModel
import com.example.climbdiary.ui.WorkoutViewModelFactory
import com.example.climbdiary.ui.theme.ClimbdiaryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = WorkoutRepository(AppDatabase.getInstance(applicationContext).workoutDao())
        val settingsRepository = SettingsRepository(applicationContext.settingsDataStore)
        setContent {
            val viewModel: WorkoutViewModel =
                viewModel(factory = WorkoutViewModelFactory(repository, settingsRepository))
            val settings by viewModel.settings.collectAsState()
            val isDarkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            ClimbdiaryTheme(darkTheme = isDarkTheme) {
                ClimbDiaryApp(viewModel)
            }
        }
    }
}

@Composable
fun ClimbDiaryApp(viewModel: WorkoutViewModel) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "calendar") {
        composable("calendar") {
            MainScreen(
                viewModel = viewModel,
                onAddEntry = { navController.navigate("add") },
                onEntryClick = { entryId ->
                    navController.navigate("detail/$entryId")
                },
                onSettingsClick = { navController.navigate("settings") }
            )
        }
        composable("add") {
            AddEntryScreen(
                viewModel = viewModel,
                onDone = { navController.popBackStack() }
            )
        }
        composable(
            route = "detail/{entryId}",
            arguments = listOf(navArgument("entryId") { type = NavType.LongType })
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getLong("entryId") ?: return@composable
            DetailScreen(
                entryId = entryId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("settings") {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onNavigateTo = { route -> navController.navigate(route) }
            )
        }
        composable("settings/about") {
            SettingDetailScreen(
                title = "앱 소개",
                description = "Climb Diary는 일주일 운동 기록을 간단히 저장하고 확인할 수 있는 앱입니다.",
                onBack = { navController.popBackStack() }
            )
        }
        composable("settings/theme") {
            ThemeSettingsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("settings/text-style") {
            TextStyleSettingsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("settings/lock") {
            SettingDetailScreen(
                title = "화면 잠금",
                description = "앱 잠금(비밀번호/생체인증)을 설정할 수 있습니다.",
                onBack = { navController.popBackStack() }
            )
        }
        composable("settings/rate") {
            SettingDetailScreen(
                title = "앱 평가하기",
                description = "스토어 평가 페이지로 연결할 수 있도록 구현할 예정입니다.",
                onBack = { navController.popBackStack() }
            )
        }
    }
}
