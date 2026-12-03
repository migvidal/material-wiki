package com.migvidal.materialwiki.feature.page.image_details

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.migvidal.materialwiki.R
import com.migvidal.materialwiki.core.network.api.common_model.ImageDescriptor
import com.migvidal.materialwiki.core.ui.components.CustomAsyncImage
import com.migvidal.materialwiki.core.ui.components.CustomText
import com.migvidal.materialwiki.core.ui.components.HtmlView
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.feature.page.image_details.ImageDetailsModel.MetadataPage.ImageInfo.Metadata
import kotlinx.coroutines.launch

@Composable
fun ImageDetailsUi(
    url: String,
    mainImg: ImageDescriptor?,
    scaffoldPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val viewModel = hiltViewModel<ImageDetailsViewModel, ImageDetailsViewModel.Factory> {
        it.create(url = url, mainImg = mainImg)
    }
    val state = viewModel.state.collectAsStateWithLifecycle(ImageDetailState()).value
    val connected = state.connected
    val status = state.response.status
    when {
        !connected -> Text(text = stringResource(R.string.no_internet))
        status is RequestStatus.Failure -> Text(text = status.message)
        else -> ImageDetailsBody(
            modifier = modifier,
            state = state,
            scaffoldPadding = scaffoldPadding,
        )
    }
}

@Composable
private fun ImageDetailsBody(
    state: ImageDetailState,
    scaffoldPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        val response = state.response
        val isLoading = response.status is RequestStatus.Loading

        val scrollPosition by remember { derivedStateOf { scrollState.value } }
        val img = state.image

        val maxCornerSize = 100
        val minCornerSize = 0
        val imgCornerSize by animateIntAsState(
            targetValue = run {
                val size = scrollPosition / 4
                size.coerceIn(minCornerSize, maxCornerSize)
            }
        )
        val shape = RoundedCornerShape(imgCornerSize)
        val imgIsMinimized = imgCornerSize == maxCornerSize
        val imgRatio by animateFloatAsState(targetValue = run {
            if (img == null) return@run 1f
            val variableRatio = img.width / img.height.toFloat() + scrollPosition / 40
            variableRatio
        })
        val topPadding = scaffoldPadding.calculateTopPadding()
        val imgSizeModifier = when {
            imgIsMinimized -> Modifier.size(topPadding)
            else -> Modifier
        }
        val windowHeight = LocalWindowInfo.current.containerDpSize.height

        CustomAsyncImage(
            modifier = Modifier
                .heightIn(max = windowHeight * 2 / 3)
                .then(imgSizeModifier)
                .clip(shape)
                .scrollable(
                    state = scrollState,
                    orientation = Orientation.Vertical,
                    reverseDirection = true,
                )
                .clickable {

                },
            urlOrNull = img?.url,
            isDataLoading = isLoading,
            aspectRatio = if (imgIsMinimized) 1f else imgRatio,
        )
        val metadata =
            response.data?.query?.pages?.firstOrNull()?.imageinfo?.firstOrNull()?.extMetadata
        Details(metadata = metadata, isLoading = isLoading, scrollState = scrollState)
    }
}

@Composable
private fun Details(
    metadata: Map<String, Metadata>?,
    isLoading: Boolean,
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.verticalScroll(state = scrollState)) {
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