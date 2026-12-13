package com.migvidal.materialwiki.core.ui.components

import android.os.Parcelable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.migvidal.materialwiki.R
import com.migvidal.materialwiki.core.data.network.ConnectionStatus
import com.migvidal.materialwiki.core.ui.model.RequestStatus
import com.migvidal.materialwiki.core.ui.model.RequestStatus.Failure.FailureKind.WhileCaching
import com.migvidal.materialwiki.core.ui.model.RequestStatus.Failure.FailureKind.WhileFetching
import com.migvidal.materialwiki.feature.feed.model.UiMostReadInfo
import kotlinx.coroutines.launch
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Composable
fun LoadingDataScaffold(
    connectionStatus: ConnectionStatus,
    requestStatus: RequestStatus,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    PullToRefreshBox(
        modifier = modifier,
        isRefreshing = requestStatus is RequestStatus.Loading,
        onRefresh = onRefresh,
    ) {
        Column {
            val connected = connectionStatus == ConnectionStatus.GAINED
            when {
                !connected -> Text(text = stringResource(R.string.no_internet))
                requestStatus is RequestStatus.Failure -> when(requestStatus.kind) {
                    WhileFetching -> Text(text = "Error fetching data")
                    WhileCaching -> Text(text = "Error caching data")
                }
            }
            content()
        }
    }
}

@Composable
fun <T> LazyRowWithTextCard(
    isLoading: Boolean,
    header: @Composable RowScope.() -> Unit,
    rowItems: List<T>,
    rowItem: @Composable (itemOrNull: T?) -> Unit,
    modifier: Modifier = Modifier,
    leadIn: @Composable ColumnScope.() -> Unit = {},
) {
    CustomCard(modifier = modifier) {
        Column {
            val state = rememberLazyListState()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                header()

                if (!isLoading && state.canScrollBackward) {
                    val scope = rememberCoroutineScope()
                    TextButton(
                        onClick = { scope.launch { state.animateScrollToItem(index = 0) } }
                    ) {
                        Text("Back to first")
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                leadIn()
            }

            if (rowItems.size > 1) {
                LazyRow(state = state) {
                    items(items = rowItems) { item ->
                        rowItem(item)
                    }
                }
            } else {
                rowItem(rowItems.firstOrNull())
            }
        }
    }
}


@Composable
fun MostReadInfo(mostRead: UiMostReadInfo, isLoading: Boolean, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.Bottom) {
        val rank = "#${mostRead.rank}"
        CustomText(
            textOrNull = rank,
            isLoading = isLoading,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.size(8.dp))
        val views = mostRead.views.toString()
        if (!isLoading) {
            Icon(
                modifier = Modifier
                    .size(16.dp),
                painter = painterResource(R.drawable.sharp_bar_chart_24),
                contentDescription = "Views",
            )
        }
        CustomText(
            textOrNull = views,
            isLoading = isLoading,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Serializable
@Parcelize
data class MostRead(val rank: Int, val views: Int) : Parcelable