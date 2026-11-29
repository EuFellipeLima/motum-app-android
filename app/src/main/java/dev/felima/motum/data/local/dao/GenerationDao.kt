package dev.felima.motum.data.local.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.felima.motum.data.local.entities.GenerationEntity
import kotlinx.coroutines.flow.Flow

data class ModelGroup(
    val model: String,
    @ColumnInfo(name = "gen_count") val genCount: Int
)

@Dao
interface GenerationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGenerations(generations: List<GenerationEntity>)

    @Query("DELETE FROM generations")
    suspend fun clearAll()

    @Query("SELECT DISTINCT brand_id FROM generations ORDER BY brand_id ASC")
    fun getDistinctBrandsFlow(): Flow<List<String>>

    @Query("SELECT model, COUNT(*) as gen_count FROM generations WHERE brand_id = :brandId GROUP BY model ORDER BY model ASC")
    suspend fun getModelsByBrand(brandId: String): List<ModelGroup>

    @Query("SELECT * FROM generations WHERE brand_id = :brandId AND model = :modelName ORDER BY sort_index ASC, start_year ASC")
    suspend fun getGenerationsByModel(brandId: String, modelName: String): List<GenerationEntity>

    @Query("SELECT * FROM generations WHERE id = :generationId")
    suspend fun getGenerationById(generationId: String): GenerationEntity?
}