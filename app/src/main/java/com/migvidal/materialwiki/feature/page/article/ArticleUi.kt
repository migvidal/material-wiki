package com.migvidal.materialwiki.feature.page.article

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalGridApi
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.GridTrackSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.migvidal.materialwiki.R
import com.migvidal.materialwiki.core.network.api.core.ImageDescriptor
import com.migvidal.materialwiki.core.ui.components.CustomAsyncImage
import com.migvidal.materialwiki.core.ui.components.CustomText
import com.migvidal.materialwiki.core.ui.components.MostReadInfo
import com.migvidal.materialwiki.core.ui.components.parallax
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.feature.feed.model.UiImage

@Composable
fun ArticleUi(
    state: ArticleState,
    modifier: Modifier = Modifier,
    eventSink: (ArticleEvent) -> Unit,
) {
    val status = state.response?.status
    PullToRefreshBox(
        modifier = modifier,
        isRefreshing = status is RequestStatus.Loading,
        onRefresh = { eventSink(ArticleEvent.Refresh) },
    ) {
        Column {
            val connected = state.connected
            when {
                !connected -> Text(text = stringResource(R.string.no_internet))
                status is RequestStatus.Failure -> Text(text = status.message)
            }
            ArticleBody(state = state, eventSink = eventSink)
        }
    }
}

@Composable
private fun ArticleBody(
    state: ArticleState,
    eventSink: (ArticleEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        val response = state.response

        state.mostReadInfo?.let {
            MostReadInfo(mostRead = it, isLoading = false)
        }

        val article = response?.data
        val summary = article?.summary

        CustomText(
            textOrNull = summary,
            isLoading = false,
            fontWeight = FontWeight.Bold,
        )

        val status = response?.status

        ImagesSection(
            isLoading = status is RequestStatus.Loading,
            article = response?.data,
            mainImage = state.mainImage,
            onImageClick = { eventSink(ArticleEvent.ImageClicked(it.fileLocalUri)) },
        )
    }
}

@OptIn(ExperimentalGridApi::class)
@Composable
private fun ImagesSection(
    isLoading: Boolean,
    article: Article?,
    mainImage: UiImage?,
    onImageClick: (UiImage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = modifier.verticalScroll(state = scrollState)
    ) {
        val heroScale by remember {
            derivedStateOf {
                val scale = 200f / scrollState.value
                scale.coerceIn(0.1f..1f)
            }
        }
        Box(
            modifier = Modifier
                .parallax(scrollState = scrollState, rate = 2)
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .scale(scale = heroScale)
                .clip(MaterialTheme.shapes.extraLarge),
            contentAlignment = Alignment.Center,
        ) {
            CustomAsyncImage(
                modifier = Modifier.blur(radius = 20.dp),
                uriOrNull = mainImage?.fileLocalUri,
                isDataLoading = false,
            )
            CustomAsyncImage(
                modifier = Modifier
                    .clickable {
                        mainImage?.let { onImageClick(it) }
                    },
                uriOrNull = mainImage?.fileLocalUri,
                isDataLoading = false,
                contentScale = ContentScale.Fit,
            )
        }

        val images = article?.images
        Grid(
            config = {
                repeat(2) {
                    column(.5f)
                }
                val rowCount = if (images == null) 2 else images.size / 2
                repeat(rowCount) {
                    row(GridTrackSize.Auto)
                }
            },
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            images?.forEach { img ->
                CustomAsyncImage(
                    modifier = Modifier.clickable {
                        //onImageClick(img)
                    },
                    uriOrNull = img.fileLocalUri, isDataLoading = isLoading, aspectRatio = 1f,
                )
            }
        }
    }
}