package com.migvidal.materialwiki.feature.feed

import com.migvidal.materialwiki.core.data.storage.db.FeedArticleEntity
import com.migvidal.materialwiki.core.data.storage.db.FeedArticleEntity.OnThisDayInfoEntity
import com.migvidal.materialwiki.core.data.storage.db.ImagesWrapperEntity
import com.migvidal.materialwiki.core.data.storage.db.TitleEntity
import com.migvidal.materialwiki.core.data.storage.db.daos.FeedArticleDao
import com.migvidal.materialwiki.feature.commons.ImageDataSource
import com.migvidal.materialwiki.feature.commons.TextsCacheWriter
import com.migvidal.materialwiki.feature.feed.model.ApiFeed
import com.migvidal.materialwiki.feature.feed.model.toDescriptor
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
        val entities = articles.mapNotNull { article ->
            val img = article.originalimage?.toDescriptor(null) ?: return@mapNotNull null
            val imagesWrapperEntity =
                imageDataSource.cacheImagesWrapper(original = img, date = date)
            article.toDbEntity(
                date = date,
                titleEntity = textsCacheWriter.cacheTitles(article.titles).first(),
                imagesWrapperEntity = imagesWrapperEntity,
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
        val entities = onThisDayArticle.mapNotNull { page ->
            val titleEntity = textsCacheWriter.cacheTitles(page.titles).first()
            val original = page.originalimage?.toDescriptor(null) ?: return@mapNotNull null
            val thumb = page.thumbnail?.toDescriptor(null)
            val imagesWrapperEntity = imageDataSource.cacheImagesWrapper(
                date = date,
                original = original,
                thumbnail = thumb,
            )
            val onThisDayInfoEntity = OnThisDayInfoEntity(
                latitude = page.coordinates?.lat,
                longitude = page.coordinates?.lon,
                onThisDayText = text,
                onThisDayYear = year,
            ).also { onThisDayInfoDataSource.cacheOnThisDayInfo(it) }

            page.toDbEntity(
                date = date,
                titleEntity = titleEntity,
                imagesWrapperEntity = imagesWrapperEntity,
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
            val image = mostRead.originalimage?.toDescriptor(null)
            val imagesEntity = image?.let {
                imageDataSource.cacheImagesWrapper(date = date, original = it, thumbnail = null)
            }
            val mostReadInfoEntity =
                FeedArticleEntity.MostReadInfoEntity(views = mostRead.views, rank = mostRead.rank)
                    .also { mostReadInfoDataSource.cacheMostReadInfo(it) }
            mostRead.toDbEntity(
                date = date,
                titleEntity = titleEntity,
                imagesWrapperEntity = imagesEntity,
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
    imagesWrapperEntity: ImagesWrapperEntity?,
) = FeedArticleEntity(
    title = title,
    titlesId = titleEntity.id,
    extract = extract,
    imagesWrapperId = imagesWrapperEntity?.id,
    isFeatured = true,
    description = description,
    mostReadId = null,
    onThisDayId = null,
    date = date,
)

private fun ApiFeed.MostRead.ApiMostReadArticle.toDbEntity(
    date: LocalDate,
    titleEntity: TitleEntity,
    imagesWrapperEntity: ImagesWrapperEntity?,
    mostReadInfoEntity: FeedArticleEntity.MostReadInfoEntity,
) = FeedArticleEntity(
    title = title,
    titlesId = titleEntity.id,
    extract = extract,
    imagesWrapperId = imagesWrapperEntity?.id,
    isFeatured = false,
    description = description,
    mostReadId = mostReadInfoEntity.id,
    onThisDayId = null,
    date = date,
)

private fun ApiFeed.OnThisDay.OnThisDayArticle.toDbEntity(
    date: LocalDate,
    titleEntity: TitleEntity,
    imagesWrapperEntity: ImagesWrapperEntity?,
    onThisDayInfoEntity: OnThisDayInfoEntity,
) = FeedArticleEntity(
    title = title,
    titlesId = titleEntity.id,
    extract = extract,
    imagesWrapperId = imagesWrapperEntity?.id,
    isFeatured = false,
    description = description,
    mostReadId = null,
    onThisDayId = onThisDayInfoEntity.id,
    date = date,
)
