package lt.vilniustech.gsk.mkdfu_22.cameraappnew.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun DrawingCanvas(
    modifier: Modifier = Modifier,
    strokeColor: Color = Color.Red,
    strokeWidth: Float = 10f
) {
    // Her path artık kendi rengiyle birlikte saklanıyor
    var paths by remember { mutableStateOf(listOf<Pair<Path, Color>>()) }

    var currentPath by remember { mutableStateOf(Path()) }
    var currentColor by remember { mutableStateOf(strokeColor) }

    Canvas(
        modifier = modifier.pointerInput(strokeColor) {
            detectDragGestures(
                onDragStart = { offset ->
                    currentColor = strokeColor // O an seçili rengi kaydet
                    currentPath = Path().apply {
                        moveTo(offset.x, offset.y)
                    }
                },
                onDrag = { change, _ ->
                    currentPath.lineTo(change.position.x, change.position.y)
                },
                onDragEnd = {
                    // Path + o path'e ait renk listeye ekleniyor
                    paths = paths + (currentPath to currentColor)
                    currentPath = Path()
                }
            )
        }
    ) {
        // Önceki tüm path + renkleri çiz
        paths.forEach { (path, color) ->
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = strokeWidth)
            )
        }

        // O an çizilen path'i göster
        drawPath(
            path = currentPath,
            color = currentColor,
            style = Stroke(width = strokeWidth)
        )
    }
}
