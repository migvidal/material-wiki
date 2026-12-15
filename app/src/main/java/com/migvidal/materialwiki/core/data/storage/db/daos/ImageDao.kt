package com.migvidal.materialwiki.core.data.storage.db.daos

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.migvidal.materialwiki.core.data.storage.db.ImageEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

@Dao
interface ImageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg imageEntity: ImageEntity):LongArray

    @Query("DELETE FROM image")
    suspend fun deleteAll()

    @Query("DELETE FROM image WHERE ownerArticleTitle IS NOT NULL")
    suspend fun deleteHavingOwnerArticle()

    @Query("SELECT * FROM image WHERE title = :title")
    fun getByTitle(title: String): Flow<ImageEntity?>

    @Query("SELECT * FROM image WHERE date = :date")
    fun getByDate(date: LocalDate): Flow<List<ImageEntity>>

    @Query("SELECT * FROM image WHERE ownerArticleTitle = :ownerArticleTitle")
    fun getByOwnerArticle(ownerArticleTitle: String): Flow<List<ImageEntity>>
}