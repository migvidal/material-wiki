package com.migvidal.materialwiki.feature.page.image_details

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.migvidal.materialwiki.R
import com.migvidal.materialwiki.core.network.api.core.ImageDescriptor
import com.migvidal.materialwiki.core.ui.components.CustomAsyncImage
import com.migvidal.materialwiki.core.ui.components.CustomText
import com.migvidal.materialwiki.core.ui.components.HtmlView
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.feature.feed.model.UiImage
import me.saket.telephoto.zoomable.rememberZoomablePeekOverlayState
import me.saket.telephoto.zoomable.zoomablePeekOverlay

@Composable
fun ImageDetailsUi(
    state: ImageDetailState,
    scaffoldPadding: PaddingValues,
    modifier: Modifier = Modifier,
    eventSink: (ImageDetailsEvent) -> Unit,
) {
    val status = state.detailsResponse.status
    PullToRefreshBox(
        modifier = modifier,
        isRefreshing = status is RequestStatus.Loading,
        onRefresh = { eventSink(ImageDetailsEvent.Refresh) },
    ) {
        ImageDetailsBody(
            state = state,
            eventSink = eventSink,
            scaffoldPadding = scaffoldPadding,
        )
    }
}

@Composable
private fun ImageDetailsBody(
    state: ImageDetailState,
    eventSink: (ImageDetailsEvent) -> Unit,
    scaffoldPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val response = state.detailsResponse
    val isLoading = response.status is RequestStatus.Loading

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        val detailsResponse = state.detailsResponse
        val status = detailsResponse.status
        when {
            !state.connected -> Text(text = stringResource(R.string.no_internet))
            status is RequestStatus.Failure -> Text(text = status.message)
        }

        val listState = rememberLazyListState()

        LazyColumn(modifier = Modifier.fillMaxWidth(), state = listState) {
            stickyHeader {
                val image = state.image
                Image(
                    image = image,
                    isLoading = isLoading,
                    listState = listState,
                    scaffoldPadding = scaffoldPadding,
                    onClick = {
                        image?.let { eventSink(ImageDetailsEvent.ImageClicked(it)) }
                    },
                )
            }
            item(contentType = "dummy") {}

            item {
                CustomText(
                    textOrNull = stringResource(R.string.description),
                    isLoading = isLoading,
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            val data = response.data?.response
            item {
                val multiLangDescriptions = data?.description?.language
                val description = multiLangDescriptions?.find { it.code in setOf("default", "en") }
                HtmlView(
                    modifier = Modifier.fillMaxWidth(),
                    htmlOrNull = description?.value,
                    isLoading = isLoading
                )
            }


            val file = data?.file
            fileInfo(file = file, isLoading = isLoading)
        }
    }
}

@Composable
private fun Image(
    image: UiImage?,
    isLoading: Boolean,
    listState: LazyListState,
    scaffoldPadding: PaddingValues,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val maxCornerSize = 100
    val minCornerSize = 0
    val topPadding = scaffoldPadding.calculateTopPadding()

    var width by remember { mutableIntStateOf(0) }

    val density = LocalDensity.current

    val isMinimized = with(density) { width.toDp() } == topPadding

    val ratio by animateFloatAsState(targetValue = if (isMinimized) 1f else 16 / 9f)

    val cornerSize by animateIntAsState(
        targetValue = if (isMinimized) maxCornerSize else minCornerSize
    )
    val shape = RoundedCornerShape(percent = cornerSize)

    val scrollInfo by remember {
        derivedStateOf {
            listState.layoutInfo.visibleItemsInfo.find { it.contentType == "dummy" }
        }
    }

    val offset by animateFloatAsState(targetValue = scrollInfo?.offset?.toFloat() ?: 1f)

    val widthFraction by animateFloatAsState(
        targetValue = (1 - 100 / offset).coerceIn(1 / 100f, 1f)
    )
    val windowHeight = LocalWindowInfo.current.containerDpSize.height

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = windowHeight)
            .background(color = MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.TopCenter,
    ) {
        val screenHeight = LocalWindowInfo.current.containerDpSize.height
        CustomAsyncImage(
            modifier = Modifier
                .sizeIn(minWidth = topPadding, minHeight = topPadding, maxHeight = screenHeight / 2)
                .fillMaxWidth(widthFraction)
                .clip(shape)
                .clickable(onClick = onClick)
                .zoomablePeekOverlay(state = rememberZoomablePeekOverlayState())
                .onSizeChanged {
                    width = it.width
                },
            uriOrNull = image?.fileLocalUri,
            isDataLoading = isLoading,
            aspectRatio = ratio,
        )
    }
}

private fun LazyListScope.fileInfo(
    file: MagnusToolsImageDetailsModel.Response.File?,
    isLoading: Boolean,
) {
    item {
        CustomText(
            textOrNull = stringResource(R.string.file_data),
            isLoading = isLoading,
            style = MaterialTheme.typography.titleLarge,
        )
    }
    val items = if (file == null) {
        buildList {
            repeat(2) {
                add(R.string.empty to "")
            }
        }
    } else {
        with(file) {
            listOf(
                R.string.title to title,
                R.string.name to name,
                R.string.date to date,
                R.string.author to author,
                R.string.source to source,
                R.string.size to " $width x $height",
                R.string.uploaded to " by $uploader in $uploadDate",
            )
        }
    }

    items(items = items) { (titleRes, value) ->
        Row {
            HtmlView(
                htmlOrNull = "<b>${stringResource(titleRes)}</b>",
                isLoading = isLoading,
            )
            Spacer(Modifier.size(8.dp))
            HtmlView(htmlOrNull = value, isLoading = isLoading)
        }
    }
}
