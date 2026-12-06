package com.migvidal.materialwiki.feature.page.image_details

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.migvidal.materialwiki.R
import com.migvidal.materialwiki.core.network.api.core.ImageDescriptor
import com.migvidal.materialwiki.core.ui.components.CustomAsyncImage
import com.migvidal.materialwiki.core.ui.components.CustomText
import com.migvidal.materialwiki.core.ui.components.HtmlView
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import me.saket.telephoto.zoomable.rememberZoomablePeekOverlayState
import me.saket.telephoto.zoomable.zoomablePeekOverlay
import kotlin.collections.mapOf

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
    val scrollState = rememberScrollState()
    val response = state.detailsResponse
    val isLoading = response.status is RequestStatus.Loading

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        val detailsResponse = state.detailsResponse
        val status = detailsResponse.status
        when {
            !state.connected -> Text(text = stringResource(R.string.no_internet))
            status is RequestStatus.Failure -> Text(text = status.message)
        }

        Column(modifier = modifier.verticalScroll(state = scrollState)) {
            val image = state.image
            Image(
                image = image,
                isLoading = isLoading,
                scrollState = scrollState,
                scaffoldPadding = scaffoldPadding,
                onClick = {
                    image?.let { eventSink(ImageDetailsEvent.ImageClicked(it)) }
                }
            )
            CustomText(
                textOrNull = stringResource(R.string.description),
                isLoading = isLoading,
                style = MaterialTheme.typography.titleLarge,
            )
            val data = response.data?.response
            val multiLangDescriptions = data?.description?.language
            val description = multiLangDescriptions?.find { it.code in setOf("default", "en") }
            HtmlView(
                modifier = Modifier.fillMaxWidth(),
                htmlOrNull = description?.value,
                isLoading = isLoading
            )
            val file = data?.file

            FileInfo(file = file, isLoading = isLoading)
        }
    }
}

@Composable
private fun Image(
    image: ImageDescriptor?,
    isLoading: Boolean,
    scrollState: ScrollState,
    scaffoldPadding: PaddingValues,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollPosition by remember { derivedStateOf { scrollState.value } }

    val maxCornerSize = 100
    val minCornerSize = 0
    val cornerSize by animateIntAsState(
        targetValue = run {
            val size = scrollPosition / 2
            size.coerceIn(minCornerSize, maxCornerSize)
        }
    )
    val shape = RoundedCornerShape(percent = cornerSize)
    val topPadding = scaffoldPadding.calculateTopPadding()
    val isMinimized = cornerSize == maxCornerSize
    val ratio by animateFloatAsState(targetValue = run {
        if (image == null) return@run 1f
        image.width / image.height.toFloat()
    })
    val windowHeight = LocalWindowInfo.current.containerDpSize.height
    val heightFraction by animateFloatAsState(targetValue = run {
        val fraction = 1f - cornerSize / 100f
        fraction.coerceIn(0f, 1f)
    })

    CustomAsyncImage(
        modifier = modifier
            .heightIn(min = topPadding, max = windowHeight * 2 / 3)
            .clip(shape)
            .clickable(onClick = onClick)
            .zoomablePeekOverlay(state = rememberZoomablePeekOverlayState()),
        urlOrNull = image?.url,
        isDataLoading = isLoading,
        aspectRatio = if (isMinimized) 1f else ratio,
    )
}

@Composable
private fun FileInfo(
    file: MagnusToolsImageDetailsModel.Response.File?,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        CustomText(
            textOrNull = stringResource(R.string.file_data),
            isLoading = isLoading,
            style = MaterialTheme.typography.titleLarge,
        )
        val items = if (file == null) {
            buildMap {
                repeat(2) {
                    put(key = R.string.empty, value = "")
                }
            }
        } else {
            with(file) {
                mapOf(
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
        items.forEach { (titleRes, value) ->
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

}
