package com.migvidal.materialwiki.feature.image_details

import com.migvidal.materialwiki.core.data.network.api.api_service.core.ImageDescriptor
import com.migvidal.materialwiki.core.data.network.api.api_service.magnus_tools_wiki_commons.MagnusToolsWikiCommonsApi
import com.migvidal.materialwiki.core.data.storage.db.DbCallbacks
import com.migvidal.materialwiki.core.data.storage.db.ImageEntity
import com.migvidal.materialwiki.core.data.storage.db.ImageFileEntity
import com.migvidal.materialwiki.core.data.storage.db.daos.ImageFileDao
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.core.ui.model.downloadData
import com.migvidal.materialwiki.feature.commons.ImageDataSource
import com.migvidal.materialwiki.feature.image_details.ApiImageDetailsModel.ApiResponse.ApiDescription.ApiLanguage
import com.migvidal.materialwiki.feature.image_details.ApiImageDetailsModel.ApiResponse.ApiFile
import com.migvidal.materialwiki.feature.image_details.ApiImageDetailsModel.ApiResponse.ApiLicenses.ApiLicense
import com.migvidal.materialwiki.feature.image_details.ApiImageDetailsModel.ApiResponse.ApiVersions.ApiVersion
import io.ktor.http.Url
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageDetailsDataSource @Inject constructor(
    private val api: MagnusToolsWikiCommonsApi,
    private val imageDataSource: ImageDataSource,
    private val versionDao: ImageFileDao.ImageVersionDao,
    private val licenseDao: ImageFileDao.ImageLicenseDao,
    private val descriptionDao: ImageFileDao.ImageDescriptionDao,
    private val imageFileDao: ImageFileDao,
    private val databaseCallbacks: DbCallbacks,
) {
    private val _requestStatus = MutableStateFlow<RequestStatus>(RequestStatus.Success)
    val requestStatus = _requestStatus.asStateFlow()

    fun imageDetailsFlow(title: String) = imageFileDao.getByTitle(title)

    suspend fun downloadImageDetails(name: String) {
        downloadData(
            status = _requestStatus,
            fetchBlock = {
                api.getImageInfo(
                    name = name,
                    thumbnailWidth = 120,
                    thumbnailHeight = 120
                )
            },
            cacheBlock = { data ->
                clearCache(name)
                cacheImageDetails(model = data.response)
            },
        )
    }

    suspend fun cacheImageDetails(
        model: ApiImageDetailsModel.ApiResponse,
    ) {
        val thumbEntity = cacheThumbnail(model.file.urls.thumbnail)
        val entity = model.file.toImageFileEntity(
            thumbnailEntity = thumbEntity
        )
        imageFileDao.insert(entity)
        val languages = model.description.language.toTypedArray()
        cacheImageDescriptions(owner = entity, *languages)

        val licenses = model.licenses.license.toTypedArray()
        cacheImageLicenses(owner = entity, *licenses)

        val versions = model.versions.version.toTypedArray()
        cacheImageVersions(owner = entity, *versions)
    }

    private suspend fun cacheThumbnail(
        thumbUrl: Url,
    ): ImageEntity? {
        val thumb = ImageDescriptor(url = thumbUrl.toString(), ownerArticleTitle = null)
        return imageDataSource.cacheImages(date = null, thumb).firstOrNull()
    }

    private suspend fun cacheImageDescriptions(
        owner: ImageFileEntity,
        vararg descLanguages: ApiLanguage,
    ) {
        val entities = descLanguages.map {
            it.toDbEntity(owner)
        }
        descriptionDao.insert(*entities.toTypedArray())
    }

    private suspend fun cacheImageLicenses(owner: ImageFileEntity, vararg apiLicenses: ApiLicense) {
        val entities = apiLicenses.map {
            it.toDbEntity(ownerFileEntity = owner)
        }
        licenseDao.insert(*entities.toTypedArray())
    }

    private suspend fun cacheImageVersions(owner: ImageFileEntity, vararg versions: ApiVersion) {
        val entities = versions.mapNotNull {
            val thumb = ImageDescriptor(
                height = it.thumbheight,
                width = it.thumbwidth,
                url = it.thumburl.toString(),
                ownerArticleTitle = owner.title,
            )
            val entity = imageDataSource.cacheImages(date = null, thumb).firstOrNull()
                ?: return@mapNotNull null
            it.toDbEntity(imageEntity = entity, ownerFileEntity = owner)
        }
        versionDao.insert(*entities.toTypedArray())
    }

    suspend fun clearCache(imageName: String) {
        imageFileDao.deleteAll()
        imageDataSource.deleteFileFromCache(imageName)
    }
}

fun ApiVersion.toDbEntity(
    imageEntity: ImageEntity,
    ownerFileEntity: ImageFileEntity,
) =
    ImageFileEntity.ImageVersionEntity(
        sha1 = sha1,
        timestamp = timestamp,
        imageTitle = imageEntity.title,
        ownerFileTitle = ownerFileEntity.title,
    )

fun ApiLicense.toDbEntity(ownerFileEntity: ImageFileEntity) =
    ImageFileEntity.ImageLicenseEntity(
        title = name,
        ownerFileTitle = ownerFileEntity.title,
    )

fun ApiLanguage.toDbEntity(ownerFileEntity: ImageFileEntity) =
    ImageFileEntity.ImageDescriptionEntity(
        langCode = code,
        langName = name,
        description = value,
        ownerFileTitle = ownerFileEntity.title,
    )

fun ApiFile.toImageFileEntity(thumbnailEntity: ImageEntity?) = ImageFileEntity(
    title = title,
    thumbnailTitle = thumbnailEntity?.title,
    name = name,
    sizeBytes = size,
    uploader = uploader,
    uploadDate = uploadDate,
    author = author,
    source = source,
    permission = permission,
)
