package com.migvidal.materialwiki.core.data.data_source

import com.migvidal.materialwiki.core.data.storage.db.DayImageEntity
import com.migvidal.materialwiki.core.data.storage.db.daos.DayImageDao
import com.migvidal.materialwiki.feature.feed.model.ApiFeed
import com.migvidal.materialwiki.feature.feed.model.toDbEntity
import com.migvidal.materialwiki.feature.feed.model.toDescriptor
import kotlinx.datetime.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DayImageDataSource @Inject constructor(
    private val textDataSource: TextDataSource,
    private val imageDataSource: ImageDataSource,
    private val dayImageDao: DayImageDao,
) {
    fun getDayImageFlow(date: LocalDate) = dayImageDao.getByDate(date)

    suspend fun cacheDayImage(image: ApiFeed.ImageOfTheDay, date: LocalDate): DayImageEntity? {
        val img = image.image.toDescriptor() ?: return null
        val description = image.description?.let { textDataSource.cacheTexts(it) }?.first()
        val entity = image.toDbEntity(
            image = imageDataSource.cacheImages(date = date, img).firstOrNull(),
            artist = textDataSource.cacheTexts(image.artist).first(),
            credit = textDataSource.cacheTexts(image.credit).first(),
            description = description,
            date = date,
        )
        dayImageDao.insert(entity)
        return entity
    }

}