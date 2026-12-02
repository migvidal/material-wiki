package com.migvidal.materialwiki.screen.home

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
    modifier: Modifier = Modifier,
    navController: NavHostController,
    selectedItem: Selectable,
) {
    val destination = when (selectedItem) {
        is ImageDto -> ImageDestination
        is TitledPageDto -> PageDestination
        is IddPageDto -> PageDestination
    }

    if (selectedItem !is PageNavDto) return
    val key = when (selectedItem) {
        is IddPageDto -> selectedItem.pageId.toString()
        is TitledPageDto -> selectedItem.titles.canonical
    }
    val articleViewModel = hiltViewModel<ArticleViewModel, ArticleViewModel.Factory>(
        key = key,
        creationCallback = { factory ->
            factory.create(selectedItem)
        }
    )
    val articleState = articleViewModel.state.collectAsStateWithLifecycle(initialValue = ArticleState()).value

    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = destination,
    ) {
        composable<PageDestination> {
            ArticleUi(state = articleState) { event ->
                when (event) {
                    is ArticleEvent.ImageClicked -> {
                        navController.navigate(route = ImageDestination(event.url))
                    }
                }
            }
        }
        composable<ImageDestination> {
            val args = it.toRoute<ImageDestination>()
            ImageDetailsUi(url = args.url, mainImg = articleState.mainImage)
        }
    }

    LaunchedEffect(destination) {
        navController.navigate(destination) {
            popUpTo(id = 0)
        }
    }
}