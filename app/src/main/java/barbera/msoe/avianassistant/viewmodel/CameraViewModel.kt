package barbera.msoe.avianassistant.viewmodel

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import barbera.msoe.avianassistant.ml.ClassifierManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CameraViewModel : ViewModel() {

    fun classifyImage(
        context: Context,
        bitmap: Bitmap,
        onResult: (String, Float) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val classifier = ClassifierManager(context)
            val (label, confidence) = classifier.predict(bitmap)

            // Switch back to Main thread to update UI
            launch(Dispatchers.Main) {
                onResult(label, confidence)
            }
        }
    }
}