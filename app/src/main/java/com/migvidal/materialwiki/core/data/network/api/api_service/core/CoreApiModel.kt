package com.migvidal.materialwiki.core.data.network.api.api_service.core
import android.os.Parcelable
import com.migvidal.materialwiki.core.getImageNameFromUrl
import io.ktor.http.Url
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

interface Page {
    val title: String
    val pageid: Int?
}

@Serializable
data class Query<out T : Page>(
    val normalized: List<Normalized> = emptyList(),
    val pages: List<T> = emptyList(),
) {
    @Serializable
    data class Normalized(
        val fromencoded: Boolean? = null,
        val from: String? = null,
        val to: String? = null,
    )
}

sealed interface Sizeable{
    val height: Int
    val width: Int
}

@Serializable
data class SourcedApiImage(
    override val height: Int,
    override val width: Int,
    val source: Url,
) : Sizeable

@Serializable
data class UrlApiImage(
    override val height: Int,
    override val width: Int,
    val url: Url,
) : Sizeable

@Serializable
@Parcelize
data class ImageDescriptor(
    val url: Url,
    val ownerArticleTitle: String?,
    override val height: Int = AUTOMATIC,
    override val width: Int = AUTOMATIC,
    val title: String = getImageNameFromUrl(url),
): Sizeable, Parcelable {
    companion object {
        const val AUTOMATIC = -1
    }
}

fun SourcedApiImage.toDescriptor() = ImageDescriptor(
    height = height,
    width = width,
    url = source,
    ownerArticleTitle = null,
)

fun UrlApiImage.toDescriptor(ownerArticleTitle: String) = ImageDescriptor(
    height = height,
    width = width,
    url = url,
    ownerArticleTitle = ownerArticleTitle,
)
