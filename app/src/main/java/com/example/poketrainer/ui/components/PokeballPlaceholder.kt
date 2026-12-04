package com.example.poketrainer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** Pokébola gris con contorno discontinuo: placeholder cuando sprite_url es null. */
@Composable
fun PokeballPlaceholder(
    modifier: Modifier = Modifier,
    ink: Color = Color.Gray,
) {
    Canvas(modifier) {
        val radius = size.minDimension * 0.40f
        val width = 2.dp.toPx()
        val dash = PathEffect.dashPathEffect(floatArrayOf(width * 3, width * 2))
        drawCircle(ink, radius, style = Stroke(width, pathEffect = dash))
        val half = Offset(radius, 0f)
        drawLine(ink, center - half, center + half, width)
        drawCircle(Color.LightGray, radius * 0.22f)
        drawCircle(ink, radius * 0.22f, style = Stroke(width))
    }
}
