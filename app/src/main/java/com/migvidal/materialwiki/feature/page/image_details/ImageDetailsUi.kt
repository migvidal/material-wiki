package com.migvidal.materialwiki.feature.page.image_details

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.migvidal.materialwiki.R
import com.migvidal.materialwiki.core.network.api.common_model.ImageDescriptor
import com.migvidal.materialwiki.core.ui.components.CustomAsyncImage
import com.migvidal.materialwiki.core.ui.components.CustomText
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.feature.page.image_details.ImageDetailsModel.MetadataPage.ImageInfo.Metadata

@Composable
fun ImageDetailsUi(url: String, mainImg: ImageDescriptor?, modifier: Modifier = Modifier) {
    val viewModel = hiltViewModel<ImageDetailsViewModel, ImageDetailsViewModel.Factory> {
        it.create(url = url, mainImg = mainImg)
    }
    val state = viewModel.state.collectAsStateWithLifecycle(ImageDetailState()).value
    val connected = state.connected
    val status = state.response.status
    when {
        !connected -> Text(text = stringResource(R.string.no_internet))
        status is RequestStatus.Failure -> Text(text = status.message)
        else -> ImageDetailsBody(modifier = modifier, state = state)
    }
}

@Composable
private fun ImageDetailsBody(state: ImageDetailState, modifier: Modifier = Modifier) {
    val scrollState = rememberScrollState()
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        val response = state.response
        val isLoading = response.status is RequestStatus.Loading

        val scrollPosition by remember { derivedStateOf { scrollState.value } }
        val imageHeight by animateIntAsState(
            targetValue = (400 - scrollPosition).coerceIn(100, 300)
        )
        val imageCornerSize by animateIntAsState(targetValue = scrollPosition.coerceIn(0, 100))
        val shape = RoundedCornerShape(imageCornerSize)
        CustomAsyncImage(
            modifier = Modifier
                .height(imageHeight.dp)
                .clip(shape),
            urlOrNull = state.image?.url,
            isDataLoading = isLoading,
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
            CustomText(textOrNull = data?.value?.toString(), isLoading = isLoading)
        }
    }
}