package com.migvidal.materialwiki.screen.home

import android.os.Parcelable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.migvidal.materialwiki.core.ui.model.IddPageDto
import com.migvidal.materialwiki.core.ui.model.ImageDto
import com.migvidal.materialwiki.core.ui.model.NavDto
import com.migvidal.materialwiki.core.ui.model.PageNavDto
import com.migvidal.materialwiki.core.ui.model.Selectable
import com.migvidal.materialwiki.core.ui.model.TitledPageDto
import com.migvidal.materialwiki.feature.page.article.ArticleEvent
import com.migvidal.materialwiki.feature.page.article.ArticleUi
import com.migvidal.materialwiki.feature.page.image_details.ImageDetailsUi
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data object PageDestination

@Serializable
data object ImageDestination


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

    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = destination,
    ) {
        composable<PageDestination> {
            if (selectedItem !is PageNavDto) return@composable
            ArticleUi(pageNavDto = selectedItem) { event ->
                when (event) {
                    is ArticleEvent.ImageClicked -> {}
                }
            }
        }
        composable<ImageDestination> {
            ImageDetailsUi()
        }
    }

    LaunchedEffect(destination) {
        navController.navigate(destination) {
            popUpTo(id = 0)
        }
    }
}