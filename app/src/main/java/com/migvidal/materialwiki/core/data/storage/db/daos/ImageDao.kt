package com.migvidal.materialwiki.core.data.storage.db.daos

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.migvidal.materialwiki.core.data.storage.db.ImageEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlin.uuid.Uuid

@Dao
interface ImageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg imageEntity: ImageEntity):LongArray

    @Query("DELETE FROM image")
    suspend fun deleteAll()

    @Query("SELECT * FROM image WHERE id = :id")
    fun getById(id: Uuid): Flow<ImageEntity?>

    @Query("SELECT * FROM image WHERE date = :date")
    fun getByDate(date: LocalDate): Flow<List<ImageEntity>>
}