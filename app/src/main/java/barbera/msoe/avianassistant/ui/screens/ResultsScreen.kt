package barbera.msoe.avianassistant.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import barbera.msoe.avianassistant.viewmodel.ResultViewModel

@Composable
fun ResultsScreen(
    label: String,
    confidence: Float,
    source: String,
    imagePath: String,
    navController: NavController
) {
    val context = LocalContext.current
    val viewModel: ResultViewModel = viewModel()

    var showSavePrompt by remember { mutableStateOf(true) }
    var saved by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Bird: $label", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Confidence: ${(confidence * 100).format(2)}%")

        Spacer(modifier = Modifier.height(32.dp))

        if (showSavePrompt && !saved) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(onClick = {
                    viewModel.saveClassification(context, imagePath, label, confidence)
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
            Spacer(modifier = Modifier.height(16.dp))
        }

        Button(onClick = {
            navController.popBackStack(source, inclusive = false)
        }) {
            Text("Back to ${source.replaceFirstChar { it.uppercase() }}")
        }
    }
}
fun Float.format(digits: Int) = "%.${digits}f".format(this)