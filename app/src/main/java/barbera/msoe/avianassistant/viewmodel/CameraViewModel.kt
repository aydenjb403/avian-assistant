package barbera.msoe.avianassistant.viewmodel

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import barbera.msoe.avianassistant.ml.ClassifierManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.core.graphics.scale

class CameraViewModel : ViewModel() {

    fun classifyImage(
        context: Context,
        bitmap: Bitmap,
        onResult: (String, Float) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val resizedBitmap = bitmap.scale(224, 224)
            val classifier = ClassifierManager(context)
            val (label, confidence) = classifier.predict(resizedBitmap)

            // Switch back to Main thread to update UI
            launch(Dispatchers.Main) {
                onResult(label, confidence)
            }
        }
    }
}