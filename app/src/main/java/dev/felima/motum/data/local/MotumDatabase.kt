package dev.felima.motum.data.local


import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import dev.felima.motum.data.local.dao.EngineDao
import dev.felima.motum.data.local.dao.GenerationDao
import dev.felima.motum.data.local.dao.PlatformDao
import dev.felima.motum.data.local.dao.TrimDao
import dev.felima.motum.data.local.entities.EngineEntity
import dev.felima.motum.data.local.entities.GenerationEntity
import dev.felima.motum.data.local.entities.MapStringStringConverter
import dev.felima.motum.data.local.entities.PlatformEntity
import dev.felima.motum.data.local.entities.TrimEntity

@Database(
    entities = [
        EngineEntity::class,
        GenerationEntity::class,
        PlatformEntity::class,
        TrimEntity::class
    ],
    version = 2,
    exportSchema = false
)

@TypeConverters(MapStringStringConverter::class)
abstract class MotumDatabase : RoomDatabase() {
    abstract fun trimDao(): TrimDao
    abstract fun generationDao(): GenerationDao
    abstract fun engineDao(): EngineDao
    abstract fun platformDao(): PlatformDao

    companion object {
        @Volatile
        private var INSTANCE: MotumDatabase? = null

        fun getDatabase(context: Context): MotumDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MotumDatabase::class.java,
                    "motum_database"
                )
                .fallbackToDestructiveMigration() // Temporary solution for alpha phase
                .build()

                INSTANCE = instance
                instance
            }
        }
    }
}