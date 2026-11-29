package com.migvidal.materialwiki.core.ui.components

import android.util.Log
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import coil3.network.NetworkHeaders
import coil3.network.httpHeaders
import coil3.request.ImageRequest
import com.migvidal.materialwiki.R
import com.migvidal.materialwiki.core.USER_AGENT_KEY
import com.migvidal.materialwiki.core.getUserAgent
import com.migvidal.materialwiki.core.ui.model.RequestStatus

private const val DEFAULT_IMAGE_ASPECT_RATIO = 3 / 2f

@Composable
fun CustomAsyncImage(
    urlOrNull: String?,
    isDataLoading: Boolean,
    modifier: Modifier = Modifier,
    aspectRatio: Float? = null,
    contentScale: ContentScale = ContentScale.Crop,
) {
    var imageStatus by remember { mutableStateOf<RequestStatus>(RequestStatus.Loading) }
    val boxModifier = if (urlOrNull == null && isDataLoading) {
        Modifier
            .aspectRatio(DEFAULT_IMAGE_ASPECT_RATIO)
            .shimmer()
    } else {
        when (imageStatus) {
            is RequestStatus.Failure -> {
                Modifier
            }

            RequestStatus.Success -> {
                Modifier.aspectRatio(aspectRatio ?: DEFAULT_IMAGE_ASPECT_RATIO)
            }

            RequestStatus.Loading -> {
                Modifier
                    .aspectRatio(DEFAULT_IMAGE_ASPECT_RATIO)
                    .shimmer()
            }
        }
    }

    val context = LocalContext.current
    val headers = NetworkHeaders.Builder().add(USER_AGENT_KEY, getUserAgent(context)).build()

    val isVisible = imageStatus !is RequestStatus.Failure && urlOrNull != null

    Box(
        modifier = modifier
            .then(boxModifier)
            .animateContentSize()
    ) {
        if (isVisible) {
            val request = ImageRequest.Builder(context)
                .data(urlOrNull)
                .httpHeaders(headers)
                .build()
            AsyncImage(
                modifier = Modifier
                    .fillMaxWidth(),
                model = request,
                contentScale = contentScale,
                contentDescription = null,
                onLoading = { imageStatus = RequestStatus.Loading },
                onSuccess = { imageStatus = RequestStatus.Success },
                onError = {
                    val t = it.result.throwable
                    Log.e("Image", "Req: ${it.result.request.data}", t)
                    imageStatus = RequestStatus.Failure()
                },
            )
        } else {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(DEFAULT_IMAGE_ASPECT_RATIO),
                color = MaterialTheme.colorScheme.error,
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.sharp_broken_image_24),
                        contentDescription = "No image found",
                        tint = MaterialTheme.colorScheme.onError,
                    )
                }
            }
        }
    }
}