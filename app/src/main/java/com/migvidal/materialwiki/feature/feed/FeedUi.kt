package com.migvidal.materialwiki.feature.feed

import androidx.annotation.StringRes
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.migvidal.materialwiki.R
import com.migvidal.materialwiki.core.data.network.ConnectionStatus
import com.migvidal.materialwiki.core.ui.components.CardWithImage
import com.migvidal.materialwiki.core.ui.components.CardWithSmallImage
import com.migvidal.materialwiki.core.ui.components.CustomAsyncImage
import com.migvidal.materialwiki.core.ui.components.CustomAsyncImageDefaults
import com.migvidal.materialwiki.core.ui.components.LazyRowWithTextCard
import com.migvidal.materialwiki.core.ui.components.CustomElevatedCard
import com.migvidal.materialwiki.core.ui.components.CustomPreHeading
import com.migvidal.materialwiki.core.ui.components.CustomText
import com.migvidal.materialwiki.core.ui.components.LoadingDataScaffold
import com.migvidal.materialwiki.core.ui.components.MostReadInfo
import com.migvidal.materialwiki.core.ui.model.ImageDto
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.core.ui.model.RequestStatus.Failure.FailureKind.WhileCaching
import com.migvidal.materialwiki.core.ui.model.RequestStatus.Failure.FailureKind.WhileFetching
import com.migvidal.materialwiki.core.ui.model.TitledPageDto
import com.migvidal.materialwiki.feature.feed.model.UiDayImage
import com.migvidal.materialwiki.feature.feed.model.UiFeedArticle

@Composable
fun FeedUi(
    modifier: Modifier = Modifier,
    state: FeedState,
    eventSink: (FeedEvent) -> Unit,
) {
    LoadingDataScaffold(
        modifier = modifier,
        connectionStatus = state.connectionStatus,
        requestStatus = state.requestStatus,
        onRefresh = { eventSink(FeedEvent.Refresh) },
    ) {
        Text(text = "Last update: ${ state.lastUpdatedAt }")
        Text(text = "Con status: ${ state.connectionStatus }")
        FeedBody(state = state, eventSink = eventSink)
    }
}

@Composable
private fun FeedBody(
    state: FeedState,
    eventSink: (FeedEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val status = state.requestStatus
    val isLoading = status is RequestStatus.Loading
    val feed = state.data
    val selectedItem = state.selectedItem
    LazyColumn(modifier = modifier) {

        val cardPadding = Modifier.padding(vertical = 8.dp)

        customStickyHeader(R.string.today)

        item {
            val img = feed.dayImage
            val isSelected =
                selectedItem is ImageDto && selectedItem.image?.fileLocalUri == img?.image?.fileLocalUri
            ImageOfTheDay(
                modifier = Modifier.then(cardPadding),
                imageModel = img,
                isLoading = isLoading,
                isSelected = isSelected,
                onClick = {
                    img ?: return@ImageOfTheDay
                    val event = FeedEvent.ImageClicked(title = img.title, image = img.image)
                    eventSink(event)
                })
        }
        val articles = feed.articles
        item {
            val featured = articles.find { it.isFeatured }
            val isSelected =
                selectedItem is TitledPageDto && selectedItem.titles.canonical == featured?.titles?.canonical
            Featured(
                modifier = Modifier
                    .then(cardPadding)
                    .padding(horizontal = 16.dp),
                featuredArticle = featured,
                isLoading = isLoading,
                isSelected = isSelected,
                onClick = {
                    val img = featured?.thumbnail ?: return@Featured
                    val event = FeedEvent.ItemClicked(
                        titles = featured.titles,
                        mainImage = img,
                    )
                    eventSink(event)
                })
        }
        item {
            val mostRead = articles.filter { it.mostReadInfo != null }

            MostReadSection(
                modifier = Modifier.then(cardPadding),
                mostRead = mostRead,
                isLoading = isLoading,
                isSelected = { selectedItem is TitledPageDto && selectedItem.titles.canonical == it },
                onItemClicked = { item ->
                    val mostReadInfo = item.mostReadInfo
                    val event = FeedEvent.ItemClicked(
                        titles = item.titles,
                        mainImage = item.thumbnail,
                        mostRead = mostReadInfo,
                    )
                    eventSink(event)
                })
        }
        customStickyHeader(R.string.on_this_day)

        val onThisDay = articles.filter { it.onThisDayInfo != null }
        val onThisDayOrganized = onThisDay.groupBy { it.onThisDayInfo!!.onThisDayYear }.toList()
        items(items = onThisDayOrganized) { (_, articles) ->
            OnThisDayItem(
                modifier = Modifier.then(cardPadding),
                onThisDayArticles = articles,
                isLoading = isLoading,
                isSelected = { selectedItem is TitledPageDto && selectedItem.titles.canonical == it },
                onItemClicked = { item ->
                    val event =
                        FeedEvent.ItemClicked(
                            titles = item.titles,
                            mainImage = item.thumbnail,
                        )
                    eventSink(event)
                },
            )
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                contentAlignment = Alignment.Center,
            ) { Text(text = "You've reached the end!") }
        }
    }
}

