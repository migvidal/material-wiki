package com.migvidal.materialwiki.feature.feed

import com.migvidal.materialwiki.core.data.network.api.api_service.core.toDescriptor
import com.migvidal.materialwiki.core.data.storage.db.FeedArticleEntity
import com.migvidal.materialwiki.core.data.storage.db.FeedArticleEntity.OnThisDayInfoEntity
import com.migvidal.materialwiki.core.data.storage.db.ImageEntity
import com.migvidal.materialwiki.core.data.storage.db.TitleEntity
import com.migvidal.materialwiki.core.data.storage.db.daos.FeedArticleDao
import com.migvidal.materialwiki.feature.commons.ImageDataSource
import com.migvidal.materialwiki.feature.commons.TextsCacheWriter
import com.migvidal.materialwiki.feature.feed.model.ApiFeed
import kotlinx.datetime.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeedArticleDataSource @Inject constructor(
    private val feedArticleDao: FeedArticleDao,
    private val imageDataSource: ImageDataSource,
    private val textsCacheWriter: TextsCacheWriter,
    private val onThisDayInfoDataSource: OnThisDayInfoDataSource,
    private val mostReadInfoDataSource: MostReadInfoDataSource,

    ) {
    fun getArticlesFlow(date: LocalDate) = feedArticleDao.getByDate(date)

    suspend fun cacheFeaturedArticles(
        date: LocalDate,
        vararg articles: ApiFeed.ApiFeaturedArticle,
    ): List<FeedArticleEntity> {
        val entities = articles.map { article ->
            val img = article.originalimage?.toDescriptor()
            val imgEntity =
                img?.let { imageDataSource.cacheImages(date = date, it) }?.firstOrNull()
            article.toDbEntity(
                date = date,
                titleEntity = textsCacheWriter.cacheTitles(article.titles).first(),
                thumbnailEntity = imgEntity,
            )
        }
        feedArticleDao.insert(*entities.toTypedArray())
        return entities
    }

    suspend fun cacheOnThisDay(
        date: LocalDate,
        vararg onThisDay: ApiFeed.OnThisDay
    ): List<FeedArticleEntity> {
        val entities = onThisDay.flatMap {
            cacheOnThisDay(date = date, text = it.text, year = it.year, *it.articles.toTypedArray())
        }
        return entities
    }

    private suspend fun cacheOnThisDay(
        date: LocalDate,
        text: String,
        year: Int,
        vararg onThisDayArticle: ApiFeed.OnThisDay.OnThisDayArticle,
    ): List<FeedArticleEntity> {
        val entities = onThisDayArticle.map { page ->
            val titleEntity = textsCacheWriter.cacheTitles(page.titles).first()
            val thumb = page.thumbnail?.toDescriptor()
            val thumbEntity =
                thumb?.let { imageDataSource.cacheImages(date = date, it) }?.firstOrNull()
            val onThisDayInfoEntity = OnThisDayInfoEntity(
                latitude = page.coordinates?.lat,
                longitude = page.coordinates?.lon,
                onThisDayText = text,
                onThisDayYear = year,
            ).also { onThisDayInfoDataSource.cacheOnThisDayInfo(it) }

            page.toDbEntity(
                date = date,
                titleEntity = titleEntity,
                thumbnailEntity = thumbEntity,
                onThisDayInfoEntity = onThisDayInfoEntity,
            )
        }
        feedArticleDao.insert(*entities.toTypedArray())
        return entities
    }

    suspend fun cacheMostRead(
        date: LocalDate,
        vararg mostReadArticles: ApiFeed.MostRead.ApiMostReadArticle,
    ): List<FeedArticleEntity> {
        val entities = mostReadArticles.map { mostRead ->
            val titleEntity = textsCacheWriter.cacheTitles(mostRead.titles).first()
            val image = with(mostRead) { thumbnail ?: originalimage }
            val imageDescriptor = image?.toDescriptor()
            val imageEntity =
                imageDescriptor?.let { imageDataSource.cacheImages(date = date, it) }?.firstOrNull()
            val mostReadInfoEntity =
                FeedArticleEntity.MostReadInfoEntity(views = mostRead.views, rank = mostRead.rank)
                    .also { mostReadInfoDataSource.cacheMostReadInfo(it) }
            mostRead.toDbEntity(
                date = date,
                titleEntity = titleEntity,
                thumbnailEntity = imageEntity,
                mostReadInfoEntity = mostReadInfoEntity
            )
        }
        feedArticleDao.insert(*entities.toTypedArray())
        return entities
    }
}

private fun ApiFeed.ApiFeaturedArticle.toDbEntity(
    date: LocalDate,
    titleEntity: TitleEntity,
    thumbnailEntity: ImageEntity?,
) = FeedArticleEntity(
    title = title,
    titlesId = titleEntity.id,
    extract = extract,
    thumbnailTitle = thumbnailEntity?.title,
    isFeatured = true,
    description = description,
    mostReadId = null,
    onThisDayId = null,
    date = date,
)

private fun ApiFeed.MostRead.ApiMostReadArticle.toDbEntity(
    date: LocalDate,
    titleEntity: TitleEntity,
    thumbnailEntity: ImageEntity?,
    mostReadInfoEntity: FeedArticleEntity.MostReadInfoEntity,
) = FeedArticleEntity(
    title = title,
    titlesId = titleEntity.id,
    extract = extract,
    thumbnailTitle = thumbnailEntity?.title,
    isFeatured = false,
    description = description,
    mostReadId = mostReadInfoEntity.id,
    onThisDayId = null,
    date = date,
)

private fun ApiFeed.OnThisDay.OnThisDayArticle.toDbEntity(
    date: LocalDate,
    titleEntity: TitleEntity,
    thumbnailEntity: ImageEntity?,
    onThisDayInfoEntity: OnThisDayInfoEntity,
) = FeedArticleEntity(
    title = title,
    titlesId = titleEntity.id,
    extract = extract,
    thumbnailTitle = thumbnailEntity?.title,
    isFeatured = false,
    description = description,
    mostReadId = null,
    onThisDayId = onThisDayInfoEntity.id,
    date = date,
)
