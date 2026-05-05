package dev.felima.motum.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.felima.motum.data.local.entities.TrimEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrimDao {
    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertTrims(trims: List<TrimEntity>)

    @Query("SELECT * FROM trims WHERE base_id = :generationId ORDER BY year DESC")
    fun getTrimsForGeneration(generationId: String): Flow<List<TrimEntity>>

    @Query("SELECT * FROM trims WHERE id = :trimId")
    suspend fun getTrimById(trimId: String): TrimEntity?

    @Query("SELECT * FROM trims WHERE base_id = :generationId ORDER BY year DESC")
    suspend fun getTrimsForGenerationList(generationId: String): List<TrimEntity>
}