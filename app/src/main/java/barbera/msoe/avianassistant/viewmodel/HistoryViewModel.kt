package barbera.msoe.avianassistant.viewmodel

import android.app.Application
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.*
import barbera.msoe.avianassistant.data.AppDatabase
import barbera.msoe.avianassistant.data.ClassificationRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.runtime.State
import barbera.msoe.avianassistant.data.repository.UserRepository
import kotlinx.coroutines.withContext

enum class SortOption {
    DATE, SPECIES, CONFIDENCE
}

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).classificationDao()

    private val _allRecords = MutableLiveData<List<ClassificationRecord>>(emptyList())
    private val _searchQuery = mutableStateOf("")
    private val _sortOption = mutableStateOf(SortOption.DATE)

    val sortOption: State<SortOption> get() = _sortOption

    val records: State<List<ClassificationRecord>> = derivedStateOf {
        val query = _searchQuery.value.trim().lowercase()
        val sorted = when (_sortOption.value) {
            SortOption.DATE -> _allRecords.value.orEmpty().sortedByDescending { it.timestamp }
            SortOption.SPECIES -> _allRecords.value.orEmpty().sortedBy { it.label.lowercase() }
            SortOption.CONFIDENCE -> _allRecords.value.orEmpty().sortedByDescending { it.confidence }
        }
        if (query.isBlank()) sorted
        else sorted.filter {
            it.label.lowercase().contains(query) ||
                    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(it.timestamp)).contains(query)
        }
    }

    private val userId = UserRepository(application).getCurrentUserId()

    fun loadHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            _allRecords.postValue(dao.getByUser(userId))
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortOption(option: SortOption) {
        _sortOption.value = option
    }

    fun deleteRecord(record: ClassificationRecord, onDone: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.delete(record)
            loadHistory()

            withContext(Dispatchers.Main) {
                onDone() // ✅ Now safe to call UI-related code
            }
        }
    }
}