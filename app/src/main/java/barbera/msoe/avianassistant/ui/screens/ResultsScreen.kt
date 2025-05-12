package barbera.msoe.avianassistant.ui.screens

import android.app.Application
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import barbera.msoe.avianassistant.data.repository.UserRepository
import barbera.msoe.avianassistant.viewmodel.ResultViewModel
import coil.compose.rememberAsyncImagePainter
import barbera.msoe.avianassistant.utils.format

@Composable
fun ResultsScreen(
    label: String,
    confidence: Float,
    source: String,           // e.g. "camera" or "upload"
    imagePath: String,
    navController: NavController
) {
    val context = LocalContext.current

    // ViewModel with access to Application context (for userId + Room)
    val viewModel: ResultViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application)
    )

    // UI state
    var showSavePrompt by remember { mutableStateOf(true) }
    var saved by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Image preview
        Image(
            painter = rememberAsyncImagePainter(imagePath),
            contentDescription = "Captured Bird",
            modifier = Modifier
                .size(256.dp)
                .padding(bottom = 16.dp)
        )

        Text("Bird: $label", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Confidence: ${(confidence * 100).format(2)}%", style = MaterialTheme.typography.bodyLarge)

        Spacer(modifier = Modifier.height(32.dp))
        val userId = UserRepository(context).getCurrentUserId()
        // Prompt to save
        if (showSavePrompt && !saved) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(onClick = {
                    viewModel.saveClassification(
                        context = context,
                        imagePath = imagePath,
                        label = label,
                        confidence = confidence,
                        userId = userId
                    )
                    saved = true
                    showSavePrompt = false
                }) {
                    Text("Save to History")
                }
                Button(onClick = {
                    showSavePrompt = false
                }) {
                    Text("Dismiss")
                }
            }
        } else if (saved) {
            Text("✅ Saved to history")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Back to source screen
        Button(onClick = {
            navController.popBackStack(source, inclusive = false)
        }) {
            Text("Back to ${source.replaceFirstChar { it.uppercase() }}")
        }
    }
}