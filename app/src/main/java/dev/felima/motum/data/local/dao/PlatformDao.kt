package dev.felima.motum.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.felima.motum.data.local.entities.PlatformEntity

@Dao
interface PlatformDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlatforms(platforms: List<PlatformEntity>)

    @Query("SELECT * FROM platforms WHERE id = :platformId")
    suspend fun getPlatformById(platformId: String): PlatformEntity?
}