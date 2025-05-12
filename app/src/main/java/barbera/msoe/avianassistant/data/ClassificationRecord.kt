package barbera.msoe.avianassistant.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class ClassificationRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val imagePath: String,
    val label: String,
    val confidence: Float,
    val timestamp: Long = System.currentTimeMillis()
)