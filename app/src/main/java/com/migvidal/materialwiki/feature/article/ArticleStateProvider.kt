package com.migvidal.materialwiki.feature.article

import com.migvidal.materialwiki.core.data.network.ConnectionStatus
import com.migvidal.materialwiki.core.data.network.NetworkManager
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.feature.feed.model.UiImage
import com.migvidal.materialwiki.feature.feed.model.UiMostReadInfo
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ArticleStateProvider @Inject constructor(
    private val articleDataSource: ArticleDataSource,
    private val networkManager: NetworkManager,
) {

    fun getState(title: String, mainImage: UiImage?, mostReadInfo: UiMostReadInfo?) = combine(
        flow = articleDataSource.getArticleFlow(title),
        flow2 = networkManager.status,
        flow3 = articleDataSource.requestStatus,
    ) { article, conStatus, requestStatus ->
        ArticleState(
            title = title,
            data = article,
            connectionStatus = conStatus,
            requestStatus= requestStatus,
            mainImage = mainImage,
            mostReadInfo = mostReadInfo,
        )
    }

    suspend fun downloadByTitle(title: String) = articleDataSource.downloadByTitle(title)
    suspend fun downloadById(id: Int) = articleDataSource.downloadById(id)
}

data class ArticleState(
    val title: String,
    val data: UiArticle?,
    val connectionStatus: ConnectionStatus,
    val requestStatus: RequestStatus,
    val mainImage: UiImage?,
    val mostReadInfo: UiMostReadInfo?,
)