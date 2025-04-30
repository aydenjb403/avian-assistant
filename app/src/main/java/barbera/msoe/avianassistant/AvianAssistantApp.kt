package barbera.msoe.avianassistant

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import barbera.msoe.avianassistant.ui.screens.*

@Composable
fun AvianAssistantApp() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController)
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "camera",
            modifier = Modifier.padding(paddingValues)
        ) {
            // Camera Screen
            composable("camera") {
                CameraScreen(navController)
            }

            // Result Screen with arguments (bird label and confidence)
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

            // History Screen
            composable("history") {
                HistoryScreen(navController)
            }

            // Upload Screen
            composable("upload") {
                UploadScreen(navController)
            }
            composable(
                "historyDetail/{recordId}",
                arguments = listOf(navArgument("recordId") { type = NavType.LongType })
            ) { backStackEntry ->
                val recordId = backStackEntry.arguments?.getLong("recordId") ?: 0L
                HistoryDetailScreen(recordId = recordId, navController = navController)
            }
        }
    }
}