private fun LazyListScope.customStickyHeader(@StringRes text: Int) {
    return stickyHeader {
        Surface(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(text),
                style = MaterialTheme.typography.displaySmall,
            )
        }
    }
}

@Composable
private fun ImageOfTheDay(
    imageModel: UiDayImage?,
    isLoading: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CustomElevatedCard(
        modifier = modifier,
        shape = RectangleShape,
        onClick = onClick,
        isSelected = isSelected,
    ) {
        val img = imageModel?.image
        CustomAsyncImage(
            uriOrNull = img?.fileLocalUri,
            isDataLoading = isLoading,
            aspectRatio = img?.run { width / height.toFloat() }
                ?: CustomAsyncImageDefaults.DEFAULT_ASPECT_RATIO,
        )
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)) {
            CustomPreHeading(textOrNull = "Image of the day", isLoading = isLoading)
            CustomText(
                textOrNull = imageModel?.description?.text,
                isLoading = isLoading,
                style = MaterialTheme.typography.titleLarge,
            )
            val attribution = buildString {
                append(imageModel?.artist?.text)
                append(" · ")
                append(imageModel?.credit?.text)
            }
            CustomText(textOrNull = attribution, isLoading = isLoading)
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun Featured(
    featuredArticle: UiFeedArticle?,
    isLoading: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = featuredArticle?.titles?.display
    CardWithImage(
        modifier = modifier,
        isSelected = isSelected,
        image = {
            val img = featuredArticle?.thumbnail
            CustomAsyncImage(
                uriOrNull = img?.fileLocalUri,
                isDataLoading = isLoading,
            )
        },
        onClick = onClick,
    ) {
        CustomPreHeading(textOrNull = "Featured", isLoading = isLoading)
        CustomText(
            textOrNull = title,
            isLoading = isLoading,
            style = MaterialTheme.typography.titleLarge,
        )

        val description = featuredArticle?.description
        CustomText(
            textOrNull = description,
            isLoading = isLoading,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
private fun MostReadSection(
    mostRead: List<UiFeedArticle>,
    isSelected: (title: String?) -> Boolean,
    isLoading: Boolean,
    onItemClicked: (UiFeedArticle) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRowWithTextCard(modifier = modifier, isLoading = isLoading, header = {
        CustomPreHeading(
            textOrNull = "Most read · ${mostRead.firstOrNull()?.date}",
            isLoading = isLoading,
        )
    }, rowItems = mostRead, rowItem = { item ->
        val img = item?.thumbnail
        val titles = item?.titles
        val title = titles?.display

        CardWithImage(
            modifier = Modifier.padding(horizontal = 8.dp),
            isSelected = isSelected(titles?.canonical),
            onClick = {
                item?.let { onItemClicked(it) }
            },
            image = {
                CustomAsyncImage(
                    modifier = Modifier.width(400.dp),
                    uriOrNull = img?.fileLocalUri,
                    isDataLoading = isLoading,
                )
            },
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                mostRead.firstOrNull()?.mostReadInfo?.let {
                    MostReadInfo(mostRead = it, isLoading = isLoading)
                }

                CustomText(
                    textOrNull = title,
                    isLoading = isLoading,
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
    })
}

@Composable
private fun OnThisDayItem(
    onThisDayArticles: List<UiFeedArticle>,
    isLoading: Boolean,
    isSelected: (title: String?) -> Boolean,
    onItemClicked: (UiFeedArticle) -> Unit,
    modifier: Modifier = Modifier,
) {
    val firstItemInfo = onThisDayArticles.firstOrNull()?.onThisDayInfo
    LazyRowWithTextCard(
        modifier = modifier,
        isLoading = isLoading,
        header = {
            Column {
                val onThisDayYear = firstItemInfo?.onThisDayYear
                CustomText(
                    textOrNull = onThisDayYear?.toString(),
                    isLoading = isLoading,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        leadIn = {
            val text = firstItemInfo?.onThisDayText
            CustomText(textOrNull = text, isLoading = isLoading)
        },
        rowItems = onThisDayArticles,
        rowItem = { article ->
            val titles = article?.titles
            CardWithSmallImage(
                modifier = Modifier
                    .padding(horizontal = 8.dp),
                onClick = { article?.let { onItemClicked(it) } },
                isSelected = isSelected(titles?.canonical),
                image = {
                    val thumb = article?.thumbnail
                    CustomAsyncImage(
                        uriOrNull = thumb?.fileLocalUri,
                        isDataLoading = isLoading,
                        contentScale = ContentScale.Crop,
                    )
                }) {
                CustomText(
                    textOrNull = titles?.display,
                    isLoading = isLoading,
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
    )

}
