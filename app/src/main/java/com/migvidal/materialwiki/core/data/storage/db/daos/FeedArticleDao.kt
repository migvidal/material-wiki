package com.migvidal.materialwiki.core.data.storage.db.daos

import androidx.room3.Dao
import androidx.room3.Embedded
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Relation
import androidx.room3.Transaction
import com.migvidal.materialwiki.core.data.storage.db.FeedArticleEntity
import com.migvidal.materialwiki.core.data.storage.db.ImagesWrapperEntity
import com.migvidal.materialwiki.core.data.storage.db.TextEntity
import com.migvidal.materialwiki.core.data.storage.db.TitleEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

@Dao
interface FeedArticleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg feedArticleDao: FeedArticleEntity): LongArray

    @Query("DELETE FROM feed_article")
    suspend fun deleteAll()

    @Transaction
    @Query("""SELECT * FROM feed_article WHERE date = :date """)

    fun getByDate(date: LocalDate): Flow<List<FeedArticleTuple>>

}

data class FeedArticleTuple(
    @Embedded
    val article: FeedArticleEntity,

    @Relation(parentColumns = ["titlesId"], entityColumns = ["id"])
    val titles: TitleEntity,

    @Relation(parentColumns = ["extractId"], entityColumns = ["id"])
    val extract: TextEntity,

    @Relation(parentColumns = ["imagesId"], entityColumns = ["id"])
    val images: ImagesWrapperEntity,

    @Relation(parentColumns = ["mostReadId"], entityColumns = ["id"])
    val mostReadInfo: FeedArticleEntity.MostReadInfoEntity?,

    @Relation(parentColumns = ["onThisDayId"], entityColumns = ["id"])
    val onThisDayInfo: FeedArticleEntity.OnThisDayInfoEntity?,
)

