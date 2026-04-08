package dev.felima.motum.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.felima.motum.data.local.entities.EngineEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EngineDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEngines(engines: List<EngineEntity>)

    @Query("SELECT * FROM engines WHERE id = :engineId")
    fun getEngineByIdFlow(engineId: String): Flow<EngineEntity?>

    @Query("SELECT * FROM engines WHERE id = :engineId")
    suspend fun getEngineById(engineId: String): EngineEntity?
}