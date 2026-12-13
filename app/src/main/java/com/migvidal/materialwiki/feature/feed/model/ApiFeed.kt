package com.migvidal.materialwiki.feature.feed.model

import android.os.Parcelable
import com.migvidal.materialwiki.core.data.network.api.api_service.core.ApiImage
import com.migvidal.materialwiki.core.data.network.api.api_service.core.ImageDescriptor
import com.migvidal.materialwiki.core.data.network.api.api_service.core.Page
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private const val EXTRACT_HTML_SERIAL_NAME = "extract_html"

@Serializable
data class ApiFeed(
    @SerialName("tfa") val featuredArticle: ApiFeaturedArticle,
    val image: ImageOfTheDay,
    val mostread: MostRead? = null,
    @SerialName("onthisday") val onThisDay: List<OnThisDay>,
) {
    @Serializable
    data class ApiFeaturedArticle(
        override val title: String,
        override val pageid: Int? = null,
        override val titles: Titles,
        override val originalimage: ApiImage? = null,
        override val thumbnail: ApiImage? = null,
        override val description: String? = null,
        override val extract: String,
        @SerialName(EXTRACT_HTML_SERIAL_NAME) override val extractHtml: String? = null,
    ) : ApiFeedArticle

    @Serializable
    data class ImageOfTheDay(
        val title: String,
        val image: ApiImage,
        @SerialName("filepage") val filePage: String? = null,
        val artist: TextWrapper,
        val credit: TextWrapper,
        val description: TextWrapper? = null,
    ) {
        @Serializable
        data class TextWrapper(val text: String, val html: String?)
    }

    @Serializable
    data class MostRead(val date: String, val articles: List<ApiMostReadArticle>) {
        @Serializable
        data class ApiMostReadArticle(
            override val title: String,
            override val pageid: Int? = null,
            override val titles: Titles,
            override val originalimage: ApiImage? = null,
            override val description: String? = null,
            override val extract: String,
            override val thumbnail: ApiImage? = null,
            @SerialName(EXTRACT_HTML_SERIAL_NAME) override val extractHtml: String? = null,
            val views: Int,
            val rank: Int,
        ) : ApiFeedArticle
    }

    @Serializable
    data class OnThisDay(
        val text: String,
        @SerialName("pages") val articles: List<OnThisDayArticle>,
        val year: Int,
    ) {
        @Serializable
        data class OnThisDayArticle(
            override val title: String,
            override val pageid: Int? = null,
            override val titles: Titles,
            override val originalimage: ApiImage? = null,
            override val thumbnail: ApiImage? = null,
            override val description: String? = null,
            override val extract: String,
            @SerialName(EXTRACT_HTML_SERIAL_NAME) override val extractHtml: String? = null,
            val coordinates: Coordinates? = null,
        ) : ApiFeedArticle {
            @Serializable
            data class Coordinates(val lat: Double, val lon: Double)
        }
    }
}


@Serializable
sealed interface ApiFeedArticle : Page {
    val titles: Titles
    val originalimage: ApiImage?
    val thumbnail: ApiImage?
    val description: String?
    val extract: String
    val extractHtml: String?
}

@Serializable
@Parcelize
data class Titles(
    val canonical: String,
    val normalized: String?,
) : Parcelable

fun ApiImage.toDescriptor(ownerArticleTitle: String?): ImageDescriptor? {
    val link = source ?: url ?: return null
    return ImageDescriptor(
        height = height,
        width = width,
        url = link,
        ownerArticleTitle = ownerArticleTitle,
    )
}