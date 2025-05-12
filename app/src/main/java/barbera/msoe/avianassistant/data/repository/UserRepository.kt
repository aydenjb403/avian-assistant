package barbera.msoe.avianassistant.data.repository

import android.content.Context
import android.content.SharedPreferences
import barbera.msoe.avianassistant.data.AppDatabase
import barbera.msoe.avianassistant.data.User
import java.security.MessageDigest

class UserRepository(private val context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val prefs: SharedPreferences =
        context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

    suspend fun login(username: String, password: String): Boolean {
        val user = db.userDao().getByUsername(username)
        return if (user != null && user.passwordHash == hash(password)) {
            setCurrentUserId(user.id)
            true
        } else {
            false
        }
    }

    suspend fun signup(username: String, password: String): Boolean {
        if (db.userDao().getByUsername(username) != null) return false
        val user = User(username = username, passwordHash = hash(password))
        val id = db.userDao().insert(user)
        setCurrentUserId(id)
        return true
    }

    fun getCurrentUserId(): Long =
        prefs.getLong("currentUserId", -1)

    fun logout() {
        prefs.edit().remove("currentUserId").apply()
    }

    private fun setCurrentUserId(id: Long) {
        prefs.edit().putLong("currentUserId", id).apply()
    }

    private fun hash(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}