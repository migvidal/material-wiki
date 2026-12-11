package com.migvidal.materialwiki.core.data.storage.db.daos

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.migvidal.materialwiki.core.data.storage.db.FeedArticleEntity
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

@Dao
interface MostReadInfoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg mostReadInfoDao: FeedArticleEntity.MostReadInfoEntity): LongArray

    @Query("DELETE FROM most_read_info")
    suspend fun deleteAll()

    @Query("SELECT * FROM most_read_info WHERE id = :id")
    fun getById(id: Uuid): Flow<FeedArticleEntity.MostReadInfoEntity?>
}