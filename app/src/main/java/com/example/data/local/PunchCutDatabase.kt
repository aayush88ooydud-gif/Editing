package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.model.CaptionLanguage
import com.example.model.CaptionStyle
import com.example.model.ComedyVibe
import com.example.model.ProjectJsonCodec
import com.example.model.ShortVideoProject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "video_projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val videoUri: String?,
    val durationMs: Long,
    val trimStartMs: Long,
    val trimEndMs: Long,
    val captionStyleId: String,
    val captionLanguageId: String = CaptionLanguage.HINGLISH.id,
    val captionAppearanceJson: String = "",
    val comedyVibeId: String,
    val detectedMood: String,
    val originalVolume: Float,
    val sfxMasterVolume: Float,
    val captionsJson: String,
    val sfxCuesJson: String,
    val updatedAt: Long
)

@Dao
interface ProjectDao {
    @Query("SELECT * FROM video_projects ORDER BY updatedAt DESC")
    fun observeAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM video_projects WHERE id = :id LIMIT 1")
    suspend fun getProjectById(id: String): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(project: ProjectEntity)

    @Query("DELETE FROM video_projects WHERE id = :id")
    suspend fun deleteProjectById(id: String)
}

@Database(entities = [ProjectEntity::class], version = 3, exportSchema = false)
abstract class PunchCutDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE video_projects ADD COLUMN captionLanguageId TEXT NOT NULL DEFAULT 'HINGLISH'"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE video_projects ADD COLUMN captionAppearanceJson TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        @Volatile
        private var instance: PunchCutDatabase? = null

        fun getInstance(context: Context): PunchCutDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PunchCutDatabase::class.java,
                    "punchcut_studio.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { instance = it }
            }
        }
    }
}

class ProjectRepository(private val dao: ProjectDao) {
    val allProjects: Flow<List<ShortVideoProject>> =
        dao.observeAllProjects().map { entities -> entities.map { it.toDomain() } }

    suspend fun getProject(id: String): ShortVideoProject? = dao.getProjectById(id)?.toDomain()

    suspend fun saveProject(project: ShortVideoProject) {
        dao.upsertProject(project.copy(updatedAt = System.currentTimeMillis()).toEntity())
    }

    suspend fun deleteProject(id: String) {
        dao.deleteProjectById(id)
    }

    private fun ProjectEntity.toDomain(): ShortVideoProject = ShortVideoProject(
        id = id,
        title = title,
        videoUri = videoUri,
        durationMs = durationMs,
        trimStartMs = trimStartMs,
        trimEndMs = trimEndMs,
        captionStyle = CaptionStyle.fromId(captionStyleId),
        captionLanguage = CaptionLanguage.fromId(captionLanguageId),
        captionAppearance = ProjectJsonCodec.decodeAppearance(captionAppearanceJson),
        comedyVibe = ComedyVibe.fromId(comedyVibeId),
        detectedMood = detectedMood,
        originalVolume = originalVolume,
        sfxMasterVolume = sfxMasterVolume,
        captions = ProjectJsonCodec.decodeCaptions(captionsJson),
        sfxCues = ProjectJsonCodec.decodeSfxCues(sfxCuesJson),
        updatedAt = updatedAt
    )

    private fun ShortVideoProject.toEntity(): ProjectEntity = ProjectEntity(
        id = id,
        title = title,
        videoUri = videoUri,
        durationMs = durationMs,
        trimStartMs = trimStartMs,
        trimEndMs = trimEndMs,
        captionStyleId = captionStyle.id,
        captionLanguageId = captionLanguage.id,
        captionAppearanceJson = ProjectJsonCodec.encodeAppearance(captionAppearance),
        comedyVibeId = comedyVibe.id,
        detectedMood = detectedMood,
        originalVolume = originalVolume,
        sfxMasterVolume = sfxMasterVolume,
        captionsJson = ProjectJsonCodec.encodeCaptions(captions),
        sfxCuesJson = ProjectJsonCodec.encodeSfxCues(sfxCues),
        updatedAt = updatedAt
    )
}
