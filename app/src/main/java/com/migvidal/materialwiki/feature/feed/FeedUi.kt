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
import com.migvidal.materialwiki.core.ui.components.CardWithImage
import com.migvidal.materialwiki.core.ui.components.CardWithSmallImage
import com.migvidal.materialwiki.core.ui.components.CustomAsyncImage
import com.migvidal.materialwiki.core.ui.components.CustomAsyncImageDefaults
import com.migvidal.materialwiki.core.ui.components.LazyRowWithTextCard
import com.migvidal.materialwiki.core.ui.components.CustomElevatedCard
import com.migvidal.materialwiki.core.ui.components.CustomPreHeading
import com.migvidal.materialwiki.core.ui.components.CustomText
import com.migvidal.materialwiki.core.ui.components.MostRead
import com.migvidal.materialwiki.core.ui.components.MostReadInfo
import com.migvidal.materialwiki.core.ui.model.ImageDto
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.core.ui.model.TitledPageDto

@Composable
fun FeedUi(
    modifier: Modifier = Modifier,
    state: FeedState,
    eventSink: (FeedEvent) -> Unit,
) {
    val status = state.response.status
    PullToRefreshBox(
        isRefreshing = status is RequestStatus.Loading,
        onRefresh = { eventSink(FeedEvent.Refresh) },
    ) {
        Column(modifier = modifier) {
            val connected = state.connected
            when {
                !connected -> Text(stringResource(R.string.no_internet))
                status is RequestStatus.Failure -> Text(text = status.message)
                else -> FeedBody(state = state, eventSink = eventSink)
            }
        }
    }
}

@Composable
private fun FeedBody(
    state: FeedState,
    eventSink: (FeedEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val response = state.response
    val status = response.status
    val isLoading = status is RequestStatus.Loading
    val feed = response.data
    val selectedItem = state.selectedItem
    LazyColumn(modifier = modifier) {

        val cardPadding = Modifier.padding(vertical = 8.dp)

        customStickyHeader(R.string.today)

        item {
            val img = feed?.image
            val isSelected =
                selectedItem is ImageDto && selectedItem.imageDescriptor.url == img?.image?.url
            ImageOfTheDay(
                modifier = Modifier.then(cardPadding),
                imageModel = img,
                isLoading = isLoading,
                isSelected = isSelected,
                onClick = {
                    img ?: return@ImageOfTheDay
                    val imgDescriptor = img.image.toDescriptor() ?: return@ImageOfTheDay
                    val event = FeedEvent.ImageClicked(title = img.title, image = imgDescriptor)
                    eventSink(event)
                })
        }
        item {
            val featured = feed?.featuredArticle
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
                    val img = featured?.originalimage ?: return@Featured
                    val imgDescriptor = img.toDescriptor()
                    val event = FeedEvent.ItemClicked(
                        titles = featured.titles,
                        mainImage = imgDescriptor,
                    )
                    eventSink(event)
                })
        }
        item {
            val mostRead = feed?.mostread

            MostReadSection(
                modifier = Modifier.then(cardPadding),
                mostRead = mostRead,
                isLoading = isLoading,
                isSelected = { selectedItem is TitledPageDto && selectedItem.titles.canonical == it },
                onItemClicked = { item ->
                    val imgDescriptor = item.originalimage?.toDescriptor() ?: return@MostReadSection
                    val mostReadInfo = MostRead(rank = item.rank, views = item.views)
                    val event = FeedEvent.ItemClicked(
                        titles = item.titles,
                        mainImage = imgDescriptor,
                        mostRead = mostReadInfo,
                    )
                    eventSink(event)
                })
        }
        customStickyHeader(R.string.on_this_day)

        val onThisDay = feed?.onThisDay
        items(count = onThisDay?.size ?: 3) { index ->
            val item = onThisDay?.get(index)
            OnThisDayItem(
                modifier = Modifier.then(cardPadding),
                onThisDay = item,
                isLoading = isLoading,
                isSelected = { selectedItem is TitledPageDto && selectedItem.titles.canonical == it },
                onItemClicked = { item ->
                    val imgDescriptor = item.originalimage?.toDescriptor() ?: return@OnThisDayItem
                    val event =
                        FeedEvent.ItemClicked(titles = item.titles, mainImage = imgDescriptor)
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
    imageModel: FeedModel.ImageOfTheDay?,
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
        val url = img?.run { url ?: source }
        CustomAsyncImage(
            urlOrNull = url,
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
    featuredArticle: FeedModel.FeaturedArticle?,
    isLoading: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = featuredArticle?.titles?.normalized
    CardWithImage(
        modifier = modifier,
        isSelected = isSelected,
        image = {
            val img = featuredArticle?.originalimage
            CustomAsyncImage(
                urlOrNull = img?.source,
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
    mostRead: FeedModel.MostRead?,
    isSelected: (title: String?) -> Boolean,
    isLoading: Boolean,
    onItemClicked: (FeedModel.MostRead.MostReadArticle) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRowWithTextCard(modifier = modifier, isLoading = isLoading, header = {
        CustomPreHeading(
            textOrNull = "Most read · ${mostRead?.date}",
            isLoading = isLoading,
        )
    }, rowItems = mostRead?.articles ?: emptyList(), rowItem = { item ->
        val img = item?.originalimage
        val titles = item?.titles
        val title = titles?.normalized

        CardWithImage(
            modifier = Modifier.padding(horizontal = 8.dp),
            isSelected = isSelected(titles?.canonical),
            onClick = {
                item?.let { onItemClicked(it) }
            },
            image = {
                CustomAsyncImage(
                    modifier = Modifier.width(400.dp),
                    urlOrNull = img?.source,
                    isDataLoading = isLoading,
                )
            },
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                val mostRead = item?.run { MostRead(rank, views) }

                mostRead?.let { MostReadInfo(mostRead = it, isLoading = isLoading) }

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
    onThisDay: FeedModel.OnThisDay?,
    isLoading: Boolean,
    isSelected: (title: String?) -> Boolean,
    onItemClicked: (FeedModel.OnThisDay.OnThisDayPage) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRowWithTextCard(
        modifier = modifier,
        isLoading = isLoading,
        header = {
            Column {
                CustomText(
                    textOrNull = onThisDay?.year?.toString(),
                    isLoading = isLoading,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        leadIn = {
            CustomText(textOrNull = onThisDay?.text, isLoading = isLoading)
        },
        rowItems = onThisDay?.pages ?: emptyList(),
        rowItem = { page ->
            val titles = page?.titles
            CardWithSmallImage(
                modifier = Modifier
                    .padding(horizontal = 8.dp),
                onClick = { page?.let { onItemClicked(it) } },
                isSelected = isSelected(titles?.canonical),
                image = {
                    val thumb = page?.thumbnail
                    CustomAsyncImage(
                        urlOrNull = thumb?.source,
                        isDataLoading = isLoading,
                        contentScale = ContentScale.Crop,
                    )
                }) {
                CustomText(
                    textOrNull = titles?.normalized,
                    isLoading = isLoading,
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
    )

}
