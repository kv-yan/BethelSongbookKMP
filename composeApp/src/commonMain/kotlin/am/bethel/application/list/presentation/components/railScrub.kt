package am.bethel.application.list.presentation.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp

val RailWidth = 40.dp          // = list end padding (28.dp) + row horizontal padding (12.dp)
val RailBubbleSize = 52.dp
val RailBubbleGap = 4.dp

// Draws its content but reports zero size, so it can never change the parent's layout
fun Modifier.noLayoutSize(): Modifier = layout { measurable, _ ->
    val placeable = measurable.measure(Constraints())
    layout(0, 0) { placeable.place(0, 0) }
}

fun Modifier.railScrub(
    itemCount: Int,
    onIndexChange: (Int) -> Unit,
    onScrubbingChange: (Boolean) -> Unit = {},
): Modifier = pointerInput(itemCount) {
    awaitEachGesture {
        val down = awaitFirstDown()
        var last = -1

        fun report(y: Float) {
            val i = (y / size.height * itemCount).toInt().coerceIn(0, itemCount - 1)
            if (i != last) {
                last = i
                onIndexChange(i)
            }
        }

        onScrubbingChange(true)
        report(down.position.y)
        down.consume()
        do {
            val event = awaitPointerEvent()
            event.changes.firstOrNull()?.let {
                report(it.position.y)
                it.consume()
            }
        } while (event.changes.any { it.pressed })
        onScrubbingChange(false)
    }
}