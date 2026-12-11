package com.migvidal.materialwiki.core.data.data_source

import com.migvidal.materialwiki.core.data.storage.db.FeedArticleEntity
import com.migvidal.materialwiki.core.data.storage.db.daos.FeedArticleDao
import com.migvidal.materialwiki.feature.feed.model.ApiFeed
import com.migvidal.materialwiki.feature.feed.model.ApiFeedArticle
import com.migvidal.materialwiki.feature.feed.model.toDbEntity
import com.migvidal.materialwiki.feature.feed.model.toDescriptor
import kotlinx.datetime.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeedArticleDataSource @Inject constructor(
    private val feedArticleDao: FeedArticleDao,
    private val imageDataSource: ImageDataSource,
    private val textDataSource: TextDataSource,

) {
    fun getArticlesFlow(date: LocalDate) = feedArticleDao.getByDate(date)

    suspend fun cacheArticle(article: ApiFeedArticle, date: LocalDate): FeedArticleEntity? {
        val img = article.originalimage?.toDescriptor() ?: return null
        val imagesEntity = imageDataSource.cacheImagesWrapper(original = img, date = date)
        val extractWrapper =
            ApiFeed.ImageOfTheDay.TextWrapper(text = article.extract, html = article.extractHtml)
        val entity = article.toDbEntity(
            images = imagesEntity,
            titles = textDataSource.cacheTitles(article.titles).first(),
            extract = textDataSource.cacheTexts(extractWrapper).first(),
            isFeatured = true,
            mostRead = null,
            onThisDay = null,
            date = date,
        )
        feedArticleDao.insert(entity)
        return entity
    }
}
