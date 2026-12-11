package com.migvidal.materialwiki.core.data.data_source

import com.migvidal.materialwiki.core.data.network.api.api_service.core.ImageDescriptor
import com.migvidal.materialwiki.core.data.storage.db.ImageEntity
import com.migvidal.materialwiki.core.data.storage.db.ImagesWrapperEntity
import com.migvidal.materialwiki.core.data.storage.db.daos.ImageDao
import com.migvidal.materialwiki.core.data.storage.db.daos.ImagesWrapperDao
import com.migvidal.materialwiki.core.data.storage.files.ImageFilesRepository
import com.migvidal.materialwiki.feature.feed.model.toDbEntity
import kotlinx.datetime.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.uuid.Uuid

@Singleton
class ImageDataSource @Inject constructor(
    private val imageRepository: ImageFilesRepository,
    private val imageDao: ImageDao,
    private val imagesWrapperDao: ImagesWrapperDao,
) {
    val imagesDirUri = imageRepository.imagesDirUri

    fun getImagesFlow(date: LocalDate) = imageDao.getByDate(date)

    suspend fun getImageWrapper(id: Uuid) = imagesWrapperDao.getById(id)

    fun getImageWrappers(date: LocalDate) = imagesWrapperDao.getByDate(date)
    fun clearFileCache() = imageRepository.deleteAll()

    suspend fun cacheImages(date: LocalDate, vararg img: ImageDescriptor): List<ImageEntity> {
        val namesAndImages = img.associateBy { imageRepository.saveImage(it.url) }
        val entities = namesAndImages.mapNotNull { (name, img) ->
            name ?: return@mapNotNull null
            img.toDbEntity(savedFileName = name, date = date)
        }
        imageDao.insert(*entities.toTypedArray())
        return entities
    }

    suspend fun cacheImagesWrapper(
        date: LocalDate,
        original: ImageDescriptor,
        thumbnail: ImageDescriptor? = null,
    ): ImagesWrapperEntity? {
        val entity = if (thumbnail == null) {
            val originalEntity = cacheImages(date = date, original).firstOrNull() ?: return null
            ImagesWrapperEntity(originalId = originalEntity.id, thumbnailId = null, date = date)
        } else {
            val entities = cacheImages(date = date, original, thumbnail)
            val originalEntity = entities.firstOrNull() ?: return null
            val thumbEntity = entities.lastOrNull()
            ImagesWrapperEntity(
                originalId = originalEntity.id,
                thumbnailId = thumbEntity?.id,
                date = date,
            )
        }
        imagesWrapperDao.insert(entity)
        return entity
    }
}