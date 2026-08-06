package com.example.kmpsample

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kmpsample.pitchDetection.ChromaVector
import com.example.kmpsample.pitchDetection.PitchClass

private val noteLabels = PitchClass.entries.map { it.displayName }

@Composable
fun ChromaBarsView(
    chroma: ChromaVector?,
    tint: Color = Color(0xFFE8963A)
) {
    val weights = chroma?.weights ?: List(12) { 0f }

    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.height(90.dp),
            verticalAlignment = androidx.compose.ui.Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            weights.forEachIndexed { index, weight ->
                ChromaBar(weight = weight, tint = tint)
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            noteLabels.forEach { label ->
                Text(
                    text = label,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = Color(0xFF5A6B6A),
                    modifier = Modifier.width(20.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ChromaBar(weight: Float, tint: Color) {
    val animatedWeight by animateFloatAsState(
        targetValue = weight.coerceIn(0f, 1f),
        animationSpec = tween(120),
        label = "chromaBar"
    )

    Canvas(modifier = Modifier.width(20.dp).fillMaxHeight()) {
        val barHeight = size.height * animatedWeight
        drawRect(
            color = tint.copy(alpha = 0.25f + 0.75f * animatedWeight),
            topLeft = Offset(0f, size.height - barHeight),
            size = Size(size.width, barHeight)
        )
    }
}