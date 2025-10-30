package com.isoapp.presentation.ui.drawing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.isoapp.domain.model.Drawing
import com.isoapp.domain.model.DrawingElement
import com.isoapp.domain.model.Point2D
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI

private val ISOMETRIC_ANGLE = PI / 6.0
private val COS_30 = cos(ISOMETRIC_ANGLE).toFloat()
private val SIN_30 = sin(ISOMETRIC_ANGLE).toFloat()

@Composable
fun DrawingCanvas(
    drawing: Drawing,
    onElementSelected: (Point2D) -> Unit,
    onElementMoved: (Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        onElementSelected(Point2D(offset.x.toDouble(), offset.y.toDouble()))
                    },
                    onDrag = { change, dragAmount ->
                        onElementMoved(dragAmount)
                        change.consume()
                    }
                )
            }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onElementSelected(Point2D(offset.x.toDouble(), offset.y.toDouble()))
                }
            }
    ) {
        drawGrid()

        drawing.elements.forEach { element ->
            drawElement(element)
        }
    }
}

private fun DrawScope.drawGrid() {
    val gridSize = 50.dp.toPx()
    val width = size.width
    val height = size.height

    val color = Color.LightGray.copy(alpha = 0.5f)
    val stroke = Stroke(width = 1f)

    var y = 0f
    while (y < height + width) {
        drawLine(
            color = color,
            start = Offset(0f, y),
            end = Offset(width, y - width * SIN_30 / COS_30),
            strokeWidth = stroke.width
        )
        y += gridSize
    }
}

private fun DrawScope.drawElement(element: DrawingElement) {
    val center = Offset(element.position.x.toFloat(), element.position.y.toFloat())
    val radius = 15f * element.scale.toFloat()

    drawCircle(
        color = Color.Blue,
        center = center,
        radius = radius
    )

    if (element.isSelected) {
        drawCircle(
            color = Color.Red,
            center = center,
            radius = radius + 5f,
            style = Stroke(width = 3f)
        )
    }

    if (element.partId.contains("pipe")) {
        val lineLength = 100f
        val endX = center.x + lineLength * COS_30
        val endY = center.y + lineLength * SIN_30
        drawLine(
            color = Color.Black,
            start = center,
            end = Offset(endX, endY),
            strokeWidth = 5f
        )
    }
}
