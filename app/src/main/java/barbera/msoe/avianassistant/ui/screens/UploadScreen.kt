package barbera.msoe.avianassistant.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import barbera.msoe.avianassistant.utils.uriToBitmap
import barbera.msoe.avianassistant.viewmodel.CameraViewModel
import barbera.msoe.avianassistant.utils.saveBitmapToInternalStorage
@Composable
fun UploadScreen(navController: NavController) {
    val context = LocalContext.current
    val viewModel: CameraViewModel = viewModel()

    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var savedImagePath by remember { mutableStateOf<String?>(null) }
    // Launcher to open image picker
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val bitmap = uriToBitmap(context, it)
            if (bitmap != null) {
                val imagePath = saveBitmapToInternalStorage(context, bitmap)
                selectedBitmap = bitmap
                savedImagePath = imagePath
                showDialog = true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Button(onClick = { launcher.launch("image/*") }) {
            Text("Choose Image from Gallery")
        }
    }

    if (showDialog && selectedBitmap != null) {
        ConfirmClassificationScreen(
            imageBitmap = selectedBitmap!!,
            onConfirm = {
                viewModel.classifyImage(
                    context = context,
                    bitmap = selectedBitmap!!,
                    onResult = { label, confidence ->
                        val encodedPath = Uri.encode(savedImagePath)
                        navController.navigate("result/${label}/${confidence}/upload/$encodedPath")
                    }
                )
            },
            onDismiss = {
                selectedBitmap = null
                showDialog = false
                savedImagePath = null
            }
        )
    }
}