package com.migvidal.materialwiki.feature.page.image_details

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.migvidal.materialwiki.R
import com.migvidal.materialwiki.core.network.api.common_model.ImageDescriptor
import com.migvidal.materialwiki.core.ui.components.CustomAsyncImage
import com.migvidal.materialwiki.core.ui.components.CustomText
import com.migvidal.materialwiki.core.ui.components.HtmlView
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.feature.page.article.ArticleEvent
import com.migvidal.materialwiki.feature.page.image_details.ImageDetailsModel.MetadataPage.ImageInfo.Metadata
import me.saket.telephoto.zoomable.rememberZoomablePeekOverlayState
import me.saket.telephoto.zoomable.zoomablePeekOverlay

@Composable
fun ImageDetailsUi(
    state: ImageDetailState,
    scaffoldPadding: PaddingValues,
    modifier: Modifier = Modifier,
    eventSink: (ImageDetailsEvent) -> Unit,
) {
    val connected = state.connected
    val status = state.response.status
    PullToRefreshBox(
        modifier = modifier,
        isRefreshing = status is RequestStatus.Loading,
        onRefresh = { eventSink(ImageDetailsEvent.Refresh) },
    ) {
        Column(modifier) {
            when {
                !connected -> Text(text = stringResource(R.string.no_internet))
                status is RequestStatus.Failure -> Text(text = status.message)
            }
            ImageDetailsBody(
                state = state,
                eventSink = eventSink,
                scaffoldPadding = scaffoldPadding,
            )
        }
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
    val response = state.response
    val isLoading = response.status is RequestStatus.Loading

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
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

        val metadata =
            response.data?.query?.pages?.firstOrNull()?.imageinfo?.firstOrNull()?.extMetadata

        Column(modifier = modifier.verticalScroll(state = scrollState)) {
            CustomText(
                textOrNull = "URL",
                isLoading = isLoading,
                style = MaterialTheme.typography.titleMedium
            )
            CustomText(
                textOrNull = image?.url,
                isLoading = isLoading,
            )
            Details(
                metadata = metadata,
                isLoading = isLoading
            )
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
            val size = scrollPosition / 4
            size.coerceIn(minCornerSize, maxCornerSize)
        }
    )
    val shape = RoundedCornerShape(cornerSize)
    val isMinimized = cornerSize == maxCornerSize
    val ratio by animateFloatAsState(targetValue = run {
        if (image == null) return@run 1f
        val variableRatio = image.width / image.height.toFloat() + scrollPosition / 40
        variableRatio
    })
    val topPadding = scaffoldPadding.calculateTopPadding()
    val sizeModifier = when {
        isMinimized -> Modifier.size(topPadding)
        else -> Modifier
    }
    val windowHeight = LocalWindowInfo.current.containerDpSize.height

    CustomAsyncImage(
        modifier = modifier
            .heightIn(max = windowHeight * 2 / 3)
            .then(sizeModifier)
            .clip(shape)
            .scrollable(
                state = scrollState,
                orientation = Orientation.Vertical,
                reverseDirection = true,
            )
            .clickable(onClick = onClick)
            .zoomablePeekOverlay(state = rememberZoomablePeekOverlayState()),
        urlOrNull = image?.url,
        isDataLoading = isLoading,
        aspectRatio = if (isMinimized) 1f else ratio,
    )
}

@Composable
private fun Details(
    metadata: Map<String, Metadata>?,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        val map = metadata ?: mapOf<String?, Metadata?>(null to null)
        map.forEach { (index, data) ->
            CustomText(
                textOrNull = index,
                isLoading = isLoading,
                style = MaterialTheme.typography.titleMedium
            )
            HtmlView(htmlOrNull = data?.value?.toString(), isLoading = isLoading)
        }
    }
}