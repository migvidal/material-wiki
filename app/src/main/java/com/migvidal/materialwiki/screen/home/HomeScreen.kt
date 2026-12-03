package com.migvidal.materialwiki.screen.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.NavigableListDetailPaneScaffold
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.migvidal.materialwiki.R
import com.migvidal.materialwiki.core.ui.components.CustomTopAppBar
import com.migvidal.materialwiki.core.ui.model.IddPageDto
import com.migvidal.materialwiki.core.ui.model.ImageDto
import com.migvidal.materialwiki.core.ui.model.NavDto
import com.migvidal.materialwiki.core.ui.model.TitledPageDto
import com.migvidal.materialwiki.feature.feed.FeedEvent
import com.migvidal.materialwiki.feature.feed.FeedUi
import com.migvidal.materialwiki.feature.feed.FeedViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val navigator = rememberListDetailPaneScaffoldNavigator<NavDto>()
    val scope = rememberCoroutineScope()
    val feedViewModel: FeedViewModel = hiltViewModel()
    val feedState = feedViewModel.feedState.collectAsStateWithLifecycle(null).value
    NavigableListDetailPaneScaffold(modifier = modifier, navigator = navigator, listPane = {
        AnimatedPane {
            FeedUi(state = feedState ?: return@AnimatedPane) { event ->
                when (event) {
                    is FeedEvent.ClickEvent -> {
                        val navDto = when (event) {
                            is FeedEvent.ImageClicked -> {
                                ImageDto(title = event.title, imageDescriptor = event.image)
                            }

                            is FeedEvent.ItemClicked -> {
                                TitledPageDto(
                                    mainImage = event.mainImage,
                                    mostReadInfo = event.mostRead,
                                    titles = event.titles,
                                )
                            }
                        }
                        feedViewModel.selectItem(navDto)
                        scope.launch {
                            navigator.navigateTo(
                                pane = ListDetailPaneScaffoldRole.Detail,
                                contentKey = navDto,
                            )
                        }
                    }

                    FeedEvent.Refresh -> feedViewModel.fetchFeed()
                }
            }
        }
    }, detailPane = {
        val key = navigator.currentDestination?.contentKey
        val detailNavController = rememberNavController()
        var canPop by rememberSaveable { mutableStateOf(false) }

        LaunchedEffect(key1 = detailNavController) {
            detailNavController.addOnDestinationChangedListener { controller, _, _ ->
                canPop = controller.previousBackStackEntry != null
            }
        }

        Scaffold(topBar = tb@{
            if (key == null) return@tb
            val title = when (key) {
                is ImageDto -> ""
                is IddPageDto -> stringResource(R.string.article)
                is TitledPageDto -> key.titles.normalized
            }

            val canGoBack = navigator.canNavigateBack() || canPop
            CustomTopAppBar(
                title = if (canPop) "" else title,
                canGoBack = canGoBack,
                onGoBack = {
                    scope.launch {
                        val navigationConsumed = detailNavController.navigateUp()
                        if (!navigationConsumed) navigator.navigateBack()
                    }
                },
            )
        }) { innerPadding ->
            AnimatedPane {
                if (key == null) {
                    Text(text = stringResource(R.string.nothing_selected))
                    return@AnimatedPane
                }

                DetailNav(
                    navController = detailNavController,
                    selectedItem = feedState?.selectedItem ?: return@AnimatedPane,
                    scaffoldPadding = innerPadding,
                )
            }
        }

    })
}