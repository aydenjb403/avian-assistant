package barbera.msoe.avianassistant.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import barbera.msoe.avianassistant.data.AppDatabase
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
    fun updateUsername(userId: Long, newUsername: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val dao = AppDatabase.getInstance(getApplication()).userDao()
            val user = dao.getById(userId) ?: return@launch onResult(false)
            dao.insert(user.copy(username = newUsername))
            withContext(Dispatchers.Main) {
                onResult(true)
            }
        }
    }

    fun changePassword(userId: Long, currentPassword: String, newPassword: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val repo = UserRepository(getApplication())
            val dao = AppDatabase.getInstance(getApplication()).userDao()
            val user = dao.getById(userId)
            if (user != null && user.passwordHash == repo.hash(currentPassword)) {
                dao.insert(user.copy(passwordHash = repo.hash(newPassword)))
                withContext(Dispatchers.Main) {
                    onResult(true)
                }
            } else {
                withContext(Dispatchers.Main) {
                    onResult(false)
                }
            }
        }
    }
}