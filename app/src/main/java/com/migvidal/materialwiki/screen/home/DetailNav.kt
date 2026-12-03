package com.migvidal.materialwiki.screen.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.migvidal.materialwiki.core.ui.model.IddPageDto
import com.migvidal.materialwiki.core.ui.model.ImageDto
import com.migvidal.materialwiki.core.ui.model.PageNavDto
import com.migvidal.materialwiki.core.ui.model.Selectable
import com.migvidal.materialwiki.core.ui.model.TitledPageDto
import com.migvidal.materialwiki.feature.page.article.ArticleEvent
import com.migvidal.materialwiki.feature.page.article.ArticleState
import com.migvidal.materialwiki.feature.page.article.ArticleUi
import com.migvidal.materialwiki.feature.page.article.ArticleViewModel
import com.migvidal.materialwiki.feature.page.image_details.ImageDetailsUi
import kotlinx.serialization.Serializable

@Serializable
data object PageDestination

@Serializable
data class ImageDestination(val url: String)


@Composable
fun DetailNav(
    navController: NavHostController,
    selectedItem: Selectable,
    scaffoldPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {

    val key = when (selectedItem) {
        is IddPageDto -> selectedItem.pageId.toString()
        is TitledPageDto -> selectedItem.titles.canonical
        is ImageDto -> selectedItem.imageDescriptor.url
    }
    val destination = when (selectedItem) {
        is ImageDto -> ImageDestination(url = key)
        is TitledPageDto -> PageDestination
        is IddPageDto -> PageDestination
    }
    val articleState = run {
        if (selectedItem !is PageNavDto) return@run null
        val articleViewModel = hiltViewModel<ArticleViewModel, ArticleViewModel.Factory>(
            key = key,
            creationCallback = { factory ->
                factory.create(selectedItem)
            }
        )
        articleViewModel.state.collectAsStateWithLifecycle(initialValue = ArticleState()).value
    }

    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = destination,
    ) {
        composable<PageDestination> {
            ArticleUi(
                state = articleState ?: return@composable,
                modifier = Modifier.padding(scaffoldPadding),
            ) { event ->
                when (event) {
                    is ArticleEvent.ImageClicked -> {
                        navController.navigate(route = ImageDestination(event.url))
                    }
                }
            }
        }
        composable<ImageDestination> {
            val args = it.toRoute<ImageDestination>()
            val mainImg = if (selectedItem is ImageDto) {
                selectedItem.imageDescriptor
            } else {
                articleState?.mainImage
            }
            ImageDetailsUi(
                url = args.url,
                mainImg = mainImg,
                scaffoldPadding = scaffoldPadding,
            )
        }
    }

    LaunchedEffect(destination) {
        navController.navigate(destination) {
            popUpTo(id = 0)
        }
    }
}