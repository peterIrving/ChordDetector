package com.example.kmpsample

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kmpsample.pitchDetection.ChromaListener
import com.example.kmpsample.signalProcessing.AudioPlayer
import com.example.kmpsample.signalProcessing.WindowedAudioSource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ---- Design tokens ----
private val AmpBlack = Color(0xFF16110D)
private val CharcoalPanel = Color(0xFF221B15)
private val Ember = Color(0xFFE8963A)
private val RustLow = Color(0xFF8B4A3A)
private val DimAsh = Color(0xFF5A6B6A)
private val Parchment = Color(0xFFF1E7D6)

private const val CONFIDENCE_THRESHOLD = 0.7f
private const val STRONG_MATCH_THRESHOLD = 0.85f

@Composable
fun ChordListenerView(
    viewModel: ChordListenerViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val match = state?.chordMatch
    val chromaVector = state?.chromaVector

    val isConfident = match != null && match.confidence >= CONFIDENCE_THRESHOLD

    val glowColor = when {
        !isConfident -> DimAsh
        match.confidence >= STRONG_MATCH_THRESHOLD -> Ember
        else -> RustLow
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(glowColor.copy(alpha = if (isConfident) 0.22f else 0.08f), AmpBlack),
                    radius = 900f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
//            if (isConfident) {
//                ChordReadout(name = match!!.name, glowColor = glowColor)
//                Spacer(Modifier.height(28.dp))
//                ConfidenceNeedle(confidence = match!!.confidence, tint = glowColor)
//                Spacer(Modifier.height(12.dp))
//                Text(
//                    text = "${(match!!.confidence * 100).toInt()}%  MATCH",
//                    color = Parchment.copy(alpha = 0.55f),
//                    fontFamily = FontFamily.Monospace,
//                    fontSize = 13.sp,
//                    letterSpacing = 3.sp
//                )
//            } else {
//                ListeningIndicator()
//            }
            Box(modifier = Modifier.height(100.dp)) {
                if (isConfident) {
                    ChordReadout(name = match.name, glowColor = glowColor)

                } else {
                    ListeningIndicator()
                }
            }
            Spacer(Modifier.height(28.dp))
            ConfidenceNeedle(confidence = (match?.confidence ?: 0f), tint = glowColor)
            Spacer(Modifier.height(12.dp))
            Text(
                text = "${((match?.confidence ?: 0f) * 100).toInt()}%  MATCH",
                color = Parchment.copy(alpha = 0.55f),
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                letterSpacing = 3.sp
            )
            if(chromaVector != null) {
                ChromaBarsView(chromaVector)
            }
        }
    }
}

@Composable
private fun ChordReadout(name: String, glowColor: Color) {
    Text(
        text = name.uppercase(),
        color = Parchment,
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Black,
        fontSize = 76.sp,
        letterSpacing = 6.sp,
        textAlign = TextAlign.Center
    )
}

/** VU-meter style needle sweeping across a semicircle — the signature element. */
@Composable
private fun ConfidenceNeedle(confidence: Float, tint: Color) {
    val animatedConfidence by animateFloatAsState(
        targetValue = confidence,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 120f),
        label = "confidence"
    )

    Canvas(modifier = Modifier.size(width = 220.dp, height = 110.dp)) {
        val strokeWidth = 6.dp.toPx()
        val radius = size.width / 2f - strokeWidth
        val center = Offset(size.width / 2f, size.height)

        // Track: the full arc, dim
        drawArc(
            color = CharcoalPanel,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Fill: how far the confidence sweeps, tinted
        drawArc(
            color = tint,
            startAngle = 180f,
            sweepAngle = 180f * animatedConfidence,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // only on JVM
//        val angleRad = Math.toRadians((180f - 180f * animatedConfidence).toDouble())
        val angleRad = (180.0 - 180.0 * animatedConfidence) * (PI / 180.0)

        val needleLength = radius - strokeWidth
        val needleEnd = Offset(
            x = center.x + (needleLength * cos(angleRad)).toFloat(),
            y = center.y - (needleLength * sin(angleRad)).toFloat()
        )
        drawLine(
            color = Parchment,
            start = center,
            end = needleEnd,
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun ListeningIndicator() {
    val transition = rememberInfiniteTransition(label = "listening")
    val breathe by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    Text(
        text = "· LISTENING ·",
        color = DimAsh.copy(alpha = breathe),
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        letterSpacing = 5.sp
    )
}