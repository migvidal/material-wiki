package com.migvidal.materialwiki.feature.feed.model

import com.migvidal.materialwiki.core.network.api.core.ImageDescriptor
import com.migvidal.materialwiki.core.storage.db.DayImageEntity
import com.migvidal.materialwiki.core.storage.db.FeedArticleEntity
import com.migvidal.materialwiki.core.storage.db.ImageEntity
import com.migvidal.materialwiki.core.storage.db.ImagesWrapperEntity
import com.migvidal.materialwiki.core.storage.db.TextEntity
import com.migvidal.materialwiki.core.storage.db.TitleEntity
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

fun ImageDescriptor.toDbEntity(savedFileName: String) = ImageEntity(
    fileName = savedFileName,
    width = width,
    height = height,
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
