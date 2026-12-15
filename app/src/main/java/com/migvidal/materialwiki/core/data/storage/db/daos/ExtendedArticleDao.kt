package com.migvidal.materialwiki.core.data.storage.db.daos

import androidx.room3.Dao
import androidx.room3.Embedded
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Relation
import androidx.room3.Transaction
import com.migvidal.materialwiki.core.data.storage.db.ExtendedArticleEntity
import com.migvidal.materialwiki.core.data.storage.db.ImageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExtendedArticleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg extendedArticle: ExtendedArticleEntity): LongArray

    @Query("DELETE FROM extended_article")
    suspend fun deleteAll()

    @Query("DELETE FROM extended_article WHERE title = :title")
    suspend fun deleteByTitle(title:String)

    @Query("SELECT * FROM extended_article WHERE title = :title")
    @Transaction
    fun getByTitle(title: String): Flow<ExtendedArticleTuple?>
}

data class ExtendedArticleTuple(
    @Embedded
    val article: ExtendedArticleEntity,

    @Relation(parentColumns = ["title"], entityColumns = ["ownerArticleTitle"])
    val images: List<ImageEntity>,
)