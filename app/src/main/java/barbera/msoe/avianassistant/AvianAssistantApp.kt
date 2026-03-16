package barbera.msoe.avianassistant

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import barbera.msoe.avianassistant.ui.screens.*
import androidx.compose.runtime.getValue
@Composable
fun AvianAssistantApp() {
    val navController = rememberNavController()
    val context = LocalContext.current

    // ✅ Track current screen dynamically
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // ✅ Decide initial screen (login or camera)
    val startDestination = remember {
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val userId = prefs.getLong("currentUserId", -1L)
        if (userId != -1L) "camera" else "login"
    }

    Scaffold(
        bottomBar = {
            if (currentRoute != "login") {
                BottomNavigationBar(navController)
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("camera") {
                CameraScreen(navController)
            }
            composable(
                route = "result/{label}/{confidence}/{source}/{imagePath}",
                arguments = listOf(
                    navArgument("label") { type = NavType.StringType },
                    navArgument("confidence") { type = NavType.FloatType },
                    navArgument("source") { type = NavType.StringType },
                    navArgument("imagePath") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val label = backStackEntry.arguments?.getString("label") ?: "Unknown"
                val confidence = backStackEntry.arguments?.getFloat("confidence") ?: 0f
                val source = backStackEntry.arguments?.getString("source") ?: "camera"
                val encodedPath = backStackEntry.arguments?.getString("imagePath") ?: ""
                val imagePath = Uri.decode(encodedPath)

                ResultsScreen(
                    label = label,
                    confidence = confidence,
                    source = source,
                    imagePath = imagePath,
                    navController = navController
                )
            }
            composable("history") {
                HistoryScreen(navController)
            }
            composable("upload") {
                UploadScreen(navController)
            }
            composable(
                "historyDetail/{recordId}",
                arguments = listOf(navArgument("recordId") { type = NavType.LongType })
            ) { backStackEntry ->
                val recordId = backStackEntry.arguments?.getLong("recordId") ?: 0L
                HistoryDetailScreen(recordId, navController)
            }
            composable("login") {
                LoginScreen(navController)
            }
            composable("profile") {
                ProfileScreen(navController)
            }
        }
    }
}