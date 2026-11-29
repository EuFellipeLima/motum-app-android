package dev.felima.motum.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.felima.motum.data.local.entities.TrimEntity

@Dao
interface TrimDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrims(trims: List<TrimEntity>)

    @Query("DELETE FROM trims")
    suspend fun clearAll()

    @Query("SELECT * FROM trims WHERE base_id = :generationId ORDER BY start_year DESC, trim_name ASC")
    suspend fun getTrimsForGenerationList(generationId: String): List<TrimEntity>
}