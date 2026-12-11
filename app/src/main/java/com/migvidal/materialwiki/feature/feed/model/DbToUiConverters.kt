package com.migvidal.materialwiki.feature.feed.model

import com.migvidal.materialwiki.core.data.storage.db.FeedArticleEntity
import com.migvidal.materialwiki.core.data.storage.db.ImageEntity
import com.migvidal.materialwiki.core.data.storage.db.TextEntity
import com.migvidal.materialwiki.core.data.storage.db.TitleEntity
import com.migvidal.materialwiki.core.data.storage.db.daos.DayImageTuple
import com.migvidal.materialwiki.core.data.storage.db.daos.FeedArticleTuple
import com.migvidal.materialwiki.core.data.storage.db.daos.ImagesWrapperTuple
import java.net.URI


fun TextEntity.toUiModel() = UiText(
    text = text,
    html = html,
)

fun TitleEntity.toUiModel() = UiTitles(
    canonical = canonical,
    display = display,
)

fun ImageEntity.toUiModel(imagesDirUri: URI) = UiImage(
    width = width,
    height = height,
    fileLocalUri = "$imagesDirUri/$fileName",
)

fun ImagesWrapperTuple.toUiModel(imagesDirUri: URI) = UiImages(
    original = original.toUiModel(imagesDirUri),
    thumbnail = thumbnail?.toUiModel(imagesDirUri),
)

fun DayImageTuple.toUiModel(imagesDirUri: URI) = UiDayImage(
    date = dayImage.date,
    title = dayImage.title,
    image = image?.toUiModel(imagesDirUri),
    filePage = dayImage.filePage,
    artist = artist.toUiModel(),
    credit = credit.toUiModel(),
    description = description?.toUiModel(),
)

fun FeedArticleEntity.MostReadInfoEntity.toUiModel() = UiMostReadInfo(
    views = views,
    rank = rank,
)

fun FeedArticleEntity.OnThisDayInfoEntity.toUiModel(): UiOnThisDayInfo {
    val coordinates = run {
        UiCoordinates(
            latitude = latitude ?: return@run null,
            longitude = longitude ?: return@run null,
        )
    }
    return UiOnThisDayInfo(
        coordinates = coordinates,
        onThisDayText = onThisDayText,
        onThisDayYear = onThisDayYear,
    )
}

fun FeedArticleTuple.toUiModel(articleImages: ImagesWrapperTuple, imagesDirUri: URI) = UiFeedArticle(
    date = article.date,
    titles = titles.toUiModel(),
    images = articleImages.toUiModel(imagesDirUri),
    description = article.description,
    extract = UiText(text = article.extract, html = null),
    isFeatured = article.isFeatured,
    mostReadInfo = mostReadInfo?.toUiModel(),
    onThisDayInfo = onThisDayInfo?.toUiModel(),
)