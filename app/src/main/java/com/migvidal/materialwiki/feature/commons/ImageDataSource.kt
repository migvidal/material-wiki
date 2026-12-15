package com.migvidal.materialwiki.feature.commons

import com.migvidal.materialwiki.core.data.network.api.api_service.core.ImageDescriptor
import com.migvidal.materialwiki.core.data.storage.db.ImageEntity
import com.migvidal.materialwiki.core.data.storage.db.daos.ImageDao
import com.migvidal.materialwiki.core.data.storage.files.ImageFilesRepository
import com.migvidal.materialwiki.feature.feed.model.toDbEntity
import kotlinx.datetime.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageDataSource @Inject constructor(
    private val imageRepository: ImageFilesRepository,
    private val imageDao: ImageDao,
) {
    val imagesDirUri = imageRepository.imagesDirUri

    fun getImagesByDate(date: LocalDate) = imageDao.getByDate(date)
    fun getImagesByOwnerArticle(title: String) = imageDao.getByOwnerArticle(title)
    suspend fun deleteImagesWithOwnerArticle() = imageDao.deleteHavingOwnerArticle()
    fun clearFileCache() = imageRepository.deleteAll()
    fun deleteFileFromCache(imageName: String) = imageRepository.deleteFile(imageName)

    suspend fun cacheImages(
        date: LocalDate? = null,
        vararg img: ImageDescriptor,
    ): List<ImageEntity> {
        val namesAndImages = img.associateBy { imageRepository.saveImage(it.url) }
        val entities = namesAndImages.mapNotNull { [name, img] ->
            name ?: return@mapNotNull null
            img.toDbEntity(savedFileName = name, date = date)
        }
        imageDao.insert(*entities.toTypedArray())
        return entities
    }
}