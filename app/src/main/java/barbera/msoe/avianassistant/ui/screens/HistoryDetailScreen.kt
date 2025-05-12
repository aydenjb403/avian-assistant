package barbera.msoe.avianassistant.ui.screens

import android.app.Application
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import barbera.msoe.avianassistant.data.AppDatabase
import barbera.msoe.avianassistant.data.ClassificationRecord
import barbera.msoe.avianassistant.utils.format
import barbera.msoe.avianassistant.viewmodel.HistoryViewModel
import coil.compose.rememberAsyncImagePainter
import java.util.Date

@Composable
fun HistoryDetailScreen(recordId: Long, navController: NavController) {
    val context = LocalContext.current

    val viewModel: HistoryViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application)
    )

    var record by remember { mutableStateOf<ClassificationRecord?>(null) }

    LaunchedEffect(Unit) {
        val dao = AppDatabase.getInstance(context).classificationDao()
        record = dao.getById(recordId)
    }

    record?.let {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = rememberAsyncImagePainter(it.imagePath),
                contentDescription = null,
                modifier = Modifier.size(256.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text("Species: ${it.label}", style = MaterialTheme.typography.titleLarge)
            Text("Confidence: ${(it.confidence * 100).format(2)}%")
            Text("Date: ${Date(it.timestamp).toReadableDate()}")

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    viewModel.deleteRecord(it) {
                        navController.popBackStack()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Delete Classification", color = MaterialTheme.colorScheme.onError)
            }

            Spacer(Modifier.height(16.dp))

            Button(onClick = { navController.popBackStack() }) {
                Text("Back to History")
            }
        }
    } ?: Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

