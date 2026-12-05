package app.threedollars.manager.feature.storemanagement.components.reorder

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Stable
internal class LazyListReorderState(
    private val listState: LazyListState,
    private val scope: CoroutineScope,
    private val isVertical: Boolean,
    private val onMove: (fromKey: Any, toKey: Any) -> Unit,
    private val isMovable: (Any) -> Boolean,
) {
    var draggingKey by mutableStateOf<Any?>(null)
        private set

    var dragOffset by mutableFloatStateOf(0f)
        private set

    private var awaitingLayoutIndex: Int? = null
    private var edgeScrollJob: Job? = null

    fun isDragging(key: Any): Boolean = draggingKey == key

    fun onDragStart(key: Any) {
        draggingKey = key
        dragOffset = 0f
        awaitingLayoutIndex = null
        edgeScrollJob?.cancel()
        edgeScrollJob = scope.launch { scrollWhileAtEdge() }
    }

    fun onDrag(delta: Offset) {
        if (draggingKey == null) return
        dragOffset += if (isVertical) delta.y else delta.x
        moveIfCrossed()
    }

    fun onDragEnd() {
        edgeScrollJob?.cancel()
        edgeScrollJob = null
        draggingKey = null
        dragOffset = 0f
        awaitingLayoutIndex = null
    }

    private fun draggedSlot(slots: List<ReorderSlot>): ReorderSlot? {
        val key = draggingKey ?: return null
        val dragged = slots.firstOrNull { it.key == key } ?: return null
        val expectedIndex = awaitingLayoutIndex
        if (expectedIndex != null && dragged.index != expectedIndex) return null
        awaitingLayoutIndex = null
        return dragged
    }

    private fun visibleSlots(): List<ReorderSlot> = listState.layoutInfo.visibleItemsInfo.map { it.toSlot() }

    private fun moveIfCrossed() {
        val slots = visibleSlots()
        val dragged = draggedSlot(slots) ?: return
        val target = findReorderTarget(dragged, dragOffset, slots, isMovable) ?: return
        val firstIndex = listState.firstVisibleItemIndex
        val firstOffset = listState.firstVisibleItemScrollOffset
        onMove(dragged.key, target.key)
        dragOffset -= offsetAfterMove(dragged, target) - dragged.offset
        awaitingLayoutIndex = target.index
        if (dragged.index == firstIndex || target.index == firstIndex) {
            listState.requestScrollToItem(firstIndex, firstOffset)
        }
    }

    private suspend fun scrollWhileAtEdge() {
        while (scope.isActive && draggingKey != null) {
            withFrameNanos { }
            moveIfCrossed()
            val key = draggingKey ?: return
            val dragged = visibleSlots().firstOrNull { it.key == key } ?: continue
            val layoutInfo = listState.layoutInfo
            val start = dragged.offset + dragOffset
            val overscroll = edgeOverscroll(
                start = start,
                end = start + dragged.size,
                viewportStart = layoutInfo.viewportStartOffset,
                viewportEnd = layoutInfo.viewportEndOffset,
            )
            if (overscroll != 0f) {
                dragOffset += listState.scrollBy(edgeScrollStep(overscroll))
            }
        }
    }

    private fun LazyListItemInfo.toSlot() = ReorderSlot(key = key, index = index, offset = offset, size = size)
}

@Composable
internal fun rememberLazyListReorderState(
    listState: LazyListState,
    isVertical: Boolean = true,
    isMovable: (Any) -> Boolean = { true },
    onMove: (fromKey: Any, toKey: Any) -> Unit,
): LazyListReorderState {
    val scope = rememberCoroutineScope()
    val currentOnMove by rememberUpdatedState(onMove)
    val currentIsMovable by rememberUpdatedState(isMovable)
    return remember(listState, isVertical) {
        LazyListReorderState(
            listState = listState,
            scope = scope,
            isVertical = isVertical,
            onMove = { from, to -> currentOnMove(from, to) },
            isMovable = { key -> currentIsMovable(key) },
        )
    }
}

internal fun Modifier.reorderDragHandle(state: LazyListReorderState, key: Any): Modifier =
    pointerInput(state, key) {
        detectDragGesturesAfterLongPress(
            onDragStart = { state.onDragStart(key) },
            onDrag = { change, delta ->
                change.consume()
                state.onDrag(delta)
            },
            onDragEnd = state::onDragEnd,
            onDragCancel = state::onDragEnd,
        )
    }
