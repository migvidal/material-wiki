package com.migvidal.materialwiki.screen.home

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.toRoute
import com.migvidal.materialwiki.R
import com.migvidal.materialwiki.core.ui.components.CustomAsyncImage
import com.migvidal.materialwiki.core.ui.model.IddPageDto
import com.migvidal.materialwiki.core.ui.model.ImageDto
import com.migvidal.materialwiki.core.ui.model.PageNavDto
import com.migvidal.materialwiki.core.ui.model.Selectable
import com.migvidal.materialwiki.core.ui.model.TitledPageDto
import com.migvidal.materialwiki.feature.article.ArticleEvent
import com.migvidal.materialwiki.feature.article.ArticleState
import com.migvidal.materialwiki.feature.article.ArticleUi
import com.migvidal.materialwiki.feature.article.ArticleViewModel
import com.migvidal.materialwiki.feature.image_details.ImageDetailsEvent
import com.migvidal.materialwiki.feature.image_details.ImageDetailsUi
import com.migvidal.materialwiki.feature.image_details.ImageDetailsViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import me.saket.telephoto.zoomable.rememberZoomableState
import me.saket.telephoto.zoomable.zoomable

@Serializable
data object NothingDestination

@Serializable
data object PageDestination

@Serializable
data class ImageDestination(val url: String, val title: String)

@Serializable
data class FullScreenImageDestination(val url: String, val width: Int, val height: Int)


@Composable
fun DetailNav(
    navController: NavHostController,
    selectedItem: Selectable?,
    scaffoldPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val key = when (selectedItem) {
        is IddPageDto -> selectedItem.pageId.toString()
        is TitledPageDto -> selectedItem.titles.canonical
        is ImageDto -> selectedItem.image?.fileLocalUri
        null -> null
    }
    val destination = when (selectedItem) {
        is ImageDto -> {
            val img = selectedItem.image
            if (img == null) {
                NothingDestination
            } else {
                ImageDestination(url = img.fileLocalUri, title = img.title)
            }
        }

        is TitledPageDto -> PageDestination
        is IddPageDto -> PageDestination
        null -> NothingDestination
    }

    val articleViewModel = run {
        if (selectedItem !is PageNavDto) return@run null
        hiltViewModel<ArticleViewModel, ArticleViewModel.Factory>(
            key = key,
            creationCallback = { it.create(selectedItem) },
        )
    }
    val articleState =
        articleViewModel?.state?.collectAsStateWithLifecycle(initialValue = null)?.value

    LaunchedEffect(key) {
        navController.popBackStack(route = destination, inclusive = false)
    }

    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = NothingDestination,
    ) {
        composable<NothingDestination> {
            Text(text = stringResource(R.string.nothing_selected))
        }
        composable<PageDestination> {
            ArticleUi(
                state = articleState ?: return@composable,
                modifier = Modifier.padding(scaffoldPadding),
            ) { event ->
                when (event) {
                    is ArticleEvent.ImageClicked -> {
                        navController.navigate(
                            route = ImageDestination(url = event.url, title = event.title)
                        )
                    }

                    ArticleEvent.Refresh -> articleViewModel.download()
                }
            }
        }
        composable<ImageDestination> { backStackEntry ->
            val args = backStackEntry.toRoute<ImageDestination>()
            val mainImg = if (selectedItem is ImageDto) {
                selectedItem.image
            } else {
                articleState?.mainImage
            }

            val viewModel =
                hiltViewModel<ImageDetailsViewModel, ImageDetailsViewModel.Factory>(key = args.url) {
                    it.create(url = args.url, mainImg = mainImg)
                }
            val state =
                viewModel.state(title = args.title).collectAsStateWithLifecycle(null).value
                    ?: return@composable

            ImageDetailsUi(
                state = state,
                scaffoldPadding = scaffoldPadding,
            ) { event ->
                when (event) {
                    is ImageDetailsEvent.ImageClicked -> {
                        val route = with(event.image) {
                            FullScreenImageDestination(
                                url = fileLocalUri,
                                width = width,
                                height = height
                            )
                        }
                        navController.navigate(route)
                    }

                    ImageDetailsEvent.Refresh -> viewModel.download()
                }
            }
        }
        dialog<FullScreenImageDestination>(
            dialogProperties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
            )
        ) {
            val args = it.toRoute<FullScreenImageDestination>()
            val scope = rememberCoroutineScope()
            val state = rememberZoomableState()
            CustomAsyncImage(
                modifier = Modifier
                    .zoomable(state = state, clipToBounds = false)
                    .pointerInput(Unit) {
                        detectTapGestures(onDoubleTap = { offset ->
                            val level = state.zoomFraction
                            scope.launch {
                                if (level == null || level == .0f) {
                                    state.zoomBy(zoomFactor = 10f, centroid = offset)
                                } else {
                                    state.resetZoom()
                                }
                            }
                        })
                    },
                uriOrNull = args.url,
                isDataLoading = false,
                aspectRatio = args.width / args.height.toFloat(),
            )
        }
    }

    LaunchedEffect(destination) {
        navController.navigate(destination) {
            popUpTo(id = 0)
        }
    }
}