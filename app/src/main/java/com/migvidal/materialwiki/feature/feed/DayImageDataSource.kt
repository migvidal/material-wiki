package com.migvidal.materialwiki.feature.feed

import com.migvidal.materialwiki.core.data.network.api.api_service.core.toDescriptor
import com.migvidal.materialwiki.core.data.storage.db.DayImageEntity
import com.migvidal.materialwiki.core.data.storage.db.daos.DayImageDao
import com.migvidal.materialwiki.feature.commons.ImageDataSource
import com.migvidal.materialwiki.feature.commons.TextsCacheWriter
import com.migvidal.materialwiki.feature.feed.model.ApiFeed
import com.migvidal.materialwiki.feature.feed.model.toDbEntity
import kotlinx.datetime.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DayImageDataSource @Inject constructor(
    private val textsCacheWriter: TextsCacheWriter,
    private val imageDataSource: ImageDataSource,
    private val dayImageDao: DayImageDao,
) {
    fun getDayImageFlow(date: LocalDate) = dayImageDao.getByDate(date)

    suspend fun cacheDayImage(image: ApiFeed.ImageOfTheDay, date: LocalDate): DayImageEntity? {
        val img = image.image.toDescriptor()
        val description = image.description?.let { textsCacheWriter.cacheTexts(it) }?.first()
        val entity = image.toDbEntity(
            image = imageDataSource.cacheImages(date = date, img).firstOrNull(),
            artist = textsCacheWriter.cacheTexts(image.artist).first(),
            credit = textsCacheWriter.cacheTexts(image.credit).first(),
            description = description,
            date = date,
        )
        dayImageDao.insert(entity)
        return entity
    }

}