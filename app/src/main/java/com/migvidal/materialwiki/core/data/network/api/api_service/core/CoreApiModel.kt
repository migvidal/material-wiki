package com.migvidal.materialwiki.core.data.network.api.api_service.core
import android.os.Parcelable
import com.migvidal.materialwiki.core.getImageNameFromUrl
import com.migvidal.materialwiki.feature.article.ApiArticleResponse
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
data class ApiImage(
    override val height: Int,
    override val width: Int,
    val source: String? = null,
    val url: String? = null,
) : Sizeable

@Serializable
@Parcelize
data class ImageDescriptor(
    val url: String,
    val ownerArticleTitle: String?,
    override val height: Int = AUTOMATIC,
    override val width: Int = AUTOMATIC,
    val title: String = getImageNameFromUrl(url),
): Sizeable, Parcelable {
    companion object {
        const val AUTOMATIC = -1
    }
}
