package barbera.msoe.avianassistant.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import barbera.msoe.avianassistant.data.AppDatabase
import barbera.msoe.avianassistant.data.ClassificationRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ResultViewModel : ViewModel() {

    fun saveClassification(
        context: Context,
        imagePath: String,
        label: String,
        confidence: Float,
        userId: Long // ✅ Add this
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val dao = AppDatabase.getInstance(context).classificationDao()
            dao.insert(
                ClassificationRecord(
                    userId = userId, // ✅ Now passed correctly
                    imagePath = imagePath,
                    label = label,
                    confidence = confidence
                )
            )
        }
    }
}

