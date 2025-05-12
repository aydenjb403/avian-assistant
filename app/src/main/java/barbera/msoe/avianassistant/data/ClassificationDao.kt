package barbera.msoe.avianassistant.data

import androidx.room.*


@Dao
interface ClassificationDao {
    @Insert
    suspend fun insert(record: ClassificationRecord)

    @Delete
    suspend fun delete(record: ClassificationRecord)

    @Query("SELECT * FROM ClassificationRecord")
    suspend fun getAll(): List<ClassificationRecord>

    @Query("SELECT * FROM ClassificationRecord WHERE id = :id")
    suspend fun getById(id: Long): ClassificationRecord

    @Query("SELECT * FROM ClassificationRecord WHERE userId = :userId ORDER BY timestamp DESC")
    suspend fun getByUser(userId: Long): List<ClassificationRecord>
}