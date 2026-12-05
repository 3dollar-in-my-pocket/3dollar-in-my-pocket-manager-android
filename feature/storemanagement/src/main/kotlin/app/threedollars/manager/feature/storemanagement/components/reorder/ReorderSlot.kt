package app.threedollars.manager.feature.storemanagement.components.reorder

internal data class ReorderSlot(
    val key: Any,
    val index: Int,
    val offset: Int,
    val size: Int,
) {
    val center: Float get() = offset + size / 2f
}

internal fun findReorderTarget(
    dragged: ReorderSlot,
    dragOffset: Float,
    slots: List<ReorderSlot>,
    isMovable: (Any) -> Boolean,
): ReorderSlot? {
    val draggedStart = dragged.offset + dragOffset
    val draggedEnd = draggedStart + dragged.size
    val isMovingForward = dragOffset > 0
    val neighborIndex = if (isMovingForward) dragged.index + 1 else dragged.index - 1
    return slots.firstOrNull { it.index == neighborIndex }
        ?.takeIf { dragOffset != 0f && isMovable(it.key) }
        ?.takeIf { neighbor -> if (isMovingForward) draggedEnd > neighbor.center else draggedStart < neighbor.center }
}

internal fun offsetAfterMove(dragged: ReorderSlot, target: ReorderSlot): Int =
    if (target.index > dragged.index) dragged.offset + target.size else target.offset

internal fun edgeOverscroll(start: Float, end: Float, viewportStart: Int, viewportEnd: Int): Float = when {
    start < viewportStart -> start - viewportStart
    end > viewportEnd -> end - viewportEnd
    else -> 0f
}

private const val EDGE_SCROLL_RATIO = 0.25f
private const val EDGE_SCROLL_MAX_STEP = 40f

internal fun edgeScrollStep(overscroll: Float): Float =
    (overscroll * EDGE_SCROLL_RATIO).coerceIn(-EDGE_SCROLL_MAX_STEP, EDGE_SCROLL_MAX_STEP)

internal fun <T> List<T>.moved(fromIndex: Int, toIndex: Int): List<T> {
    if (fromIndex !in indices || toIndex !in indices || fromIndex == toIndex) return this
    return toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
}
