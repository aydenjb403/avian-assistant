package barbera.msoe.avianassistant.viewmodel

import android.app.Application
import androidx.lifecycle.*
import barbera.msoe.avianassistant.data.AppDatabase
import barbera.msoe.avianassistant.data.ClassificationRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val _records = MutableLiveData<List<ClassificationRecord>>()
    val records: LiveData<List<ClassificationRecord>> = _records

    init {
        loadHistory()
    }

    fun loadHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            val dao = AppDatabase.getInstance(getApplication()).classificationDao()
            val all = dao.getAll()
            _records.postValue(all)
        }
    }
}