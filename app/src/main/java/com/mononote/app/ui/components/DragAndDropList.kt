package com.mononote.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

class DragDropState internal constructor(
    val listState: LazyListState,
    private val scope: CoroutineScope,
    private val onMove: (Int, Int) -> Unit,
    private val onDragEnd: () -> Unit
) {
    var draggingItemIndex by mutableStateOf<Int?>(null)
        private set

    private var draggingItemDraggedDelta by mutableFloatStateOf(0f)
    private var draggingItemInitialOffset by mutableIntStateOf(0)

    val draggingItemOffset: Float
        get() = draggingItemLayoutInfo?.let { item ->
            draggingItemInitialOffset + draggingItemDraggedDelta - item.offset
        } ?: 0f

    private val draggingItemLayoutInfo: LazyListItemInfo?
        get() = listState.layoutInfo.visibleItemsInfo
            .firstOrNull { it.index == draggingItemIndex }

    internal fun onDragStart(offset: Offset) {
        listState.layoutInfo.visibleItemsInfo
            .firstOrNull { item ->
                offset.y.toInt() in item.offset..(item.offset + item.size)
            }?.also {
                draggingItemIndex = it.index
                draggingItemInitialOffset = it.offset
            }
    }

    internal fun onDragFinished() {
        if (draggingItemIndex != null) {
            onDragEnd()
        }
        draggingItemIndex = null
        draggingItemDraggedDelta = 0f
        draggingItemInitialOffset = 0
    }

    internal fun onDrag(offset: Offset) {
        draggingItemDraggedDelta += offset.y

        val draggingItem = draggingItemLayoutInfo ?: return
        val currentOffset = draggingItem.offset + draggingItemOffset
        val middleOffset = currentOffset + draggingItem.size / 2

        val targetItem = listState.layoutInfo.visibleItemsInfo
            .find { item ->
                middleOffset.toInt() in item.offset..(item.offset + item.size) &&
                        draggingItem.index != item.index
            }

        if (targetItem != null) {
            val currentIndex = draggingItem.index
            val targetIndex = targetItem.index
            if (currentIndex != targetIndex) {
                onMove(currentIndex, targetIndex)
                draggingItemIndex = targetIndex
            }
        }
    }
}

@Composable
fun rememberDragDropState(
    listState: LazyListState = rememberLazyListState(),
    onMove: (Int, Int) -> Unit,
    onDragEnd: () -> Unit = {}
): DragDropState {
    val scope = rememberCoroutineScope()
    return remember(listState, scope, onMove, onDragEnd) {
        DragDropState(listState, scope, onMove, onDragEnd)
    }
}

fun Modifier.dragContainer(dragDropState: DragDropState): Modifier {
    return pointerInput(dragDropState) {
        detectDragGesturesAfterLongPress(
            onDrag = { change, offset ->
                change.consume()
                dragDropState.onDrag(offset = offset)
            },
            onDragStart = { offset -> dragDropState.onDragStart(offset) },
            onDragEnd = { dragDropState.onDragFinished() },
            onDragCancel = { dragDropState.onDragFinished() }
        )
    }
}

@Composable
fun DraggableItem(
    dragDropState: DragDropState,
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable (isDragging: Boolean) -> Unit
) {
    val isDragging = index == dragDropState.draggingItemIndex
    val draggingModifier = if (isDragging) {
        Modifier
            .zIndex(2f)
            .graphicsLayer {
                translationY = dragDropState.draggingItemOffset
                scaleX = 1.03f
                scaleY = 1.03f
                shadowElevation = 12f
            }
    } else {
        Modifier.graphicsLayer {
            translationY = 0f
        }
    }

    Box(modifier = modifier.then(draggingModifier)) {
        content(isDragging)
    }
}
