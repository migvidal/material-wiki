package com.migvidal.materialwiki.feature.feed.model

import com.migvidal.materialwiki.core.data.network.api.api_service.core.ImageDescriptor
import com.migvidal.materialwiki.core.data.storage.db.DayImageEntity
import com.migvidal.materialwiki.core.data.storage.db.FeedArticleEntity
import com.migvidal.materialwiki.core.data.storage.db.ImageEntity
import com.migvidal.materialwiki.core.data.storage.db.ImagesWrapperEntity
import com.migvidal.materialwiki.core.data.storage.db.TextEntity
import com.migvidal.materialwiki.core.data.storage.db.TitleEntity
import kotlinx.datetime.LocalDate

fun ApiFeedArticle.toDbEntity(
    images: ImagesWrapperEntity,
    titles: TitleEntity,
    extract: TextEntity,
    isFeatured: Boolean,
    date: LocalDate,
    mostRead: FeedArticleEntity.MostReadInfoEntity? = null,
    onThisDay: FeedArticleEntity.OnThisDayInfoEntity? = null,
) = FeedArticleEntity(
    title = title,
    titlesId = titles.id,
    extractId = extract.id,
    imagesId = images.id,
    isFeatured = isFeatured,
    description = description,
    mostReadId = mostRead?.id,
    onThisDayId = onThisDay?.id,
    date = date,
)

fun ApiFeed.ImageOfTheDay.TextWrapper.toDbEntity() = TextEntity(text = text, html = html)

fun Titles.toDbEntity() = TitleEntity(canonical = canonical, display = normalized)

fun ImageDescriptor.toDbEntity(savedFileName: String, date: LocalDate) = ImageEntity(
    fileName = savedFileName,
    width = width,
    height = height,
    date = date,
)

fun ApiFeed.ImageOfTheDay.toDbEntity(
    image: ImageEntity,
    artist: TextEntity,
    credit: TextEntity,
    description: TextEntity? = null,
    date: LocalDate,
) = DayImageEntity(
    imageId = image.id,
    title = title,
    filePage = filePage,
    artistId = artist.id,
    creditId = credit.id,
    descriptionId = description?.id,
    date = date,
)
