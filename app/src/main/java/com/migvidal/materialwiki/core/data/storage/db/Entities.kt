package com.migvidal.materialwiki.core.data.storage.db

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey
import kotlinx.datetime.LocalDate
import kotlin.uuid.Uuid

sealed interface Dated {
    val date: LocalDate?
}

@Entity(
    tableName = "images_wrapper",
    foreignKeys = [
        ForeignKey(
            entity = ImageEntity::class,
            parentColumns = ["id"],
            childColumns = ["originalId"],
        ),
        ForeignKey(
            entity = ImageEntity::class,
            parentColumns = ["id"],
            childColumns = ["thumbnailId"],
        ),
    ],
)
data class ImagesWrapperEntity(
    @PrimaryKey val id: Uuid = Uuid.random(),
    val originalId: Uuid,
    val thumbnailId: Uuid? = null,
    override val date: LocalDate?,
) : Dated

@Entity(
    tableName = "image", foreignKeys = [
        ForeignKey(
            entity = ExtendedArticleEntity::class,
            parentColumns = ["title"],
            childColumns = ["ownerArticleTitle"],
        )
    ]
)
data class ImageEntity(
    @PrimaryKey val id: Uuid = Uuid.random(),
    val fileName: String,
    val width: Int,
    val height: Int,
    val ownerArticleTitle: String?,
    override val date: LocalDate?,
) : Dated

@Entity(tableName = "text")
data class TextEntity(
    @PrimaryKey val id: Uuid = Uuid.random(),
    val text: String,
    val html: String?,
)

@Entity(tableName = "title")
data class TitleEntity(
    @PrimaryKey val id: Uuid = Uuid.random(),
    val canonical: String,
    val display: String?,
)

@Entity(
    tableName = "feed_article", foreignKeys = [
        ForeignKey(
            entity = TitleEntity::class,
            parentColumns = ["id"],
            childColumns = ["titlesId"],
        ),
        ForeignKey(
            entity = ImagesWrapperEntity::class,
            parentColumns = ["id"],
            childColumns = ["imagesWrapperId"],
        ),
        ForeignKey(
            entity = FeedArticleEntity.MostReadInfoEntity::class,
            parentColumns = ["id"],
            childColumns = ["mostReadId"],
        ),
        ForeignKey(
            entity = FeedArticleEntity.OnThisDayInfoEntity::class,
            parentColumns = ["id"],
            childColumns = ["onThisDayId"],
        ),
    ]
)
data class FeedArticleEntity(
    @PrimaryKey val title: String,
    val titlesId: Uuid,
    val extract: String,
    val imagesWrapperId: Uuid?,
    val isFeatured: Boolean,
    val description: String?,
    val mostReadId: Uuid?,
    val onThisDayId: Uuid?,
    override val date: LocalDate,
) : Dated {
    @Entity(tableName = "most_read_info")
    data class MostReadInfoEntity(
        @PrimaryKey val id: Uuid = Uuid.random(),
        val views: Int,
        val rank: Int,
    )

    @Entity(tableName = "on_this_day_info")
    data class OnThisDayInfoEntity(
        @PrimaryKey val id: Uuid = Uuid.random(),
        val latitude: Double?,
        val longitude: Double?,
        val onThisDayText: String,
        val onThisDayYear: Int,
    )
}


@Entity(
    tableName = "day_image", foreignKeys = [
        ForeignKey(
            entity = ImageEntity::class,
            parentColumns = ["id"],
            childColumns = ["imageId"],
        ),
        ForeignKey(
            entity = TextEntity::class,
            parentColumns = ["id"],
            childColumns = ["artistId"],
        ),
        ForeignKey(
            entity = TextEntity::class,
            parentColumns = ["id"],
            childColumns = ["creditId"],
        ),
        ForeignKey(
            entity = TextEntity::class,
            parentColumns = ["id"],
            childColumns = ["descriptionId"],
        ),

    ]
)
data class DayImageEntity(
    @PrimaryKey val title: String,
    val imageId: Uuid?,
    val filePage: String?,
    val artistId: Uuid,
    val creditId: Uuid,
    val descriptionId: Uuid?,
    override val date: LocalDate,
) : Dated

@Entity(tableName = "extended_article")
data class ExtendedArticleEntity(
    @PrimaryKey val title: String,
    val description: String?,
    val wikiBaseItem: String?,
    val canonicalUrl: String?,
)

