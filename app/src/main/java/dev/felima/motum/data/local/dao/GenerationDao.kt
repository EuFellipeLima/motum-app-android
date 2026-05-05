package dev.felima.motum.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.felima.motum.data.local.entities.GenerationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GenerationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGenerations(generations: List<GenerationEntity>)

    // Find all generations for a given brand
    @Query("SELECT * FROM generations WHERE brand_id = :brandId ORDER BY start_year DESC")
    fun getGenerationsByBrand(brandId: String): Flow<List<GenerationEntity>>

    @Query("SELECT * FROM generations WHERE id = :generationId")
    suspend fun getGenerationById(generationId: String): GenerationEntity?

    @Query("SELECT * FROM generations")
    suspend fun getAllGenerations(): List<GenerationEntity>
}