package com.migvidal.materialwiki.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

@Composable
fun CustomCard(
    modifier: Modifier = Modifier,
    shape: Shape = CardDefaults.shape,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = shape,
        content = content,
    )
}

@Composable
fun CustomElevatedCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = CardDefaults.elevatedShape,
    isSelected: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceContainerHighest

    }
    ElevatedCard(
        modifier = modifier,
        onClick = onClick,
        colors = CardDefaults.elevatedCardColors(
            containerColor = containerColor,
        ),
        shape = shape,
        content = content,
    )
}

@Composable
fun CardWithImage(
    onClick: () -> Unit,
    isSelected: Boolean,
    image: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    CustomElevatedCard(
        modifier = modifier,
        onClick = onClick,
        isSelected = isSelected,
    ) {
        image()
        Column(modifier = Modifier.padding(8.dp)) {
            content()
        }
    }
}

@Composable
fun CardWithSmallImage(
    onClick: () -> Unit,
    isSelected: Boolean,
    image: @Composable BoxScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    CustomElevatedCard(
        modifier = modifier,
        onClick = onClick,
        isSelected = isSelected,
    ) {
        Row {
            Box(modifier = Modifier.width(40.dp).fillMaxHeight()) { image() }
            Column(modifier = Modifier.padding(8.dp)) {
                content()
            }
        }
    }
}