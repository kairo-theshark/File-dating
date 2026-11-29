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
 * Holds drag physics and strict axis-locking state for the top swipe card.
 * Locking the gesture axis prevents diagonal horizontal swipes from triggering details.
 */
@Stable
class SwipeCardState(
    private val scope: CoroutineScope,
    private val axisLockThresholdPx: Float,
    private val horizontalSwipeThresholdPx: Float,
    private val verticalSwipeThresholdPx: Float,
    private val dismissTargetOffsetPx: Float,
) {
    val offsetX = Animatable(0f)
    val offsetY = Animatable(0f)

    var lockedAxis: GestureAxis = GestureAxis.UNDECIDED
        private set

    private var cumulativeDx = 0f
    private var cumulativeDy = 0f
    private var isAnimatingDismiss = false

    val horizontalProgress: Float
        get() = (offsetX.value / horizontalSwipeThresholdPx).coerceIn(-1f, 1f)

    val verticalProgress: Float
        get() = ((-offsetY.value) / verticalSwipeThresholdPx).coerceIn(0f, 1f)

    fun onDragStart() {
        if (isAnimatingDismiss) return
        lockedAxis = GestureAxis.UNDECIDED
        cumulativeDx = 0f
        cumulativeDy = 0f
    }

    fun onDrag(dx: Float, dy: Float) {
        if (isAnimatingDismiss) return

        cumulativeDx += dx
        cumulativeDy += dy

        if (lockedAxis == GestureAxis.UNDECIDED) {
            val absDx = abs(cumulativeDx)
            val absDy = abs(cumulativeDy)
            if (absDx > axisLockThresholdPx || absDy > axisLockThresholdPx) {
                lockedAxis = if (absDx >= absDy) {
                    GestureAxis.HORIZONTAL
                } else {
                    GestureAxis.VERTICAL
                }
            }
        }

        scope.launch {
            when (lockedAxis) {
                GestureAxis.HORIZONTAL -> {
                    offsetX.snapTo(offsetX.value + dx)
                    if (offsetY.value != 0f) offsetY.snapTo(0f)
                }
                GestureAxis.VERTICAL -> {
                    val nextY = (offsetY.value + dy).coerceAtMost(0f)
                    offsetY.snapTo(nextY)
                    if (offsetX.value != 0f) offsetX.snapTo(0f)
                }
                GestureAxis.UNDECIDED -> Unit
            }
        }
    }

    fun onDragEnd(
        onSwipedLeft: () -> Unit,
        onSwipedRight: () -> Unit,
        onSwipedUp: () -> Unit,
    ) {
        if (isAnimatingDismiss) return

        when (lockedAxis) {
            GestureAxis.HORIZONTAL -> {
                when {
                    offsetX.value <= -horizontalSwipeThresholdPx -> dismissLeft(onSwipedLeft)
                    offsetX.value >= horizontalSwipeThresholdPx -> dismissRight(onSwipedRight)
                    else -> resetPosition()
                }
            }
            GestureAxis.VERTICAL -> {
                val triggered = offsetY.value <= -verticalSwipeThresholdPx
                resetPosition()
                if (triggered) {
                    onSwipedUp()
                }
            }
            GestureAxis.UNDECIDED -> resetPosition()
        }
    }

    fun dismissLeft(onSwipedLeft: () -> Unit) {
        if (isAnimatingDismiss) return
        isAnimatingDismiss = true
        scope.launch {
            offsetX.animateTo(-dismissTargetOffsetPx, tween(durationMillis = 220))
            onSwipedLeft()
        }
    }

    fun dismissRight(onSwipedRight: () -> Unit) {
        if (isAnimatingDismiss) return
        isAnimatingDismiss = true
        scope.launch {
            offsetX.animateTo(dismissTargetOffsetPx, tween(durationMillis = 220))
            onSwipedRight()
        }
    }

    private fun resetPosition() {
        lockedAxis = GestureAxis.UNDECIDED
        scope.launch {
            launch { offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow)) }
            launch { offsetY.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow)) }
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
    val verticalThresholdPx = with(density) { 78.dp.toPx() }
    val dismissTargetPx = with(density) { 520.dp.toPx() }

    return remember(cardKey, axisLockPx, horizontalThresholdPx, verticalThresholdPx) {
        SwipeCardState(
            scope = scope,
            axisLockThresholdPx = axisLockPx,
            horizontalSwipeThresholdPx = horizontalThresholdPx,
            verticalSwipeThresholdPx = verticalThresholdPx,
            dismissTargetOffsetPx = dismissTargetPx,
        )
    }
}
