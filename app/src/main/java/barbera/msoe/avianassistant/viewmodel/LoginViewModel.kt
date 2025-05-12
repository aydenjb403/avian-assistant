package barbera.msoe.avianassistant.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import barbera.msoe.avianassistant.data.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = UserRepository(application)

    fun login(username: String, password: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val success = repo.login(username, password)
            withContext(Dispatchers.Main) {
                onResult(success)
            }
        }
    }

    fun signup(username: String, password: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val success = repo.signup(username, password)
            withContext(Dispatchers.Main) {
                onResult(success)
            }
        }
    }

    fun getCurrentUserId(): Long = repo.getCurrentUserId()
    fun logout() = repo.logout()
}