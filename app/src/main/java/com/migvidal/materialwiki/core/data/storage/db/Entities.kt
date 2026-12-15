package com.migvidal.materialwiki.core.data.storage.db

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey
import io.ktor.http.Url
import kotlinx.datetime.LocalDate
import kotlin.time.Instant
import kotlin.uuid.Uuid

sealed interface Dated {
    val date: LocalDate?
}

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
    @PrimaryKey val title:String,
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
            entity = ImageEntity::class,
            parentColumns = ["title"],
            childColumns = ["thumbnailTitle"],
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
    val thumbnailTitle: String?,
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
            parentColumns = ["title"],
            childColumns = ["imageTitle"],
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
    val imageTitle: String?,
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
    val canonicalUrl: Url?,
)

@Entity(
    tableName = "image_file",
    foreignKeys = [
        ForeignKey(
            entity = ImageEntity::class,
            parentColumns = ["title"],
            childColumns = ["thumbnailTitle"],
        )
    ],
)
data class ImageFileEntity(
    @PrimaryKey val title: String,
    val thumbnailTitle: String?,
    val name: String,
    val sizeBytes: Int,
    val uploader: String,
    val uploadDate: Instant,
    val author: String,
    val source: String,
    val permission: String,
) {
    @Entity(
        tableName = "image_description",
        foreignKeys = [
            ForeignKey(
                entity = ImageFileEntity::class,
                parentColumns = ["title"],
                childColumns = ["ownerFileTitle"],
            )
        ],
    )
    data class ImageDescriptionEntity(
        @PrimaryKey val id: Uuid = Uuid.random(),
        val langCode: String,
        val langName: String?,
        val description: String,
        val ownerFileTitle: String,
    )

    @Entity(
        tableName = "image_license",
        foreignKeys = [
            ForeignKey(
                entity = ImageFileEntity::class,
                parentColumns = ["title"],
                childColumns = ["ownerFileTitle"],
            )
        ],
    )
    data class ImageLicenseEntity(
        @PrimaryKey val title: String,
        val ownerFileTitle: String,
    )

    @Entity(
        tableName = "image_version",
        foreignKeys = [
            ForeignKey(
                entity = ImageFileEntity::class,
                parentColumns = ["title"],
                childColumns = ["ownerFileTitle"],
            ),
            ForeignKey(
                entity = ImageEntity::class,
                parentColumns = ["title"],
                childColumns = ["imageTitle"],
            ),
        ],
    )
    data class ImageVersionEntity(
        @PrimaryKey val sha1: String,
        val timestamp: Instant,
        val imageTitle: String,
        val ownerFileTitle: String,
    )
}

