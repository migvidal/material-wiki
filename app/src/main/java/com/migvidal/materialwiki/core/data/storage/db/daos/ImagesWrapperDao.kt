package com.migvidal.materialwiki.core.data.storage.db.daos

import androidx.room3.Dao
import androidx.room3.Embedded
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Relation
import androidx.room3.Transaction
import com.migvidal.materialwiki.core.data.storage.db.ImageEntity
import com.migvidal.materialwiki.core.data.storage.db.ImagesWrapperEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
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

    @Transaction
    @Query("SELECT * FROM images_wrapper WHERE date = :date")
    fun getByDate(date: LocalDate): Flow<List<ImagesWrapperTuple>>
}

data class ImagesWrapperTuple(
    @Embedded
    val images: ImagesWrapperEntity,

    @Relation(parentColumns = ["originalId"], entityColumns = ["id"])
    val original: ImageEntity,

    @Relation(parentColumns = ["thumbnailId"], entityColumns = ["id"])
    val thumbnail: ImageEntity?,
)