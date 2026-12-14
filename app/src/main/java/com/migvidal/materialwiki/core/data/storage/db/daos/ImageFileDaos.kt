package com.migvidal.materialwiki.core.data.storage.db.daos

import androidx.room3.Dao
import androidx.room3.Embedded
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Relation
import androidx.room3.Transaction
import com.migvidal.materialwiki.core.data.storage.db.ImageEntity
import com.migvidal.materialwiki.core.data.storage.db.ImageFileEntity
import com.migvidal.materialwiki.core.data.storage.db.ImageFileEntity.ImageDescriptionEntity
import com.migvidal.materialwiki.core.data.storage.db.ImageFileEntity.ImageLicenseEntity
import com.migvidal.materialwiki.core.data.storage.db.ImageFileEntity.ImageVersionEntity
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

@Dao
interface ImageFileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg entity: ImageFileEntity): LongArray

    @Query("DELETE FROM image")
    suspend fun deleteAll()

    @Query("SELECT * FROM image_file WHERE title = :title")
    @Transaction
    fun getByTitle(title: String): Flow<ImageFileTuple?>


    @Dao
    interface ImageDescriptionDao {

        @Insert(onConflict = OnConflictStrategy.REPLACE)
        suspend fun insert(vararg entity: ImageDescriptionEntity): LongArray

        @Query("DELETE FROM image_description")
        suspend fun deleteAll()

        @Query("SELECT * FROM image_description WHERE id = :id")
        @Transaction
        fun getById(id: Uuid): Flow<ImageDescriptionEntity?>
    }

    @Dao
    interface ImageLicenseDao {

        @Insert(onConflict = OnConflictStrategy.REPLACE)
        suspend fun insert(vararg entity: ImageLicenseEntity): LongArray

        @Query("DELETE FROM image_license")
        suspend fun deleteAll()

        @Query("SELECT * FROM image_license WHERE title= :title")
        @Transaction
        fun getByTitle(title: String): Flow<ImageLicenseEntity?>
    }

    @Dao
    interface ImageVersionDao {

        @Insert(onConflict = OnConflictStrategy.REPLACE)
        suspend fun insert(vararg entity: ImageVersionEntity): LongArray

        @Query("DELETE FROM image_version")
        suspend fun deleteAll()

        @Query("SELECT * FROM image_version WHERE sha1 = :sha1")
        @Transaction
        fun getByTitle(sha1: String): Flow<ImageVersionEntity?>
    }
}

data class ImageFileTuple(
    @Embedded
    val imageFileEntity: ImageFileEntity,

    @Relation(parentColumns = ["thumbnailTitle"], entityColumns = ["title"])
    val thumbnail: ImageEntity?,

    @Relation(parentColumns = ["title"], entityColumns = ["id"])
    val descriptions: List<ImageDescriptionEntity>,

    @Relation(parentColumns = ["title"], entityColumns = ["title"])
    val licenses: List<ImageLicenseEntity>,

    @Relation(parentColumns = ["title"], entityColumns = ["sha1"])
    val versions: List<ImageVersionEntity>,
)