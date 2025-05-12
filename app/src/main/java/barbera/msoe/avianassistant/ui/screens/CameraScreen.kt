package barbera.msoe.avianassistant.ui.screens

import android.Manifest
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import barbera.msoe.avianassistant.utils.rotateBitmapIfNeeded
import barbera.msoe.avianassistant.viewmodel.CameraViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale


@Composable
fun RequestCameraPermission(onPermissionGranted: () -> Unit) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            onPermissionGranted()
        } else {
            Toast.makeText(context, "Camera permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }
}

// 👇 ADD CameraPreview here too
@Composable
fun CameraScreen(navController: NavController) {
    val context = LocalContext.current
    val viewModel: CameraViewModel = viewModel()

    val imageCapture = remember { ImageCapture.Builder().build() }

    var showDialog by remember { mutableStateOf(false) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var savedImagePath by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        CameraPreview(imageCapture = imageCapture)

        Button(
            onClick = {
                takePhoto(
                    context = context,
                    imageCapture = imageCapture,
                    onPhotoCaptured = { bitmap, path ->
                        capturedBitmap = bitmap
                        savedImagePath = path
                        showDialog = true
                    }
                )
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            Text("Capture")
        }

        if (showDialog && capturedBitmap != null && savedImagePath != null) {
            ConfirmClassificationScreen(
                imageBitmap = capturedBitmap!!,
                onConfirm = {
                    viewModel.classifyImage(
                        context = context,
                        bitmap = capturedBitmap!!,
                        onResult = { label, confidence ->
                            val encodedPath = Uri.encode(savedImagePath)
                            navController.navigate("result/$label/$confidence/camera/$encodedPath")
                        }
                    )
                },
                onDismiss = {
                    showDialog = false
                    capturedBitmap = null
                    savedImagePath = null
                }
            )
        }
    }
}
fun takePhoto(
    context: android.content.Context,
    imageCapture: ImageCapture,
    onPhotoCaptured: (Bitmap, String) -> Unit
) {
    val photoFile = File(
        context.cacheDir,
        SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(java.util.Date()) + ".jpg"
    )

    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    imageCapture.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onError(exc: ImageCaptureException) {
                exc.printStackTrace()
            }

            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                val original = BitmapFactory.decodeFile(photoFile.absolutePath)
                val rotatedBitmap = rotateBitmapIfNeeded(original, photoFile.absolutePath)
                onPhotoCaptured(rotatedBitmap, photoFile.absolutePath)
            }
        }
    )
}

@Composable
fun ConfirmClassificationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Classify Photo?") },
        text = { Text("Would you like to classify this captured photo?") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Yes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("No")
            }
        }
    )
}