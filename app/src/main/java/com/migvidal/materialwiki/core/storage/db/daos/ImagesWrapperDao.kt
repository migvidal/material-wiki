package com.migvidal.materialwiki.core.storage.db.daos

import androidx.room3.Dao
import androidx.room3.Embedded
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Relation
import androidx.room3.Transaction
import com.migvidal.materialwiki.core.storage.db.ImageEntity
import com.migvidal.materialwiki.core.storage.db.ImagesWrapperEntity
import kotlin.uuid.Uuid

@Dao
interface ImagesWrapperDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg imagesEntity: ImagesWrapperEntity): LongArray

    @Query("DELETE FROM images_wrapper")
    suspend fun deleteAll()

    @Transaction
    @Query("SELECT * FROM images_wrapper WHERE id = :id")
    suspend fun getById(id: Uuid): ImagesWrapperTuple?
}

data class ImagesWrapperTuple(
    @Embedded
    val images: ImagesWrapperEntity,

    @Relation(parentColumns = ["originalId"], entityColumns = ["id"])
    val original: ImageEntity,

    @Relation(parentColumns = ["thumbnailId"], entityColumns = ["id"])
    val thumbnail: ImageEntity?,
)