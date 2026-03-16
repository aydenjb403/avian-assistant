package barbera.msoe.avianassistant


import android.app.Application
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import barbera.msoe.avianassistant.viewmodel.LoginViewModel

@Composable
fun BottomNavigationBar(navController: NavController) {
    val context = LocalContext.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // 🔒 Access the LoginViewModel for logout logic
    val viewModel: LoginViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application)
    )

    val items = listOf(
        NavItem("Upload", "upload", R.drawable.baseline_file_upload_24),
        NavItem("Camera", "camera", R.drawable.baseline_camera_alt_24),
        NavItem("History", "history", R.drawable.baseline_history_24),
        NavItem("Profile", "profile", R.drawable.baseline_person_24)
    )

    NavigationBar {
        items.forEach { item ->
            val isSelected = currentRoute == item.route

            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    if (item.route == "logout") {
                        // ✅ Handle logout logic here
                        viewModel.logout()
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true } // Clear back stack
                        }
                    } else if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(id = item.iconRes),
                        contentDescription = item.title,
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                },
                label = { Text(item.title) }
            )
        }
    }
}
data class NavItem(
    val title: String,
    val route: String,
    val iconRes: Int
)


