package com.migvidal.materialwiki.core.data.storage.db.daos

import androidx.room3.Dao
import androidx.room3.Embedded
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Relation
import androidx.room3.Transaction
import com.migvidal.materialwiki.core.data.storage.db.DayImageEntity
import com.migvidal.materialwiki.core.data.storage.db.ImageEntity
import com.migvidal.materialwiki.core.data.storage.db.TextEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlin.uuid.Uuid

@Dao
interface DayImageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg dayImageEntity: DayImageEntity): LongArray

    @Query("DELETE FROM day_image")
    suspend fun deleteAll()

    @Transaction
    @Query("SELECT * FROM day_image WHERE date = :date")
    fun getByDate(date: LocalDate): Flow<DayImageTuple?>
}

data class DayImageTuple(
    @Embedded
    val dayImage: DayImageEntity,

    @Relation(parentColumns = ["imageTitle"], entityColumns = ["title"])
    val image: ImageEntity?,

    @Relation(parentColumns = ["artistId"], entityColumns = ["id"])
    val artist: TextEntity,

    @Relation(parentColumns = ["creditId"], entityColumns = ["id"])
    val credit: TextEntity,

    @Relation(parentColumns = ["descriptionId"], entityColumns = ["id"])
    val description: TextEntity?,
)