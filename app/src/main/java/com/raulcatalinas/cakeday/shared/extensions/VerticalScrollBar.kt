package com.raulcatalinas.cakeday.shared.extensions

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun Modifier.verticalScrollbar(
    state: ScrollState,
    width: Dp = 4.dp,
    color: Color =
        MaterialTheme
            .colorScheme
            .onSurfaceVariant
            .copy(alpha = 0.5f),
    paddingEnd: Dp = 4.dp
): Modifier {
    return drawWithContent {
        drawContent()

        if (state.maxValue <= 0) return@drawWithContent

        val widthPx = width.toPx()
        val paddingEndPx = paddingEnd.toPx()

        val visibleHeight = size.height
        val totalHeight = state.maxValue + visibleHeight

        val thumbHeight = (visibleHeight / totalHeight) * visibleHeight
        val thumbOffset = (state.value.toFloat() / state.maxValue) * (visibleHeight - thumbHeight)

        val radius = widthPx / 2f

        drawRoundRect(
            color = color,
            topLeft = Offset(
                x = size.width - widthPx - paddingEndPx,
                y = thumbOffset
            ),
            size = Size(
                width = widthPx,
                height = thumbHeight
            ),
            cornerRadius = CornerRadius(x = radius, y = radius)
        )
    }
}

@Composable
fun Modifier.verticalScrollbar(
    state: LazyListState,
    width: Dp = 4.dp,
    color: Color =
        MaterialTheme
            .colorScheme
            .onSurfaceVariant
            .copy(alpha = 0.5f),
    paddingEnd: Dp = (-8).dp,
    minThumbHeight: Dp = 24.dp
): Modifier {
    return drawWithContent {
        drawContent()

        val layoutInfo = state.layoutInfo
        val visibleItems = layoutInfo.visibleItemsInfo
        val totalItems = layoutInfo.totalItemsCount

        if (visibleItems.isEmpty() || totalItems == 0) return@drawWithContent

        // Average item height, including the spacing between items
        val averageItemSize =
            visibleItems.sumOf { it.size }.toFloat() / visibleItems.size +
                    layoutInfo.mainAxisItemSpacing

        val viewportHeight = size.height
        val totalContentHeight = averageItemSize * totalItems

        // Everything fits on screen: no scrollbar needed
        if (totalContentHeight <= viewportHeight) return@drawWithContent

        val scrolled =
            state.firstVisibleItemIndex * averageItemSize + state.firstVisibleItemScrollOffset
        val maxScroll = totalContentHeight - viewportHeight

        val thumbHeight = (viewportHeight / totalContentHeight * viewportHeight)
            .coerceAtLeast(minThumbHeight.toPx())
        val thumbOffset = (scrolled / maxScroll).coerceIn(0f, 1f) * (viewportHeight - thumbHeight)

        val widthPx = width.toPx()
        val radius = widthPx / 2f

        drawRoundRect(
            color = color,
            topLeft = Offset(
                x = size.width - widthPx - paddingEnd.toPx(),
                y = thumbOffset
            ),
            size = Size(
                width = widthPx,
                height = thumbHeight
            ),
            cornerRadius = CornerRadius(
                x = radius,
                y = radius
            )
        )
    }
}


@Composable
fun Modifier.verticalScrollbar(
    state: LazyGridState,
    itemHeight: Dp,
    width: Dp = 4.dp,
    color: Color =
        MaterialTheme
            .colorScheme
            .onSurfaceVariant
            .copy(alpha = 0.5f),
    paddingEnd: Dp = (-8).dp,
    minThumbHeight: Dp = 24.dp
): Modifier {
    return drawWithContent {
        drawContent()

        val layoutInfo = state.layoutInfo
        val visibleItems = layoutInfo.visibleItemsInfo
        val totalItems = layoutInfo.totalItemsCount

        if (visibleItems.isEmpty() || totalItems == 0) {
            return@drawWithContent
        }

        val itemHeightPx = itemHeight.toPx()

        if (itemHeightPx <= 0f) {
            return@drawWithContent
        }

        // Determine the number of columns from the visible items.
        var columnCount = 0

        for (item in visibleItems) {
            columnCount = maxOf(
                columnCount,
                item.column + 1
            )
        }

        if (columnCount == 0) {
            return@drawWithContent
        }

        val totalRows = (totalItems + columnCount - 1) / columnCount
        val spacing = layoutInfo.mainAxisItemSpacing.toFloat()

        val totalContentHeight =
            layoutInfo.beforeContentPadding +
                    layoutInfo.afterContentPadding +
                    totalRows * itemHeightPx +
                    (totalRows - 1).coerceAtLeast(0) * spacing

        val viewportHeight = size.height

        if (totalContentHeight <= viewportHeight) {
            return@drawWithContent
        }

        val rowHeight = itemHeightPx + spacing

        val scrollOffset =
            (state.firstVisibleItemIndex / columnCount) * rowHeight +
                    state.firstVisibleItemScrollOffset

        val maxScroll = totalContentHeight - viewportHeight

        val widthPx = width.toPx()
        val minThumbHeightPx = minThumbHeight.toPx()

        val thumbHeight =
            (viewportHeight * viewportHeight / totalContentHeight)
                .coerceIn(
                    minThumbHeightPx.coerceAtMost(viewportHeight),
                    viewportHeight
                )

        val thumbOffset =
            (scrollOffset / maxScroll)
                .coerceIn(0f, 1f) * (viewportHeight - thumbHeight)

        val radius = widthPx / 2f

        drawRoundRect(
            color = color,
            topLeft = Offset(
                x = size.width - widthPx - paddingEnd.toPx(),
                y = thumbOffset
            ),
            size = Size(
                width = widthPx,
                height = thumbHeight
            ),
            cornerRadius = CornerRadius(
                x = radius,
                y = radius
            )
        )
    }
}
