package dev.kairo.filedating.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs

enum class GestureAxis {
    UNDECIDED,
    HORIZONTAL,
    VERTICAL,
}

/**
 * Holds drag physics, strict axis locking, and unified pull-up expansion progress (0f..1f).
 */
@Stable
class SwipeCardState(
    private val scope: CoroutineScope,
    private val axisLockThresholdPx: Float,
    private val horizontalSwipeThresholdPx: Float,
    private val verticalExpandDistancePx: Float,
    private val dismissTargetOffsetPx: Float,
) {
    val offsetX = Animatable(0f)
    val expandProgress = Animatable(0f)

    var lockedAxis: GestureAxis = GestureAxis.UNDECIDED
        private set

    private var cumulativeDx = 0f
    private var cumulativeDy = 0f
    private var wasExpandedOnStart = false
    private var isAnimatingDismiss = false

    val isExpanded: Boolean
        get() = expandProgress.value > 0.5f

    val horizontalProgress: Float
        get() = (offsetX.value / horizontalSwipeThresholdPx).coerceIn(-1f, 1f)

    fun onDragStart() {
        if (isAnimatingDismiss) return
        lockedAxis = GestureAxis.UNDECIDED
        cumulativeDx = 0f
        cumulativeDy = 0f
        wasExpandedOnStart = isExpanded
    }

    fun onDrag(dx: Float, dy: Float) {
        if (isAnimatingDismiss) return

        cumulativeDx += dx
        cumulativeDy += dy

        if (lockedAxis == GestureAxis.UNDECIDED) {
            val absDx = abs(cumulativeDx)
            val absDy = abs(cumulativeDy)
            if ((absDx > axisLockThresholdPx) || (absDy > axisLockThresholdPx)) {
                lockedAxis = if (wasExpandedOnStart) {
                    GestureAxis.VERTICAL
                } else if (absDx >= absDy) {
                    GestureAxis.HORIZONTAL
                } else {
                    GestureAxis.VERTICAL
                }
            }
        }

        scope.launch {
            when (lockedAxis) {
                GestureAxis.HORIZONTAL -> {
                    if (!wasExpandedOnStart) {
                        offsetX.snapTo(offsetX.value + dx)
                    }
                }
                GestureAxis.VERTICAL -> {
                    val deltaProgress = -dy / verticalExpandDistancePx
                    val next = (expandProgress.value + deltaProgress).coerceIn(0f, 1f)
                    expandProgress.snapTo(next)
                    if (offsetX.value != 0f) offsetX.snapTo(0f)
                }
                GestureAxis.UNDECIDED -> Unit
            }
        }
    }

    fun onDragEnd(
        onSwipedLeft: () -> Unit,
        onSwipedRight: () -> Unit,
    ) {
        if (isAnimatingDismiss) return

        when (lockedAxis) {
            GestureAxis.HORIZONTAL -> {
                if (!wasExpandedOnStart) {
                    when {
                        offsetX.value <= -horizontalSwipeThresholdPx -> dismissLeft(onSwipedLeft)
                        offsetX.value >= horizontalSwipeThresholdPx -> dismissRight(onSwipedRight)
                        else -> resetHorizontal()
                    }
                }
            }
            GestureAxis.VERTICAL -> {
                val shouldExpand = if (wasExpandedOnStart) {
                    expandProgress.value > 0.72f
                } else {
                    expandProgress.value >= 0.25f
                }
                if (shouldExpand) expand() else collapse()
            }
            GestureAxis.UNDECIDED -> resetHorizontal()
        }
        lockedAxis = GestureAxis.UNDECIDED
    }

    fun toggleExpanded() {
        if (isAnimatingDismiss) return
        if (isExpanded) collapse() else expand()
    }

    fun expand() {
        if (isAnimatingDismiss) return
        scope.launch {
            if (offsetX.value != 0f) offsetX.animateTo(0f, tween(150))
            expandProgress.animateTo(1f, spring(stiffness = Spring.StiffnessMediumLow))
        }
    }

    fun collapse() {
        if (isAnimatingDismiss) return
        scope.launch {
            expandProgress.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
        }
    }

    fun dismissLeft(onSwipedLeft: () -> Unit) {
        if (isAnimatingDismiss) return
        isAnimatingDismiss = true
        scope.launch {
            if (expandProgress.value > 0f) {
                expandProgress.animateTo(0f, tween(durationMillis = 120))
            }
            offsetX.animateTo(-dismissTargetOffsetPx, tween(durationMillis = 220))
            onSwipedLeft()
        }
    }

    fun dismissRight(onSwipedRight: () -> Unit) {
        if (isAnimatingDismiss) return
        isAnimatingDismiss = true
        scope.launch {
            if (expandProgress.value > 0f) {
                expandProgress.animateTo(0f, tween(durationMillis = 120))
            }
            offsetX.animateTo(dismissTargetOffsetPx, tween(durationMillis = 220))
            onSwipedRight()
        }
    }

    private fun resetHorizontal() {
        scope.launch {
            offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
        }
    }
}

@Composable
fun rememberSwipeCardState(
    cardKey: Any,
): SwipeCardState {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val axisLockPx = with(density) { 10.dp.toPx() }
    val horizontalThresholdPx = with(density) { 112.dp.toPx() }
    val verticalExpandDistancePx = with(density) { 240.dp.toPx() }
    val dismissTargetPx = with(density) { 520.dp.toPx() }

    return remember(cardKey, axisLockPx, horizontalThresholdPx, verticalExpandDistancePx) {
        SwipeCardState(
            scope = scope,
            axisLockThresholdPx = axisLockPx,
            horizontalSwipeThresholdPx = horizontalThresholdPx,
            verticalExpandDistancePx = verticalExpandDistancePx,
            dismissTargetOffsetPx = dismissTargetPx,
        )
    }
}
