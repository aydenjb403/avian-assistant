package barbera.msoe.avianassistant.data

import androidx.room.*

import androidx.room.*

@Dao
interface ClassificationDao {
    @Insert
    suspend fun insert(record: ClassificationRecord)

    @Query("SELECT * FROM ClassificationRecord ORDER BY timestamp DESC")
    suspend fun getAll(): List<ClassificationRecord>

    @Query("SELECT * FROM ClassificationRecord WHERE id = :id")
    suspend fun getById(id: Long): ClassificationRecord
}