package com.migvidal.materialwiki.core.data.network.api.api_service.wikipedia

import androidx.compose.ui.text.intl.Locale
import com.migvidal.materialwiki.core.data.network.api.di.WIKIPEDIA_CLIENT
import com.migvidal.materialwiki.feature.feed.model.ApiFeed
import com.migvidal.materialwiki.feature.article.ApiArticleResponse
import com.migvidal.materialwiki.feature.article.ApiImagePageResponse
import com.migvidal.materialwiki.feature.search.SearchModel
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.appendPathSegments
import io.ktor.util.StringValuesBuilder
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import javax.inject.Inject
import javax.inject.Named

class NetworkWikipediaApi @Inject constructor(@Named(WIKIPEDIA_CLIENT) private val httpClient: HttpClient) :
    WikipediaApi {

    override suspend fun getArticlePageByTitle(title: String): ApiArticleResponse {
        return httpClient.get("") {
            url {
                parameters.apply {
                    appendArticleParams()
                    appendTitlesParam(title)
                    append(name = "titles", value = title)
                }
            }
        }.body()
    }

    override suspend fun getArticlePageById(pageId: Int): ApiArticleResponse {
        return httpClient.get("") {
            url {
                parameters.apply {
                    appendArticleParams()
                    append(name = "pageids", value = pageId.toString())
                }
            }
        }.body()
    }

    override suspend fun getImagePageByTitle(title: String): ApiImagePageResponse {
        return httpClient.get("") {
            url {
                parameters.apply {
                    appendTitlesParam(title)
                    append(name="prop", value="imageinfo")
                    append(name="iiprop", value="url|size|dimensions|thumburls")
                }
            }
        }.body()
    }

    override suspend fun getSearch(term: String): SearchModel {
        return httpClient.get("") {
            url {
                parameters.apply {
                    append(name = "generator", value = "prefixsearch")
                    append(name = "prop", value = "pageimages|pageterms")
                    append(name = "piprop", value = "thumbnail")
                    append(name = "prop", value = "")
                    append(name = "pithumbsize", value = "50")
                    append(name = "pilimit", value = "10")
                    append(name = "redirects", value = "true")
                    append(name = "wbptterms", value = "description")
                    append(name = "gpslimit", value = "20")
                    append(name = "gpsoffset", value = "0")
                    append(name = "gpssearch", value = term)
                }
            }
        }.body<SearchModel>()
    }

    override suspend fun getFeed(forDate: LocalDate): ApiFeed {
        return httpClient.get("https://api.wikimedia.org/feed/v1/wikipedia/en/featured/") {
            url {
                val yyyy = forDate.year.toString()
                val mm = forDate.month.number.paddedLeading()
                val dd = forDate.day.paddedLeading()
                appendPathSegments(yyyy, mm, dd)
            }
        }.body<ApiFeed>()
    }
}

private fun StringValuesBuilder.appendArticleParams() {
    append(name = "prop", value = "info|pageprops|images|imageinfo")
    append(name = "inprop", value = "url")
    append(name = "iiprop", value = "url|size")
}

private fun StringValuesBuilder.appendTitlesParam(title: String) {
    append(name = "titles", value = title)
}

private fun Int.paddedLeading(): String {
    val locale = Locale.current.platformLocale
    return String.format(locale = locale, format = "%02d", this)
}